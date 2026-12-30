package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Dual-Route Reactor Pneumatic Rabbit & High-Current Accelerator Target Station Screen. */
final class IsotopeTargetScreen extends MachineScreen {
    private LabButton recBtn, eBtn, iBtn, coolBtn, fireBtn;

    IsotopeTargetScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "TGT", true);
    }

    @Override protected void init() {
        super.init();
        recBtn = control(12, 28, 124, 16, Component.empty(), 0);
        eBtn = control(12, 46, 60, 15, Component.empty(), 1);
        iBtn = control(76, 46, 60, 15, Component.empty(), 2);
        coolBtn = control(12, 64, 124, 15, Component.empty(), 3);
        fireBtn = control(12, 82, 124, 17, Component.translatable("acc.nucleolab.tgt.btn_run"), 4);
    }

    @Override protected void updateControls() {
        var recs = TargetRecipe.values();
        var rec = recs[Math.floorMod(v(0), recs.length)];
        int f = v(3);
        recBtn.setMessage(Component.translatable(rec.route == ProductionRoute.REACTOR_NEUTRON ? "ui2.nucleolab.iso_rec_rx" : "ui2.nucleolab.iso_rec_ac", rec.nuclideId.toUpperCase()));
        eBtn.setMessage(Component.literal(v(1) + " MeV"));
        iBtn.setMessage(Component.literal(v(2) + " µA"));
        coolBtn.setMessage(Component.translatable(((f & 1) != 0 && (f & 2) != 0) ? "ui2.nucleolab.tgt_cool_on" : "ui2.nucleolab.tgt_cool_off"));
        fireBtn.active = (f & 4) != 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var recs = TargetRecipe.values();
        var rec = recs[Math.floorMod(v(0), recs.length)];
        int f = v(3);
        var r = IsotopeProductionSimulator.evaluateIrradiation(new TargetIrradiationInput(
                rec, v(1), v(2), (f & 1) != 0 && (f & 2) != 0, true));
        label(g, Component.translatable("ui2.nucleolab.slot_cap"), 18, 178, 30, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_cool"), 54, 178, 30, 0xff38bdf8);
        label(g, Component.translatable("ui2.nucleolab.slot_hotout"), 102, 178, 38, GOLD);
        label(g, Readout.line("yield", Readout.number("%.0f", r.targetHeatFluxWcm2()), Readout.number("%.0f", r.producedActivityMBq())),
                12, 106, 124, r.windowBurnThroughFault() ? ALERT : GREEN);
        label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()),
                12, 122, 124, r.irradiationSuccess() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.literal(rec.reactionLabel), px + 4, py + 6, pw - 8, CYAN);
        label(g, Readout.line("route", rec.route == ProductionRoute.REACTOR_NEUTRON ? Readout.text("rabbit") : Readout.text("beam")),
                px + 4, py + 24, pw - 8, GOLD);
        label(g, Readout.line("reaction_threshold", Readout.number("%.0f", rec.thresholdMeV)), px + 4, py + 40, pw - 8, PAPER);
        int heatBar = Math.min(pw - 16, (int) Math.round((r.targetHeatFluxWcm2() / 2400.0) * (pw - 16)));
        g.fill(px + 8, py + 60, px + 8 + heatBar, py + 72, r.windowBurnThroughFault() ? ALERT : 0xff38bdf8);
        caption(g, Component.translatable("acc.nucleolab.tgt.hint"));
    }
}
