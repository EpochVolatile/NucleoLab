package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.frontier.AdsTransmutationSimulator;
import com.nucleolab.physics.frontier.AdsTransmutationSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Accelerator-Driven Subcritical System (ADS — CiADS / MYRRHA) Minor-Actinide Transmuter Console Screen. */
final class AdsTransmutationScreen extends MachineScreen {
    private LabButton tripBtn, keffBtn, runBtn;

    AdsTransmutationScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "ADS", true);
    }

    @Override protected void init() {
        super.init();
        tripBtn = control(12, 28, 124, 16, Component.empty(), 0);
        keffBtn = control(12, 48, 124, 16, Component.empty(), 1);
        runBtn = control(12, 68, 124, 18, Component.translatable("frontier.nucleolab.ads.btn_run"), 2);
    }

    @Override protected void updateControls() {
        int f = v(2);
        tripBtn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.ads_beam_trip" : "ui2.nucleolab.ads_beam_on"));
        keffBtn.setMessage(fmt("k_eff = %.3f ↻", v(1) / 1000.0));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(2);
        var r = AdsTransmutationSimulator.evaluate(new AdsInput(v(0) / 10.0, v(1) / 1000.0, true, (f & 2) != 0, (f & 1) != 0));
        label(g, Component.literal("Cm244"), 16, 178, 34, 0xffa855f7);
        label(g, fmt("M = 1/(1-k) = %.1f · %.0f MWth", r.multiplicationFactorM(), r.thermalPowerMW()),
                12, 96, 124, r.transmutationQualified() ? GREEN : GOLD);
        label(g, Readout.line("waste", Readout.number("%.0f", r.wasteToxicityHorizonYears())),
                12, 112, 124, r.wasteToxicityHorizonYears() < 500 ? GREEN : ALERT);
        label(g, Component.translatable("frontier.nucleolab.status." + r.statusCode()), 12, 128, 124, r.transmutationQualified() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.ads_title"), px + 4, py + 6, pw - 8, 0xffa855f7);
        label(g, Readout.line("actinides", Readout.number("%.1f", r.actinideTransmutedKgPerYr())), px + 4, py + 28, pw - 8, GREEN);
        label(g, Component.translatable("ui.nucleolab.ads_hlw_compress"), px + 4, py + 48, pw - 8, GOLD);
        caption(g, Component.translatable("frontier.nucleolab.ads.hint"));
    }
}
