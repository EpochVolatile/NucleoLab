package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 LIGO Laser Interferometer & GW170817 Kilonova r-Process Observatory Console. */
final class GwKilonovaScreen extends MachineScreen {
    GwKilonovaScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "GW", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("c18.nucleolab.gw.btn_event"), 0);
        control(80, 114, 64, 15, Component.translatable("c18.nucleolab.gw.btn_seis"), 1);
        control(12, 131, 64, 15, Component.translatable("c18.nucleolab.gw.btn_sqz"), 2);
        control(80, 131, 64, 15, Component.translatable("c18.nucleolab.gw.btn_ir"), 3);
        control(12, 148, 132, 16, Component.translatable("c18.nucleolab.gw.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean sn = (f & 1) != 0;
        boolean seis = (f & 2) != 0;
        boolean sqz = (f & 4) != 0;
        boolean ir = (f & 8) != 0;
        boolean mono = (f & 16) != 0;

        var evt = sn ? CosmicEvent.SN1987A_CORE_COLLAPSE : CosmicEvent.GW170817_KILONOVA;
        var res = KilonovaMultimessengerSimulator.evaluate(new KilonovaInput(evt, seis, sqz, ir, mono));

        label(g, Component.translatable(sn ? "c18.nucleolab.gw.mode_sn" : "c18.nucleolab.gw.mode_bns"), 12, 28, 134, CYAN);
        label(g, Component.translatable("c18.nucleolab.gw.strain_snr",
                String.format("%.1f", res.strainSensitivityLog10()), String.format("%.1f", res.snrSigma())), 12, 41, 134, GOLD);
        label(g, Component.translatable("c18.nucleolab.gw.yield",
                String.format("%.1f", res.rProcessGoldEarthMasses()),
                String.format("%.1f", res.co56DecaySlopeDays())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("c18.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.multimessengerLocked() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable(sn ? "c18.nucleolab.gw.plot_sn" : "c18.nucleolab.gw.plot_chirp"), px + 4, py + 3, pw - 8, MUTED);
        double[] wave = res.chirpOrLightCurve24();
        var plot = new Plot(g);
        int col = sn ? 0xFFF59E0B : (res.multimessengerLocked() ? 0xFF38BDF8 : 0xFFEF4444);
        for (int i = 0; i < wave.length - 1; i++) {
            int x1 = px + 6 + i * 6;
            int y1 = py + ph - 6 - (int) Math.round(wave[i] * (ph - 22));
            int x2 = px + 6 + (i + 1) * 6;
            int y2 = py + ph - 6 - (int) Math.round(wave[i + 1] * (ph - 22));
            plot.stroke(x1, y1, x2, y2, 1.8, col);
        }
        caption(g, Component.translatable("c18.nucleolab.gw.hint"));
    }
}
