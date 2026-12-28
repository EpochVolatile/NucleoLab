package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.history.AmsSpectrometerSimulator;
import com.nucleolab.physics.history.AmsSpectrometerSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 5 MV Tandem Accelerator Mass Spectrometry (AMS) Console (C-14, Al-26, Pu-244). */
final class AmsSpectrometerScreen extends MachineScreen {
    AmsSpectrometerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "AMS", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("h16.nucleolab.ams.btn_iso"), 0);
        control(80, 114, 64, 15, Component.translatable("h16.nucleolab.ams.btn_neg"), 1);
        control(12, 131, 64, 15, Component.translatable("h16.nucleolab.ams.btn_mv"), 2);
        control(80, 131, 64, 15, Component.translatable("h16.nucleolab.ams.btn_strip"), 3);
        control(12, 148, 64, 15, Component.translatable("h16.nucleolab.ams.btn_bragg"), 4);
        control(80, 148, 64, 15, Component.translatable("h16.nucleolab.ams.btn_run"), 5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int flags = v(0);
        boolean neg = (flags & 1) != 0;
        boolean strip = (flags & 2) != 0;
        boolean bragg = (flags & 4) != 0;
        boolean mono = (flags & 8) != 0;
        var iso = AmsIsotope.values()[Math.floorMod(v(1), AmsIsotope.values().length)];
        int mv = Math.max(1, v(2));

        var res = AmsSpectrometerSimulator.evaluate(new AmsInput(iso, neg, mv, strip, bragg, mono));

        label(g, Component.translatable("h16.nucleolab.ams.iso_" + iso.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("h16.nucleolab.ams.energy_rej",
                String.format("%.0f", res.finalBeamEnergyMeV()),
                String.format("%.1f", res.isobarRejectionLog10())), 12, 41, 134, GOLD);
        boolean preview=empty(0)||menu.hall(7)==27&&menu.hall(12)!=0;
        if(preview)label(g,Component.translatable("lab.nucleolab.preview"),12,56,134,GOLD);
        else label(g, Component.translatable("h16.nucleolab.ams.speedup",
                String.format("%.1e", res.measuredRatio()),
                String.format("%.0f", res.decayCountSpeedupFactor())), 12, 53, 134, PAPER);
        if(!preview)paragraph(g, font, Component.translatable("h16.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.ultratraceLocked() ? GREEN : ALERT);

        // Right: Live Delta-E / E Bragg Chamber Isobar Rejection Spectrum!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("h16.nucleolab.ams.bragg_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] spec = res.braggSpectrum20();
        for (int i = 0; i < spec.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(spec[i] * (ph - 22)));
            int col = i >= 12 ? 0xFF34D399 : (spec[i] > 0.35 ? 0xFFEF4444 : 0xFF38BDF8);
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("h16.nucleolab.ams.hint"));
    }
}
