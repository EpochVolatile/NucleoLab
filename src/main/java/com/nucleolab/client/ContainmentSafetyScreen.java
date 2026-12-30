package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator;
import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Defense-in-Depth Double Containment Safety & 3x3 Core Loading Fq Optimizer Screen. */
final class ContainmentSafetyScreen extends MachineScreen {
    private LabButton modeBtn, opt1Btn, opt2Btn, runBtn;

    ContainmentSafetyScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "SAFE", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 48, 60, 15, Component.empty(), 1);
        opt2Btn = control(76, 48, 60, 15, Component.empty(), 2);
        runBtn = control(12, 68, 124, 18, Component.translatable("ult.nucleolab.safe.btn_run"), 3);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean core = (f & 1) != 0;
        modeBtn.setMessage(Component.translatable(core ? "ui2.nucleolab.mode_core_fq" : "ui2.nucleolab.mode_containment"));
        if (!core) {
            opt1Btn.setMessage(Component.translatable((f & 4) != 0 ? "ui2.nucleolab.par_on" : "ui2.nucleolab.par_off"));
            opt2Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.prhr_on" : "ui2.nucleolab.prhr_off"));
        } else {
            var pat = CoreLoadingPattern.values()[Math.floorMod(v(1), 3)];
            opt1Btn.setMessage(Component.translatable("ui2.nucleolab.pat_idx", pat.ordinal() + 1));
            opt2Btn.setMessage(Component.translatable((f & 32) != 0 ? "ui2.nucleolab.poison_ok" : "ui2.nucleolab.no_poison"));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean core = (f & 1) != 0;
        label(g, Component.literal("KI"), 20, 178, 28, GOLD);
        label(g, Component.literal("Gd157"), 52, 178, 36, CYAN);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!core) {
            var r = ContainmentSafetySimulator.evaluateContainment(new ContainmentInput(
                    (f & 2) != 0, (f & 4) != 0, (f & 8) != 0, (f & 16) != 0, true));
            label(g, fmt("P=%.2f MPa · H₂=%.1f%%", r.containmentPressureMPa(), r.hydrogenVolumePct()),
                    12, 96, 124, r.hydrogenVolumePct() < 4.0 ? GREEN : ALERT);
            label(g, Readout.line("thyroid", Readout.number("%.1f", r.thyroidI131BlockingPct())), 12, 112, 124, CYAN);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.passiveSafeContained() ? GREEN : ALERT);
            label(g, Component.translatable("ui.nucleolab.containment_sbo"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Component.translatable("ui.nucleolab.containment_par_note"), px + 4, py + 28, pw - 8, GREEN);
            label(g, Readout.line("hydrogen", Readout.number("%.1f", r.hydrogenVolumePct())), px + 4, py + 48, pw - 8, r.hydrogenVolumePct() < 4.0 ? GREEN : ALERT);
        } else {
            var pat = CoreLoadingPattern.values()[Math.floorMod(v(1), 3)];
            var r = ContainmentSafetySimulator.evaluateCoreLoading(pat, (f & 32) != 0);
            label(g, Readout.line("peaking", Readout.number("%.2f", r.radialPeakingFq())), 12, 96, 124, r.flattenedSafe() ? GREEN : ALERT);
            label(g, Readout.line("cycle", Readout.number("%.1f", r.cycleLengthMonths())), 12, 112, 124, CYAN);
            label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.flattenedSafe() ? GREEN : ALERT);
            // Draw 3x3 core radial power map!
            label(g, Component.literal(pat.label), px + 4, py + 6, pw - 8, GOLD);
            for (int r0 = 0; r0 < 3; r0++) {
                for (int c0 = 0; c0 < 3; c0++) {
                    boolean center = r0 == 1 && c0 == 1;
                    int col = pat == CoreLoadingPattern.ALL_HIGH_CENTER && center ? 0xffef4444
                            : pat == CoreLoadingPattern.LOW_LEAKAGE_GD_POISON && (f & 32) != 0 ? 0xff10b981 : 0xfff59e0b;
                    g.fill(px + 48 + c0 * 18, py + 24 + r0 * 18, px + 64 + c0 * 18, py + 40 + r0 * 18, col);
                }
            }
        }
        caption(g, Component.translatable("ult.nucleolab.safe.hint"));
    }
}
