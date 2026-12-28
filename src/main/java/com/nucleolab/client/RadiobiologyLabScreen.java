package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Heavy-Ion Radiobiology & DNA LET/RBE/OER Microbeam Console. */
final class RadiobiologyLabScreen extends MachineScreen {
    RadiobiologyLabScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "LET", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("q21.nucleolab.bio.btn_beam"), 0);
        control(80, 114, 64, 15, Component.translatable("q21.nucleolab.bio.btn_hyp"), 1);
        control(12, 131, 64, 15, Component.translatable("q21.nucleolab.bio.btn_frac"), 2);
        control(80, 131, 64, 15, Component.translatable("q21.nucleolab.bio.btn_rep"), 3);
        control(12, 148, 132, 16, Component.translatable("q21.nucleolab.bio.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int bIdx = Math.floorMod(f & 3, RadiationBeam.values().length);
        boolean hyp = (f & 4) != 0;
        boolean frac = (f & 8) != 0;
        boolean rep = (f & 16) != 0;
        boolean mono = (f & 32) != 0;

        var beam = RadiationBeam.values()[bIdx];
        var res = RadiobiologyLetSimulator.evaluate(new BioInput(beam, hyp, frac, rep, mono));

        label(g, Component.translatable("q21.nucleolab.bio.beam." + beam.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("q21.nucleolab.bio.let_rbe",
                String.format("%.1f", res.letKeVPerUm()),
                String.format("%.1f", res.rbe()),
                String.format("%.2f", res.effectiveOer())), 12, 41, 134, GOLD);
        label(g, Component.translatable("q21.nucleolab.bio.surv",
                String.format("%.1f", res.tumorSurvivalLog10()),
                String.format("%.0f", res.healthySurvivalPct())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("q21.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.therapeuticWindowPassed() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("q21.nucleolab.bio.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] curve = res.survivalCurve20();
        for (int i = 0; i < curve.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(curve[i] * (ph - 22)));
            int col = res.therapeuticWindowPassed() ? 0xFF22C55E : 0xFFF59E0B;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("q21.nucleolab.bio.hint"));
    }
}
