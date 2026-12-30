package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Radiometric Dating (C-14 / K-Ar / U-Pb) & Nuclear Astrophysics Stellar Nucleosynthesis Lab Screen. */
final class DatingAstrophysicsScreen extends MachineScreen {
    private LabButton modeBtn, optBtn, runBtn;

    DatingAstrophysicsScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "AGE", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        optBtn = control(12, 48, 124, 16, Component.empty(), 1);
        runBtn = control(12, 68, 124, 18, Component.translatable("ult.nucleolab.astro.btn_run"), 2);
    }

    @Override protected void updateControls() {
        boolean astro = (v(0) & 1) != 0;
        modeBtn.setMessage(Component.translatable(astro ? "ui2.nucleolab.lab_astro" : "ui2.nucleolab.lab_dating"));
        if (!astro) {
            optBtn.setMessage(Component.translatable("ui2.nucleolab.dating_" + Math.floorMod(v(1), 3)));
        } else {
            optBtn.setMessage(Component.translatable("ui2.nucleolab.stellar_" + Math.floorMod(v(2), 4)));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean astro = (v(0) & 1) != 0;
        label(g, Component.translatable("ui2.nucleolab.slot_fossil"), 16, 178, 40, GOLD);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!astro) {
            var clk = DatingClock.values()[Math.floorMod(v(1), 3)];
            var r = ForensicsAndInterdisciplinarySimulator.evaluateDating(clk, (v(0) & 2) != 0);
            label(g, Readout.line("age", Readout.number("%.3e", r.calculatedAgeYears())), 12, 96, 124, GREEN);
            label(g, Readout.line("parent", Readout.number("%.1f", clk.parentRemainingFrac * 100)), 12, 112, 124, CYAN);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.validClock() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.radioactive_clocks"), px + 4, py + 6, pw - 8, GOLD);
            label(g, Component.literal("C-14 · K-40/Ar-40 · U-238/Pb-206"), px + 4, py + 28, pw - 8, CYAN);
        } else {
            var proc = StellarProcess.values()[Math.floorMod(v(2), 4)];
            var r = ForensicsAndInterdisciplinarySimulator.evaluateAstrophysics(proc);
            label(g, Readout.line("core", Readout.number("%.0f", r.coreTempMK())), 12, 96, 124, GOLD);
            label(g, Component.translatable("ui2.nucleolab.key_nuclide", r.signatureNuclide().toUpperCase()), 12, 112, 124, CYAN);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, GREEN);
            label(g, Component.translatable("ui.nucleolab.cosmic_origin"), px + 4, py + 6, pw - 8, 0xffa855f7);
            label(g, Component.translatable("ui2.nucleolab.stellar_" + proc.ordinal()), px + 4, py + 28, pw - 8, GOLD);
        }
        caption(g, Component.translatable("ult.nucleolab.astro.hint"));
    }
}
