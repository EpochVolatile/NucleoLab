package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.accelerator.RadiotherapySimulator;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Proton / Carbon-12 Bragg-Peak Gantry & BNCT Epithermal Therapy Clinic Screen. */
final class RadiotherapyScreen extends MachineScreen {
    private LabButton modeBtn, modBtn, optBtn, runBtn;

    RadiotherapyScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "MED", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        modBtn = control(12, 48, 124, 16, Component.empty(), 1);
        optBtn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("acc.nucleolab.med.btn_run"), 3);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean bnct = (f & 1) != 0;
        boolean fixed = (f & 8) != 0;
        modeBtn.active = !fixed;
        modBtn.active = !bnct;
        modeBtn.setMessage(Component.translatable(fixed ? "oncology.nucleolab.port" : bnct ? "ui2.nucleolab.clinic_bnct" : "ui2.nucleolab.clinic_bragg"));
        if (!bnct) {
            var m = BeamModality.values()[Math.floorMod(v(1), 3)];
            modBtn.setMessage(Component.translatable("ui2.nucleolab.rt_beam", m.id.toUpperCase()));
            optBtn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.sobp_on" : "ui2.nucleolab.sobp_off"));
        } else {
            modBtn.setMessage(Component.translatable((f & 4) != 0 ? "ui2.nucleolab.bpa_ok" : "ui2.nucleolab.bpa_need"));
            optBtn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.epi_on" : "ui2.nucleolab.epi_off"));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean bnct = (f & 1) != 0;
        label(g, Component.translatable("ui2.nucleolab.slot_boron"), 16, 178, 38, CYAN);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!bnct) {
            var m = BeamModality.values()[Math.floorMod(v(1), 3)];
            var r = RadiotherapySimulator.evaluateBraggPeak(new BraggInput(m, v(2), v(3), (f & 2) != 0));
            label(g, Readout.line("depth", Readout.number("%.0f", r.entranceDosePct()), Readout.number("%.0f", r.tumorPeakDosePct()), Readout.number("%.1f", r.exitDoseBehindTumorPct())),
                    12, 112, 124, r.planOptimal() ? GREEN : GOLD);
            label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.planOptimal() ? GREEN : ALERT);
            label(g, Component.translatable("ui2.nucleolab.depth_dose", v(2)), px + 4, py + 4, pw - 8, CYAN);
            // Plot real 30-cm Bragg Peak depth-dose curve!
            int tx = px + 6 + v(2) * (pw - 12) / 30;
            g.fill(tx - 2, py + 16, tx + 2, py + ph - 4, 0x44f43f5e);
            int barCol = m == BeamModality.XRAY_6MV ? ALERT : m == BeamModality.PROTON_BRAGG ? 0xff22d3ee : 0xffa855f7;
            for (int cm = 0; cm < 30; cm++) {
                int bx = px + 6 + cm * (pw - 12) / 30;
                int bh = Math.max(0, (int) Math.round((r.depthDose30Cm()[cm] / 100.0) * (ph - 22)));
                if (bh > 0) g.fill(bx, py + ph - 4 - bh, bx + 4, py + ph - 4, barCol);
            }
        } else {
            boolean hasB = (f & 4) != 0;
            var r = RadiotherapySimulator.evaluateBnct(new BnctInput((f & 2) != 0, hasB, hasB ? 42.0 : 0.0));
            label(g, Readout.line("tissue", Readout.number("%.1f", r.tumorCellDoseGyEq()), Readout.number("%.1f", r.healthyTissueDoseGyEq())),
                    12, 112, 124, r.bnctQualified() ? GREEN : ALERT);
            label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()),
                    12, 128, 124, r.bnctQualified() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.bnct_cell_kill"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Readout.line("ratio", Readout.number("%.2f", r.therapeuticRatio())), px + 4, py + 28, pw - 8, r.bnctQualified() ? GREEN : GOLD);
        }
        caption(g, Component.translatable("acc.nucleolab.med.hint"));
    }
}
