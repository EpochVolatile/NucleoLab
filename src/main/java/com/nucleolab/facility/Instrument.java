package com.nucleolab.facility;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.team.Access;
import com.nucleolab.process.ProcessRecipe;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.*;
import net.neoforged.neoforge.items.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** A closed optical or materials station. Manual buttons and pipes use the
 * same four bins. Only the server can consume inputs or commit a result. */
public abstract class Instrument extends BlockEntity implements MenuProvider {
    protected final ItemStackHandler bins=new ItemStackHandler(4){
        @Override public boolean isItemValid(int slot,ItemStack stack){
            return slot>=0 && slot<2 && !stack.isEmpty() && accepts(slot,stack);
        }
        @Override protected void onContentsChanged(int i){setChanged();}
    };
    private final IItemHandler port=new AutomationPorts(this,bins,i->i>=0&&i<2,i->i>=2&&i<4);
    private final Bank bank;
    private static final class Bank extends EnergyStorage {
        Bank(int capacity){super(capacity,4096,0);}
        void set(int n){energy=Math.clamp(n,0,capacity);}
    }

    protected Instrument(BlockEntityType<?> type,BlockPos pos,BlockState state,int capacity){
        super(type,pos,state);
        bank=new Bank(capacity);
    }
    @Override public Component getDisplayName(){return getBlockState().getBlock().getName();}
    public final IEnergyStorage energyPort(){return AutomationPorts.input(this,bank);}
    public final IItemHandler itemPort(){return port;}
    public final int charge(){return bank.getEnergyStored();}
    protected final void charge(int n){bank.set(n);setChanged();}
    protected final void pull(ServerLevel l,int target){
        if(target<=charge())return;
        for(Direction face:Direction.values()){
            var pos=worldPosition.relative(face);
            if(!l.isLoaded(pos)||!Access.mayConnect(this,pos))continue;
            var source=l.getCapability(Capabilities.EnergyStorage.BLOCK,pos,face.getOpposite());
            if(source==null || !source.canExtract())continue;
            int quote=bank.receiveEnergy(target-charge(),true);
            int got=source.extractEnergy(quote,false);
            if(got>0){bank.receiveEnergy(Math.min(got,quote),false);setChanged();}
            if(charge()>=target)break;
        }
    }

    protected boolean accepts(int index,ItemStack stack){
        if(!(level instanceof ServerLevel l))return false;
        var other=slot(1-index);
        for(var r:ProcessRecipe.at(l,getBlockState().getBlock())){
            if(r.accepts(index,stack,l.getGameTime()) &&
                    (other.isEmpty() || r.accepts(1-index,other,l.getGameTime())))return true;
        }
        return false;
    }
    public final boolean near(ServerPlayer p){
        return !isRemoved() && p.isAlive() && level==p.level() && level.isLoaded(worldPosition)
                && p.canInteractWithBlock(worldPosition,1) && level.getBlockEntity(worldPosition)==this
                && !com.nucleolab.command.PlannedPlacement.reserved(p.serverLevel(),worldPosition);
    }
    protected boolean loadSupply(ItemStack hand){return false;}
    protected void dropSupplies(){}
    public final boolean offer(ServerPlayer p,ItemStack hand){
        if(!near(p) || !Access.write(p,this) || hand.isEmpty() || hand!=p.getMainHandItem())return false;
        if(loadSupply(hand))return true;
        for(int i=0;i<2;i++)if(bins.isItemValid(i,hand) && bins.insertItem(i,hand.copyWithCount(1),false).isEmpty()){
            hand.shrink(1);return true;
        }
        return false;
    }
    public final void take(ServerPlayer p,boolean inputs){
        if(!near(p) || !Access.write(p,this))return;
        if(inputs)cancel();
        for(int i=inputs?0:2,end=i+2;i<end;i++){
            var s=bins.extractItem(i,64,false);
            if(!s.isEmpty())ItemHandlerHelper.giveItemToPlayer(p,s);
        }
    }
    public final void eject(){
        dropSupplies();
        for(int i=0;i<4;i++){
            var drop=bins.extractItem(i,64,false);
            if(!drop.isEmpty())Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,
                    worldPosition.getZ()+.5,drop);
        }
    }
    protected final ItemStack slot(int slot){return bins.getStackInSlot(slot);}
    protected final void lit(boolean active){
        var state=getBlockState();
        if(!isRemoved() && state.getValue(LIT)!=active)
            level.setBlock(worldPosition,state.setValue(LIT,active),Block.UPDATE_CLIENTS);
    }
    public abstract void tick(ServerLevel level);
    protected abstract void cancel();
    public abstract int meter(int index);
    public abstract boolean button(ServerPlayer p,int id);
    public abstract Component first();
    public abstract Component second();
    public abstract boolean asleep();
    public abstract boolean protect(ServerLevel level,java.util.function.Consumer<BlockPos> mark);

    @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.saveAdditional(tag,r);
        tag.put("trays",bins.serializeNBT(r));
        tag.putInt("fe",charge());
    }
    @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider r){
        super.loadAdditional(tag,r);
        if(tag.contains("trays")){
            var data=tag.getCompound("trays").copy();data.putInt("Size",4);
            bins.deserializeNBT(r,data);
        }
        bank.set(tag.getInt("fe"));
    }
}
