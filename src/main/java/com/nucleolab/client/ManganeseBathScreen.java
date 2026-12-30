package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Primary Neutron Emission-Rate Screen: 1 m Manganese Sulphate Bath (Mn-55 -> Mn-56). */
final class ManganeseBathScreen extends StandardsScreen {
    private LabButton pumpBtn, corrBtn, radBtn, runBtn;

    ManganeseBathScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "MNB");
    }

    @Override protected void init() {
        super.init();
        pumpBtn = control(12, 28, 124, 16, Component.empty(), 0);
        corrBtn = control(12, 48, 124, 16, Component.empty(), 1);
        radBtn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("met.nucleolab.mnb.btn_run"), 3);
    }

    @Override protected void updateControls() {
        radBtn.active = v(5)==0;
        int f = v(0);
        pumpBtn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.mn_pump_on" : "ui2.nucleolab.mn_pump_off"));
        corrBtn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.mn_corr_on" : "ui2.nucleolab.mn_corr_off"));
        radBtn.setMessage(Component.translatable("ui2.nucleolab.sphere_rad", v(2)));
        runBtn.active = v(5)!=2 && v(5)<5 && (f & 4) != 0 && (f & 8) != 0;
    }

    @Override protected void measurement(GuiGraphics g, float partial) {
        int f = v(0);
        var src = NeutronStandardSource.values()[Math.floorMod(v(1), NeutronStandardSource.values().length)];
        var r = NeutronStandardsSimulator.evaluateManganeseBath(new ManganeseBathInput(
                src, 40.0, v(2), (f & 1) != 0 && (f & 4) != 0, (f & 2) != 0));
        label(g, Component.translatable("ui2.nucleolab.slot_nsrc"), 12, 178, 30, GOLD);
        label(g, Component.literal("MnSO₄"), 42, 178, 30, 0xfff472b6);
        label(g, Component.translatable("ui2.nucleolab.slot_cert"), 74, 178, 28, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_out"), 112, 178, 24, GREEN);
        label(g, Readout.line("emission", Readout.number("%.2e", r.reconstructedEmissionRateS()), Readout.number("%.2f", r.relativeErrorPercent())),
                12, 112, 124, r.primaryQualified() ? GREEN : ALERT);
        label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                12, 128, 124, r.primaryQualified() ? GREEN : GOLD);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui2.nucleolab.mn_balance", src.id.toUpperCase()), px + 4, py + 6, pw - 8, CYAN);
        label(g, fmt("f_Mn = %.1f%% · f_H = %.1f%%", r.mnCaptureFraction() * 100, r.hydrogenCaptureFraction() * 100),
                px + 4, py + 24, pw - 8, 0xfff472b6);
        label(g, Readout.line("fast_loss", Readout.number("%.2f", r.fastLossAndLeakageFraction() * 100)), px + 4, py + 40, pw - 8, GOLD);
        label(g, Readout.line("saturation", Readout.number("%.0f", r.saturatedMn56ActivityBq() / 1000.0)), px + 4, py + 56, pw - 8, GREEN);
        label(g, fmt("U(k=2) = ±%.2f%%", r.expandedUncertaintyPctK2()), px + 4, py + 70, pw - 8, PAPER);
        caption(g, Component.translatable("met.nucleolab.mnb.hint"));
    }
}
