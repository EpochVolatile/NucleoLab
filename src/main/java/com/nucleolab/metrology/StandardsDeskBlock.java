package com.nucleolab.metrology;

import com.nucleolab.machine.FloorInstrumentBlock;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A replacement in compact mode may reconnect to an intact, colour-keyed installation. */
final class StandardsDeskBlock extends FloorInstrumentBlock {
    StandardsDeskBlock(BiFunction<BlockPos,BlockState,? extends StandardsBench> factory) {
        super(factory);
    }

    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity user,ItemStack stack) {
        super.setPlacedBy(level,pos,state,user,stack);
        if (!level.isClientSide && state.getValue(MODE)==Mode.COMPACT
                && level.getBlockEntity(pos) instanceof StandardsBench station) station.reconnect();
    }
}
