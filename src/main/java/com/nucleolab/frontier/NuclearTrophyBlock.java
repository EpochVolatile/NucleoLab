package com.nucleolab.frontier;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Placeable Commemorative 3D Hologram Trophy Pedestal — Right-Click cycles 6 Nuclear Monument Holograms! */
public final class NuclearTrophyBlock extends Block implements EntityBlock {
    public NuclearTrophyBlock() {
        super(Properties.ofFullCopy(Blocks.QUARTZ_BLOCK).strength(2.5F).lightLevel(s -> 9));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NuclearTrophyBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof NuclearTrophyBlockEntity be) {
            int next = be.cycleHologram();
            player.displayClientMessage(Component.translatable("frontier.nucleolab.trophy.mode_" + next), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
