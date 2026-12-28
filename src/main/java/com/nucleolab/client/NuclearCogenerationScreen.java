package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Nuclear Desalination & Zero-Carbon District-Heating Cogeneration Plant Console. */
final class NuclearCogenerationScreen extends MachineScreen {
    NuclearCogenerationScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "CHP", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 110, 64, 15, Component.translatable("civ22.nucleolab.chp.btn_mode"), 0);
        control(80, 110, 64, 15, Component.translatable("civ22.nucleolab.chp.btn_bar"), 1);
        control(12, 127, 64, 15, Component.translatable("civ22.nucleolab.chp.btn_posp"), 2);
        control(80, 127, 64, 15, Component.translatable("civ22.nucleolab.chp.btn_mon"), 3);
        control(12, 144, 132, 15, Component.translatable("civ22.nucleolab.chp.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int mIdx = Math.floorMod(f & 3, CogenMode.values().length);
        boolean bar = (f & 4) != 0;
        boolean posP = (f & 8) != 0;
        boolean mon = (f & 16) != 0;
        boolean mono = (f & 32) != 0;

        var mode = CogenMode.values()[mIdx];
        var res = NuclearCogenerationSimulator.evaluate(new CogenInput(mode, bar, posP, mon, mono));

        label(g, Component.translatable("civ22.nucleolab.chp.mode." + mode.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("civ22.nucleolab.chp.eff",
                String.format("%.1f", res.totalThermalEffPct()), String.format("%.2f", res.productTritiumBqPerL())), 12, 41, 134, GOLD);
        label(g, Component.translatable("civ22.nucleolab.chp.output",
                String.format("%.0f", res.freshwaterM3PerDay() / 1000.0), String.format("%.0f", res.districtHeatMwTh())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("civ22.nucleolab.status." + res.statusCode()),
                12, 66, 134, 40, res.safeZeroBqDelivery() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("civ22.nucleolab.chp.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] curve = res.cascadeYield20();
        for (int i = 0; i < curve.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(curve[i] * (ph - 22)));
            int col = res.safeZeroBqDelivery() ? 0xFF38BDF8 : 0xFFEF4444;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("civ22.nucleolab.chp.hint"));
    }
}
