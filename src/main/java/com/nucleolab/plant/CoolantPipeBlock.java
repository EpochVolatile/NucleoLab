package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class CoolantPipeBlock extends com.nucleolab.machine.EquipmentBlock.Line implements EntityBlock {
    public CoolantPipeBlock() {
        super("coolant_pipe", Properties.ofFullCopy(Blocks.GLASS).strength(3, 8).noOcclusion());
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoolantPipeBlockEntity(pos, state);
    }
}
