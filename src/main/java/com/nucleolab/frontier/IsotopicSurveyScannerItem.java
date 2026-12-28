package com.nucleolab.frontier;

import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.RadiationField;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Survival Handheld Isotopic Survey Scanner:
 * Right-click scans a 24-block radius for live RadiationEmitters AND 16-block radius for buried
 * Uraninite / Galena / Borax nuclear ores, reporting exact direction, distance & dominant channel!
 */
public final class IsotopicSurveyScannerItem extends Item {
    public IsotopicSurveyScannerItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            var pos = sp.blockPosition();
            var det = RadiationField.center(pos);
            var sources = RadiationField.sources(sl, det, 24);
            if (!sources.isEmpty()) {
                var best = sources.get(0);
                double bestD2 = best.position().distanceSquared(det);
                for (var s : sources) {
                    double d2 = s.position().distanceSquared(det);
                    if (d2 < bestD2) { best = s; bestD2 = d2; }
                }
                double dist = Math.sqrt(bestD2);
                String dir = cardinal(best.position().x() - det.x(), best.position().z() - det.z());
                var rate = RadiationField.at(sl, det);
                sp.displayClientMessage(Component.translatable("frontier.nucleolab.scanner.source",
                        sources.size(), String.format(Locale.ROOT, "%.1f", dist), dir,
                        String.format(Locale.ROOT, "%.2f", rate.total())), true);
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
            // Otherwise scan 14-block radius for buried nuclear ores (Uraninite / Galena / Borax)!
            BlockPos foundOre = null;
            String oreKey = "";
            double bestOreD2 = Double.MAX_VALUE;
            for (int dx = -14; dx <= 14; dx++) {
                for (int dy = -10; dy <= 10; dy++) {
                    for (int dz = -14; dz <= 14; dz++) {
                        double d2 = dx * dx + dy * dy + dz * dz;
                        if (d2 >= bestOreD2) continue;
                        var p = pos.offset(dx, dy, dz);
                        if (!sl.isLoaded(p)) continue;
                        var st = sl.getBlockState(p);
                        if (st.is(RadiationContent.URANINITE.get())) { foundOre = p; oreKey = "block.nucleolab.uraninite_ore"; bestOreD2 = d2; }
                        else if (st.is(RadiationContent.GALENA.get())) { foundOre = p; oreKey = "block.nucleolab.galena_ore"; bestOreD2 = d2; }
                        else if (st.is(RadiationContent.BORAX.get())) { foundOre = p; oreKey = "block.nucleolab.borax_ore"; bestOreD2 = d2; }
                    }
                }
            }
            if (foundOre != null) {
                double dist = Math.sqrt(bestOreD2);
                String dir = cardinal(foundOre.getX() - pos.getX(), foundOre.getZ() - pos.getZ());
                sp.displayClientMessage(Component.translatable("frontier.nucleolab.scanner.ore",
                        Component.translatable(oreKey), String.format(Locale.ROOT, "%.1f", dist), dir, foundOre.getY()), true);
            } else {
                sp.displayClientMessage(Component.translatable("frontier.nucleolab.scanner.clear"), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static String cardinal(double dx, double dz) {
        if (Math.abs(dx) < 0.5 && Math.abs(dz) < 0.5) return "HERE";
        if (Math.abs(dx) > Math.abs(dz)) return dx > 0 ? "E" : "W";
        return dz > 0 ? "S" : "N";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("frontier.nucleolab.scanner.tip").withStyle(ChatFormatting.AQUA));
    }
}
