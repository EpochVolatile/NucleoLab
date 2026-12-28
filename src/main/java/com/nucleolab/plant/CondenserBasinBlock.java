package com.nucleolab.plant;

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

public final class CondenserBasinBlock extends com.nucleolab.machine.EquipmentBlock implements EntityBlock {
    public CondenserBasinBlock() {
        super("condenser_basin", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CondenserBasinBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CondenserBasinBlockEntity basin) {
            var st = basin.inspect();
            player.displayClientMessage(Component.translatable(
                    st.valid() ? "plant.nucleolab.tower_ready" : "plant.nucleolab.tower_incomplete",
                    st.height(), st.shellBlocks()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
