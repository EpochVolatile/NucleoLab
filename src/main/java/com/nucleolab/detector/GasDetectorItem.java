package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Fabricated Gas-Filled Detector assembly (Ionization Chamber, P-10 Proportional Counter, or G-M Tube). */
public final class GasDetectorItem extends Item {
    public GasDetectorItem() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack of(GasDetectorComponent data) {
        var stack = DetectorContent.GAS_DETECTOR_ASSEMBLY.toStack();
        stack.set(DetectorContent.GAS_DATA.get(), data);
        return stack;
    }

    public static GasDetectorComponent data(ItemStack stack) {
        return stack.getOrDefault(DetectorContent.GAS_DATA.get(),
                GasDetectorComponent.ideal(DetectorArchetype.IONIZATION_CHAMBER, false));
    }

    @Override public Component getName(ItemStack stack) {
        var g = stack.get(DetectorContent.GAS_DATA.get());
        if (g == null) return super.getName(stack);
        return Component.translatable("detector.nucleolab.gas_named",
                Component.translatable("detector.nucleolab.arch." + g.archetypeId()));
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        var g = stack.get(DetectorContent.GAS_DATA.get());
        if (g == null) return;
        tips.add(Component.translatable("detector.nucleolab.gas.tip_fill",
                Component.translatable("detector.nucleolab.gas.fill." + g.gasFillId()),
                String.format(Locale.ROOT, "%.0f%%", g.anodeCentering() * 100.0))
                .withStyle(ChatFormatting.AQUA));
        if (g.archetype() == DetectorArchetype.IONIZATION_CHAMBER) {
            tips.add(Component.translatable(g.guardRingInstalled()
                    ? "detector.nucleolab.gas.guard_ok" : "detector.nucleolab.gas.guard_missing")
                    .withStyle(g.guardRingInstalled() ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        tips.add(Component.translatable(g.vacuumBakedOut() && g.leakCheckPassed()
                ? "detector.nucleolab.gas.vac_ok" : "detector.nucleolab.gas.vac_bad")
                .withStyle(g.vacuumBakedOut() && g.leakCheckPassed() ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        if (!g.electrodesPolished()) {
            tips.add(Component.translatable("detector.nucleolab.gas.fault.electrode_burr").withStyle(ChatFormatting.RED));
        }
        if (!g.ceramicInsulatorClean()) {
            tips.add(Component.translatable("detector.nucleolab.gas.fault.insulation_creepage").withStyle(ChatFormatting.RED));
        }
        if (g.calibrated()) {
            tips.add(Component.translatable("detector.nucleolab.gas.cal_ok",
                    String.format(Locale.ROOT, "%.0f V", g.calibratedVoltageV()),
                    String.format(Locale.ROOT, "%.1f fA", g.measuredDarkCurrentFa()))
                    .withStyle(ChatFormatting.GREEN));
        } else {
            tips.add(Component.translatable("detector.nucleolab.gas.cal_needed").withStyle(ChatFormatting.YELLOW));
        }
    }
}
