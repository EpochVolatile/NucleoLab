package com.nucleolab.collider;

import com.nucleolab.guide.GuideProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class StandardModelDisplayBlock extends Block {
    StandardModelDisplayBlock() {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).lightLevel(s -> 11));
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                          Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server) GuideProgress.openStandardModel(server);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
