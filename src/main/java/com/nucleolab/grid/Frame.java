package com.nucleolab.grid;

import com.nucleolab.team.Access;

import com.nucleolab.physics.climate.Dispatch;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static com.nucleolab.grid.Grid.say;

/** Manual drawers. Only the board at a unique matching socket may debit them. */
public final class Frame extends BlockEntity {
    private final ItemStackHandler drawers = new ItemStackHandler(Dispatch.SLOTS);
    private int carry;

    /** Standalone rack charging. With a matching board all transfers must pass
     * through it so that a cable cannot bypass the breaker or reserve setting. */
    final net.neoforged.neoforge.energy.IEnergyStorage charger=new net.neoforged.neoforge.energy.IEnergyStorage(){
        @Override public boolean canReceive(){
            if(isRemoved() || !(level instanceof ServerLevel l) || !Access.exposed(Frame.this))return false;
            var front=getBlockState().getValue(GridBlock.FACE);
            var neighbor=worldPosition.relative(front.getClockWise());
            return l.isLoaded(neighbor) && !(l.getBlockEntity(neighbor) instanceof Inverter) && capacity()>0;
        }
        @Override public int receiveEnergy(int max,boolean simulate){
            if(max<=0 || !canReceive())return 0;
            var transfer=Dispatch.charge(max,capacity()-stored(),carry);
            if(!simulate && transfer.input()>0)apply(transfer.saved(),transfer.carry());
            return transfer.input();
        }
        @Override public int extractEnergy(int amount,boolean simulate){return 0;}
        @Override public boolean canExtract(){return false;}
        @Override public int getEnergyStored(){return stored();}
        @Override public int getMaxEnergyStored(){return capacity();}
    };
    public int comparator(){return capacity()==0?0:Math.ceilDiv(15*stored(),capacity());}

    Frame(BlockPos p, BlockState s) { super(Grid.STORAGE.get(), p, s); }
    public int count() {
        int n = 0;
        for (int i=0;i<Dispatch.SLOTS;i++) if (!drawers.getStackInSlot(i).isEmpty()) n++;
        return n;
    }
    public int stored() {
        int n = 0;
        for (int i=0;i<Dispatch.SLOTS;i++) n += Pack.charge(drawers.getStackInSlot(i));
        return n;
    }
    public int capacity() { return count()*Dispatch.STORAGE; }
    int carry() { return carry; }

    private void refresh() {
        setChanged();
        if (level == null || isRemoved()) return;
        var state=getBlockState();
        var next=state.setValue(GridBlock.MODE,count()).setValue(LIT,stored()>0);
        if (state!=next) level.setBlock(worldPosition,next,Block.UPDATE_ALL);
    }

    private void notifyBoard() {
        if (!(level instanceof ServerLevel world)) return;
        var neighbor=worldPosition.relative(getBlockState().getValue(GridBlock.FACE).getClockWise());
        if (world.isLoaded(neighbor) && world.getBlockEntity(neighbor) instanceof Inverter unit)
            unit.storageChanged(world);
    }

    /** Used by the demonstration builder and real player interactions. Always take one. */
    public boolean insert(ItemStack stack) {
        if (!stack.is(Grid.PACK.get()) || isRemoved() || !(level instanceof ServerLevel)) return false;
        for (int i=0;i<Dispatch.SLOTS;i++) if (drawers.getStackInSlot(i).isEmpty()) {
            drawers.setStackInSlot(i,stack.split(1));
            refresh();
            notifyBoard();
            return true;
        }
        return false;
    }
    public void use(ServerPlayer user, ItemStack held, boolean remove) {
        if ((remove || !held.isEmpty()) && !Access.write(user,this))return;
        if (remove) {
            for (int i=Dispatch.SLOTS-1;i>=0;i--) {
                var taken=drawers.extractItem(i,1,false);
                if (!taken.isEmpty()) {
                    refresh();
                    notifyBoard();
                    if (!user.addItem(taken)) user.drop(taken,false);
                    break;
                }
            }
        } else if (held.is(Grid.PACK.get())) {
            if (insert(held)) Grid.award(user,"drawer");
            else {
                user.displayClientMessage(say("full"),true);
                return;
            }
        }
        user.displayClientMessage(say("rack",count(),stored(),capacity()),true);
    }
    void spill(ServerLevel world) {
        for (int i=0;i<Dispatch.SLOTS;i++) {
            var stack=drawers.extractItem(i,1,false);
            if (!stack.isEmpty()) Containers.dropItemStack(world,worldPosition.getX()+.5,worldPosition.getY()+.35,
                    worldPosition.getZ()+.5,stack);
        }
        notifyBoard();
    }
    void apply(int delta, int tenths) {
        if (delta==0 && carry==tenths) return;
        if (stored()+delta<0 || stored()+delta>capacity()) throw new IllegalStateException("Invalid drawer transfer");
        for (int i=0;i<Dispatch.SLOTS && delta!=0;i++) {
            var item=drawers.getStackInSlot(delta>0 ? i : Dispatch.SLOTS-1-i);
            if (item.isEmpty()) continue;
            int old=Pack.charge(item);
            int next=Math.clamp(old+delta,0,Dispatch.STORAGE);
            Pack.set(item,next);
            delta-=next-old;
        }
        carry=tenths;
        refresh();
    }
    @Override protected void saveAdditional(CompoundTag data, HolderLookup.Provider lookup) {
        super.saveAdditional(data,lookup);
        data.put("drawers",drawers.serializeNBT(lookup));
        data.putInt("tenths",carry);
    }
    @Override protected void loadAdditional(CompoundTag data, HolderLookup.Provider lookup) {
        super.loadAdditional(data,lookup);
        if (data.contains("drawers")) {
            var tag=data.getCompound("drawers");
            tag.putInt("Size",Dispatch.SLOTS);
            drawers.deserializeNBT(lookup,tag);
        }
        carry=Math.clamp(data.getInt("tenths"),0,9);
    }
}
