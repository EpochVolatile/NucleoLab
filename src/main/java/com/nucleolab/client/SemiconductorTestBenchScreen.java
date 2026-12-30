package com.nucleolab.client;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SemiconductorDetectorItem;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.EnvironmentMode;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.ReadoutFrontend;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.SemiconductorFault;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.TestBenchInput;
import com.nucleolab.sample.SampleContent;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * Interactive Semiconductor Detector Bias, I-V Leakage, Depletion & Charge-Sensitive Preamp Console.
 * Lets players compare SBD, Si PIN, and CVD Diamond across 295 K, 450 K high-temp, and 120x beam fluence!
 */
final class SemiconductorTestBenchScreen extends MachineScreen {
    private boolean showSpectrum = false;
    private LabButton ampBtn, guardBtn, gndBtn, envBtn, calBtn, plotBtn;

    SemiconductorTestBenchScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "SEMI");
    }

    @Override protected void init() {
        super.init();
        control(12, 30, 24, 16, Component.literal("-20V"), 1);
        control(112, 30, 24, 16, Component.literal("+20V"), 2);
        ampBtn = control(12, 50, 124, 16, Component.empty(), 3);
        guardBtn = control(12, 70, 60, 16, Component.empty(), 4);
        gndBtn = control(76, 70, 60, 16, Component.empty(), 5);
        envBtn = control(12, 90, 124, 16, Component.empty(), 6);
        calBtn = control(12, 110, 124, 18, Component.translatable("detector.nucleolab.gas.btn_cal"), 0);
        plotBtn = addRenderableWidget(new LabButton(leftPos + 252, topPos + 28, 56, 14,
                Component.translatable("ui.nucleolab.iv_curve_btn"), false, b -> {
            showSpectrum = !showSpectrum;
            b.setMessage(Component.translatable(showSpectrum ? "ui2.nucleolab.btn_spectrum" : "ui.nucleolab.iv_curve_btn"));
        }));
    }

    @Override protected void updateControls() {
        var ro = ReadoutFrontend.values()[Math.floorMod(v(1), ReadoutFrontend.values().length)];
        var env = EnvironmentMode.values()[Math.floorMod(v(4), EnvironmentMode.values().length)];
        ampBtn.setMessage(Component.translatable("detector.nucleolab.semi.amp." + ro.id));
        guardBtn.setMessage(Component.translatable(v(2) != 0 ? "ui2.nucleolab.guard_on" : "ui2.nucleolab.float_err"));
        gndBtn.setMessage(Component.translatable(v(3) != 0 ? "ui2.nucleolab.gnd_ok" : "ui2.nucleolab.float_err"));
        envBtn.setMessage(Component.translatable("detector.nucleolab.semi.env." + env.id));
        calBtn.active = !empty(0);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int bias = v(0);
        var ro = ReadoutFrontend.values()[Math.floorMod(v(1), ReadoutFrontend.values().length)];
        boolean guard = v(2) != 0;
        boolean gnd = v(3) != 0;
        var env = EnvironmentMode.values()[Math.floorMod(v(4), EnvironmentMode.values().length)];

        center(g, fmt("-%d V", bias), 74, 34, 70, CYAN);

        label(g, Component.translatable("detector.nucleolab.semi.slot_chip"), 12, 178, 30, CYAN);
        label(g, Component.translatable("detector.nucleolab.mca.slot_src"), 42, 178, 30, GOLD);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 71, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 110, 178, 28, GREEN);

        int px = 152, py = 45, pw = 154, ph = 70;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!menu.getSlot(0).getItem().is(DetectorContent.SEMICONDUCTOR_DETECTOR.get())) {
            paragraph(g, font, Component.translatable("detector.nucleolab.semi.insert_chip"), 12, 132, 124, 42, MUTED);
            center(g, Component.translatable("detector.nucleolab.semi.no_plot"), px + pw / 2, py + 29, pw - 8, MUTED);
            return;
        }

        var chip = SemiconductorDetectorItem.data(menu.getSlot(0).getItem());
        var src = menu.getSlot(1).getItem().get(SampleContent.COMPONENT.get());
        String srcId = src != null ? src.primaryNuclideId() : "";
        var res = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                chip.toSpec(), bias, ro, guard, gnd, env, srcId));

        // Left telemetry
        String leakStr = res.leakageCurrentNanoAmps() > 999.0
                ? String.format(Locale.ROOT, "I=%.1e nA!", res.leakageCurrentNanoAmps())
                : String.format(Locale.ROOT, "I=%.2f nA", res.leakageCurrentNanoAmps());
        label(g, Component.literal(String.format(Locale.ROOT, "%s · CCE %.0f%%", leakStr, res.chargeCollectionEfficiency() * 100.0)),
                12, 133, 124, res.leakageCurrentNanoAmps() > 80.0 ? ALERT : GREEN);
        label(g, Readout.line("depletion", Readout.number("%.0f", res.depletionDepthUm()), Readout.number("%.0f", res.maxThicknessUm()), Readout.number("%.2f", res.bandgapEv())),
                12, 145, 124, CYAN);
        label(g, Component.translatable("detector.nucleolab.semi.fault." + res.primaryFault().id),
                12, 157, 124, res.primaryFault() == SemiconductorFault.READY ? GREEN : ALERT);

        // Right graph: I-V Leakage Log-Scale Curve OR Live Energy Spectrum
        int lineColor = 0xff000000 | chip.archetype().emissionRgb;
        if (showSpectrum) {
            label(g, Component.translatable("ui2.nucleolab.cspa_fwhm", String.format(Locale.ROOT, "%.2f", res.fwhmKeV())),
                    px, 30, 98, lineColor);
            double maxC = 10.0;
            for (double c : res.spectrum64()) if (c > maxC) maxC = c;
            for (int i = 0; i < res.spectrum64().length; i++) {
                int bx = px + 2 + i * (pw - 4) / res.spectrum64().length;
                int bw = Math.max(1, (pw - 4) / res.spectrum64().length);
                int bh = Math.max(0, Math.min(ph - 4, (int) Math.round(res.spectrum64()[i] / maxC * (ph - 6))));
                if (bh > 0) g.fill(bx, py + ph - 2 - bh, bx + bw, py + ph - 2, lineColor);
            }
        } else {
            label(g, Component.translatable("ui.nucleolab.log_iv_title"), px, 30, 98, GOLD);
            var plot = new Plot(g);
            for (int i = 0; i < res.ivCurveNanoAmps40().length - 1; i++) {
                double x1 = px + 2 + i * (pw - 4) / (double) (res.ivCurveNanoAmps40().length - 1);
                double x2 = px + 2 + (i + 1) * (pw - 4) / (double) (res.ivCurveNanoAmps40().length - 1);
                double y1 = logY(res.ivCurveNanoAmps40()[i], py, ph);
                double y2 = logY(res.ivCurveNanoAmps40()[i + 1], py, ph);
                plot.stroke(x1, y1, x2, y2, 1.6, res.leakageCurrentNanoAmps() > 80.0 ? ALERT : lineColor);
            }
            int cx = px + 2 + Math.min(390, bias) * (pw - 4) / 390;
            g.fill(cx, py + 2, cx + 1, py + ph - 2, GOLD);
        }

        // Depletion depth bar + status footer
        bar(g, px, py + ph + 3, pw, res.depletionFraction(), lineColor);
        String foot = !res.identifiedNuclideId().isEmpty()
                ? Readout.text("identify", res.identifiedNuclideId().toUpperCase(Locale.ROOT), Readout.number("%.1f", res.peakEnergyKeV()), Readout.number("%.2f", res.fwhmPercent()))
                : Readout.text("bias", Readout.number("%.2f", res.wPairEv()), bias);
        label(g, Component.literal(foot), px, py + ph + 11, pw, res.calibrationReady() ? GREEN : GOLD);
    }

    private static double logY(double nA, int py, int ph) {
        double lg = Math.log10(Math.max(1e-3, nA)); // -3 .. +6
        double norm = Math.max(0.0, Math.min(1.0, (lg + 3.0) / 9.0));
        return py + ph - 3 - norm * (ph - 6);
    }
}
