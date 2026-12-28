package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Thorium FLiBe Molten-Salt Redox, Xe-135 He-Sparging & Pa-233 Holdup Console. */
final class MsrChemistryScreen extends MachineScreen {
    MsrChemistryScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "LiF", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("e19.nucleolab.msr.btn_li7"), 0);
        control(80, 114, 64, 15, Component.translatable("e19.nucleolab.msr.btn_redox"), 1);
        control(12, 131, 64, 15, Component.translatable("e19.nucleolab.msr.btn_sparge"), 2);
        control(80, 131, 64, 15, Component.translatable("e19.nucleolab.msr.btn_pa233"), 3);
        control(12, 148, 132, 16, Component.translatable("e19.nucleolab.msr.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int rIdx = Math.floorMod(f & 3, RedoxMode.values().length);
        boolean li7 = (f & 4) != 0;
        boolean sparge = (f & 8) != 0;
        boolean pa233 = (f & 16) != 0;
        boolean mono = (f & 32) != 0;

        var redox = RedoxMode.values()[rIdx];
        var res = MsrChemistrySimulator.evaluate(new MsrChemInput(li7, redox, sparge, pa233, mono));

        label(g, Component.translatable("e19.nucleolab.msr.redox." + redox.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("e19.nucleolab.msr.xe_br",
                String.format("%.0f", res.xe135PoisonPcm()),
                String.format("%.3f", res.thBreedingRatio())), 12, 41, 134, GOLD);
        label(g, Component.translatable("e19.nucleolab.msr.corr_t",
                String.format("%.1f", res.corrosionUmPerYear()),
                String.format("%.0f", res.tritiumRateCiPerDay())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("e19.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.chemistryOptimal() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable(sparge ? "e19.nucleolab.msr.plot_sparge" : "e19.nucleolab.msr.plot_pit"), px + 4, py + 3, pw - 8, MUTED);
        double[] trace = res.xeTrace20();
        for (int i = 0; i < trace.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(trace[i] * (ph - 22)));
            int col = sparge ? 0xFF22C55E : 0xFFF59E0B;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("e19.nucleolab.msr.hint"));
    }
}
