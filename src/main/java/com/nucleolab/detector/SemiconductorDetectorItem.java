package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Stateful Semiconductor Detector item (Gold-Silicon SBD, Silicon PIN Diode, or CVD Diamond).
 * Demonstrates real-world SBD bare-surface fragility: touching/handling an SBD chip carelessly
 * (right-click while standing in rain or bare-handed) contaminates the gold barrier and ruins leakage!
 */
public final class SemiconductorDetectorItem extends Item {
    SemiconductorDetectorItem() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack of(SemiconductorDetectorComponent data) {
        var stack = DetectorContent.SEMICONDUCTOR_DETECTOR.toStack();
        stack.set(DetectorContent.SEMICONDUCTOR_DATA.get(), data);
        return stack;
    }

    public static SemiconductorDetectorComponent data(ItemStack stack) {
        var comp = stack.get(DetectorContent.SEMICONDUCTOR_DATA.get());
        return comp != null ? comp : SemiconductorDetectorComponent.ideal(DetectorArchetype.SBD_SILICON, false);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        var d = data(stack);
        if (!level.isClientSide && d.archetype() == DetectorArchetype.SBD_SILICON && d.surfaceClean() && !player.isShiftKeyDown()) {
            // Bare-hand touch warning / educational SBD surface contamination demo
            stack.set(DetectorContent.SEMICONDUCTOR_DATA.get(), d.contaminated());
            player.displayClientMessage(Component.translatable("detector.nucleolab.semi.sbd_touched")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override public Component getName(ItemStack stack) {
        var d = data(stack);
        return Component.translatable("detector.nucleolab.semi_named",
                Component.translatable("detector.nucleolab.arch." + d.archetypeId()));
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        var d = data(stack);
        var arch = d.archetype();
        if (arch == DetectorArchetype.SBD_SILICON) {
            tip.add(Component.translatable("detector.nucleolab.semi.tip_sbd",
                    String.format(Locale.ROOT, "%.0f nm", d.goldThicknessNm()),
                    d.surfaceClean() ? "CLEAN" : "CONTAMINATED!")
                    .withStyle(d.surfaceClean() && d.goldThicknessNm() <= 60.0 ? ChatFormatting.YELLOW : ChatFormatting.RED));
        } else if (arch == DetectorArchetype.SI_PIN) {
            tip.add(Component.translatable("detector.nucleolab.semi.tip_pin",
                    String.format(Locale.ROOT, "%.1f kΩ·cm", d.resistivityKOhmCm()),
                    d.passivationIntact() ? "SiO₂ OK" : "CRACKED!")
                    .withStyle(d.passivationIntact() && d.resistivityKOhmCm() >= 3.0 ? ChatFormatting.AQUA : ChatFormatting.RED));
        } else {
            tip.add(Component.translatable("detector.nucleolab.semi.tip_diamond",
                    d.cvdSingleCrystal() ? "scCVD (Single)" : "pCVD (Poly)",
                    String.format(Locale.ROOT, "%.0f%%", (1.0 - d.cvdDefectDensity()) * 100.0))
                    .withStyle(d.cvdSingleCrystal() ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD));
        }
        tip.add(Component.translatable(d.guardRingInstalled()
                ? "detector.nucleolab.gas.guard_ok" : "detector.nucleolab.gas.guard_missing")
                .withStyle(d.guardRingInstalled() ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (d.calibrated()) {
            tip.add(Component.translatable("detector.nucleolab.semi.cal_ok",
                    String.format(Locale.ROOT, "%.0f V", d.calibratedBiasV()),
                    String.format(Locale.ROOT, "%.2f nA", d.measuredLeakageNa()),
                    String.format(Locale.ROOT, "%.0f%%", d.measuredCce() * 100.0))
                    .withStyle(ChatFormatting.GREEN));
        } else {
            tip.add(Component.translatable("detector.nucleolab.semi.cal_needed").withStyle(ChatFormatting.GRAY));
        }
    }
}
