package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.megascience.DeepUndergroundSimulator;
import com.nucleolab.physics.megascience.DeepUndergroundSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Deep Underground CJPL / JUNO 20-kt Neutrino Sphere & PandaX Xe-136 Dark Matter TPC Screen. */
final class DeepUndergroundScreen extends MachineScreen {
    private LabButton modeBtn, rockBtn, optBtn, runBtn;

    DeepUndergroundScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "DEEP", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        rockBtn = control(12, 48, 124, 16, Component.empty(), 1);
        optBtn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("mega.nucleolab.deep.btn_run"), 3);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean px = (f & 1) != 0;
        modeBtn.setMessage(Component.translatable(px ? "ui2.nucleolab.lab_pandax" : "ui2.nucleolab.lab_juno"));
        rockBtn.setMessage(Component.translatable("ui2.nucleolab.rock_overburden", v(1)));
        optBtn.setMessage(px ? Component.translatable((f & 4) != 0 ? "ui2.nucleolab.sig_wimp" : "ui2.nucleolab.sig_ebg")
                : Component.translatable("ui2.nucleolab.pwr_baseline", v(2)));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean pxMode = (f & 1) != 0;
        label(g, Component.literal("LSC/Xe"), 16, 178, 36, CYAN);
        label(g, Component.literal("Gd157"), 54, 178, 36, GOLD);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!pxMode) {
            var r = DeepUndergroundSimulator.evaluateJuno(new JunoInput(v(1), v(2), 3.5, (f & 32) != 0, (f & 8) != 0));
            label(g, fmt("P(νe→νe) = %.3f · %.1f IBD/d", r.survivalProbabilityPee(), r.ibdCoincidenceRatePerDay()),
                    12, 112, 124, r.oscillationMeasured() ? GREEN : GOLD);
            label(g, Component.translatable("mega.nucleolab.status." + r.statusCode()), 12, 128, 124, r.oscillationMeasured() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.juno_osc"), px + 4, py + 6, pw - 8, GOLD);
            label(g, Readout.line("cosmic", Readout.number("%.5f", r.cosmicMuonRateHzM2())), px + 4, py + 24, pw - 8, CYAN);
            label(g, Readout.line("survival", Readout.number("%.1f", r.survivalProbabilityPee() * 100)), px + 4, py + 44, pw - 8, GREEN);
        } else {
            var r = DeepUndergroundSimulator.evaluatePandaX(new PandaXInput(v(1), (f & 16) != 0, (f & 2) != 0, (f & 4) != 0));
            label(g, fmt("log10(S2/S1) = %.2f", r.log10S2OverS1()), 12, 112, 124, r.nuclearRecoilSeparated() ? GREEN : GOLD);
            label(g, Component.translatable("mega.nucleolab.status." + r.statusCode()), 12, 128, 124, r.nuclearRecoilSeparated() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.pandax_tpc"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Readout.line("cosmic", Readout.number("%.5f", r.cosmicMuonRateHzM2())), px + 4, py + 24, pw - 8, PAPER);
            label(g, fmt("S1=%.0f · S2=%.0f ph", r.s1PromptPhotons(), r.s2ElectroluminescencePhotons()), px + 4, py + 44, pw - 8, GOLD);
        }
        caption(g, Component.translatable("mega.nucleolab.deep.hint"));
    }
}
