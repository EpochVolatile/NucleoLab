package com.nucleolab.client;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.GasDetectorItem;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GasDetectorSimulator;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasFault;
import com.nucleolab.physics.detector.GasDetectorSimulator.TestBenchInput;
import com.nucleolab.physics.detector.GasDetectorSimulator.WiringScheme;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.nuclide.RadiationType;
import com.nucleolab.sample.SampleContent;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * Interactive Gas Detector Wiring, Femtoampere Dark-Current & 6-Region HV Plateau Curve Console.
 */
final class GasDetectorTestBenchScreen extends MachineScreen {
    private LabButton wireBtn, capBtn, gndBtn, fluxBtn, calBtn;

    GasDetectorTestBenchScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "HV-G");
    }

    @Override protected void init() {
        super.init();
        wireBtn = control(12, 30, 124, 18, Component.empty(), 1);
        capBtn = control(12, 52, 60, 16, Component.empty(), 2);
        gndBtn = control(76, 52, 60, 16, Component.empty(), 3);
        control(12, 72, 24, 16, Component.literal("-50V"), 4);
        control(112, 72, 24, 16, Component.literal("+50V"), 5);
        fluxBtn = control(12, 92, 124, 16, Component.empty(), 6);
        calBtn = control(12, 112, 124, 18, Component.translatable("detector.nucleolab.gas.btn_cal"), 0);
    }

    @Override protected void updateControls() {
        var scheme = WiringScheme.values()[Math.floorMod(v(0), WiringScheme.values().length)];
        wireBtn.setMessage(Component.translatable("detector.nucleolab.gas.wire." + scheme.id));
        capBtn.setMessage(Component.translatable(v(1) != 0 ? "ui2.nucleolab.cap_in" : "ui2.nucleolab.cap_out"));
        gndBtn.setMessage(Component.translatable(v(2) != 0 ? "ui2.nucleolab.gnd_ok" : "ui2.nucleolab.float_err"));
        fluxBtn.setMessage(Component.translatable(v(4) != 0
                ? "detector.nucleolab.gas.flux_high" : "detector.nucleolab.gas.flux_normal"));
        calBtn.active = !empty(0) && !empty(1);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var scheme = WiringScheme.values()[Math.floorMod(v(0), WiringScheme.values().length)];
        boolean cap = v(1) != 0;
        boolean gnd = v(2) != 0;
        int hv = v(3);
        boolean highFlux = v(4) != 0;

        center(g, fmt("%d V", hv), 74, 76, 70, hv > 1200 ? ALERT : CYAN);

        // Slot labels above 4 side-by-side slots
        label(g, Component.translatable("detector.nucleolab.gas.slot_tube"), 12, 178, 30, CYAN);
        label(g, Component.translatable("detector.nucleolab.mca.slot_src"), 42, 178, 30, GOLD);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 71, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 110, 178, 28, GREEN);

        // Right pane: Live 60-point 0..1500 V Gas Multiplication / G-M Plateau Curve
        int px = 152, py = 44, pw = 154, ph = 72;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!menu.getSlot(0).getItem().is(DetectorContent.GAS_DETECTOR_ASSEMBLY.get())) {
            paragraph(g, font, Component.translatable("detector.nucleolab.gas.insert_tube"), 12, 134, 124, 38, MUTED);
            center(g, Component.translatable("detector.nucleolab.gas.no_curve"), px + pw / 2, py + 30, pw - 8, MUTED);
            return;
        }

        var tube = GasDetectorItem.data(menu.getSlot(0).getItem());
        var src = menu.getSlot(1).getItem().get(SampleContent.COMPONENT.get());
        boolean hasA = false, hasB = false;
        double rate = src != null ? (highFlux ? 15_000.0 : 1_200.0) : 0.0;
        double dose = src != null ? (highFlux ? 450.0 : 35.0) : 0.0;
        if (src != null) {
            var sp = NuclideRegistry.all().get(src.primaryNuclideId());
            if (sp != null) {
                for (var br : sp.branches()) for (var em : br.emissions()) {
                    if (em.type() == RadiationType.ALPHA) hasA = true;
                    if (em.type() == RadiationType.BETA_MINUS || em.type() == RadiationType.BETA_PLUS) hasB = true;
                }
            }
        }
        var in = new TestBenchInput(tube.toSpec(), scheme, cap, gnd, hv, rate, dose, hasA, hasB);
        var m = GasDetectorSimulator.evaluate(in);
        double[] curve = GasDetectorSimulator.samplePlateauCurve(in);

        // Left live telemetry
        label(g, Component.translatable("detector.nucleolab.gas.region." + m.region().id),
                12, 134, 124, m.breakdownDamaged() ? ALERT : CYAN);
        label(g, fmt("Dark: %.1f fA  ·  DT: %.0f%%", m.darkCurrentFemtoAmps(), m.deadTimeLossPercent()),
                12, 146, 124, m.darkCurrentFemtoAmps() > 80.0 ? ALERT : PAPER);
        label(g, Component.translatable("detector.nucleolab.gas.fault." + m.primaryFault().id),
                12, 158, 124, m.primaryFault() == GasFault.READY ? GREEN : ALERT);

        // Plot header
        String titleStr = tube.archetype() == DetectorArchetype.GEIGER_MULLER
                ? String.format(Locale.ROOT, "G-M Plateau (%.0f–%.0fV · %.1f%%/100V)",
                        m.plateauStartV(), m.plateauEndV(), m.plateauSlopePercentPer100V())
                : String.format(Locale.ROOT, "Gas Gain Curve (0–1500V · M=%.0g)", m.gasMultiplicationGain());
        label(g, Component.literal(titleStr), px, 30, pw, CYAN);

        // Shade target operating voltage band
        int bandLo = tube.archetype() == DetectorArchetype.IONIZATION_CHAMBER ? 50
                : tube.archetype() == DetectorArchetype.PROPORTIONAL_COUNTER ? 360 : 920;
        int bandHi = tube.archetype() == DetectorArchetype.IONIZATION_CHAMBER ? 330
                : tube.archetype() == DetectorArchetype.PROPORTIONAL_COUNTER ? 750 : 1220;
        int bx0 = px + 1 + bandLo * (pw - 2) / 1500;
        int bx1 = px + 1 + bandHi * (pw - 2) / 1500;
        g.fill(bx0, py + 1, bx1, py + ph - 1, 0x2244ffaa);

        // Draw 60-point curve
        var plot = new Plot(g);
        int lineColor = m.breakdownDamaged() ? ALERT : (0xff000000 | tube.archetype().emissionRgb);
        for (int i = 0; i < curve.length - 1; i++) {
            double x1 = px + 2 + i * (pw - 4) / (double) (curve.length - 1);
            double x2 = px + 2 + (i + 1) * (pw - 4) / (double) (curve.length - 1);
            double y1 = py + ph - 3 - curve[i] * (ph - 6);
            double y2 = py + ph - 3 - curve[i + 1] * (ph - 6);
            plot.stroke(x1, y1, x2, y2, 1.6, lineColor);
        }

        // Draw active HV vertical cursor
        int cx = px + 2 + Math.min(1500, hv) * (pw - 4) / 1500;
        g.fill(cx, py + 2, cx + 1, py + ph - 2, GOLD);

        // Footer live readout
        String foot = tube.archetype() == DetectorArchetype.IONIZATION_CHAMBER
                ? String.format(Locale.ROOT, "DC Signal: %.2f pA  (Zero Dead-Time)", m.signalCurrentPicoAmps())
                : tube.archetype() == DetectorArchetype.PROPORTIONAL_COUNTER
                ? String.format(Locale.ROOT, "Rate: %.0f cps · FWHM %.1f%% · %s",
                        m.observedCountRateCps(), m.proportionalFwhmPercent(),
                        m.alphaBetaSeparated() ? "α/β Split OK" : "P-10 Pulse")
                : String.format(Locale.ROOT, "Obs: %.0f / %.0f cps (τ=%.0f µs)",
                        m.observedCountRateCps(), rate, m.deadTimeMicroSeconds());
        label(g, Component.literal(foot), px, py + ph + 4, pw, m.calibrationReady() ? GREEN : GOLD);
    }
}
