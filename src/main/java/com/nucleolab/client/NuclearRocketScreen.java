package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** NERVA / DRACO Nuclear Thermal Rocket Test Stand Console Screen. */
final class NuclearRocketScreen extends MachineScreen {
    private LabButton gasBtn, tempBtn, nozBtn, fireBtn;

    NuclearRocketScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "NTR", true);
    }

    @Override protected void init() {
        super.init();
        gasBtn = control(12, 28, 124, 16, Component.empty(), 0);
        tempBtn = control(12, 48, 60, 15, Component.empty(), 1);
        nozBtn = control(76, 48, 60, 15, Component.empty(), 2);
        fireBtn = control(12, 68, 124, 18, Component.translatable("frontier.nucleolab.ntr.btn_fire"), 3);
    }

    @Override protected void updateControls() {
        var gas = PropellantGas.values()[Math.floorMod(v(0), 3)];
        int f = v(2);
        gasBtn.setMessage(Component.literal(gas.label + " ↻"));
        tempBtn.setMessage(Component.literal(v(1) + " K"));
        nozBtn.setMessage(Component.translatable((f & 1) != 0 ? "ui2.nucleolab.noz_on" : "ui2.nucleolab.noz_off"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var gas = PropellantGas.values()[Math.floorMod(v(0), 3)];
        int f = v(2);
        var effGas = (gas == PropellantGas.LIQUID_HYDROGEN && (f & 4) == 0) ? PropellantGas.WATER_STEAM : gas;
        var r = SpaceNuclearSimulator.evaluateNtr(new NtrInput(effGas, v(1), 900.0, (f & 2) != 0, (f & 1) != 0));
        label(g, Component.translatable("ui2.nucleolab.slot_carbide"), 14, 178, 38, GOLD);
        label(g, Component.literal("LH₂"), 56, 178, 28, CYAN);
        label(g, Readout.line("thrust", Readout.number("%.0f", r.specificImpulseSec()), Readout.number("%.0f", r.thrustKN())), 12, 96, 124, r.highIspQualified() ? GREEN : GOLD);
        label(g, Readout.line("mars", Readout.number("%.0f", r.marsTransitDays())), 12, 112, 124, CYAN);
        label(g, Component.translatable("frontier.nucleolab.status." + r.statusCode()), 12, 128, 124, r.highIspQualified() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.nerva_isp_formula"), px + 4, py + 6, pw - 8, GOLD);
        int barW = Math.min(pw - 16, (int) Math.round((r.specificImpulseSec() / 950.0) * (pw - 16)));
        g.fill(px + 8, py + 28, px + 8 + Math.max(4, barW), py + 44, r.highIspQualified() ? 0xff22d3ee : 0xfff59e0b);
        label(g, Component.translatable("ui.nucleolab.chem_rocket_ref"), px + 4, py + 52, pw - 8, MUTED);
        label(g, fmt("NTR %s: %.0f s (%.0f d)", effGas.id.toUpperCase(), r.specificImpulseSec(), r.marsTransitDays()),
                px + 4, py + 66, pw - 8, GREEN);
        caption(g, Component.translatable("frontier.nucleolab.ntr.hint"));
    }
}
