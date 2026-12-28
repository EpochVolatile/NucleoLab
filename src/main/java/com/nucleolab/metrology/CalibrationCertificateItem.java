package com.nucleolab.metrology;

import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** ISO/IEC 17025 Traceable Calibration Certificate issued by Primary & Secondary Metrology Standards. */
public final class CalibrationCertificateItem extends Item {
    CalibrationCertificateItem() {
        super(new Properties().stacksTo(16));
    }

    public static ItemStack of(CalibrationCertificateComponent cert) {
        var stack = new ItemStack(MetrologyContent.CALIBRATION_CERTIFICATE.get());
        stack.set(MetrologyContent.CERT_DATA.get(), cert);
        return stack;
    }

    public static CalibrationCertificateComponent get(ItemStack stack) {
        return stack.getOrDefault(MetrologyContent.CERT_DATA.get(), CalibrationCertificateComponent.blank());
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        var c = get(stack);
        if (!c.isIssued()) {
            lines.add(Component.translatable("met.nucleolab.cert.blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        lines.add(Component.translatable("met.nucleolab.cert.header",
                c.domain().toUpperCase(Locale.ROOT), c.standardId()).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("met.nucleolab.cert.factor",
                c.subjectId(), String.format(Locale.ROOT, "%.4f", c.calFactorN()),
                String.format(Locale.ROOT, "%.2f%%", c.expandedUncPctK2())).withStyle(ChatFormatting.GREEN));
        lines.add(Component.translatable("met.nucleolab.cert.traceable").withStyle(ChatFormatting.GOLD));
    }
}
