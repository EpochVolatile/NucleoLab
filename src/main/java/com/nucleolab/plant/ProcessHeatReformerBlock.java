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

/** Industrial high-temperature process-heat & thermochemical hydrogen reformer for VHTR/GFR loops. */
public final class ProcessHeatReformerBlock extends com.nucleolab.machine.EquipmentBlock implements EntityBlock {
    public ProcessHeatReformerBlock() {
        super("process_heat_reformer", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ProcessHeatReformerBlockEntity(pos, state);
    }

    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("heat_reformer", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof ProcessHeatReformerBlockEntity be) {
                if (btn == 1) {
                    var stack = be.extractHydrogen();
                    if (!stack.isEmpty()) p.getInventory().placeItemBackInInventory(stack);
                }
                openPanel(p, pos, be);
            }
        });
    }

    private static boolean openPanel(ServerPlayer sp, BlockPos pos, ProcessHeatReformerBlockEntity be) {
        var meters = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.Meter(
                Component.translatable("stationui.nucleolab.progress"),
                Component.literal(Math.round(be.hydrogenProgress() * 100f) + "%  ·  " + be.storedHydrogen()),
                Math.clamp(be.hydrogenProgress(), 0f, 1f),
                be.storedHydrogen() > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.CYAN));
        var lines = java.util.List.<Component>of(Component.translatable("plant.nucleolab.reformer_status",
                String.format(java.util.Locale.ROOT, "%.0f", be.outletK()),
                String.format(java.util.Locale.ROOT, "%.1f", be.processHeatMW()),
                Math.round(be.hydrogenProgress() * 100f),
                be.storedHydrogen()));
        var btns = java.util.List.of(
                new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1, Component.translatable("stationui.nucleolab.take_out"), be.storedHydrogen() > 0, false),
                new com.nucleolab.climate.InfoPanelNet.ButtonSpec(2, Component.translatable("stationui.nucleolab.refresh"), true, false));
        int accent = be.processHeatMW() > 0 ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD;
        return com.nucleolab.climate.InfoPanelNet.showInteractive(sp, pos, "heat_reformer",
                be.getBlockState().getBlock().getName(),
                Component.literal(String.format(java.util.Locale.ROOT, "%.0f K", be.outletK())),
                meters, lines, Component.empty(), accent, btns);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                         Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof ProcessHeatReformerBlockEntity be) {
            if (openPanel(sp, pos, be)) return InteractionResult.CONSUME;
            var stack = be.extractHydrogen();
            if (!stack.isEmpty()) {
                sp.getInventory().placeItemBackInInventory(stack);
            }
            sp.displayClientMessage(Component.translatable("plant.nucleolab.reformer_status",
                    String.format(java.util.Locale.ROOT, "%.0f", be.outletK()),
                    String.format(java.util.Locale.ROOT, "%.1f", be.processHeatMW()),
                    Math.round(be.hydrogenProgress() * 100f),
                    be.storedHydrogen()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this) && !level.isClientSide && level.getBlockEntity(pos) instanceof ProcessHeatReformerBlockEntity be) {
            var stack = be.extractHydrogen();
            if (!stack.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
