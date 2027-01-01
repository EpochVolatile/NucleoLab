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

    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("online_refuel", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof OnlineRefuelMachineBlockEntity be)
                openPanel(p, pos, be);
        });
    }

    private static boolean openPanel(ServerPlayer sp, BlockPos pos, OnlineRefuelMachineBlockEntity be) {
        float integrity = Math.clamp(1f - be.fuelDepletion(), 0f, 1f);
        var meters = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("stationui.nucleolab.fuel"),
                Component.literal(Math.round(integrity * 100f) + "%"),
                integrity, integrity > 0.3f ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD));
        var lines = java.util.List.<Component>of(Component.translatable("plant.nucleolab.refueler_status",
                be.refuelCount(), Math.round(integrity * 100f)));
        var btns = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                Component.translatable("stationui.nucleolab.refresh"), true, false));
        return com.nucleolab.climate.InfoPanelNet.showInteractive(sp, pos, "online_refuel",
                be.getBlockState().getBlock().getName(), Component.literal("#" + be.refuelCount()),
                meters, lines, Component.empty(), com.nucleolab.climate.InfoPanelNet.CYAN, btns);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof OnlineRefuelMachineBlockEntity be) {
            if (openPanel(sp, pos, be)) return InteractionResult.CONSUME;
            sp.displayClientMessage(Component.translatable("plant.nucleolab.refueler_status",
                    be.refuelCount(), Math.round((1f - be.fuelDepletion()) * 100f)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
