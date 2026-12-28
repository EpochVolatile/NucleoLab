package com.nucleolab.frontier;

import com.nucleolab.machine.FloorInstrumentBlock;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Preserve the footprint and item model. A comparator can drive remote
 * indicators in a separate control room without a global network. */
public final class HallBlock extends FloorInstrumentBlock {
    public HallBlock(BiFunction<BlockPos, BlockState, ? extends HallConsole> factory) {
        super(factory);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this) && level.getBlockEntity(pos) instanceof HallConsole panel) panel.disconnect();
        super.onRemove(state,level,pos,next,moving);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }

    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof HallConsole panel && panel.running() ? 15 : 0;
    }
}
