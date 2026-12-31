package com.nucleolab.process;

import com.nucleolab.team.Access;
import java.util.*;
import java.util.function.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.Containers;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.*;

/** Two feed positions, four independent product bins. PGNA keeps its historic 0/1 layout.
 * A machine commits only after every product and site prerequisite has been checked. */
public final class BatchLine {
    private final BlockEntity owner;
    private final ItemStackHandler storage;
    private final int outputs;
    private final int auxiliary;
    private final int chart;
    private int progress,water;
    private ProcessRecipe running;
    private boolean completing;

    public BatchLine(BlockEntity owner,int outputs,boolean secondInput) {
        this(owner,outputs,secondInput,false);
    }
    public BatchLine(BlockEntity owner,int outputs,boolean secondInput,boolean pharmacy) {
        this.owner=owner;
        this.outputs=outputs;
        auxiliary=secondInput?outputs+1:-1;
        chart=pharmacy?outputs+2:-1;
        storage=new ItemStackHandler(1+outputs+(secondInput?1:0)+(pharmacy?1:0)){
            @Override protected void onContentsChanged(int slot){owner.setChanged();}
        };
    }

    private boolean available(){return !completing && Access.exposed(owner);}
    private ItemStack feed(int port){return port==0?storage.getStackInSlot(0):
            auxiliary<0?ItemStack.EMPTY:storage.getStackInSlot(auxiliary);}
    public int maps(){return chart<0?0:storage.getStackInSlot(chart).getCount();}
    private boolean guides(ProcessRecipe r){
        if(maps()==0 || !com.nucleolab.xfel.Xfel.benefits.getAsBoolean())return false;
        var product=r.products().getFirst();
        return product.is(com.nucleolab.oncology.Clinic.LUTETIUM.get())
                || product.is(com.nucleolab.oncology.Clinic.ACTINIUM.get())
                || product.is(com.nucleolab.oncology.Clinic.BPA.get());
    }
    private void apply(ItemStack s){
        storage.extractItem(chart,1,false);
        s.set(com.nucleolab.xfel.Xfel.GUIDED.get(),true);
    }
    public void stamp(ServerPlayer p,ProcessRecipe r,ItemStack drug){
        if(!completing && guides(r) && Access.write(p,owner) && p.canInteractWithBlock(owner.getBlockPos(),1))apply(drug);
    }
    private boolean accepts(int index,ItemStack s){
        if(index>=0 && index==chart)return s.is(com.nucleolab.xfel.Xfel.MAP.get()) && com.nucleolab.xfel.Xfel.benefits.getAsBoolean();
        if(s.isEmpty() || index<0 || index!=0 && index!=auxiliary || !(owner.getLevel() instanceof ServerLevel l))return false;
        int input=index==0?0:1;
        var other=feed(1-input);
        for(var r:ProcessRecipe.at(l,owner.getBlockState().getBlock()))
            if(r.accepts(input,s,l.getGameTime()) && (other.isEmpty() || r.accepts(1-input,other,l.getGameTime())))
                return true;
        return false;
    }

    public final IItemHandler items=new IItemHandler(){
        @Override public int getSlots(){return storage.getSlots();}
        @Override public int getSlotLimit(int slot){return storage.getSlotLimit(slot);}
        @Override public ItemStack getStackInSlot(int slot){
            return available()?storage.getStackInSlot(slot).copy():ItemStack.EMPTY;
        }
        @Override public boolean isItemValid(int slot,ItemStack s){return available() && accepts(slot,s);}
        @Override public ItemStack insertItem(int slot,ItemStack s,boolean simulate){
            return isItemValid(slot,s)?storage.insertItem(slot,s.copy(),simulate):s;
        }
        @Override public ItemStack extractItem(int slot,int amount,boolean simulate){
            return slot>0 && slot<=outputs && amount>0 && available()?
                    storage.extractItem(slot,amount,simulate).copy():ItemStack.EMPTY;
        }
    };

    public final IFluidHandler inlet=new IFluidHandler(){
        @Override public int getTanks(){return 1;}
        @Override public int getTankCapacity(int index){return index==0?4000:0;}
        @Override public FluidStack getFluidInTank(int index){
            return index==0 && water>0?new FluidStack(Fluids.WATER,water):FluidStack.EMPTY;
        }
        @Override public boolean isFluidValid(int index,FluidStack fluid){
            return index==0 && fluid.is(Fluids.WATER) && fluid.getComponentsPatch().isEmpty();
        }
        @Override public int fill(FluidStack fluid,FluidAction action){
            if(!available() || !isFluidValid(0,fluid))return 0;
            int fill=Math.clamp(fluid.getAmount(),0,4000-water);
            if(fill>0 && action.execute()){water+=fill;owner.setChanged();}
            return fill;
        }
        @Override public FluidStack drain(FluidStack fluid,FluidAction action){return FluidStack.EMPTY;}
        @Override public FluidStack drain(int amount,FluidAction action){return FluidStack.EMPTY;}
    };

    private boolean availableSpace(ProcessRecipe recipe){
        if(recipe.mode()==ProcessSpec.Mode.PGNA){
            // Do not roll a new ore just because an old output is blocking a belt.
            return storage.getStackInSlot(1).isEmpty();
        }
        if(recipe.products().size()>outputs)return false;
        for(int i=0;i<recipe.products().size();i++)
            if(!storage.insertItem(i+1,recipe.products().get(i).copy(),true).isEmpty())return false;
        return true;
    }

    /** Site checks may consume the targeted in-world block. Invoke exactly once on the committing tick. */
    public boolean tick(ServerLevel level,int energy,IntConsumer debit,Predicate<ProcessRecipe> site){
        if(completing || owner.isRemoved() || feed(0).isEmpty() && water==0)return false;
        var r=ProcessRecipe.find(level,owner.getBlockState().getBlock(),feed(0),feed(1));
        if(r==null || water<r.water())return false;
        var station=owner.getBlockState();
        int cost=station.is(com.nucleolab.field.Field.NANO.get())||station.is(com.nucleolab.field.Field.CDI.get())
                ?com.nucleolab.expedition.Polar.cost(owner,r.fe()):r.fe();
        boolean guided=guides(r);
        int duration=r.ticks();
        if(r.mode()==ProcessSpec.Mode.HYDROGEN&&owner instanceof com.nucleolab.field.ProcessUnit u&&u.industrialHeat(level))
            duration=Math.max(1,duration/2);
        if((station.is(com.nucleolab.field.Field.NANO.get())||station.is(com.nucleolab.field.Field.CDI.get())
                ||station.is(com.nucleolab.field.Field.RADIO.get()))&&com.nucleolab.team.Collective.benefit(owner,1))
            duration=Math.max(1,duration*3/4);
        if((feed(1).is(com.nucleolab.field.Field.CLAD.get())||r.products().getFirst().is(com.nucleolab.field.Field.CLAD.get()))
                &&com.nucleolab.team.Collective.benefit(owner,8))duration=Math.max(1,duration/2);
        if(guided){
            cost=com.nucleolab.physics.xfel.Materials.optimized(cost);
            duration=com.nucleolab.physics.xfel.Materials.optimized(duration);
        }
        if(energy<cost)return false;
        if(running!=null && running!=r)progress=0;
        running=r;
        if(progress<duration-1){
            progress++;
            owner.setChanged();
            return false;
        }
        if(!availableSpace(r))return false;
        completing=true;
        try{
            if(!site.test(r) || owner.isRemoved())return false;
            var out=r.produce(feed(0),level.random.nextDouble(),1);
            if(!out.isEmpty()&&(station.is(com.nucleolab.field.Field.PGNA.get())||station.is(com.nucleolab.field.Field.BREED.get()))
                    &&com.nucleolab.team.Collective.benefit(owner,16)&&out.getFirst().isStackable()
                    &&storage.insertItem(1,out.getFirst().copyWithCount(out.getFirst().getCount()+1),true).isEmpty())out.getFirst().grow(1);
            if(guided)apply(out.getFirst());
            for(int i=0;i<r.inputs().size();i++)storage.extractItem(i==0?0:auxiliary,1,false);
            debit.accept(cost);
            water-=r.water();
            for(int i=0;i<out.size();i++)storage.insertItem(i+1,out.get(i),false);
            progress=0;
            owner.setChanged();
            return true;
        }finally{completing=false;}
    }

    public int signal(){
        for(int i=1;i<=outputs;i++)if(!storage.getStackInSlot(i).isEmpty())return 15;
        return progress>0?8:!feed(0).isEmpty() || !feed(1).isEmpty() || water>0?1:0;
    }
    public int water(){return water;}
    public boolean feedByHand(ServerPlayer user,ItemStack hand){
        if(completing || !Access.write(user,owner)||!user.canInteractWithBlock(owner.getBlockPos(),1)
                || hand!=user.getMainHandItem() || hand.isEmpty())return false;
        for(int i:new int[]{0,auxiliary,chart}){
            if(i<0 || !accepts(i,hand))continue;
            if(!storage.insertItem(i,hand.copyWithCount(1),false).isEmpty())continue;
            hand.shrink(1);return true;
        }
        return false;
    }
    public void collect(ServerPlayer user,boolean returnInputs){
        if(completing || !Access.write(user,owner))return;
        for(int i=0;i<storage.getSlots();i++){
            if((i==0 || i==auxiliary || i==chart)!=returnInputs)continue;
            var s=storage.extractItem(i,64,false);
            if(!s.isEmpty())ItemHandlerHelper.giveItemToPlayer(user,s);
        }
        if(returnInputs){progress=0;owner.setChanged();}
    }
    public void drop(){
        var p=owner.getBlockPos();
        for(int i=0;i<storage.getSlots();i++){
            var stack=storage.extractItem(i,64,false);
            if(!stack.isEmpty())Containers.dropItemStack(owner.getLevel(),p.getX()+.5,p.getY()+.5,p.getZ()+.5,stack);
        }
    }
    public void save(CompoundTag tag,HolderLookup.Provider registries){
        var data=storage.serializeNBT(registries);
        // Leave the three original ports and their on-disk layout unchanged without an atlas.
        if(chart>=0 && maps()==0)data.putInt("Size",chart);
        if(progress>0)data.putInt("Ticks",progress);
        if(water>0)data.putInt("Water",water);
        if(!data.getList("Items",10).isEmpty() || progress>0 || water>0)tag.put("BatchLine",data);
    }
    public void load(CompoundTag tag,HolderLookup.Provider registries,boolean legacySorter){
        if(tag.contains("BatchLine")){
            var data=tag.getCompound("BatchLine");
            progress=Math.clamp(data.getInt("Ticks"),0,71999);
            water=Math.clamp(data.getInt("Water"),0,4000);
            if(chart>=0){data=data.copy();data.putInt("Size",chart+1);}
            storage.deserializeNBT(registries,com.nucleolab.server.SavedValues.fixedSlots(data,storage));
        }else if(legacySorter && tag.contains("slots")){
            storage.deserializeNBT(registries,com.nucleolab.server.SavedValues.fixedSlots(tag.getCompound("slots"),storage));
        }
    }
}
