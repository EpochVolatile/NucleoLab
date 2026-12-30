package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Live Area Radiation Monitor (ARM) & Harsh-Field Detector Endurance Screen. */
final class ArmMonitorScreen extends MachineScreen {
    // Empty sockets have no damage bit. Do not report that as a successful endurance test.
    enum Probe {
        EMPTY("arm_empty", MUTED), OK("arm_hard_ok", GREEN), DAMAGED("arm_si_dmg", ALERT);
        final String key;
        final int color;
        Probe(String status, int color) {
            this.key = "ui2.nucleolab." + status;
            this.color = color;
        }
        static Probe from(int flags) {
            if ((flags & 4) == 0) return EMPTY;
            return (flags & 1) == 0 ? DAMAGED : OK;
        }
    }

    private LabButton downBtn, upBtn, harshBtn;

    ArmMonitorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "ARM");
    }

    @Override protected void init() {
        super.init();
        downBtn = control(12, 30, 58, 16, Component.literal("-5 µSv/h"), 0);
        upBtn = control(74, 30, 62, 16, Component.literal("+5 µSv/h"), 1);
        harshBtn = control(12, 50, 124, 16, Component.empty(), 2);
    }

    @Override protected void updateControls() {
        boolean harsh = (v(5) & 2) != 0;
        harshBtn.setMessage(Component.translatable(harsh
                ? "ic.nucleolab.arm.mode_harsh" : "ic.nucleolab.arm.mode_live"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int thr = Math.max(1, v(0));
        double total = v(1) / 10.0;
        double gamma = v(2) / 10.0;
        double neutron = v(3) / 10.0;
        int redstone = v(4);
        int flags = v(5);
        Probe probe = Probe.from(flags);

        label(g, Component.translatable("ic.nucleolab.arm.slot_probe"), 32, 178, 84, GOLD);
        label(g, Readout.line("threshold", thr), 12, 74, 124, GOLD);
        label(g, Readout.line("redstone", redstone), 12, 88, 124, redstone >= 15 ? ALERT : CYAN);
        label(g, Component.translatable(switch (probe) {
            case EMPTY -> "ic.nucleolab.arm.no_probe";
            case OK -> "ic.nucleolab.arm.probe_ok";
            case DAMAGED -> "ic.nucleolab.arm.probe_damaged";
        }), 12, 104, 124, probe.color);
        paragraph(g, font, Component.translatable("ic.nucleolab.arm.hint"), 12, 120, 124, 54, MUTED);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff08121d);
        g.renderOutline(px, py, pw, ph, probe == Probe.DAMAGED || redstone >= 15 ? ALERT : redstone > 0 ? GOLD : LINE);
        label(g, Component.translatable("ui.nucleolab.arm_live_field"), px, 29, pw, CYAN);

        label(g, Readout.line("rate", Readout.number("%.1f", total)), px + 8, py + 10, pw - 16, redstone >= 15 ? ALERT : GREEN);
        label(g, Readout.line("rates", Readout.number("%.1f", gamma), Readout.number("%.1f", neutron)), px + 8, py + 24, pw - 16, CYAN);

        int bw = pw - 16;
        int fill = Math.min(bw, (int) Math.round((total / Math.max(1.0, thr)) * bw));
        g.fill(px + 8, py + 40, px + 8 + bw, py + 52, 0xff162433);
        g.fill(px + 8, py + 40, px + 8 + fill, py + 52, redstone >= 15 ? ALERT : redstone > 0 ? GOLD : GREEN);
        label(g, Component.translatable(probe.key), px + 8, py + 60, pw - 16, probe.color);
    }
}
