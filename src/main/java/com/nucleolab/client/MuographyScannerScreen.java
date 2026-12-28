package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.centennial.MuographyTomographySimulator;
import com.nucleolab.physics.centennial.MuographyTomographySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Cosmic-Ray Muography Pyramid & Volcano Tomography Telescope Console (10x10 Live Muon Map!). */
final class MuographyScannerScreen extends MachineScreen {
    MuographyScannerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "μ⁻", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("c15.nucleolab.muon.btn_target"), 0);
        control(80, 122, 64, 16, Component.translatable("c15.nucleolab.muon.btn_coinc"), 1);
        control(12, 140, 64, 16, Component.translatable("c15.nucleolab.muon.btn_days"), 2);
        control(80, 140, 64, 16, Component.translatable("c15.nucleolab.muon.btn_run"), 3);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var tgt = ScanTarget.values()[Math.floorMod(v(0), ScanTarget.values().length)];
        int days = Math.max(1, v(1));
        int flags = v(2);
        boolean coinc = (flags & 1) != 0;
        boolean mono = (flags & 2) != 0;

        var res = MuographyTomographySimulator.evaluate(new MuographyInput(tgt, coinc, days, mono));

        label(g, Component.translatable("c15.nucleolab.muon.tgt_" + tgt.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("c15.nucleolab.muon.stats",
                days, String.format("%.1f", res.discoverySigma())), 12, 42, 134, GOLD);
        label(g, Component.translatable("c15.nucleolab.muon.excess",
                String.format("%.0f", res.opacityMetersWaterEq()),
                String.format("%+.1f", res.voidFluxExcessPct())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("c15.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.anomalyImaged() ? GREEN : ALERT);

        // Right: Live 10x10 Cosmic-Ray Muon Transmission Tomogram!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("c15.nucleolab.muon.map_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] map = res.tomogram10x10();
        int ox = px + 42, oy = py + 15;
        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {
                double val = map[row * 10 + col];
                int c = val > 0.72 ? (tgt == ScanTarget.REACTOR_CORIUM_INSPECT ? 0xFFEF4444 : 0xFFFACC15)
                        : (val > 0.40 ? 0xFF38BDF8 : 0xFF1E293B);
                g.fill(ox + col * 7, oy + row * 7, ox + col * 7 + 6, oy + row * 7 + 6, c);
            }
        }
        caption(g, Component.translatable("c15.nucleolab.muon.hint"));
    }
}
