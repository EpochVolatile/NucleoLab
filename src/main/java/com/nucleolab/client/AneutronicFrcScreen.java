package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.civ22.AneutronicFrcSimulator;
import com.nucleolab.physics.civ22.AneutronicFrcSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Aneutronic D-He3 / p-B11 FRC & Direct Electrostatic Energy Converter Console. */
final class AneutronicFrcScreen extends MachineScreen {
    AneutronicFrcScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "FRC", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 110, 64, 15, Component.translatable("civ22.nucleolab.frc.btn_fuel"), 0);
        control(80, 110, 64, 15, Component.translatable("civ22.nucleolab.frc.btn_beta"), 1);
        control(12, 127, 64, 15, Component.translatable("civ22.nucleolab.frc.btn_dir"), 2);
        control(80, 127, 64, 15, Component.translatable("civ22.nucleolab.frc.btn_hoti"), 3);
        control(12, 144, 132, 15, Component.translatable("civ22.nucleolab.frc.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int fuelIdx = Math.floorMod(f & 3, AneutronicFuel.values().length);
        boolean beta = (f & 4) != 0;
        boolean dir = (f & 8) != 0;
        boolean hotI = (f & 16) != 0;
        boolean mono = (f & 32) != 0;

        var fuel = AneutronicFuel.values()[fuelIdx];
        var res = AneutronicFrcSimulator.evaluate(new FrcInput(fuel, beta, dir, hotI, mono));

        label(g, Component.translatable("civ22.nucleolab.frc.fuel." + fuel.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("civ22.nucleolab.frc.eff",
                String.format("%.1f", res.electricEfficiencyPct()), String.format("%.2f", res.neutronFractionPct())), 12, 41, 134, GOLD);
        label(g, Component.translatable("civ22.nucleolab.frc.brem",
                String.format("%.2f", res.plasmaBeta()), String.format("%.2f", res.fusionToBremRatio())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("civ22.nucleolab.status." + res.statusCode()),
                12, 66, 134, 40, res.cleanDirectNetGain() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("civ22.nucleolab.frc.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] curve = res.fusionVsBrem20();
        for (int i = 0; i < curve.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(curve[i] * (ph - 22)));
            int col = res.cleanDirectNetGain() ? (i >= 5 && i <= 15 ? 0xFF34D399 : 0xFFA855F7) : 0xFFEF4444;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("civ22.nucleolab.frc.hint"));
    }
}
