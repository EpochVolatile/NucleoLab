package com.nucleolab.detector;

import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Portable MCA calibration report & gamma-spectroscopy log card (AE2/storage friendly). */
public final class SpectrumDataCardItem extends Item {
    public SpectrumDataCardItem() {
        super(new Properties().stacksTo(1));
    }

    public static ItemStack of(SpectrumReportComponent report) {
        var stack = DetectorContent.SPECTRUM_DATA_CARD.toStack();
        stack.set(DetectorContent.REPORT_DATA.get(), report);
        return stack;
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        var r = stack.get(DetectorContent.REPORT_DATA.get());
        if (r == null) {
            tips.add(Component.translatable("detector.nucleolab.tip.card_blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        tips.add(Component.translatable("detector.nucleolab.tip.card_probe",
                Component.translatable("detector.nucleolab.arch." + r.detectorId()),
                Component.translatable("detector.nucleolab.sensor." + r.photodetectorId())).withStyle(ChatFormatting.AQUA));
        tips.add(Component.translatable("detector.nucleolab.tip.card_cal",
                r.calibrated() ? String.format(Locale.ROOT, r.fwhm662() < 1 ? "%.3f%%" : "%.1f%%", r.fwhm662()) : "--")
                .withStyle(r.calibrated() ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        if (!r.identifiedNuclideId().isEmpty()) {
            tips.add(Component.translatable("detector.nucleolab.tip.card_id",
                    r.identifiedNuclideId().toUpperCase(Locale.ROOT),
                    String.format(Locale.ROOT, "%.1f keV", r.primaryPeakKeV())).withStyle(ChatFormatting.GOLD));
        }
    }
}
