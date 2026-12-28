package com.nucleolab.client;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.DetectorProbeComponent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.PulseAcquisition;
import com.nucleolab.detector.LscVialItem;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.GammaSpectrumSimulator;
import com.nucleolab.physics.detector.OpticalChainModel;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.sample.SampleContent;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * Interactive 256-Channel Multi-Channel Analyzer (MCA) Gamma & LSC Spectroscopy Screen.
 * Renders the live 256-bin spectrum curve (Linear or Log scale), photopeak energy labels,
 * Compton edge marker, LYSO natural Lu-176 self-background indicator, HV drift controls,
 * and 2-point Cs-137 / Co-60 calibration workflow.
 */
final class McaSpectrometerScreen extends MachineScreen {
    private boolean logScale;
    private LabButton cal1Btn, cal2Btn, idBtn, rippleBtn, scaleBtn;

    McaSpectrometerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "MCA");
    }

    @Override protected void init() {
        super.init();
        cal1Btn = control(12, 108, 60, 16, Component.translatable("detector.nucleolab.mca.cal1"), 0);
        cal2Btn = control(76, 108, 60, 16, Component.translatable("detector.nucleolab.mca.cal2"), 1);
        idBtn = control(12, 128, 124, 18, Component.translatable("detector.nucleolab.mca.identify"), 2);
        control(12, 150, 22, 16, Component.literal("-1%"), 3);
        control(72, 150, 22, 16, Component.literal("+1%"), 4);
        rippleBtn = control(98, 150, 38, 16, Component.translatable("ui2.nucleolab.mca_stbl"), 5);
        scaleBtn = addRenderableWidget(new LabButton(leftPos + 272, topPos + 28, 36, 14,
                Component.translatable("ui2.nucleolab.scale_lin"), false, b -> {
            logScale = !logScale;
            b.setMessage(Component.translatable(logScale ? "ui2.nucleolab.scale_log" : "ui2.nucleolab.scale_lin"));
        }));
    }

    @Override protected void updateControls() {
        boolean hasProbe = menu.getSlot(0).getItem().is(DetectorContent.DETECTOR_PROBE.get());
        boolean hasAny = hasProbe || menu.getSlot(0).getItem().is(DetectorContent.LSC_VIAL.get());
        cal1Btn.active = hasProbe && !empty(1);
        cal2Btn.active = hasProbe && !empty(1) && v(5) != 0;
        idBtn.active = hasAny || PulseAcquisition.accepts(menu.getSlot(0).getItem());
        rippleBtn.setMessage(Component.translatable(v(3) != 0 ? "ui2.nucleolab.mca_rip" : "ui2.nucleolab.mca_stbl"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean shielded = v(0) != 0;
        int hvOff = v(2);
        boolean ripple = v(3) != 0;
        int light = v(4);
        boolean cal1Locked = v(5) != 0;
        boolean calibrated = v(6) != 0;
        int statusCode = v(7);

        // Slot hint labels above the 4 side-by-side ports
        label(g, Component.translatable("detector.nucleolab.mca.slot_probe"), 12, 178, 30, CYAN);
        label(g, Component.translatable("detector.nucleolab.mca.slot_src"), 42, 178, 30, GOLD);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 71, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 110, 178, 28, GREEN);

        // Left status summary
        if(PulseAcquisition.accepts(menu.getSlot(0).getItem())){
            var r=shielded?PulseAcquisition.read(menu.getSlot(0).getItem(),menu.getSlot(1).getItem()):null;
            label(g,Component.translatable(shielded?"detector.nucleolab.mca.shield_ok":"detector.nucleolab.mca.shield_open"),
                    12,31,126,shielded?GREEN:GOLD);
            if(r==null) {
                paragraph(g,font,Component.translatable("lab.nucleolab.charge"),154,53,146,68,GOLD);
                return;
            }
            label(g,Component.translatable("detector.nucleolab.arch."+r.detector()),12,47,124,CYAN);
            label(g,fmt("%.2f keV",r.peak()),12,63,124,PAPER);
            label(g,fmt("FWHM %.2f%%",r.width()),12,77,124,GREEN);
            double max=java.util.Arrays.stream(r.counts()).max().orElse(1);
            for(int i=0;i<r.counts().length;i++){
                double norm=r.counts()[i]/Math.max(1e-9,max);
                int h=(int)Math.round(63*(logScale?Math.log1p(99*norm)/Math.log(100):norm));
                if(h>0)g.fill(159+2*i,115-h,161+2*i,115,CYAN);
            }
            label(g,fmt("MCA · 64 ch   %s",statusCode==3?r.source():""),154,122,146,PAPER);
            return;
        }
        var probe = currentProbe();
        label(g, Component.translatable(shielded
                ? "detector.nucleolab.mca.shield_ok" : "detector.nucleolab.mca.shield_open"),
                12, 31, 126, shielded ? GREEN : GOLD);
        label(g, Component.translatable(calibrated
                ? "detector.nucleolab.tip.cal_yes" : cal1Locked
                ? "detector.nucleolab.mca.cal1_wait_co60" : "detector.nucleolab.tip.cal_no"),
                12, 43, 126, calibrated ? GREEN : GOLD);

        center(g, fmt("HV %+d%%", hvOff), 53, 154, 38, hvOff == 0 ? PAPER : ALERT);

        // Right pane: Live 256-bin MCA Spectrum Plot (x: 151..307, y: 45..124)
        int px = 152, py = 45, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (probe == null) {
            paragraph(g, font, Component.translatable("detector.nucleolab.mca.insert_probe"),
                    12, 58, 124, 42, MUTED);
            center(g, Component.translatable("detector.nucleolab.mca.no_signal"), px + pw / 2, py + 32, pw - 8, MUTED);
            return;
        }

        var sampleItem = menu.getSlot(1).getItem();
        var sampleComp = sampleItem.get(SampleContent.COMPONENT.get());
        Map<String, Double> comp = sampleComp != null ? sampleComp.composition() : Map.of();

        var input = probe.toAssemblyInput(hvOff / 100.0, ripple ? 0.025 : 0.0, light);
        var report = OpticalChainModel.evaluate(input);
        var spec = GammaSpectrumSimulator.simulate(input, probe.toCalibration(), comp, shielded);

        // Left telemetry readout for current probe
        label(g, Component.translatable("detector.nucleolab.arch." + probe.archetype().id),
                12, 56, 126, CYAN);
        label(g, fmt("FWHM: %s  ·  G: %.2f×",
                spec.measuredFwhm662() >= 99.0 ? "--" : String.format(Locale.ROOT, "%.1f%%", spec.measuredFwhm662()),
                report.gainFactor()), 12, 68, 126, report.usableForSpectroscopy() ? PAPER : ALERT);
        label(g, Component.translatable("detector.nucleolab.fault." + report.primaryFault().id),
                12, 80, 126, report.primaryFault().id.equals("ready") ? GREEN : GOLD);

        String idText = spec.identifiedNuclideId().isEmpty()
                ? (statusCode == 4 ? "Cal Error" : statusCode == 2 ? "Calibrated!" : "--")
                : "ID: " + spec.identifiedNuclideId().toUpperCase(Locale.ROOT);
        label(g, Component.literal(idText), 12, 93, 126,
                !spec.identifiedNuclideId().isEmpty() ? GREEN : (statusCode == 4 ? ALERT : CYAN));

        // Plot header
        String axisTitle = spec.lscMode()
                ? "LSC 4π β (0–256 keV)"
                : (probe.calibrated() ? "γ Spectrum (0–2048 keV)" : "Uncalibrated (Ch 0–255)");
        label(g, Component.literal(axisTitle), px, 30, 118, spec.lscMode() ? GREEN : CYAN);

        // Draw 256-bin histogram mapped cleanly onto pw pixels
        double maxCount = 50.0;
        for (double c : spec.counts()) if (c > maxCount) maxCount = c;
        double logMax = Math.log10(1.0 + maxCount);
        int barColor = spec.ambientFlooded() ? ALERT
                : spec.hvDrifted() ? GOLD
                : (0xff000000 | probe.archetype().emissionRgb);

        for (int sx = 0; sx < pw - 2; sx++) {
            int b0 = sx * GammaSpectrumSimulator.BINS / (pw - 2);
            int b1 = Math.min(GammaSpectrumSimulator.BINS - 1, (sx + 1) * GammaSpectrumSimulator.BINS / (pw - 2));
            double val = 0.0;
            for (int b = b0; b <= b1; b++) val = Math.max(val, spec.counts()[b]);
            double frac = logScale
                    ? (logMax > 0 ? Math.log10(1.0 + val) / logMax : 0.0)
                    : (val / maxCount);
            int h = Math.max(0, Math.min(ph - 3, (int) Math.round(frac * (ph - 4))));
            if (h > 0) {
                g.fill(px + 1 + sx, py + ph - 1 - h, px + 2 + sx, py + ph - 1, barColor);
            }
        }

        // Annotate top 2 detected peaks directly on the spectrum!
        int drawn = 0;
        for (var peak : spec.peaks()) {
            if (drawn >= 2) break;
            int peakX = px + 1 + peak.channel() * (pw - 2) / GammaSpectrumSimulator.BINS;
            g.fill(peakX, py + 2, peakX + 1, py + ph - 2, 0x88ffff88);
            String tag = probe.calibrated()
                    ? String.format(Locale.ROOT, "%.0f", peak.calibratedKeV())
                    : "ch" + peak.channel();
            label(g, Component.literal(tag), Math.min(px + pw - 26, Math.max(px + 2, peakX - 8)),
                    py + 3 + drawn * 10, 28, GOLD);
            drawn++;
        }

        // Footer diagnostics under spectrum
        String foot = spec.ambientFlooded() ? "FLOODED: Add Light-Tight Housing!"
                : spec.hvDrifted() ? "HV DRIFT: Peaks Shifted!"
                : spec.hasIntrinsicLu176() && comp.isEmpty() ? "LYSO Lu-176 Self-BG (202/307 keV)"
                : !probe.archetype().gammaPhotopeakCapable && spec.comptonEdgeKeV() > 10
                ? String.format(Locale.ROOT, "Compton Edge E_C = %.0f keV", spec.comptonEdgeKeV())
                : spec.lscMode() && spec.comptonEdgeKeV() > 1
                ? String.format(Locale.ROOT, "β Endpoint ≈ %.1f keV", spec.comptonEdgeKeV())
                : (probe.calibrated() ? "Cs-137 & Co-60 Calibrated" : "Load Cs-137 -> Cal1, Co-60 -> Cal2");
        label(g, Component.literal(foot), px, py + ph + 4, pw,
                spec.ambientFlooded() || spec.hvDrifted() ? ALERT : MUTED);
    }

    private DetectorProbeComponent currentProbe() {
        var stack = menu.getSlot(0).getItem();
        if (stack.is(DetectorContent.DETECTOR_PROBE.get())) return DetectorProbeItem.data(stack);
        if (stack.is(DetectorContent.LSC_VIAL.get())) {
            return new DetectorProbeComponent(LscVialItem.data(stack),
                    PhotodetectorType.PMT_BIALKALI.id, true, true, true, 1.0, 0.0, 1.0, 16.0);
        }
        return null;
    }
}
