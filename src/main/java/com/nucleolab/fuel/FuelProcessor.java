package com.nucleolab.fuel;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.PoweredMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** One item per port. A complete, valid input set and empty output ports are required on every powered tick. */
abstract class FuelProcessor extends PoweredMachine {
    private final int inputs, ticks, cost;
    private int progress;

    FuelProcessor(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineMenu.Layout layout,
                  int inputs, int ticks, int cost) {
        super(type, pos, state, layout);
        this.inputs = inputs;
        this.ticks = ticks;
        this.cost = cost;
    }

    @Override protected final void slotChanged(int slot) { progress = 0; }

    @Override protected final void work(ServerLevel world) {
        for (int i = 0; i < inputs; i++) {
            if (stack(i).isEmpty() || !items.isItemValid(i, stack(i))) return;
        }
        for (int i = inputs; i < items.getSlots(); i++) if (!stack(i).isEmpty()) return;
        if (!spend(cost) || ++progress < ticks) return;
        produce();
        for (int i = 0; i < inputs; i++) items.setStackInSlot(i, ItemStack.EMPTY);
    }

    protected abstract void produce();

    @Override protected final int reading(int index) { return index == 0 ? progress : input().getEnergyStored(); }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.putInt("progress", progress);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        progress = Math.clamp(tag.getInt("progress"), 0, ticks - 1);
    }
}
