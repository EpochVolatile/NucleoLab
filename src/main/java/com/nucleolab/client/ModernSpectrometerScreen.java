package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztElectrode;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.LaBr3Input;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.SddInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.XrfTarget;
import com.nucleolab.sample.SampleContent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Modern High-Resolution Spectrometer Screen: Room-Temp CZT, Ultra-Fast LaBr3(Ce) & 125 eV SDD XRF. */
final class ModernSpectrometerScreen extends MachineScreen {
    private LabButton opt0Btn, opt1Btn, opt2Btn, acqBtn;

    ModernSpectrometerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "SPEC");
    }

    @Override protected void init() {
        super.init();
        opt0Btn = control(12, 30, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 50, 74, 16, Component.empty(), 1);
        opt2Btn = control(90, 50, 46, 16, Component.empty(), 2);
        acqBtn = control(12, 70, 124, 18, Component.translatable("adv.nucleolab.mspec.btn_acq"), 3);
    }

    @Override protected void updateControls() {
        int kind = v(0);
        int flags = v(1);
        if (kind == 1) { // CZT
            opt0Btn.setMessage(Component.translatable((flags & 1) != 0 ? "ui2.nucleolab.elec_frisch" : "ui2.nucleolab.elec_planar"));
            opt1Btn.setMessage(Component.translatable((flags & 2) != 0 ? "ui2.nucleolab.thm_ok" : "ui2.nucleolab.te_inc"));
            opt2Btn.setMessage(Component.literal(v(2) + "V"));
            opt2Btn.active = true;
        } else if (kind == 2) { // LaBr3(Ce)
            opt0Btn.setMessage(Component.translatable((flags & 4) != 0 ? "ui2.nucleolab.seal_ok" : "ui2.nucleolab.seal_wet"));
            opt1Btn.setMessage(Component.translatable((flags & 8) != 0 ? "ui2.nucleolab.la138_bg" : "ui2.nucleolab.sample_mode"));
            opt2Btn.setMessage(Component.literal("H₂O " + v(3) + "%"));
            opt2Btn.active = true;
        } else { // SDD
            opt0Btn.setMessage(Component.translatable((flags & 16) != 0 ? "ui2.nucleolab.peltier_on" : "ui2.nucleolab.peltier_off"));
            opt1Btn.setMessage(Component.translatable((flags & 32) != 0 ? "ui2.nucleolab.drift_ok" : "ui2.nucleolab.drift_fault"));
            opt2Btn.setMessage(Component.literal("XRF"));
            opt2Btn.active = false;
        }
        acqBtn.active = kind != 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int kind = v(0);
        int flags = v(1);
        label(g, Component.translatable("ui2.nucleolab.slot_probe"), 11, 178, 26, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_src_mtl"), 40, 178, 29, GOLD);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 72, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 110, 178, 28, GREEN);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (kind == 0) {
            paragraph(g, font, Component.translatable("adv.nucleolab.mspec.insert"), 12, 96, 124, 72, MUTED);
            center(g, Component.translatable("ui.nucleolab.insert_modern_spec"), px + pw / 2, py + 32, pw - 8, MUTED);
            return;
        }

        var s1 = menu.getSlot(1).getItem();
        var comp = s1.get(SampleContent.COMPONENT.get());
        String srcId = comp != null ? comp.primaryNuclideId() : "";

        double[] spec;
        int col;
        if (kind == 1) {
            var r = ModernSpectrometerSimulator.evaluateCzt(new CztInput(
                    (flags & 1) != 0 ? CztElectrode.FRISCH_GRID_PIXEL : CztElectrode.PLANAR,
                    (flags & 2) != 0, v(2), srcId));
            label(g, fmt("662 keV  ·  %.2f%%", r.fwhmPercent662()), 12, 94, 124, r.spectroscopyPass() ? GREEN : ALERT);
            label(g, Readout.line("tail", Readout.number("%.0f", r.holeTailingRatio() * 100.0), Readout.number("%.0f", r.electronCce() * 100.0)),
                    12, 108, 124, CYAN);
            label(g, Component.translatable("adv.nucleolab.mspec.status." + r.statusCode()),
                    12, 122, 124, r.spectroscopyPass() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.czt_range"), px, 29, pw, 0xffa855f7);
            spec = r.spectrum64();
            col = r.spectroscopyPass() ? 0xffa855f7 : GOLD;
        } else if (kind == 2) {
            var r = ModernSpectrometerSimulator.evaluateLaBr3(new LaBr3Input(
                    (flags & 4) != 0, v(3) / 100.0, (flags & 8) != 0 || srcId.isEmpty(), srcId));
            label(g, fmt("662 keV  %.2f%%  %.0f ns", r.fwhmPercent662(), r.decayTimeNs()),
                    12, 94, 124, r.deliquescedRuined() ? ALERT : GREEN);
            label(g, Component.translatable("ui.nucleolab.labr3_self_bg"), 12, 108, 124, GOLD);
            label(g, Component.translatable("adv.nucleolab.mspec.status." + r.statusCode()),
                    12, 122, 124, r.deliquescedRuined() ? ALERT : CYAN);
            label(g, Component.translatable("ui.nucleolab.labr3_range"), px, 29, pw, CYAN);
            spec = r.spectrum64();
            col = r.deliquescedRuined() ? ALERT : CYAN;
        } else {
            var target = XrfTarget.values()[Math.floorMod(v(4), XrfTarget.values().length)];
            var r = ModernSpectrometerSimulator.evaluateSdd(new SddInput(
                    (flags & 16) != 0, (flags & 32) != 0, target));
            label(g, fmt("%.0f°C  5.9 keV  %.0f eV", r.temperatureC(), r.fwhmEvAt59KeV()),
                    12, 94, 124, r.resolvedCleanly() ? GREEN : ALERT);
            label(g, comp!=null && target==XrfTarget.NONE?Component.translatable("lab.nucleolab.out"):Component.translatable("ui2.nucleolab.xrf_target", target.label), 12, 108, 124, GOLD);
            label(g, Component.translatable("adv.nucleolab.mspec.status." + r.statusCode()),
                    12, 122, 124, r.resolvedCleanly() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.sdd_xrf_range"), px, 29, pw, 0xff22d3ee);
            spec = r.xrfSpectrum64();
            col = r.resolvedCleanly() ? 0xff22d3ee : GOLD;
        }

        double maxH = 10.0;
        for (double val : spec) if (val > maxH) maxH = val;
        for (int i = 0; i < spec.length; i++) {
            int bx = px + 2 + i * (pw - 4) / spec.length;
            int bh = Math.max(0, Math.min(ph - 4, (int) Math.round((spec[i] / maxH) * (ph - 8))));
            if (bh > 0) g.fill(bx, py + ph - 2 - bh, bx + 2, py + ph - 2, col);
        }
    }
}
