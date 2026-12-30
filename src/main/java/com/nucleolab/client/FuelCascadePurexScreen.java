package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advancedeng.FuelCascadePurexSimulator;
import com.nucleolab.physics.advancedeng.FuelCascadePurexSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Closed Nuclear Fuel Cycle Screen: UF6 SWU Cascade, PUREX TBP MOX Extraction & 100-kyr Geological Repository. */
final class FuelCascadePurexScreen extends MachineScreen {
    private LabButton modeBtn, optBtn, runBtn;

    FuelCascadePurexScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "FUEL", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        optBtn = control(12, 48, 124, 16, Component.empty(), 1);
        runBtn = control(12, 68, 124, 18, Component.translatable("ult.nucleolab.fuel.btn_run"), 2);
    }

    @Override protected void updateControls() {
        var m = FuelCycleMode.values()[Math.floorMod(v(0), 3)];
        int f = v(3);
        modeBtn.setMessage(Component.translatable("ult.nucleolab.fuel.mode_" + m.ordinal()));
        if (m == FuelCycleMode.UF6_CENTRIFUGE_CASCADE) {
            optBtn.setMessage(Readout.line("assay", Readout.number("%.1f", v(1) / 10.0)));
        } else if (m == FuelCycleMode.PUREX_MOX_REPROCESSING) {
            optBtn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.col_on" : "ui2.nucleolab.col_off"));
        } else {
            optBtn.setMessage(Component.translatable("ui2.nucleolab.granite_depth", v(2)));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var m = FuelCycleMode.values()[Math.floorMod(v(0), 3)];
        int f = v(3);
        label(g, Component.literal("UF6/SF"), 16, 178, 36, GOLD);
        label(g, Component.literal("TBP"), 54, 178, 32, CYAN);
        label(g, Component.literal("MOX"), 104, 178, 32, GREEN);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (m == FuelCycleMode.UF6_CENTRIFUGE_CASCADE) {
            var r = FuelCascadePurexSimulator.evaluateCascade(new CascadeInput(10.0, v(1) / 1000.0, 0.0025, (f & 4) != 0));
            label(g, Readout.line("feed", Readout.number("%.1f", r.feedMassKg()), Readout.number("%.1f", r.swuRequired())), 12, 96, 124, CYAN);
            label(g, Readout.line("tails", Readout.number("%.1f", r.tailsMassKg()), r.cascadeStages()), 12, 112, 124, GOLD);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.cascadeBalanced() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.uf6_cascade"), px + 4, py + 6, pw - 8, CYAN);
            label(g, fmt("F·x_f = P·x_p + W·x_w"), px + 4, py + 28, pw - 8, GREEN);
            label(g, fmt("SWU: %.2f kg-SWU", r.swuRequired()), px + 4, py + 48, pw - 8, GOLD);
        } else if (m == FuelCycleMode.PUREX_MOX_REPROCESSING) {
            var r = FuelCascadePurexSimulator.evaluatePurex(new PurexInput((f & 8) != 0, (f & 16) != 0, 3.5, (f & 1) != 0));
            label(g, fmt("U %.1f%% · Pu %.1f%%", r.uraniumRecoveryPct(), r.plutoniumRecoveryPct()), 12, 96, 124, GREEN);
            label(g, Readout.line("cut", Readout.number("%.1f", r.hlWasteVolumeReductionPct())), 12, 112, 124, CYAN);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.moxFuelRecovered() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.purex_column"), px + 4, py + 6, pw - 8, GOLD);
            label(g, Component.translatable("ui.nucleolab.purex_mox_note"), px + 4, py + 28, pw - 8, GREEN);
        } else {
            var r = FuelCascadePurexSimulator.evaluateRepository(new RepositoryInput(v(2), (f & 2) != 0, (f & 2) != 0, true));
            label(g, Readout.line("annual", Readout.number("%.5f", r.peakDose100kyrMSvPerYear())), 12, 96, 124, r.longTermSafe() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.repo_dose_limit"), 12, 112, 124, CYAN);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.longTermSafe() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.repo_granite"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Component.translatable("ui.nucleolab.repo_barriers"), px + 4, py + 28, pw - 8, GOLD);
        }
        caption(g, Component.translatable("ult.nucleolab.fuel.hint"));
    }
}
