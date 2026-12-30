package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** IAEA Nuclear Forensics & Safeguards Workstation Screen. */
final class NuclearForensicsScreen extends MachineScreen {
    private LabButton caseBtn, guessBtn, runBtn;

    NuclearForensicsScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "IAEA", true);
    }

    @Override protected void init() {
        super.init();
        caseBtn = control(12, 28, 124, 16, Component.empty(), 0);
        guessBtn = control(12, 48, 124, 16, Component.empty(), 1);
        runBtn = control(12, 68, 124, 18, Component.translatable("ult.nucleolab.for.btn_run"), 3);
    }

    @Override protected void updateControls() {
        var mys = ForensicCase.values()[Math.floorMod(v(0), 3)];
        var gue = ForensicCase.values()[Math.floorMod(v(1), 3)];
        caseBtn.setMessage(Component.translatable("ui2.nucleolab.seized_case", mys.ordinal() + 1));
        guessBtn.setMessage(Component.translatable("ui2.nucleolab.forensic_" + gue.ordinal()));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var mys = ForensicCase.values()[Math.floorMod(v(0), 3)];
        var gue = ForensicCase.values()[Math.floorMod(v(1), 3)];
        int f = v(2);
        var r = ForensicsAndInterdisciplinarySimulator.evaluateForensics(mys, gue, (f & 1) != 0, (f & 2) != 0, (f & 4) != 0);
        label(g, Component.translatable("ui2.nucleolab.slot_seized"), 16, 178, 40, GOLD);
        label(g, fmt("U235: %.1f%% · Pu240: %.1f%%", r.measuredU235Pct(), r.measuredPu240Pct()), 12, 96, 124, CYAN);
        label(g, Readout.line("th_age", Readout.number("%.1f", r.radiochronometryAgeYears()), Readout.number("%.0f", r.neutronMultiplicityCps())), 12, 112, 124, GOLD);
        label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.caseSolved() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.iaea_safeguards"), px + 4, py + 6, pw - 8, CYAN);
        label(g, fmt(Readout.text("dating")), px + 4, py + 28, pw - 8, GOLD);
        label(g, Readout.line("multiplicity", Readout.number("%.0f", r.neutronMultiplicityCps())), px + 4, py + 48, pw - 8, GREEN);
        caption(g, Component.translatable("ult.nucleolab.for.hint"));
    }
}
