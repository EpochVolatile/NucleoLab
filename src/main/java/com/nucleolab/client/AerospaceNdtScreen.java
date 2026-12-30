package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Aerospace Heavy-Ion SEE (Commercial vs TMR Rad-Hard Chip) & Industrial Dual-Beam X/n NDT Radiography Screen. */
final class AerospaceNdtScreen extends MachineScreen {
    private LabButton modeBtn, opt1Btn, opt2Btn, runBtn;

    AerospaceNdtScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "NDT", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 48, 124, 16, Component.empty(), 1);
        opt2Btn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("ult.nucleolab.ndt.btn_run"), 3);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean ndt = (f & 1) != 0;
        modeBtn.setMessage(Component.translatable(ndt ? "ui2.nucleolab.mode_ndt" : "ui2.nucleolab.mode_see"));
        if (!ndt) {
            opt1Btn.setMessage(Component.translatable("ui2.nucleolab.heavy_ion_let", v(1)));
            opt2Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.chip_tmr" : "ui2.nucleolab.chip_cmos"));
        } else {
            var beam = NdtBeamType.values()[(f >> 2) & 1];
            var def = NdtTargetDefect.values()[(f >> 3) & 1];
            opt1Btn.setMessage(Component.translatable(beam == NdtBeamType.THERMAL_NEUTRON ? "ui2.nucleolab.beam_tn" : "ui2.nucleolab.beam_xg"));
            opt2Btn.setMessage(Component.translatable(def == NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL ? "ui2.nucleolab.ndt_water" : "ui2.nucleolab.ndt_crack"));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean ndt = (f & 1) != 0;
        label(g, Component.literal("TMR"), 20, 178, 30, CYAN);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!ndt) {
            var r = ForensicsAndInterdisciplinarySimulator.evaluateAerospaceSee(new SeeInput(v(1), (f & 2) != 0));
            label(g, fmt("SEU: %.2f%% · SEL: %s", r.seuUpsetProbPct(), r.latchupSelFault() ? Readout.text("burn") : Readout.text("none")),
                    12, 112, 124, r.missionSurvived() ? GREEN : ALERT);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.missionSurvived() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.aerospace_see"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Component.translatable((f & 2) != 0 ? "ui2.nucleolab.tmr_ok" : "ui2.nucleolab.cmos_fail"), px + 4, py + 28, pw - 8, r.missionSurvived() ? GREEN : ALERT);
        } else {
            var beam = NdtBeamType.values()[(f >> 2) & 1];
            var def = NdtTargetDefect.values()[(f >> 3) & 1];
            var r = ForensicsAndInterdisciplinarySimulator.evaluateNdt(beam, def);
            label(g, Readout.line("contrast", Readout.number("%.1f", r.contrastPct())), 12, 112, 124, r.defectResolved() ? GREEN : ALERT);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.defectResolved() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.industrial_ndt"), px + 4, py + 6, pw - 8, GOLD);
            int barW = Math.min(pw - 16, (int) Math.round((r.contrastPct() / 100.0) * (pw - 16)));
            g.fill(px + 8, py + 34, px + 8 + Math.max(4, barW), py + 50, r.defectResolved() ? 0xff10b981 : 0xffef4444);
        }
        caption(g, Component.translatable("ult.nucleolab.ndt.hint"));
    }
}
