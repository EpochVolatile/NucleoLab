package com.nucleolab.machine;

import java.util.function.IntPredicate;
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

    @Override public int getSlots() { return storage.getSlots(); }
    @Override public int getSlotLimit(int slot) { return storage.getSlotLimit(slot); }
    @Override public ItemStack getStackInSlot(int slot) {
        return owner.isRemoved() ? ItemStack.EMPTY : storage.getStackInSlot(slot).copy();
    }
    @Override public boolean isItemValid(int slot, ItemStack stack) {
        return !owner.isRemoved() && insert.test(slot) && storage.isItemValid(slot, stack);
    }
    @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return isItemValid(slot, stack) ? storage.insertItem(slot, stack.copy(), simulate) : stack;
    }
    @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return !owner.isRemoved() && amount > 0 && extract.test(slot)
                ? storage.extractItem(slot, amount, simulate).copy() : ItemStack.EMPTY;
    }
}
