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

    static {
        com.nucleolab.climate.InfoPanelNet.registerHandler("condenser_basin", (p, pos, btn) -> {
            if (p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 100
                    && p.serverLevel().getBlockEntity(pos) instanceof CondenserBasinBlockEntity basin)
                openPanel(p, pos, basin);
        });
    }

    private static boolean openPanel(net.minecraft.server.level.ServerPlayer sp, BlockPos pos, CondenserBasinBlockEntity basin) {
        var st = basin.inspect();
        var lines = java.util.List.<Component>of(Component.translatable(
                st.valid() ? "plant.nucleolab.tower_ready" : "plant.nucleolab.tower_incomplete",
                st.height(), st.shellBlocks()));
        var btns = java.util.List.of(new com.nucleolab.climate.InfoPanelNet.ButtonSpec(1,
                Component.translatable("stationui.nucleolab.refresh"), true, false));
        int accent = st.valid() ? com.nucleolab.climate.InfoPanelNet.GREEN : com.nucleolab.climate.InfoPanelNet.GOLD;
        return com.nucleolab.climate.InfoPanelNet.showInteractive(sp, pos, "condenser_basin",
                basin.getBlockState().getBlock().getName(), Component.literal("H " + st.height() + " m"),
                java.util.List.of(), lines, Component.empty(), accent, btns);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof CondenserBasinBlockEntity basin) {
            if (player instanceof net.minecraft.server.level.ServerPlayer sp && openPanel(sp, pos, basin))
                return InteractionResult.CONSUME;
            var st = basin.inspect();
            player.displayClientMessage(Component.translatable(
                    st.valid() ? "plant.nucleolab.tower_ready" : "plant.nucleolab.tower_incomplete",
                    st.height(), st.shellBlocks()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
