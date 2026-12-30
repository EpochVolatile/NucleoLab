package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.ExCoreRange;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Closed-Loop Ex-Core 10-Decade NIS & Auto-CRDM PID Power Controller Screen. */
final class AutoCrdmScreen extends MachineScreen {
    private LabButton toggleBtn, downBtn, upBtn, scanBtn;

    AutoCrdmScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "PID");
    }

    @Override protected void init() {
        super.init();
        toggleBtn = control(12, 30, 124, 18, Component.empty(), 0);
        downBtn = control(12, 52, 42, 16, Component.literal("-20 MW"), 1);
        upBtn = control(58, 52, 42, 16, Component.literal("+20 MW"), 2);
        scanBtn = control(104, 52, 32, 16, Component.translatable("ui2.nucleolab.btn_link"), 3);
    }

    @Override protected void updateControls() {
        boolean autoOn = (v(6) & 1) != 0;
        toggleBtn.setMessage(Component.translatable(autoOn
                ? "ic.nucleolab.pid.btn_on" : "ic.nucleolab.pid.btn_off"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int targetMW = v(0);
        double liveMW = v(1) / 10.0;
        double keff = v(2) / 10000.0;
        int rodPct = v(3);
        double logD = v(4) / 100.0;
        var range = ExCoreRange.values()[Math.floorMod(v(5), ExCoreRange.values().length)];
        int flags = v(6);
        boolean autoOn = (flags & 1) != 0;
        boolean linked = (flags & 2) != 0;
        boolean running = (flags & 4) != 0;
        boolean matched = (flags & 8) != 0;
        boolean hasDet = (flags & 16) != 0;

        label(g, Component.translatable("ic.nucleolab.pid.slot_nis"), 32, 178, 80, CYAN);
        label(g, Readout.line("target", targetMW, Readout.number("%.1f", liveMW)), 12, 76, 124, GOLD);
        label(g, Readout.line("keff", Readout.number("%.4f", keff), rodPct), 12, 90, 124, CYAN);
        label(g, Component.translatable(!linked ? "ic.nucleolab.pid.unlinked"
                : !hasDet ? "ic.nucleolab.pid.need_det"
                : autoOn && running ? "ic.nucleolab.pid.tracking" : "ic.nucleolab.pid.standby"),
                12, 106, 124, (linked && hasDet && autoOn && running) ? GREEN : GOLD);
        paragraph(g, font, Component.translatable("ic.nucleolab.pid.hint"), 12, 122, 124, 50, MUTED);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff08121d);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.nis_10_decade"), px, 29, pw, CYAN);

        int bw = pw - 16;
        int x0 = px + 8;
        g.fill(x0, py + 18, x0 + (int) (bw * 0.38), py + 32, 0xff1c526e);
        g.fill(x0 + (int) (bw * 0.38), py + 18, x0 + (int) (bw * 0.72), py + 32, 0xff6e551c);
        g.fill(x0 + (int) (bw * 0.72), py + 18, x0 + bw, py + 32, 0xff1e6b48);
        int fillW = Math.max(2, Math.min(bw, (int) Math.round((logD / 10.5) * bw)));
        g.fill(x0, py + 21, x0 + fillW, py + 29, matched ? GREEN : GOLD);
        label(g, Component.translatable("ui.nucleolab.nis_scale"), x0, py + 36, bw, MUTED);

        label(g, Component.translatable("ui2.nucleolab.crdm_active", range.instrumentLabel), x0, py + 50, bw, matched ? GREEN : GOLD);
        label(g, Readout.line("guard", Readout.number("%.2f", logD)), x0, py + 64, bw, CYAN);
    }
}
