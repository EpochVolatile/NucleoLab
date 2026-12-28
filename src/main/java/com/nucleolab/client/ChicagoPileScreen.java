package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.history.ChicagoPileSimulator;
import com.nucleolab.physics.history.ChicagoPileSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Chicago Pile-1 (Dec 2, 1942) Historic Graphite-Uranium Pile Console. */
final class ChicagoPileScreen extends MachineScreen {
    ChicagoPileScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "CP1", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("h16.nucleolab.cp1.btn_graphite"), 0);
        control(80, 122, 64, 16, Component.translatable("h16.nucleolab.cp1.btn_rod"), 1);
        control(12, 140, 64, 16, Component.translatable("h16.nucleolab.cp1.btn_scram"), 2);
        control(80, 140, 64, 16, Component.translatable("h16.nucleolab.cp1.btn_run"), 3);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int flags = v(0);
        boolean agot = (flags & 1) != 0;
        boolean scram = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;
        int rodCm = v(1);

        var res = ChicagoPileSimulator.evaluate(new Cp1Input(
                agot ? GraphitePurity.AGOT_ULTRA_PURE : GraphitePurity.BORON_CONTAMINATED, rodCm, scram, mono));

        label(g, Component.translatable(agot ? "h16.nucleolab.cp1.agot_pure" : "h16.nucleolab.cp1.boron_impure"),
                12, 28, 134, agot ? CYAN : ALERT);
        label(g, Component.translatable("h16.nucleolab.cp1.keff_rod",
                String.format("%.4f", res.kEff()), scram ? 0 : rodCm), 12, 42, 134,
                res.selfSustainingCritical() ? GREEN : GOLD);
        label(g, Component.translatable("h16.nucleolab.cp1.period_pwr",
                String.format("%.0f", res.reactorPeriodSeconds()),
                String.format("%.2f", res.thermalPowerWatts())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("h16.nucleolab.status." + res.statusCode()),
                12, 70, 134, 46, res.selfSustainingCritical() ? GREEN : (res.scramTripped() ? GOLD : ALERT));

        // Right: Historic BF3 Neutron Counter Strip-Chart Recorder!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("h16.nucleolab.cp1.chart_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] chart = res.bf3StripChart24();
        var plot = new Plot(g);
        int lineCol = res.scramTripped() ? 0xFFF59E0B : (res.selfSustainingCritical() ? 0xFF34D399 : 0xFF38BDF8);
        for (int i = 0; i < chart.length - 1; i++) {
            int x1 = px + 6 + i * 6;
            int y1 = py + ph - 6 - (int) Math.round(chart[i] * (ph - 22));
            int x2 = px + 6 + (i + 1) * 6;
            int y2 = py + ph - 6 - (int) Math.round(chart[i + 1] * (ph - 22));
            plot.stroke(x1, y1, x2, y2, 1.8, lineCol);
        }
        caption(g, Component.translatable("h16.nucleolab.cp1.hint"));
    }
}
