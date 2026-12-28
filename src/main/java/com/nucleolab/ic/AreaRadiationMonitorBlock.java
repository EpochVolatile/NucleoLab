package com.nucleolab.ic;

import com.nucleolab.machine.FloorInstrumentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Area Radiation Monitor (ARM) block that emits live redstone power (0..15) proportional
 * to the measured radiation field relative to its alarm threshold.
 */
public final class AreaRadiationMonitorBlock extends FloorInstrumentBlock {
    AreaRadiationMonitorBlock() {
        super(AreaRadiationMonitorBlockEntity::new);
    }

    @Override protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction dir) {
        if (level.getBlockEntity(pos) instanceof AreaRadiationMonitorBlockEntity arm) {
            return arm.redstoneSignal();
        }
        return 0;
    }
}
