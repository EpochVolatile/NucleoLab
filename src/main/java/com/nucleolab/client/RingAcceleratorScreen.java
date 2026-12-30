package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator;
import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Isochronous Spiral-Sector Cyclotron, FODO Synchrotron Storage Ring & LWFA Plasma Accelerator Screen. */
final class RingAcceleratorScreen extends MachineScreen {
    private LabButton modeBtn, opt1Btn, opt2Btn, tuneBtn, runBtn;

    RingAcceleratorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "RING", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 46, 60, 15, Component.empty(), 1);
        opt2Btn = control(76, 46, 60, 15, Component.empty(), 2);
        tuneBtn = control(12, 64, 124, 15, Component.empty(), 3);
        runBtn = control(12, 82, 124, 17, Component.translatable("acc.nucleolab.ring.btn_run"), 4);
    }

    @Override protected void updateControls() {
        int m = Math.floorMod(v(0), 3);
        int f = v(1);
        modeBtn.setMessage(Component.translatable("acc.nucleolab.ring.mode_" + m));
        if (m == 0) {
            opt1Btn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.iso_b_on" : "ui2.nucleolab.flat_b"));
            opt2Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.avf_on" : "ui2.nucleolab.avf_off"));
            tuneBtn.setMessage(Component.translatable("ui2.nucleolab.iso_target", v(2)));
        } else if (m == 1) {
            opt1Btn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.ramp_ok" : "ui2.nucleolab.ramp_desync"));
            opt2Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.sext_on" : "ui2.nucleolab.sext_off"));
            tuneBtn.setMessage(Readout.line("tune", Readout.number("%.2f", v(3) / 100.0), v(3) == 450 ? Readout.text("resonance") : Readout.text("safe")));
        } else {
            opt1Btn.setMessage(Component.translatable("ui.nucleolab.lwfa_laser"));
            opt2Btn.setMessage(Component.translatable("ui2.nucleolab.gas_jet"));
            tuneBtn.setMessage(Component.translatable("ui.nucleolab.lwfa_tajima"));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int m = Math.floorMod(v(0), 3);
        int f = v(1);
        label(g, Component.literal("FODO"), 16, 178, 36, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_dump"), 52, 178, 36, GOLD);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (m == 0) {
            var r = AcceleratorLadderSimulator.evaluateIsochronousCyclotron(new IsochronousCyclotronInput(
                    Math.max(20, v(2)), 1.5, (f & 1) != 0, (f & 2) != 0));
            label(g, fmt("E = %.0f MeV · γ=%.3f · B=%.2fT", r.achievedEnergyMeV(), r.lorentzGamma(), r.edgeFieldTesla()),
                    12, 106, 124, r.beamExtracted() ? GREEN : ALERT);
            label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()), 12, 122, 124, r.beamExtracted() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.iso_cyclotron_title"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Readout.line("slip", Readout.number("%.1f", r.phaseSlipDegrees())), px + 4, py + 26, pw - 8, r.beamExtracted() ? GREEN : ALERT);
        } else if (m == 1) {
            var r = AcceleratorLadderSimulator.evaluateSynchrotron(new SynchrotronInput(
                    Math.clamp(v(2), 1, 50), 16.0, (f & 1) != 0, v(3) / 100.0, (f & 2) != 0, (f & 4) != 0));
            label(g, fmt("E = %.1f GeV · B_dip=%.2fT", r.achievedEnergyGeV(), r.requiredDipoleFieldTesla()),
                    12, 106, 124, r.storedCleanly() ? GREEN : ALERT);
            label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()), 12, 122, 124, r.storedCleanly() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.fodo_ring_title"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Readout.line("dump", Readout.number("%.1f", r.beamLossFraction() * 100), (f & 4) != 0 ? Readout.text("armed") : Readout.text("missing")),
                    px + 4, py + 26, pw - 8, r.storedCleanly() ? GREEN : ALERT);
        } else {
            var r = AcceleratorLadderSimulator.evaluateLwfa(new LwfaInput(Math.max(50, v(2)), 4.0, 10.0));
            label(g, Readout.line("ten_mm", Readout.number("%.2f", r.outputElectronEnergyGeV())), 12, 106, 124, GREEN);
            label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()), 12, 122, 124, CYAN);
            label(g, Component.translatable("ui.nucleolab.lwfa_title"), px + 4, py + 6, pw - 8, 0xffa855f7);
            label(g, Readout.line("gradient", Readout.number("%.0f", r.wakefieldGradientGeVPerM()), Readout.number("%.0f", r.ratioVsSrfBreakdown())),
                    px + 4, py + 26, pw - 8, GOLD);
        }
        caption(g, Component.translatable(m == 1 && (f & 4) == 0
                ? "hall.nucleolab.dump" : "acc.nucleolab.ring.hint"));
    }
}
