package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Kilopower Lunar Fission Micro-Reactor Screen (Vacuum Stefan-Boltzmann T^4 Umbrella Radiators). */
final class KilopowerScreen extends MachineScreen {
    private LabButton umbBtn, strBtn, runBtn;

    KilopowerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "MOON", true);
    }

    @Override protected void init() {
        super.init();
        umbBtn = control(12, 28, 124, 16, Component.empty(), 0);
        strBtn = control(12, 48, 124, 16, Component.empty(), 1);
        runBtn = control(12, 68, 124, 18, Component.translatable("frontier.nucleolab.kp.btn_run"), 2);
    }

    @Override protected void updateControls() {
        int f = v(0);
        umbBtn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.rad_deployed" : "ui2.nucleolab.rad_folded"));
        strBtn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.stirling_on" : "ui2.nucleolab.stirling_off"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        var r = SpaceNuclearSimulator.evaluateKilopower(new KilopowerInput(80.0, 18.0, v(1), (f & 1) != 0, (f & 2) != 0));
        label(g, fmt("P_rad: %.1f kW · P_el: %.1f kWe", r.radiatedWasteHeatKw(), r.electricOutputKw()),
                12, 96, 124, r.lunarNightSustained() ? GREEN : ALERT);
        label(g, Readout.line("radiator", v(1)), 12, 112, 124, GOLD);
        label(g, Component.translatable("frontier.nucleolab.status." + r.statusCode()), 12, 128, 124, r.lunarNightSustained() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.kilopower_t4"), px + 4, py + 6, pw - 8, GOLD);
        label(g, Readout.line("rejected", Readout.number("%.1f", r.radiatedWasteHeatKw())), px + 4, py + 28, pw - 8, CYAN);
        label(g, Readout.line("lunar", Readout.number("%.1f", r.electricOutputKw())), px + 4, py + 48, pw - 8, r.lunarNightSustained() ? GREEN : ALERT);
        caption(g, Component.translatable("frontier.nucleolab.kp.hint"));
    }
}
