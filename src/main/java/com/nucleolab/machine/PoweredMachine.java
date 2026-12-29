package com.nucleolab.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** FE input accepts standard pushes and draws from adjacent loaded suppliers, including passive buffers. */
public abstract class PoweredMachine extends LabMachine {
    public static final int CAPACITY = 12000;
    private final Input input = new Input();

    protected PoweredMachine(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineMenu.Layout layout) {
        super(type, pos, state, layout);
    }

    public final IEnergyStorage input() { return input; }

    protected final boolean spend(int amount) { return input.use(amount); }

    @Override protected final void tick(ServerLevel world) {
        int needed = input.receiveEnergy(256, true);
        for (var dir : Direction.values()) {
            if (needed == 0) break;
            var pos = worldPosition.relative(dir);
            if (!world.isLoaded(pos)) continue;
            var source = world.getCapability(Capabilities.EnergyStorage.BLOCK, pos, dir.getOpposite());
            if (source == null || !source.canExtract()) continue;
            needed -= input.receiveEnergy(source.extractEnergy(needed, false), false);
        }
        work(world);
    }

    protected abstract void work(ServerLevel world);

    private final class Input extends EnergyStorage {
        Input() { super(CAPACITY, 512, 0); }

        boolean use(int amount) {
            if (amount <= 0 || energy < amount) return false;
            energy -= amount;
            setChanged();
            return true;
        }

        @Override public int receiveEnergy(int amount, boolean simulate) {
            int accepted = isRemoved()?0:super.receiveEnergy(Math.max(0,amount), simulate);
            if (!simulate && accepted > 0) setChanged();
            return accepted;
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("energy", input.serializeNBT(lookup));
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        if (tag.contains("energy")) input.deserializeNBT(lookup, tag.get("energy"));
    }
}
