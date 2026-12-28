package com.nucleolab.advanced;

import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.BadgeState;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.DosimeterKind;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.RadiationField;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Wearable Passive Personal Dosimeter Badge (TLD-100 LiF:Mg,Ti or OSL Al2O3:C).
 * Continuously accumulates real 3D RadiationField dose in the player's inventory while touring
 * BWR turbine halls, fusion parks, or calibration sources; then read out in the Dosimetry Reader
 * & zeroed in the 300-400 C Annealing Oven!
 */
public final class PassiveDosimeterBadgeItem extends Item {
    private final DosimeterKind defaultKind;

    PassiveDosimeterBadgeItem(DosimeterKind kind) {
        super(new Properties().stacksTo(1));
        this.defaultKind = kind;
    }

    public DosimeterKind defaultKind() { return defaultKind; }

    public static BadgeState state(ItemStack stack) {
        var comp = stack.get(AdvancedContent.PASSIVE_BADGE_DATA.get());
        if (comp != null) return comp.toState();
        var kind = stack.getItem() instanceof PassiveDosimeterBadgeItem badge
                ? badge.defaultKind : DosimeterKind.TLD_LIF;
        return BadgeState.fresh(kind);
    }

    public static void writeState(ItemStack stack, BadgeState state) {
        stack.set(AdvancedContent.PASSIVE_BADGE_DATA.get(), PassiveBadgeComponent.fromState(state));
    }

    public static void expose(ItemStack stack, double microSv) {
        writeState(stack, state(stack).expose(microSv));
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean selected) {
        if (!level.isClientSide && entity instanceof Player player && player.tickCount % RadiationField.INTERVAL == 0) {
            var rate = player.getData(RadiationContent.RADIATION).rate();
            double totalMicroSvH = rate.total();
            if (totalMicroSvH > 0.5) {
                // Instructional patrol scaling: 100 uSv/h for 10s accumulates ~25 uSv for clear Glow Curves
                double delta = totalMicroSvH * (RadiationField.INTERVAL / 20.0) * 0.025;
                expose(stack, delta);
            }
        }
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        var s = state(stack);
        if (s.thermalCenterDamaged()) {
            lines.add(Component.translatable("adv.nucleolab.badge.ruined").withStyle(ChatFormatting.RED));
            return;
        }
        if (s.residualBackgroundMicroSv() > 5.0) {
            lines.add(Component.translatable("adv.nucleolab.badge.residual",
                    String.format(Locale.ROOT, "%.1f µSv", s.residualBackgroundMicroSv()))
                    .withStyle(ChatFormatting.GOLD));
        }
        if (s.accumulatedMicroSv() >= 0.5) {
            lines.add(Component.translatable("adv.nucleolab.badge.exposed").withStyle(ChatFormatting.AQUA));
        } else {
            lines.add(Component.translatable("adv.nucleolab.badge.fresh", s.reuseCycles()).withStyle(ChatFormatting.GREEN));
        }
    }
}
