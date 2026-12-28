package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.quantum.BindingEnergySimulator;
import com.nucleolab.physics.quantum.BindingEnergySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Bethe–Weizsäcker SEMF Nuclear Binding Energy Curve & Supernova Iron-Wall Simulator (13.0.0). */
final class BindingEnergyScreen extends MachineScreen {
    BindingEnergyScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "B/A", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("q13.nucleolab.semf.btn_cycle"), 0);
        control(80, 122, 64, 16, Component.translatable("q13.nucleolab.semf.btn_dt"), 1);
        control(12, 140, 64, 16, Component.translatable("q13.nucleolab.semf.btn_u235"), 2);
        control(80, 140, 64, 16, Component.translatable("q13.nucleolab.semf.btn_fe56"), 3);
        control(12, 158, 132, 16, Component.translatable("q13.nucleolab.semf.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var ch = ReactionChannel.values()[Math.floorMod(v(0), ReactionChannel.values().length)];
        var res = BindingEnergySimulator.evaluate(ch);

        label(g, Component.translatable("q13.nucleolab.semf.ch_" + ch.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("q13.nucleolab.semf.qval",
                String.format("%+.2f", res.qValueMeV()),
                String.format("%+.1f", res.massDefectMilliU())), 12, 42, 134, res.exothermic() ? GREEN : ALERT);
        label(g, Component.translatable("q13.nucleolab.semf.ba_stat",
                String.format("%.2f", res.bindingPerNucleonMeV())), 12, 54, 134, GOLD);
        paragraph(g, font, Component.translatable("q13.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.exothermic() ? GREEN : ALERT);

        // Right: Live 32-point Bethe–Weizsäcker B/A (MeV/nucleon) Curve peaking at Fe-56!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("q13.nucleolab.semf.curve_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] c = res.baCurve32();
        for (int i = 0; i < c.length; i++) {
            int bx = px + 6 + i * 4;
            int barH = (int) Math.round(Math.clamp(c[i] / 9.5, 0.0, 1.0) * 60.0);
            int col = i == 0 ? 0xFF38BDF8 : (i == 7 ? 0xFFFACC15 : (i < 7 ? 0xFF34D399 : 0xFFF472B6));
            if (ch == ReactionChannel.IRON_WALL_FUSION && i == 7) col = 0xFFEF4444;
            g.fill(bx, py + ph - 6 - barH, bx + 3, py + ph - 6, col);
        }
        caption(g, Component.translatable("q13.nucleolab.semf.hint"));
    }
}
