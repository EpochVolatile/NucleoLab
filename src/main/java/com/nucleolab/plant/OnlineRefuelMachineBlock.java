package com.nucleolab.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** CANDU / PHWR online refueling gantry dock enabling fuel exchange at full power. */
public final class OnlineRefuelMachineBlock extends com.nucleolab.machine.EquipmentBlock implements EntityBlock {
    public OnlineRefuelMachineBlock() {
        super("online_refuel_machine", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OnlineRefuelMachineBlockEntity(pos, state);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof OnlineRefuelMachineBlockEntity be) {
            sp.displayClientMessage(Component.translatable("plant.nucleolab.refueler_status",
                    be.refuelCount(), Math.round((1f - be.fuelDepletion()) * 100f)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
