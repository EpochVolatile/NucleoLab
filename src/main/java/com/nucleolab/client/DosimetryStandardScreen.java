package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Primary Dosimetry Standards Screen: FAIC (X-ray CPE + kTP/kpol/ks), Graphite Cavity & mK Water Calorimeter. */
final class DosimetryStandardScreen extends StandardsScreen {
    private LabButton modeBtn, ktpBtn, kpolBtn, cpeBtn, guardBtn, certBtn;

    DosimetryStandardScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "PRIM");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        ktpBtn = control(12, 46, 60, 15, Component.empty(), 1);
        kpolBtn = control(76, 46, 60, 15, Component.empty(), 2);
        cpeBtn = control(12, 64, 60, 15, Component.empty(), 3);
        guardBtn = control(76, 64, 60, 15, Component.empty(), 4);
        certBtn = control(12, 82, 124, 17, Component.translatable("met.nucleolab.btn_certify"), 5);
    }

    @Override protected void updateControls() {
        modeBtn.active = v(5)==0;
        certBtn.active = v(5)!=2 && v(5)<5;
        int m = Math.floorMod(v(0), 3);
        int f = v(1);
        modeBtn.setMessage(Component.translatable("met.nucleolab.dos.mode_" + m));
        ktpBtn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.ktp_on" : "ui2.nucleolab.ktp_off"));
        kpolBtn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.kpol_on" : "ui2.nucleolab.kpol_off"));
        cpeBtn.setMessage(Component.translatable(m == 2 ? ((f & 8) != 0 ? "ui2.nucleolab.h2_sat_ok" : "ui2.nucleolab.o2_defect") : ((f & 8) != 0 ? "ui2.nucleolab.cpe_ok" : "ui2.nucleolab.cpe_lost")));
        guardBtn.setMessage(Component.translatable((f & 4) != 0 ? "ui2.nucleolab.guard_on" : "ui2.nucleolab.guard_off"));
    }

    @Override protected void measurement(GuiGraphics g, float partial) {
        int m = Math.floorMod(v(0), 3);
        int f = v(1);
        var mode = PrimaryDosimetryMode.values()[m];
        var r = DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                mode, v(2), v(3), (f & 1) != 0, (f & 2) != 0, (f & 4) != 0, (f & 8) != 0, (f & 8) != 0, 2.0));
        label(g, Component.translatable("ui2.nucleolab.slot_cert"), 16, 178, 36, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_signed"), 98, 178, 40, GREEN);
        label(g, Readout.line("room", v(2), v(3), Readout.number("%.4f", r.kTp())), 12, 104, 124, MUTED);
        label(g, Readout.line("uncertainty", Readout.number("%.2f", r.relativeErrorPercent()), Readout.number("%.2f", r.expandedUncertaintyPctK2())),
                12, 118, 124, r.primaryQualified() ? GREEN : ALERT);
        label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                12, 132, 124, r.primaryQualified() ? GREEN : GOLD);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.literal(mode == PrimaryDosimetryMode.WATER_CALORIMETER
                ? Readout.text("calorimeter") : Readout.text("kerma")), px + 4, py + 4, pw - 8, CYAN);
        if (mode == PrimaryDosimetryMode.WATER_CALORIMETER) {
            label(g, fmt("D_w = %.3f Gy  →  ΔT = %.3f mK", r.measuredValue(), r.deltaTempMilliKelvin()),
                    px + 4, py + 22, pw - 8, GOLD);
            int barW = Math.min(pw - 16, (int) Math.round(r.deltaTempMilliKelvin() * 180));
            g.fill(px + 8, py + 44, px + 8 + barW, py + 58, r.primaryQualified() ? GREEN : ALERT);
        } else {
            label(g, Readout.line("reference", Readout.number("%.2f", r.trueValue())), px + 4, py + 22, pw - 8, PAPER);
            label(g, Readout.line("measured", Readout.number("%.2f", r.measuredValue())), px + 4, py + 36, pw - 8,
                    r.primaryQualified() ? GREEN : ALERT);
            label(g, fmt("k_pol=%.4f · k_s=%.4f", r.kPol(), r.kS()), px + 4, py + 54, pw - 8, CYAN);
        }
        caption(g, Component.translatable("met.nucleolab.dos.hint"));
    }
}
