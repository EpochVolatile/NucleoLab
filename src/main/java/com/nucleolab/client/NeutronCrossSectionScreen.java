package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator;
import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Breit-Wigner Resonance & Doppler Broadening (300 K vs 1200 K) Neutron Cross-Section Plotter! */
final class NeutronCrossSectionScreen extends MachineScreen {
    private static final double[] PROBE_E = {0.0253, 6.674, 2_000_000.0, 14_100_000.0};
    private static final String[] PROBE_LBL = {"0.025 eV", "6.67 eV", "2.0 MeV", "14.1 MeV"};

    NeutronCrossSectionScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "σ(E)", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("med11.nucleolab.xs.btn_iso"), 0);
        control(80, 122, 64, 16, Component.translatable("med11.nucleolab.xs.btn_temp"), 1);
        control(12, 140, 132, 16, Component.translatable("med11.nucleolab.xs.btn_energy"), 2);
        control(12, 158, 132, 16, Component.translatable("med11.nucleolab.xs.btn_scan"), 3);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var all = TargetIsotope.values();
        var iso = all[Math.floorMod(v(0), all.length)];
        int tempK = Math.max(300, v(1));
        int eIdx = Math.floorMod(v(2), PROBE_E.length);
        var res = NeutronCrossSectionSimulator.evaluate(new CrossSectionInput(iso, tempK, PROBE_E[eIdx]));

        label(g, Component.translatable("med11.nucleolab.xs.header",
                iso.id.toUpperCase(), tempK, PROBE_LBL[eIdx]), 12, 28, 134, CYAN);
        label(g, Component.translatable("med11.nucleolab.xs.stats",
                String.format("%.1f", res.sigmaAtProbeBarns()),
                String.format("%.0f", res.dopplerReactivityPcm())), 12, 44, 134, GOLD);
        label(g, Component.translatable("med11.nucleolab.xs.ieff",
                String.format("%.1f", res.effectiveResonanceIntegralBarns())), 12, 58, 134, PAPER);
        paragraph(g, font, Component.translatable("med11.nucleolab.status." + res.statusKey()),
                12, 74, 134, 42, res.dopplerFeedbackProven() ? GREEN : CYAN);

        // Right: Live 32-bin log10(sigma) Breit-Wigner + Doppler Broadening overlay
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("med11.nucleolab.xs.legend"), px + 4, py + 4, pw - 8, MUTED);
        int cx = px + 6, cy = py + 18, ch = 58;
        for (int i = 0; i < 32; i++) {
            int bx = cx + i * 4;
            double cVal = Math.clamp((res.log10ColdCurve32()[i] + 3.0) / 10.0, 0.0, 1.0);
            double hVal = Math.clamp((res.log10Curve32()[i] + 3.0) / 10.0, 0.0, 1.0);
            int yCold = cy + ch - 2 - (int) (cVal * (ch - 4));
            int yHot = cy + ch - 2 - (int) (hVal * (ch - 4));
            g.fill(bx, yCold, bx + 2, cy + ch - 1, 0x9938BDF8);
            g.fill(bx + 2, yHot, bx + 4, cy + ch - 1, 0xDDF59E0B);
        }
        caption(g, Component.translatable("med11.nucleolab.xs.hint"));
    }
}
