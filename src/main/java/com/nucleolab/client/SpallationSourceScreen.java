package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.megascience.SpallationSourceSimulator;
import com.nucleolab.physics.megascience.SpallationSourceSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** CSNS / SNS / ESS Spallation Neutron Source Screen. */
final class SpallationSourceScreen extends MachineScreen {
    private LabButton eBtn, h2Btn, fireBtn;

    SpallationSourceScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "CSNS", true);
    }

    @Override protected void init() {
        super.init();
        eBtn = control(12, 28, 124, 16, Component.empty(), 0);
        h2Btn = control(12, 48, 124, 16, Component.empty(), 1);
        fireBtn = control(12, 68, 124, 18, Component.translatable("mega.nucleolab.csns.btn_fire"), 2);
    }

    @Override protected void updateControls() {
        int f = v(0);
        eBtn.setMessage(Readout.line("protons", Readout.number("%.1f", v(1) / 10.0)));
        h2Btn.setMessage(Component.translatable(((f & 1) != 0 && (f & 4) != 0) ? "ui2.nucleolab.lh2_on" : "ui2.nucleolab.lh2_warm"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        var r = SpallationSourceSimulator.evaluate(new SpallationInput(
                v(1) / 10.0, 500.0, (f & 2) != 0, (f & 1) != 0 && (f & 4) != 0, menu.hall(7)==8 ? menu.hall(9) : 20.0));
        label(g, Component.translatable("ui2.nucleolab.slot_wtgt"), 16, 178, 34, GOLD);
        label(g, Component.translatable("ui2.nucleolab.slot_cryo"), 54, 178, 34, CYAN);
        label(g, Readout.line("spallation", Readout.number("%.1f", r.neutronsPerProton())), 12, 96, 124, GREEN);
        label(g, fmt("TOF λ=%.2f Å · d=%.2f Å", r.peakTofWavelengthAngstrom(), r.resolvedLatticeSpacingAngstrom()),
                12, 112, 124, CYAN);
        label(g, Component.translatable("mega.nucleolab.status." + r.statusCode()), 12, 128, 124, r.tofDiffractionLocked() ? GREEN : GOLD);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.csns_title"), px + 4, py + 6, pw - 8, CYAN);
        label(g, Readout.line("intensity", Readout.number("%.2e", r.totalNeutronsPerSec())), px + 4, py + 24, pw - 8, GOLD);
        label(g, Component.translatable("ui.nucleolab.csns_keff_zero"), px + 4, py + 42, pw - 8, GREEN);
        caption(g, Component.translatable("mega.nucleolab.csns.hint"));
    }
}
