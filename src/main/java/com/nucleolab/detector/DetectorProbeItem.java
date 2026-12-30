package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.OpticalChainModel;
import com.nucleolab.physics.detector.PhotodetectorType;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Assembled scintillation detector probe containing crystal, optical interface, hermetic window,
 * photodetector (PMT or SiPM), light-tight housing, and optional MCA calibration certificate.
 * Unsealed NaI(Tl) probes absorb ambient humidity and deliquesce to permanent failure!
 */
public final class DetectorProbeItem extends Item {
    public DetectorProbeItem() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack of(DetectorProbeComponent data) {
        var stack = DetectorContent.DETECTOR_PROBE.toStack();
        stack.set(DetectorContent.PROBE_DATA.get(), data);
        return stack;
    }

    public static DetectorProbeComponent data(ItemStack stack) {
        return stack.getOrDefault(DetectorContent.PROBE_DATA.get(),
                DetectorProbeComponent.ideal(DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI, false));
    }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!(level instanceof ServerLevel server) || server.getGameTime() % 40 != 0) return;
        var p = stack.get(DetectorContent.PROBE_DATA.get());
        if (p == null || p.crystal().hermeticSealed() || p.archetype().hygroscopicity <= 0.0) return;
        boolean wet = entity.isInWaterRainOrBubble() || server.isRainingAt(entity.blockPosition().above());
        var next = p.advanceMoisture(server.getGameTime(), wet);
        if (next != p) stack.set(DetectorContent.PROBE_DATA.get(), next);
    }

    @Override public Component getName(ItemStack stack) {
        var p = stack.get(DetectorContent.PROBE_DATA.get());
        if (p == null) return super.getName(stack);
        return Component.translatable("detector.nucleolab.probe_named",
                Component.translatable("detector.nucleolab.arch." + p.archetype().id),
                Component.translatable("detector.nucleolab.sensor." + p.photodetector().id));
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        var p = stack.get(DetectorContent.PROBE_DATA.get());
        if (p == null) return;
        var report = OpticalChainModel.evaluate(p.toAssemblyInput(0.0, 0.0, 12));
        if(p.crystal().orbital())tips.add(com.nucleolab.orbital.Orbit.text("probe",
                Math.round(report.effectiveLightYieldPhPerMeV())).withStyle(ChatFormatting.AQUA));
        tips.add(Component.translatable("detector.nucleolab.tip.fwhm",
                report.fwhmPercentAt662KeV() >= 99.0
                        ? "--" : String.format(Locale.ROOT, "%.1f%%", report.fwhmPercentAt662KeV()),
                String.format(Locale.ROOT, "%.0f%%", report.photonCollectionEfficiency() * 100.0))
                .withStyle(report.usableForSpectroscopy() ? ChatFormatting.AQUA : ChatFormatting.RED));
        tips.add(Component.translatable(p.calibrated()
                ? "detector.nucleolab.tip.cal_yes" : "detector.nucleolab.tip.cal_no")
                .withStyle(p.calibrated() ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        if (!p.opticalCoupled()) {
            tips.add(Component.translatable("detector.nucleolab.fault.missing_optical_coupling").withStyle(ChatFormatting.GOLD));
        }
        if (!p.lightTightHousing()) {
            tips.add(Component.translatable("detector.nucleolab.fault.ambient_light_flood").withStyle(ChatFormatting.GOLD));
        }
        if (report.deliquescedRuined()) {
            tips.add(Component.translatable("detector.nucleolab.fault.deliquesced").withStyle(ChatFormatting.RED));
        } else if (p.archetype().hygroscopicity >= 0.8 && !p.crystal().hermeticSealed()) {
            tips.add(Component.translatable("detector.nucleolab.tip.hygroscopic_warn",
                    String.format(Locale.ROOT, "%.0f%%", p.crystal().moistureDamage() * 100.0)).withStyle(ChatFormatting.YELLOW));
        }
        if (p.archetype().selfBackgroundLu176) {
            tips.add(Component.translatable("detector.nucleolab.tip.lu176_self").withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
