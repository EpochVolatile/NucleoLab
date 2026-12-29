package com.nucleolab.machine;

import com.nucleolab.team.Access;
import java.util.function.IntPredicate;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;

/** External pipes never receive the mutable GUI/processing handler or a reference to its live stacks. */
public final class AutomationPorts implements IItemHandler {
    private final BlockEntity owner;
    private final IItemHandler storage;
    private final IntPredicate insert;
    private final IntPredicate extract;

    public AutomationPorts(BlockEntity owner, IItemHandler storage, IntPredicate insert, IntPredicate extract) {
        this.owner = owner;
        this.storage = storage;
        this.insert = insert;
        this.extract = extract;
    }

    /** External cables can supply a protected facility. Only a public generator
     * or buffer exports to anonymous consumers. Internal pulse banks have no output. */
    public static IEnergyStorage energy(BlockEntity owner,IEnergyStorage storage) {
        return storage==null?null:new Energy(owner,storage,true);
    }
    public static IEnergyStorage input(BlockEntity owner,IEnergyStorage storage) {
        return storage==null?null:new Energy(owner,storage,false);
    }
    private record Energy(BlockEntity owner, IEnergyStorage storage, boolean output) implements IEnergyStorage {
        @Override public boolean canReceive(){return !owner.isRemoved() && storage.canReceive();}
        @Override public boolean canExtract(){return output && storage.canExtract() && Access.exposed(owner);}
        @Override public int getEnergyStored(){return owner.isRemoved()?0:storage.getEnergyStored();}
        @Override public int getMaxEnergyStored(){return storage.getMaxEnergyStored();}
        @Override public int receiveEnergy(int amount,boolean simulate){
            if(amount<=0 || !canReceive())return 0;
            int paid=storage.receiveEnergy(amount,simulate);
            if(paid>0 && !simulate)owner.setChanged();
            return paid;
        }
        @Override public int extractEnergy(int amount,boolean simulate){
            if(amount<=0 || !canExtract())return 0;
            int paid=storage.extractEnergy(amount,simulate);
            if(paid>0 && !simulate)owner.setChanged();
            return paid;
        }
    }

    /** Only the reversible cooling loop supports draining. A pipe may cache this
     * view across card changes, so re-evaluate access on each transfer. */
    public static IFluidHandler fluid(BlockEntity owner,IFluidHandler storage,boolean reversible){
        return new Fluid(owner,storage,reversible);
    }

    private record Fluid(BlockEntity owner,IFluidHandler storage,boolean reversible) implements IFluidHandler {
        @Override public int getTanks(){return storage.getTanks();}
        @Override public int getTankCapacity(int i){return storage.getTankCapacity(i);}
        @Override public FluidStack getFluidInTank(int i){
            return Access.exposed(owner)?storage.getFluidInTank(i).copy():FluidStack.EMPTY;
        }
        @Override public boolean isFluidValid(int i,FluidStack fluid){
            return Access.exposed(owner) && !fluid.isEmpty() && storage.isFluidValid(i,fluid);
        }
        @Override public int fill(FluidStack fluid,FluidAction action){
            if(fluid.isEmpty() || !Access.exposed(owner))return 0;
            int n=storage.fill(fluid.copy(),action);
            if(n>0 && action.execute())owner.setChanged();
            return n;
        }
        @Override public FluidStack drain(FluidStack fluid,FluidAction action){
            if(!reversible || fluid.isEmpty() || !Access.exposed(owner))return FluidStack.EMPTY;
            return finish(storage.drain(fluid,action),action);
        }
        @Override public FluidStack drain(int amount,FluidAction action){
            if(!reversible || amount<=0 || !Access.exposed(owner))return FluidStack.EMPTY;
            return finish(storage.drain(amount,action),action);
        }
        private FluidStack finish(FluidStack result,FluidAction action){
            if(!result.isEmpty() && action.execute())owner.setChanged();
            return result.copy();
        }
    }

    @Override public int getSlots() { return storage.getSlots(); }
    @Override public int getSlotLimit(int slot) { return storage.getSlotLimit(slot); }
    @Override public ItemStack getStackInSlot(int slot) {
        return !Access.exposed(owner) ? ItemStack.EMPTY : storage.getStackInSlot(slot).copy();
    }
    @Override public boolean isItemValid(int slot, ItemStack stack) {
        return Access.exposed(owner) && insert.test(slot) && storage.isItemValid(slot, stack);
    }
    @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? storage.insertItem(slot, stack.copy(), simulate) : stack;
    }
    @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return Access.exposed(owner) && amount > 0 && extract.test(slot)
                ? storage.extractItem(slot, amount, simulate).copy() : ItemStack.EMPTY;
    }
}
