package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class CrdmDriveBlock extends com.nucleolab.machine.EquipmentBlock implements EntityBlock {
    public CrdmDriveBlock() {
        super("crdm_drive", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrdmDriveBlockEntity(pos, state);
    }
}
