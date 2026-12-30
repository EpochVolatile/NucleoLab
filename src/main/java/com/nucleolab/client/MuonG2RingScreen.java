package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.precision.MuonG2Simulator;
import com.nucleolab.physics.precision.MuonG2Simulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Fermilab/BNL Muon (g - 2) 3.094 GeV/c Magic-Momentum Storage Ring Console. */
final class MuonG2RingScreen extends MachineScreen {
    MuonG2RingScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "g-2", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("p17.nucleolab.g2.btn_p"), 0);
        control(80, 122, 64, 16, Component.translatable("p17.nucleolab.g2.btn_nmr"), 1);
        control(12, 140, 64, 16, Component.translatable("p17.nucleolab.g2.btn_kick"), 2);
        control(80, 140, 64, 16, Component.translatable("p17.nucleolab.g2.btn_run"), 3);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int flags = v(0);
        boolean nmr = (flags & 1) != 0;
        boolean kick = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;
        int pMeV = Math.max(1000, v(1));

        var res = MuonG2Simulator.evaluate(new G2Input(pMeV, nmr, kick, mono));

        label(g, Component.translatable("p17.nucleolab.g2.p_gamma",
                pMeV, String.format("%.1f", res.lorentzGamma())), 12, 28, 134, CYAN);
        label(g, Component.translatable("p17.nucleolab.g2.tau_esys",
                String.format("%.1f", res.dilatedLifetimeUs()),
                String.format("%.1f", res.eFieldSystematicsPpm())), 12, 42, 134,
                res.magicMomentumLocked() ? GREEN : GOLD);
        label(g, Component.translatable("p17.nucleolab.g2.amu_ppm",
                String.format("%.4f", res.measuredAMuTimes1e6()),
                String.format("%.2f", res.precisionPpm())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("p17.nucleolab.status." + res.statusCode()),
                12, 70, 134, 46, res.wiggleFitConverged() ? GREEN : ALERT);

        // Right: Iconic Decaying Cosine Positron Readout.text("wiggle") N(t)!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("p17.nucleolab.g2.wiggle_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] wig = res.wigglePlot24();
        var plot = new Plot(g);
        int col = res.wiggleFitConverged() ? 0xFFFACC15 : 0xFF38BDF8;
        for (int i = 0; i < wig.length - 1; i++) {
            int x1 = px + 6 + i * 6;
            int y1 = py + ph - 6 - (int) Math.round(wig[i] * (ph - 22));
            int x2 = px + 6 + (i + 1) * 6;
            int y2 = py + ph - 6 - (int) Math.round(wig[i + 1] * (ph - 22));
            plot.stroke(x1, y1, x2, y2, 1.8, col);
        }
        caption(g, Component.translatable("p17.nucleolab.g2.hint"));
    }
}
