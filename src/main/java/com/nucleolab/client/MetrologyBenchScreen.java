package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Precision Detector Metrology QA Console: C-V Full-Depletion Knee V_fd, 4-Point Probe & He Leak Test. */
final class MetrologyBenchScreen extends MachineScreen {
    private LabButton modeBtn, vDown, vUp, leakBtn, exportBtn;

    MetrologyBenchScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "QA");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 30, 124, 16, Component.empty(), 0);
        vDown = control(12, 50, 32, 16, Component.literal("-40V"), 1);
        vUp = control(48, 50, 32, 16, Component.literal("+40V"), 2);
        leakBtn = control(84, 50, 52, 16, Component.empty(), 3);
        exportBtn = control(12, 70, 124, 18, Component.translatable("adv.nucleolab.qa.btn_export"), 5);
    }

    @Override protected void updateControls() {
        int m = Math.floorMod(v(0), 3);
        modeBtn.setMessage(Component.translatable("adv.nucleolab.qa.mode_" + m));
        vDown.active = m == 0;
        vUp.active = m == 0;
        leakBtn.active = m == 2;
        leakBtn.setMessage(Component.translatable(v(2) != 0 ? "ui2.nucleolab.breach" : "ui2.nucleolab.intact"));
        exportBtn.active = v(5) != 0 && (m == 2 || v(4) > 0);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int m = Math.floorMod(v(0), 3);
        int maxV = Math.max(60, v(1));
        boolean breach = v(2) != 0;
        boolean cleanCer = v(3) != 0;
        int rho = v(4);
        boolean hasSample = v(5) != 0;

        label(g, Component.translatable("ui2.nucleolab.slot_dut"), 18, 178, 28, CYAN);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 52, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 98, 178, 30, GREEN);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!hasSample) {
            paragraph(g, font, Component.translatable("adv.nucleolab.qa.insert"), 12, 96, 124, 70, MUTED);
            center(g, Component.translatable("ui.nucleolab.insert_wafer_tube"), px + pw / 2, py + 32, pw - 8, MUTED);
            return;
        }

        if (m != 2 && rho == 0) {
            paragraph(g, font, Component.translatable("bench.nucleolab.resistive"), 12, 96, 124, 70, GOLD);
            return;
        }
        if (m == 0) {
            var cv = UpstreamProcessSimulator.evaluateCvCurve(Math.max(15, rho), 300.0, maxV);
            label(g, fmt("V_fd %.0f V / %d V", cv.fullDepletionVoltageV(), maxV),
                    12, 94, 124, cv.fullyDepletedAtTestV() ? GREEN : ALERT);
            label(g, fmt("C_min: %.1f pF  ·  ρ: %d Ω·cm", cv.minCapacitancePf(), rho), 12, 108, 124, CYAN);
            paragraph(g, font, Component.translatable("adv.nucleolab.qa.hint_cv"), 12, 124, 124, 50, MUTED);

            label(g, Component.translatable("ui.nucleolab.cv_curve_title"), px, 29, pw, CYAN);
            double[] curve = cv.invC2Curve32();
            double peak = Math.max(1e-9, curve[curve.length - 1]);
            for (int i = 0; i < curve.length; i++) {
                int bx = px + 4 + i * (pw - 8) / curve.length;
                int bh = Math.max(2, (int) Math.round((curve[i] / peak) * (ph - 12)));
                int col = (i > 0 && Math.abs(curve[i] - curve[i - 1]) < 1e-9) ? GREEN : GOLD;
                g.fill(bx, py + ph - 4 - bh, bx + 3, py + ph - 4, col);
            }
            label(g, Component.translatable(cv.fullyDepletedAtTestV() ? "ui2.nucleolab.cv_flat" : "ui2.nucleolab.cv_rising"),
                    px, py + ph + 4, pw, cv.fullyDepletedAtTestV() ? GREEN : ALERT);
        } else if (m == 1) {
            boolean ge = v(6) != 0;
            var fp = UpstreamProcessSimulator.evaluateFourPoint(rho, ge);
            int color = ge || fp.highResistivityFz() ? GREEN : GOLD;
            label(g, fmt("ρ = %.0f Ω·cm", fp.measuredResistivityOhmCm()), 12, 94, 124, color);
            label(g, Component.translatable(ge ? "bench.nucleolab.germanium" :
                    fp.highResistivityFz() ? "ui2.nucleolab.grade_fz" : "ui2.nucleolab.grade_cz"), 12, 110, 124, color);
            label(g, Component.translatable("ui.nucleolab.four_point_probe"), px, 29, pw, GOLD);
            center(g, Component.translatable(ge ? "bench.nucleolab.hpge" :
                    fp.highResistivityFz() ? "ui2.nucleolab.fz_pass" : "ui2.nucleolab.cz_low"),
                    px + pw / 2, py + 32, pw - 8, color);
        } else {
            var he = UpstreamProcessSimulator.evaluateHeLeak(!breach, cleanCer);
            label(g, fmt("He %.1e mbar·L/s", he.leakRateMbarLs()), 12, 94, 124, he.uhvPass() ? GREEN : ALERT);
            label(g, Component.translatable(he.uhvPass() ? "ui2.nucleolab.uhv_pass" : "ui2.nucleolab.uhv_fail"),
                    12, 110, 124, he.uhvPass() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.he_leak_log"), px, 29, pw, CYAN);
            double norm = Math.clamp((he.log10LeakRate() + 11.0) / 8.0, 0.05, 1.0);
            int bw = pw - 16;
            g.fill(px + 8, py + 30, px + 8 + bw, py + 44, 0xff162433);
            g.fill(px + 8, py + 30, px + 8 + (int) Math.round(norm * bw), py + 44, he.uhvPass() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.he_leak_scale"), px + 8, py + 50, bw, MUTED);
        }
    }
}
