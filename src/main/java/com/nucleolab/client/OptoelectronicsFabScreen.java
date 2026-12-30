package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Vacuum 10-Stage PMT & SPAD Microcell SiPM Optoelectronics Fabrication Screen. */
final class OptoelectronicsFabScreen extends MachineScreen {
    private LabButton modeBtn, pDown, pUp, opt1Btn, opt2Btn, fabBtn;

    OptoelectronicsFabScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "OPTO");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 30, 124, 16, Component.empty(), 0);
        pDown = control(12, 50, 28, 16, Component.literal("-"), 1);
        pUp = control(44, 50, 28, 16, Component.literal("+"), 2);
        opt1Btn = control(76, 50, 60, 16, Component.empty(), 3);
        opt2Btn = control(12, 70, 60, 16, Component.empty(), 4);
        fabBtn = control(76, 70, 60, 16, Component.translatable("adv.nucleolab.opto.btn_fab"), 5);
    }

    @Override protected void updateControls() {
        int m = v(0);
        modeBtn.setMessage(Component.translatable(m == 0 ? "adv.nucleolab.opto.mode_pmt" : "adv.nucleolab.opto.mode_sipm"));
        if (m == 0) {
            opt1Btn.setMessage(Component.translatable(v(2) != 0 ? "ui2.nucleolab.uhv_on" : "ui2.nucleolab.uhv_off"));
            opt2Btn.setMessage(Component.translatable(v(3) != 0 ? "ui2.nucleolab.leak_err" : "ui2.nucleolab.sealed_ok"));
        } else {
            opt1Btn.setMessage(Component.literal((v(5) - 40) + " °C"));
            opt2Btn.setMessage(Component.literal(v(6) != 0 ? Readout.text("rq") : Readout.text("no_rq")));
        }
        fabBtn.active = !empty(0) && empty(2);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int m = v(0);
        label(g, Component.translatable(m == 0 ? "ui2.nucleolab.slot_dynode" : "ui2.nucleolab.slot_spad"), 11, 178, 30, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_glass"), 44, 178, 30, MUTED);
        label(g, Component.translatable("detector.nucleolab.slot.out"), 98, 178, 36, GREEN);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (m == 0) {
            int stages = Math.max(4, v(1));
            var r = UpstreamProcessSimulator.evaluatePmtFab(stages, v(2) != 0, v(3) != 0);
            label(g, Readout.line("dynodes", stages, Readout.number("%.1e", r.gain())), 12, 94, 124, GOLD);
            label(g, Component.translatable("adv.nucleolab.opto.status." + r.statusCode()),
                    12, 108, 124, r.pass() ? GREEN : ALERT);
            paragraph(g, font, Component.translatable("adv.nucleolab.opto.hint_pmt"), 12, 124, 124, 50, MUTED);

            label(g, Component.translatable("ui.nucleolab.pmt_dynode_title"), px, 29, pw, CYAN);
            for (int i = 0; i < stages; i++) {
                int bx = px + 6 + i * (pw - 12) / 12;
                int bh = r.cathodePoisoned() ? 4 : Math.max(4, (int) Math.round((i + 1.0) / 12.0 * (ph - 12)));
                g.fill(bx, py + ph - 4 - bh, bx + 8, py + ph - 4, r.cathodePoisoned() ? ALERT : CYAN);
            }
            label(g, Component.translatable(r.cathodePoisoned() ? "ui2.nucleolab.cathode_poison" : "ui2.nucleolab.cathode_ok"),
                    px, py + ph + 4, pw, r.pass() ? GREEN : ALERT);
        } else {
            double ov = v(4) / 10.0;
            int tc = v(5) - 40;
            var r = UpstreamProcessSimulator.evaluateSipmFab(ov, tc, v(6) != 0);
            label(g, fmt("ΔV: %.1f V  ·  PDE: %.0f%%", ov, r.pdePercent()), 12, 94, 124, CYAN);
            label(g, Readout.line("dcr", Readout.number("%.0f", r.darkCountRateKhz()), Readout.number("%.0f", r.crosstalkPercent())),
                    12, 108, 124, r.pass() ? GREEN : ALERT);
            paragraph(g, font, Component.translatable("adv.nucleolab.opto.hint_sipm"), 12, 124, 124, 50, MUTED);

            label(g, Component.translatable("ui.nucleolab.sipm_tradeoff"), px, 29, pw, GOLD);
            barRow(g, px + 8, py + 12, pw - 16, "PDE", r.pdePercent() / 55.0, GREEN);
            barRow(g, px + 8, py + 34, pw - 16, "DCR", Math.min(1.0, r.darkCountRateKhz() / 600.0), r.darkCountRateKhz() > 350 ? ALERT : GOLD);
            barRow(g, px + 8, py + 56, pw - 16, Readout.text("xtalk"), Math.min(1.0, r.crosstalkPercent() / 50.0), r.crosstalkPercent() > 26 ? ALERT : CYAN);
        }
    }

    private void barRow(GuiGraphics g, int x, int y, int w, String lbl, double frac, int col) {
        label(g, Component.literal(lbl), x, y, 36, MUTED);
        int bw = w - 40;
        g.fill(x + 38, y + 1, x + 38 + bw, y + 9, 0xff162433);
        g.fill(x + 38, y + 1, x + 38 + Math.max(2, (int) Math.round(frac * bw)), y + 9, col);
    }
}
