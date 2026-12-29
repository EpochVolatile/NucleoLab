package com.nucleolab.client;

import com.nucleolab.accelerator.ClinicalBatch;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Hospital 4pi-gamma Well Dose Calibrator & HPGe Eu-152 Efficiency / Co-60 TCS Screen. */
final class ClinicalCalibratorScreen extends StandardsScreen {
    private LabButton modeBtn, opt1Btn, opt2Btn, runBtn;

    ClinicalCalibratorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "WELL");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 48, 124, 16, Component.empty(), 1);
        opt2Btn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("met.nucleolab.clin.btn_run"), 3);
    }

    @Override protected void updateControls() {
        modeBtn.active = v(5)==0;
        int f = v(0);
        boolean tcs = (f & 1) != 0;
        modeBtn.setMessage(Component.translatable(tcs ? "ui2.nucleolab.mode_hpge_tcs" : "ui2.nucleolab.mode_4pigamma"));
        if (!tcs) {
            var dial = ClinicalNuclide.values()[Math.floorMod(v(1), ClinicalNuclide.values().length)];
            opt1Btn.setMessage(Component.translatable("ui2.nucleolab.dial_setting", dial.id.toUpperCase()));
            opt2Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.geom_syringe" : "ui2.nucleolab.geom_vial"));
        } else {
            opt1Btn.setMessage(Component.translatable("ui2.nucleolab.shelf_dist", v(2)));
            opt2Btn.setMessage(Component.translatable((f & 16) != 0 ? "ui2.nucleolab.tcs_on" : "ui2.nucleolab.tcs_off"));
        }
        var batch=ClinicalBatch.read(menu.getSlot(0).getItem());
        runBtn.active = v(5)!=2 && v(5)<5 && (f & 32) != 0 && (batch==null || batch.stage()==ClinicalBatch.VIAL);
    }

    @Override protected void measurement(GuiGraphics g, float partial) {
        int f = v(0);
        boolean tcs = (f & 1) != 0;
        label(g, Component.translatable("ui2.nucleolab.slot_sample"), 12, 178, 36, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_cert"), 50, 178, 30, GOLD);
        label(g, Component.translatable("ui2.nucleolab.slot_signed"), 102, 178, 36, GREEN);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (empty(0)) {
            var load=Component.translatable("met.nucleolab.station.load");
            paragraph(g,font,load,px+6,py+12,pw-12,53,GOLD);
            caption(g,load);
            return;
        }
        if (!tcs) {
            var dials = ClinicalNuclide.values();
            var trueNuc = dials[Math.floorMod(v(3), dials.length)];
            var selDial = dials[Math.floorMod(v(1), dials.length)];
            var r = ActivityStandardsSimulator.evaluateWellCalibrator(new WellCalibratorInput(
                    trueNuc, selDial, v(4)/100.0, (f & 2) != 0, (f & 4) != 0));
            var sample=menu.getSlot(0).getItem();
            var batch=ClinicalBatch.read(sample);
            boolean checked=batch!=null && batch.stage()==ClinicalBatch.CHECKED && batch.matches(sample);
            boolean preview=r.clinicalPass() && !checked;
            int tint=!r.clinicalPass()?ALERT:checked?GREEN:CYAN;
            label(g, Component.translatable("met.nucleolab.clin.error",fmt("%.1f",r.relativeErrorPercent())),
                    12,112,124,tint);
            label(g, Component.translatable(preview?"met.nucleolab.clin.preview":"met.nucleolab.status."+r.statusCode()),
                    12,128,124,tint);
            label(g, Component.translatable("ui.nucleolab.clinical_well_title"), px + 4, py + 6, pw - 8, CYAN);
            label(g, fmt("%s · %.2f MBq", trueNuc.id.toUpperCase(), v(4)/100.0), px + 4, py + 24, pw - 8, PAPER);
            label(g, Component.translatable("met.nucleolab.clin.current",fmt("%.1f",r.ionizationCurrentPa())),
                    px+4,py+40,pw-8,GOLD);
            label(g, Component.translatable("met.nucleolab.clin.activity",fmt("%.1f",r.displayedActivityMBq())),
                    px+4,py+58,pw-8,tint);
            if (v(5)==4 && (trueNuc==ClinicalNuclide.F18 || trueNuc==ClinicalNuclide.TC99M)) {
                caption(g,Component.translatable(checked ? "met.nucleolab.clin.transfer."+trueNuc.id :
                        "met.nucleolab.clin.check"));
                return;
            }
        } else {
            var r = ActivityStandardsSimulator.evaluateHpgeEfficiencyAndTcs(new HpgeEfficiencyInput(
                    v(2), (f & 8) != 0, (f & 16) != 0, 10_000.0));
            label(g, fmt("Co-60: %.0f Bq (TCS -%.1f%%)", r.apparentActivityBq(), r.co60TcsLossFraction() * 100.0),
                    12, 112, 124, r.activityQualified() ? GREEN : ALERT);
            label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.activityQualified() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.hpge_eu152_tcs"), px + 4, py + 6, pw - 8, CYAN);
            // Plot 5-point Eu-152 efficiency curve bars
            double maxE = Math.max(0.001, r.efficiencyCurve()[0]);
            for (int i = 0; i < r.efficiencyCurve().length; i++) {
                int bx = px + 14 + i * 26;
                int bh = Math.max(3, (int) Math.round((r.efficiencyCurve()[i] / maxE) * 44));
                g.fill(bx, py + 68 - bh, bx + 14, py + 68, (f & 8) != 0 ? 0xff22d3ee : 0xff475569);
            }
            label(g, Component.translatable("met.nucleolab.clin.sum",fmt("%.0f", r.sumPeak2505Counts())), px + 4, py + 71, pw - 8, GOLD);
        }
        caption(g, Component.translatable("met.nucleolab.clin.hint"));
    }
}
