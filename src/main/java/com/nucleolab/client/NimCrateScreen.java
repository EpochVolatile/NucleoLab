package com.nucleolab.client;

import com.nucleolab.ic.IcContent;
import com.nucleolab.ic.NimCrateBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.ic.NimElectronicsSimulator;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimInput;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode;
import com.nucleolab.sample.SampleContent;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Modular NIM Nuclear Electronics Crate Console (HV Supply, Shaping Amplifier, PET Coincidence & Cosmic Veto). */
final class NimCrateScreen extends MachineScreen {
    private LabButton modeBtn, winBtn, rateBtn;

    NimCrateScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "NIM");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 30, 124, 16, Component.empty(), 0);
        control(12, 50, 24, 16, Component.literal("-100"), 1);
        control(112, 50, 24, 16, Component.literal("+100"), 2);
        control(12, 70, 24, 16, Component.literal("-0.5"), 3);
        control(112, 70, 24, 16, Component.literal("+0.5"), 4);
        winBtn = control(12, 90, 60, 16, Component.empty(), 5);
        rateBtn = control(76, 90, 60, 16, Component.empty(), 6);
    }

    @Override protected void updateControls() {
        var mode = NimMode.values()[Math.floorMod(v(0), NimMode.values().length)];
        modeBtn.setMessage(Component.translatable("ic.nucleolab.nim.mode." + mode.id));
        winBtn.setMessage(Component.translatable("ui2.nucleolab.coinc_win", v(3)));
        rateBtn.setMessage(Component.literal(v(4) != 0 ? "45k cps" : "2k cps"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var mode = NimMode.values()[Math.floorMod(v(0), NimMode.values().length)];
        int hv = v(1);
        double tauUs = Math.max(0.5, v(2) / 10.0);
        int winNs = Math.max(2, v(3));
        boolean highRate = v(4) != 0;

        center(g, fmt("HV: %d V", hv), 74, 54, 70, CYAN);
        center(g, fmt("τ = %.1f µs", tauUs), 74, 74, 70, GOLD);
        label(g, Component.translatable("ic.nucleolab.nim.slots"), 12, 144, 126, MUTED);

        var primary = NimCrateBlockEntity.archetypeFromStack(menu.getSlot(3).getItem());
        var secondary = NimCrateBlockEntity.archetypeFromStack(menu.getSlot(4).getItem());
        var src = menu.getSlot(5).getItem().get(SampleContent.COMPONENT.get());
        boolean pos511 = src != null && ("f18".equals(src.primaryNuclideId()) || "na22".equals(src.primaryNuclideId()));
        double breakdown = primary == DetectorArchetype.SBD_SILICON ? 150.0
                : primary == DetectorArchetype.SI_PIN ? 360.0
                : primary == DetectorArchetype.HPGE_SEMICONDUCTOR ? 4000.0 : 1400.0;

        var res = NimElectronicsSimulator.evaluate(new NimInput(
                mode,
                menu.getSlot(0).getItem().is(IcContent.NIM_HV_MODULE.get()),
                menu.getSlot(1).getItem().is(IcContent.NIM_SHAPING_AMP_MODULE.get()),
                menu.getSlot(2).getItem().is(IcContent.NIM_COINCIDENCE_MODULE.get()),
                hv, breakdown, tauUs, winNs, highRate ? 45_000.0 : 2_000.0, primary, secondary, pos511));

        label(g, Component.translatable("ic.nucleolab.nim.status." + res.statusCode()),
                12, 112, 124, res.optimalSetup() ? GREEN : (res.hvTripActive() ? ALERT : GOLD));
        label(g, fmt("Noise %.2f keV · Pile %.0f%%", res.electronicNoiseKeV(), res.pileupLossPercent()),
                12, 124, 124, res.pileupLossPercent() > 25.0 ? ALERT : CYAN);

        // Right dual-curve oscilloscope: Electronic Noise (Cyan) vs Pile-Up Loss (Amber) across tau = 0.5..12 us!
        int px = 152, py = 44, pw = 154, ph = 72;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.nim_tau_title"), px, 30, pw, CYAN);

        var plot = new Plot(g);
        int n = res.noiseCurve24().length;
        for (int i = 0; i < n - 1; i++) {
            double x1 = px + 2 + i * (pw - 4) / (double) (n - 1);
            double x2 = px + 2 + (i + 1) * (pw - 4) / (double) (n - 1);
            double ny1 = py + ph - 3 - Math.min(1.0, res.noiseCurve24()[i] / 3.0) * (ph - 8);
            double ny2 = py + ph - 3 - Math.min(1.0, res.noiseCurve24()[i + 1] / 3.0) * (ph - 8);
            plot.stroke(x1, ny1, x2, ny2, 1.5, CYAN);
            double py1 = py + ph - 3 - Math.min(1.0, res.pileupCurve24()[i] / 100.0) * (ph - 8);
            double py2 = py + ph - 3 - Math.min(1.0, res.pileupCurve24()[i + 1] / 100.0) * (ph - 8);
            plot.stroke(x1, py1, x2, py2, 1.5, GOLD);
        }
        int cx = px + 2 + (int) Math.round((tauUs - 0.5) / 11.5 * (pw - 4));
        g.fill(cx, py + 2, cx + 1, py + ph - 2, GREEN);

        String foot = switch (mode) {
            case SHAPING_SINGLE -> String.format(Locale.ROOT, "Throughput: %.0f cps (Cyan=Noise, Gold=Pile)",
                    res.effectiveThroughputCps());
            case PET_COINCIDENCE -> String.format(Locale.ROOT, "PET 511keV True:%.0f Acc:%.1f (S/R=%.1f)",
                    res.trueCoincidenceCps(), res.accidentalCoincidenceCps(), res.petSignalToRandomRatio());
            case COSMIC_VETO -> String.format(Locale.ROOT, "Cosmic Muon Veto: %.1f%% BG Rejected!",
                    res.cosmicBackgroundSuppressionPercent());
        };
        label(g, Component.literal(foot), px, py + ph + 4, pw, res.optimalSetup() ? GREEN : GOLD);
    }
}
