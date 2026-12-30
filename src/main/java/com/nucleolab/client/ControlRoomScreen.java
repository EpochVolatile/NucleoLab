package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Main Control Room Integrated SCADA Console Screen. */
final class ControlRoomScreen extends MachineScreen {
    private LabButton scramBtn, pidBtn, wireBtn, logBtn;

    ControlRoomScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "SCADA");
    }

    @Override protected void init() {
        super.init();
        scramBtn = control(12, 30, 124, 18, Component.translatable("ic.nucleolab.scada.btn_scram"), 0);
        pidBtn = control(12, 52, 60, 16, Component.empty(), 1);
        wireBtn = control(76, 52, 60, 16, Component.translatable("ic.nucleolab.scada.btn_wire"), 2);
        logBtn = control(12, 72, 124, 16, Component.translatable("ic.nucleolab.scada.btn_log"), 3);
    }

    @Override protected void updateControls() {
        int flags = v(7);
        boolean hasPid = (flags & 32) != 0;
        boolean pidOn = (flags & 64) != 0;
        pidBtn.active = hasPid;
        pidBtn.setMessage(Component.translatable(pidOn ? "ui2.nucleolab.pid_on" : "ui2.nucleolab.pid_off"));
        scramBtn.active = v(0) != 0;
        logBtn.active = !empty(0);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int kind = v(0);
        double mw = v(1) / 10.0;
        double kOrQ = v(2) / 1000.0;
        int rpsTrips = v(3);
        int pidTgt = v(4);
        double maxArm = v(5) / 10.0;
        int armCount = v(6);
        int flags = v(7);
        boolean running = (flags & 1) != 0;
        boolean tripped = (flags & 2) != 0;
        boolean hasRps = (flags & 4) != 0;
        boolean rpsScram = (flags & 8) != 0;
        boolean rpsAlarm = (flags & 16) != 0;
        boolean hasPid = (flags & 32) != 0;
        boolean pidOn = (flags & 64) != 0;
        boolean armDmg = (flags & 128) != 0;

        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 30, 178, 36, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 86, 178, 36, GREEN);

        label(g, kind == 0 ? Component.translatable("ic.nucleolab.scada.no_facility")
                : fmt("%s · %.1f MW", kind == 2 ? Readout.text("fusion") : Readout.text("fission"), mw),
                12, 96, 124, tripped ? ALERT : running ? GREEN : GOLD);
        label(g, hasRps ? Readout.line("votes", rpsTrips) : Component.translatable("ui.nucleolab.rps_unlinked"),
                12, 110, 124, rpsScram ? ALERT : rpsAlarm ? GOLD : CYAN);
        label(g, hasPid ? Readout.line("control", pidOn ? Readout.text("on") : Readout.text("off"), pidTgt)
                : Component.translatable("ui.nucleolab.crdm_unlinked"),
                12, 124, 124, pidOn ? GREEN : MUTED);
        label(g, Readout.line("arm", armCount, Readout.number("%.1f", maxArm)),
                12, 138, 124, (armDmg || maxArm >= 25.0) ? ALERT : CYAN);

        // Right SCADA Wall Mimic Display
        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, (tripped || rpsScram) ? ALERT : (rpsAlarm || armDmg) ? GOLD : LINE);
        label(g, Component.translatable("ic.nucleolab.scada.wall_title"), px, 29, pw, CYAN);

        // 4 live subsystem status tiles
        tile(g, px + 6, py + 8, 68, 28, kind == 2 ? Readout.text("plasma") : Readout.text("reactor"),
                tripped ? Readout.text("tripped") : running ? String.format("%.0f MW", mw) : Readout.text("idle"),
                tripped ? ALERT : running ? GREEN : 0xff30485e);
        tile(g, px + 80, py + 8, 68, 28, Readout.text("voting"),
                !hasRps ? Readout.text("none") : rpsScram ? Readout.text("scram") : rpsAlarm ? Readout.text("alarm") : Readout.text("agree"),
                rpsScram ? ALERT : rpsAlarm ? GOLD : hasRps ? GREEN : 0xff30485e);
        tile(g, px + 6, py + 42, 68, 28, kind == 2 ? Readout.text("plasma_q") : "k_eff / PID",
                kind == 2 ? String.format("Q=%.2f", kOrQ) : String.format("k=%.3f", kOrQ),
                pidOn ? GREEN : CYAN);
        tile(g, px + 80, py + 42, 68, 28, Readout.text("area"),
                armDmg ? Readout.text("damaged") : Readout.text("peak_rate", Readout.number("%.0f", maxArm)),
                (armDmg || maxArm >= 25.0) ? ALERT : armCount > 0 ? GREEN : 0xff30485e);
    }

    private void tile(GuiGraphics g, int x, int y, int w, int h, String head, String body, int col) {
        g.fill(x, y, x + w, y + h, 0xff0d1d2d);
        g.renderOutline(x, y, w, h, col);
        center(g, Component.literal(head), x + w / 2, y + 4, w - 4, MUTED);
        center(g, Component.literal(body), x + w / 2, y + 16, w - 4, col);
    }
}
