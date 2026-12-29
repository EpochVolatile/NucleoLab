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
    private LabButton modeBtn, opt1Btn, opt2Btn, runBtn, distanceBtn;

    NeutronCalibrationScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "NCAL", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 48, 124, 16, Component.empty(), 1);
        opt2Btn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 61, 18, Component.translatable("met.nucleolab.ncal.measure"), 3);
        distanceBtn = control(76, 88, 60, 18, Component.empty(), 4);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean pile = (f & 1) != 0;
        // In pile mode these rows report the hardware. Only a measurement can set the result.
        opt1Btn.active = opt2Btn.active = runBtn.active && !pile;
        distanceBtn.visible=distanceBtn.active=runBtn.visible&&!pile;
        distanceBtn.setMessage(Component.translatable("met.nucleolab.ncal.distance",v(2)));
        runBtn.setWidth(pile?124:61);
        runBtn.setMessage(Component.translatable(pile?"met.nucleolab.ncal.compare":"met.nucleolab.ncal.measure"));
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

    private static Component reading(String key, Object... values) {
        return Component.translatable("met.nucleolab.ncal." + key, values);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean pile = (f & 1) != 0;
        center(g, reading(pile ? "foil" : "detector"), 24, 178, 26, CYAN);
        center(g, reading(pile ? "cover" : "cone"), 54, 178, 26, GOLD);
        center(g, Component.translatable("ui2.nucleolab.slot_cert"), 84, 178, 26, PAPER);
        center(g, Component.translatable("ui2.nucleolab.slot_out"), 122, 178, 26, GREEN);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!pile) {
            var sources = NeutronStandardSource.values();
            var src = sources[Math.floorMod(v(1), sources.length)];
            boolean hasCone = (f & 16) != 0;
            boolean subtracted = hasCone && (f & 4) != 0;
            var r = NeutronStandardsSimulator.evaluateShadowConeHall(new ShadowConeInput(
                    src, v(2) / 100.0, (f & 2) != 0, hasCone, subtracted));
            if (subtracted) {
                label(g, fmt("H*(10) = %.2f µSv/h", r.hStar10RateUsvH()), 12, 112, 124, PAPER);
                label(g, reading("bias", fmt("%.1f", r.relativeErrorPercent())), 12, 125, 124,
                        r.iso8529Qualified() ? GREEN : ALERT);
            }
            label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                    12, subtracted ? 141 : 116, 124, r.iso8529Qualified() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.iso8529_shadow"), px + 4, py + 6, pw - 8, CYAN);
            label(g, reading("raw", fmt("%.2f", r.rawUnshadowedCps())), px + 4, py + 24, pw - 8, PAPER);
            if (hasCone) label(g, reading("shielded", fmt("%.2f", r.coneShadowedCps()),
                    fmt("%.0f", r.scatterContaminationPercent())), px + 4, py + 40, pw - 8, GOLD);
            label(g, subtracted ? reading("direct", fmt("%.2f", r.netDirectCps())) : reading("pending"),
                    px + 4, py + 58, pw - 8, subtracted ? GREEN : GOLD);
        } else {
            boolean hasCd = (f & 32) != 0;
            var r = NeutronStandardsSimulator.evaluateThermalPile(new ThermalPileInput(
                    true, hasCd, hasCd && (f & 8) != 0, 50_000.0));
            if (r.thermalQualified()) label(g, fmt("R_Cd = %.1f", r.cadmiumRatioRCd()), 12, 112, 124, GREEN);
            label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.thermalQualified() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.graphite_rcd"), px + 4, py + 6, pw - 8, CYAN);
            label(g, reading("bare", fmt("%.0f", r.bareAu198ActivityBq())), px + 4, py + 24, pw - 8, PAPER);
            if (hasCd) label(g, reading("cadmium", fmt("%.0f", r.cadmiumAu198ActivityBq()),
                    fmt("%.1f", r.epithermalFractionPercent())), px + 4, py + 40, pw - 8, GOLD);
            label(g, r.thermalQualified() ? reading("fluence", fmt("%.0f", r.pureThermalFluenceCm2S()))
                    : reading("pending_cd"), px + 4, py + 58, pw - 8, r.thermalQualified() ? GREEN : GOLD);
        }
        caption(g, reading(pile ? "thermal_caption" : "caption"));
    }
}
