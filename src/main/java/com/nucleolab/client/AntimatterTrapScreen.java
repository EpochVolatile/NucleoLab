package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.cosmos.AntimatterFactorySimulator;
import com.nucleolab.physics.cosmos.AntimatterFactorySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 CERN AD/ELENA & ALPHA-g Antihydrogen Gravity Drop Tower Console. */
final class AntimatterTrapScreen extends MachineScreen {
    AntimatterTrapScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "H̄", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("c18.nucleolab.alpha.btn_mode"), 0);
        control(80, 114, 64, 15, Component.translatable("c18.nucleolab.alpha.btn_elena"), 1);
        control(12, 131, 64, 15, Component.translatable("c18.nucleolab.alpha.btn_ioffe"), 2);
        control(80, 131, 64, 15, Component.translatable("c18.nucleolab.alpha.btn_cryo"), 3);
        control(12, 148, 132, 16, Component.translatable("c18.nucleolab.alpha.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean laser = (f & 1) != 0;
        boolean elena = (f & 2) != 0;
        boolean ioffe = (f & 4) != 0;
        boolean cryo = (f & 8) != 0;
        boolean mono = (f & 16) != 0;

        var mode = laser ? ExperimentMode.LASER_1S2S_CPT : ExperimentMode.ALPHA_G_GRAVITY_DROP;
        var res = AntimatterFactorySimulator.evaluate(new AntimatterInput(mode, elena, ioffe, cryo, mono));

        label(g, Component.translatable(laser ? "c18.nucleolab.alpha.mode_laser" : "c18.nucleolab.alpha.mode_drop"), 12, 28, 134, CYAN);
        label(g, Component.translatable("c18.nucleolab.alpha.atoms_g",
                res.trappedAntihydrogenAtoms(), String.format("%+.2f", res.measuredGravityOverG())), 12, 41, 134, GOLD);
        label(g, Component.translatable("c18.nucleolab.alpha.down_cpt",
                String.format("%.0f", res.downwardEscapeFraction() * 100.0),
                String.format("%.1f", res.cptPrecisionLog10())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("c18.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.gravityOrCptVerified() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable(laser ? "c18.nucleolab.alpha.plot_laser" : "c18.nucleolab.alpha.plot_drop"), px + 4, py + 3, pw - 8, MUTED);
        double[] hist = res.verticalDropHist20();
        for (int i = 0; i < hist.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(hist[i] * (ph - 22)));
            int col = laser ? 0xFFA855F7 : (i < 8 ? 0xFFF43F5E : 0xFF38BDF8);
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("c18.nucleolab.alpha.hint"));
    }
}
