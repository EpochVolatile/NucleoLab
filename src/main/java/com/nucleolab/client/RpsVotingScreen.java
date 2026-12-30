package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.ChannelState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Safety-Grade 2-out-of-3 Reactor Protection System (RPS) Voting Cabinet Screen. */
final class RpsVotingScreen extends MachineScreen {
    private LabButton trip1Btn, trip2Btn, trip3Btn, fault3Btn, spDown, spUp, resetBtn, scanBtn;

    RpsVotingScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "RPS");
    }

    @Override protected void init() {
        super.init();
        trip1Btn = control(12, 30, 38, 16, Component.literal("Ch1"), 0);
        trip2Btn = control(54, 30, 38, 16, Component.literal("Ch2"), 1);
        trip3Btn = control(96, 30, 38, 16, Component.literal("Ch3"), 2);
        fault3Btn = control(12, 50, 62, 16, Component.translatable("ic.nucleolab.rps.fault3"), 3);
        resetBtn = control(78, 50, 56, 16, Component.translatable("ic.nucleolab.rps.clear"), 6);
        spDown = control(12, 70, 26, 16, Component.literal("-50"), 4);
        spUp = control(42, 70, 26, 16, Component.literal("+50"), 5);
        scanBtn = control(72, 70, 62, 16, Component.translatable("ic.nucleolab.rps.scan"), 7);
    }

    @Override protected void updateControls() {
        int trips = v(6);
        trip1Btn.setMessage(Component.literal((trips & 1) != 0 ? "Ch1!" : "Ch1"));
        trip2Btn.setMessage(Component.literal((trips & 2) != 0 ? "Ch2!" : "Ch2"));
        trip3Btn.setMessage(Component.literal((trips & 4) != 0 ? "Ch3!" : "Ch3"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var vals = ChannelState.values();
        var c1 = vals[Math.floorMod(v(0), vals.length)];
        var c2 = vals[Math.floorMod(v(1), vals.length)];
        var c3 = vals[Math.floorMod(v(2), vals.length)];
        int sp = v(3);
        double mw = v(4) / 10.0;
        int flags = v(5);
        boolean scram = (flags & 1) != 0;
        boolean alarm = (flags & 2) != 0;
        boolean linked = (flags & 4) != 0;
        boolean facScram = (flags & 8) != 0;

        label(g, Component.literal("Ch.A"), 20, 178, 28, CYAN);
        label(g, Component.literal("Ch.B"), 60, 178, 28, CYAN);
        label(g, Component.literal("Ch.C"), 100, 178, 28, CYAN);

        label(g, Readout.line("trip", sp), 12, 94, 124, GOLD);
        label(g, linked ? Readout.line("power", Readout.number("%.1f", mw)) : Component.translatable("ic.nucleolab.rps.unlinked"),
                12, 108, 124, linked ? CYAN : MUTED);
        label(g, Component.translatable(scram ? "ic.nucleolab.rps.state.scram"
                : alarm ? "ic.nucleolab.rps.state.alarm" : "ic.nucleolab.rps.state.normal"),
                12, 124, 124, scram ? ALERT : alarm ? GOLD : GREEN);
        paragraph(g, font, Component.translatable("ic.nucleolab.rps.hint"), 12, 140, 124, 34, MUTED);

        // Right panel: 3-channel voting indicator panel
        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff08121d);
        g.renderOutline(px, py, pw, ph, scram ? ALERT : alarm ? GOLD : LINE);
        label(g, Component.translatable("ic.nucleolab.rps.panel_title"), px, 29, pw, GOLD);

        var states = new ChannelState[]{c1, c2, c3};
        for (int i = 0; i < 3; i++) {
            int bx = px + 8 + i * 48;
            int col = switch (states[i]) {
                case HEALTHY -> GREEN;
                case TRIPPED -> ALERT;
                case FAULTED_BYPASSED -> GOLD;
                case OFFLINE -> 0xff3b4958;
            };
            g.fill(bx, py + 10, bx + 40, py + 38, col);
            g.renderOutline(bx, py + 10, 40, 28, 0xff0d1826);
            center(g, Component.literal("CH " + (i + 1)), bx + 20, py + 15, 38, 0xff09131f);
            center(g, Component.literal(states[i].id.substring(0, Math.min(6, states[i].id.length())).toUpperCase()),
                    bx + 20, py + 26, 38, 0xff09131f);
        }

        // Bottom 2-out-of-3 trip bus bar
        int busCol = scram ? ALERT : alarm ? GOLD : GREEN;
        g.fill(px + 8, py + 48, px + pw - 8, py + 70, busCol);
        center(g, Component.translatable(scram ? "ui2.nucleolab.rps_scram"
                : alarm ? "ui2.nucleolab.rps_alarm" : "ui2.nucleolab.rps_armed"),
                px + pw / 2, py + 55, pw - 20, 0xff08121d);
        label(g, Component.translatable(facScram ? "ui2.nucleolab.plant_latched" : "ui2.nucleolab.plant_ready"),
                px, py + ph + 4, pw, facScram ? ALERT : MUTED);
    }
}
