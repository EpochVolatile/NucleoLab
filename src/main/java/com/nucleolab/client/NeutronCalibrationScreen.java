package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** ISO 8529 Shadow Cone Low-Scatter Hall & Thermal Graphite Pile Cadmium Ratio Screen. */
final class NeutronCalibrationScreen extends MachineScreen {
    private LabButton modeBtn, opt1Btn, opt2Btn, runBtn;

    NeutronCalibrationScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "NCAL", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 48, 124, 16, Component.empty(), 1);
        opt2Btn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("met.nucleolab.ncal.btn_run"), 3);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean pile = (f & 1) != 0;
        modeBtn.setMessage(Component.translatable(pile ? "ui2.nucleolab.mode_rcd" : "ui2.nucleolab.mode_shadow"));
        if (!pile) {
            var src = NeutronStandardSource.values()[Math.floorMod(v(1), NeutronStandardSource.values().length)];
            opt1Btn.setMessage(Component.translatable("ui2.nucleolab.n_source", src.id.toUpperCase()));
            opt2Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.floor_grid" : "ui2.nucleolab.floor_conc"));
        } else {
            opt1Btn.setMessage(Component.translatable((f & 32) != 0 ? "ui2.nucleolab.cd_ok" : "ui2.nucleolab.cd_need"));
            opt2Btn.setMessage(Component.translatable("ui.nucleolab.thermal_column_ev"));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean pile = (f & 1) != 0;
        label(g, Component.translatable("ui2.nucleolab.slot_det_au"), 12, 178, 30, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_cone_cd"), 42, 178, 32, GOLD);
        label(g, Component.translatable("ui2.nucleolab.slot_cert"), 74, 178, 28, PAPER);
        label(g, Component.translatable("ui2.nucleolab.slot_out"), 112, 178, 24, GREEN);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!pile) {
            var src = NeutronStandardSource.values()[Math.floorMod(v(1), NeutronStandardSource.values().length)];
            boolean hasCone = (f & 16) != 0;
            var r = NeutronStandardsSimulator.evaluateShadowConeHall(new ShadowConeInput(
                    src, v(2) / 100.0, (f & 2) != 0, hasCone, hasCone && (f & 4) != 0));
            label(g, fmt("H*(10) = %.1f µSv/h (Err %.1f%%)", r.hStar10RateUsvH(), r.relativeErrorPercent()),
                    12, 112, 124, r.iso8529Qualified() ? GREEN : ALERT);
            label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.iso8529Qualified() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.iso8529_shadow"), px + 4, py + 6, pw - 8, CYAN);
            label(g, fmt("Unshadowed: %.1f cps", r.rawUnshadowedCps()), px + 4, py + 24, pw - 8, PAPER);
            label(g, fmt("Shadow Cone: %.1f cps (%.0f%%)", r.coneShadowedCps(), r.scatterContaminationPercent()),
                    px + 4, py + 40, pw - 8, GOLD);
            label(g, fmt("Net Direct: %.1f cps", r.netDirectCps()), px + 4, py + 58, pw - 8, GREEN);
        } else {
            boolean hasCd = (f & 32) != 0;
            var r = NeutronStandardsSimulator.evaluateThermalPile(new ThermalPileInput(
                    true, hasCd, hasCd && (f & 8) != 0, 50_000.0));
            label(g, fmt("R_Cd = %.1f · Φ_th = %.0f", r.cadmiumRatioRCd(), r.pureThermalFluenceCm2S()),
                    12, 112, 124, r.thermalQualified() ? GREEN : GOLD);
            label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.thermalQualified() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.graphite_rcd"), px + 4, py + 6, pw - 8, CYAN);
            label(g, fmt("Bare Au-198: %.0f Bq", r.bareAu198ActivityBq()), px + 4, py + 24, pw - 8, PAPER);
            label(g, fmt("Cd-Covered: %.0f Bq (%.1f%%)", r.cadmiumAu198ActivityBq(), r.epithermalFractionPercent()),
                    px + 4, py + 40, pw - 8, GOLD);
            label(g, fmt("Pure Thermal: %.0f n/cm²s", r.pureThermalFluenceCm2S()), px + 4, py + 58, pw - 8, GREEN);
        }
        caption(g, Component.translatable("met.nucleolab.ncal.hint"));
    }
}
