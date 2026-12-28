package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Lead-Shielded Negative-Pressure HEPA Hot Cell Radiochemistry & Clinical QC Screen. */
final class HotCellScreen extends MachineScreen {
    private LabButton hepaBtn, shieldBtn, colBtn, runBtn;

    HotCellScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "CELL", true);
    }

    @Override protected void init() {
        super.init();
        hepaBtn = control(12, 28, 124, 16, Component.empty(), 0);
        shieldBtn = control(12, 48, 124, 16, Component.empty(), 1);
        colBtn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("acc.nucleolab.cell.btn_run"), 3);
    }

    @Override protected void updateControls() {
        int f = v(0);
        hepaBtn.setMessage(Component.translatable(((f & 1) != 0 && (f & 8) != 0) ? "ui2.nucleolab.hepa_ok" : "ui2.nucleolab.hepa_fault"));
        shieldBtn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.door_closed" : "ui2.nucleolab.door_open"));
        colBtn.setMessage(Component.translatable((f & 4) != 0 ? "ui2.nucleolab.iex_ready" : "ui2.nucleolab.iex_missing"));
        runBtn.active = (f & 96) == 32 && v(2)==0 && (f & 31)==31;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        var r = IsotopeProductionSimulator.evaluateHotCell(new HotCellInput(
                "f18", v(1), (f & 1) != 0 && (f & 8) != 0,
                (f & 2) != 0, (f & 4) != 0, (f & 16) != 0));
        label(g, Component.translatable("ui2.nucleolab.slot_cap"), 14, 178, 28, GOLD);
        label(g, Component.literal("HEPA"), 42, 178, 30, CYAN);
        label(g, Component.literal("QC"), 74, 178, 28, GREEN);
        label(g, Component.translatable("ui2.nucleolab.slot_vial"), 112, 178, 28, 0xffa855f7);
        label(g, fmt("RCP: %.1f%% · RNP: %.1f%%", r.radiochemicalPurityPct(), r.radionuclidicPurityPct()),
                12, 112, 124, r.clinicalReleaseApproved() ? GREEN : GOLD);
        boolean output=(f & 64)!=0;
        String status = v(2)!=0 ? "facility.nucleolab.mistake" : output ? "facility.nucleolab.cell.collect"
                : (f & 32)==0 ? "facility.nucleolab.cell.empty" : r.clinicalReleaseApproved()
                ? "facility.nucleolab.cell.ready" : "acc.nucleolab.status." + r.statusCode();
        label(g, Component.translatable(status), 12, 128, 124, v(2)==0 && r.clinicalReleaseApproved() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.hotcell_qc"), px + 4, py + 6, pw - 8, CYAN);
        label(g, Component.translatable(output ? "facility.nucleolab.cell.vial" : "facility.nucleolab.cell.preview",
                v(3)<0 ? "—" : fmt("%.2f MBq",v(3)/100.0)), px + 4, py + 24, pw - 8, PAPER);
        if(v(4)>=0)label(g,fmt("#%07x",v(4)),px+4,py+64,pw-8,CYAN);
        label(g, Component.translatable((f & 16) != 0 ? "ui2.nucleolab.qc_verified" : "ui2.nucleolab.qc_missing"),
                px + 4, py + 44, pw - 8, (f & 16) != 0 ? GREEN : ALERT);
        if(v(2)!=0)caption(g,Component.translatable("facility.nucleolab.mistake"));
        else caption(g, Component.translatable("acc.nucleolab.cell.hint"));
    }
}
