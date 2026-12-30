package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Primary Absolute Activity Screen: 4pi-beta-gamma Coincidence & 3-PMT TDCR LSC. */
final class AbsoluteActivityScreen extends StandardsScreen {
    private LabButton modeBtn, opt1Btn, opt2Btn, certBtn;

    AbsoluteActivityScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "BQ");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 48, 124, 16, Component.empty(), 1);
        opt2Btn = control(12, 68, 124, 16, Component.empty(), 2);
        certBtn = control(12, 88, 124, 18, Component.translatable("met.nucleolab.btn_certify"), 3);
    }

    @Override protected void updateControls() {
        modeBtn.active = v(5)==0;
        int f = v(0);
        boolean tdcr = (f & 1) != 0;
        modeBtn.setMessage(Component.translatable(tdcr ? "ui2.nucleolab.mode_tdcr" : "ui2.nucleolab.mode_4pibeta"));
        if (!tdcr) {
            opt1Btn.setMessage(Component.literal("ε_β = " + v(1) + "% · ε_γ = " + v(2) + "% ↻"));
            opt2Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.dt_corr_on" : "ui2.nucleolab.dt_corr_off"));
        } else {
            opt1Btn.setMessage(Component.translatable((f & 4) != 0 ? "ui2.nucleolab.pmt3_ok" : "ui2.nucleolab.pmt3_imbal"));
            opt2Btn.setMessage(Component.translatable("ui2.nucleolab.quench_lvl", v(3)));
        }
        certBtn.active = v(5)!=2 && v(5)<5 && (f & 8) != 0;
    }

    @Override protected void measurement(GuiGraphics g, float partial) {
        int f = v(0);
        boolean tdcr = (f & 1) != 0;
        label(g, Component.translatable("ui2.nucleolab.slot_src_vial"), 12, 178, 38, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_cert"), 50, 178, 32, GOLD);
        label(g, Component.translatable("ui2.nucleolab.slot_signed"), 102, 178, 36, GREEN);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!tdcr) {
            var r = ActivityStandardsSimulator.evaluate4PiCoincidence(new Coincidence4PiInput(
                    25_000.0, v(1) / 100.0, v(2) / 100.0, 400.0, (f & 2) != 0));
            label(g, Readout.line("activity", Readout.number("%.0f", r.measuredActivityBq()), Readout.number("%.2f", r.relativeErrorPercent())),
                    12, 112, 124, r.primaryQualified() ? GREEN : ALERT);
            label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.primaryQualified() ? GREEN : GOLD);
            label(g, Component.literal("N₀ = (N_β × N_γ) / N_c"), px + 4, py + 6, pw - 8, CYAN);
            label(g, fmt("N_β = %.0f cps", r.nBetaCps()), px + 4, py + 24, pw - 8, PAPER);
            label(g, fmt("N_γ = %.0f cps", r.nGammaCps()), px + 4, py + 38, pw - 8, PAPER);
            label(g, Readout.line("coincidence", Readout.number("%.0f", r.nCoincCps()), Readout.number("%.1f", r.accidentalCoincCps())), px + 4, py + 52, pw - 8, GOLD);
            label(g, fmt("U(k=2) = ±%.2f%%", r.expandedUncertaintyPctK2()), px + 4, py + 68, pw - 8, GREEN);
        } else {
            var r = ActivityStandardsSimulator.evaluateTdcr(new TdcrInput(
                    TdcrNuclide.H3, 12_000.0, v(3) / 100.0, (f & 4) != 0));
            label(g, Readout.line("activity", Readout.number("%.0f", r.measuredActivityBq()), Readout.number("%.2f", r.relativeErrorPercent())),
                    12, 112, 124, r.qualified() ? GREEN : ALERT);
            label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.qualified() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.tdcr_formula"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Readout.line("doubles", Readout.number("%.0f", r.doublesRateCps())), px + 4, py + 24, pw - 8, PAPER);
            label(g, Readout.line("triples", Readout.number("%.0f", r.triplesRateCps())), px + 4, py + 38, pw - 8, PAPER);
            label(g, fmt("TDCR = %.3f → ε_D = %.1f%%", r.tdcrRatio(), r.inferredDoublesEfficiency() * 100.0),
                    px + 4, py + 52, pw - 8, GOLD);
            label(g, fmt("U(k=2) = ±%.2f%%", r.expandedUncertaintyPctK2()), px + 4, py + 68, pw - 8, GREEN);
        }
        caption(g, Component.translatable("met.nucleolab.act.hint"));
    }
}
