package com.nucleolab.history;

import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.history.OkloNaturalReactorSimulator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

/**
 * Survival Geochronology & Oklo Natural-Reactor Rock Hammer (16.0.0):
 * Right-click stone, sandstone, granite, deepslate, or Oklo sandstone matrix to assay geological era (Ga),
 * calculate exact historical U-235 enrichment at that epoch, and determine whether natural fission was possible!
 */
public final class OkloGeochronHammerItem extends Item {
    public OkloGeochronHammerItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        var level = ctx.getLevel();
        var player = ctx.getPlayer();
        if (level.isClientSide || player == null) return InteractionResult.sidedSuccess(level.isClientSide);
        var state = level.getBlockState(ctx.getClickedPos());

        double ageGa;
        if (state.is(HistoryContent.OKLO_SANDSTONE_MATRIX.get()) || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE)) {
            ageGa = 1.70; // Francevillian Basin, Oklo Gabon (~1.7 Ga!)
        } else if (state.is(Blocks.DEEPSLATE) || state.is(Blocks.COBBLED_DEEPSLATE) || state.is(Blocks.BEDROCK)) {
            ageGa = 2.80; // Archean craton shield (~2.8 Ga!)
        } else if (state.is(Blocks.GRANITE) || state.is(Blocks.POLISHED_GRANITE)) {
            ageGa = 1.40; // Proterozoic basement granite (~1.4 Ga)
        } else {
            ageGa = 0.05; // Recent Cenozoic crust (~50 Ma, 0.75% U-235)
        }

        double u235Pct = OkloNaturalReactorSimulator.naturalU235PercentAtAgeGa(ageGa);
        boolean okloCapable = u235Pct >= 2.8;
        if (player instanceof ServerPlayer sp) {
            GuideProgress.observeHistoryMuseum(sp, 10);
        }
        player.displayClientMessage(Component.translatable(
                okloCapable ? "h16.nucleolab.hammer.critical_era" : "h16.nucleolab.hammer.modern_era",
                String.format("%.2f", ageGa), String.format("%.2f", u235Pct)), false);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Component.translatable("h16.nucleolab.hammer.tip").withStyle(ChatFormatting.GOLD));
    }
}
