package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.quantum.PenningTrapSimulator;
import com.nucleolab.physics.quantum.PenningTrapSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 7-Tesla Cryogenic Penning Trap Mass Spectrometer Console (Li-11 Halo, Sn-132 Magic & p̄ CPT!). */
final class PenningTrapScreen extends MachineScreen {
    PenningTrapScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "7 T", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("q13.nucleolab.penning.btn_ion"), 0);
        control(80, 122, 64, 16, Component.translatable("q13.nucleolab.penning.btn_bfield"), 1);
        control(12, 140, 64, 16, Component.translatable("q13.nucleolab.penning.btn_quad"), 2);
        control(80, 140, 64, 16, Component.translatable("q13.nucleolab.penning.btn_uhv"), 3);
        control(12, 158, 64, 16, Component.translatable("q13.nucleolab.penning.btn_rf"), 4);
        control(80, 158, 64, 16, Component.translatable("q13.nucleolab.penning.btn_weigh"), 5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var ion = TrappedIon.values()[Math.floorMod(v(0), TrappedIon.values().length)];
        double bT = v(1) / 10.0;
        int detHz = v(2);
        int flags = v(3);
        boolean quad = (flags & 1) != 0;
        boolean uhv = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;

        var res = PenningTrapSimulator.evaluate(new TrapInput(ion, bT, quad, uhv, detHz, mono));

        label(g, Component.translatable("q13.nucleolab.penning.ion_" + ion.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("q13.nucleolab.penning.fc_stat",
                String.format("%.3f", res.cyclotronFreqMHz()), String.format("%.1f", bT)), 12, 42, 134, PAPER);
        label(g, Component.translatable("q13.nucleolab.penning.ppb_stat",
                res.relativePrecisionPpb() > 999 ? "---" : String.format("%.1f", res.relativePrecisionPpb()),
                detHz), 12, 54, 134, GOLD);
        paragraph(g, font, Component.translatable("q13.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.massDefectMeasured() ? GREEN : ALERT);

        // Right: Cyclotron TOF-ICR Resonance Dip Spectrum!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("q13.nucleolab.penning.tof_title"), px + 4, py + 3, pw - 8, MUTED);
        double gamma = mono ? 1.5 : 3.5;
        for (int i = 0; i < 32; i++) {
            double df = (i - 16) * 1.2 + detHz * 0.25;
            double dip = (quad && uhv && bT >= 3.0) ? 1.0 / (1.0 + Math.pow(df / gamma, 2.0)) : 0.0;
            int yPos = py + 24 + (int) Math.round(dip * 48.0);
            int bx = px + 8 + i * 4;
            int col = dip > 0.65 ? 0xFFFACC15 : 0xFF38BDF8;
            g.fill(bx, yPos, bx + 3, yPos + 4, col);
        }
        caption(g, Component.translatable("q13.nucleolab.penning.hint"));
    }
}
