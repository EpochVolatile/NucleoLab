package com.nucleolab.detector;

import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.DetectorFamily;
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
        // Old cards reuse two numeric fields. Only spectroscopy stores a peak energy.
        var arch=DetectorArchetype.byId(r.detectorId());
        var probe=Component.translatableWithFallback("detector.nucleolab.arch."+r.detectorId(), r.detectorId());
        var sensor=r.photodetectorId();
        var subject=r.identifiedNuclideId();
        var value=String.format(Locale.ROOT,"%.5g",r.primaryPeakKeV());
        if(r.detectorId().equals("metrology_qa")){
            var key=switch(sensor){
                case "cv_vfd_volts" -> "volts";
                case "he_leak_log10" -> "leak";
                default -> "rho";
            };
            tips.add(measurement(key,value));
            tips.add(measurement(r.passed()?"pass":"fail"));
        }else if(r.detectorId().equals("control_room_scada")){
            tips.add(measurement("scada",String.format(Locale.ROOT,"%.2f",r.fwhm662()),value));
            tips.add(measurement(r.passed()?"pass":"fail"));
        }else if(subject.equals("personal_dose_uSv")){
            tips.add(measurement("dose",value));
        }else if(subject.equals("2d_beam_centered")){
            tips.add(measurement("spot",value));
        }else if(subject.equals("neutron_flux")){
            tips.add(measurement("flux",value));
        }else if(sensor.equals("modern_spec")){
            tips.add(probe);
            tips.add(measurement(arch==DetectorArchetype.SDD_XRF?"xrf":"width",subject.toUpperCase(Locale.ROOT),value));
        }else if(arch.family==DetectorFamily.GAS_FILLED && !sensor.equals("charge")){
            tips.add(probe);
            tips.add(measurement("bias",subject.toUpperCase(Locale.ROOT),value));
        }else{
            var key="detector.nucleolab.sensor."+sensor;
            if(net.minecraft.locale.Language.getInstance().has(key))
                tips.add(Component.translatable("detector.nucleolab.tip.card_probe",probe,Component.translatable(key)).withStyle(ChatFormatting.AQUA));
            else tips.add(probe);
            tips.add(Component.translatable(sensor.equals("charge") || arch.isSemiconductor() && arch!=DetectorArchetype.HPGE_SEMICONDUCTOR
                            ?"bench.nucleolab.resolution":"detector.nucleolab.tip.card_cal",
                    r.calibrated()?String.format(Locale.ROOT,r.fwhm662()<1?"%.3f%%":"%.1f%%",r.fwhm662()):"--")
                    .withStyle(r.calibrated()?ChatFormatting.GREEN:ChatFormatting.YELLOW));
            if(!subject.isEmpty())tips.add(Component.translatable("detector.nucleolab.tip.card_id",
                    subject.toUpperCase(Locale.ROOT),String.format(Locale.ROOT,"%.1f keV",r.primaryPeakKeV())).withStyle(ChatFormatting.GOLD));
        }
    }

    private static Component measurement(String key,Object... args){
        return Component.translatable("bench.nucleolab."+key,args).withStyle(ChatFormatting.AQUA);
    }
}
