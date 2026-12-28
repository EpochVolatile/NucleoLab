package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Ultracold Neutron (UCN) Halbach Magnetic Bottle & Lifetime Puzzle Console. */
final class UltracoldNeutronScreen extends MachineScreen {
    UltracoldNeutronScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "UCN", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("p17.nucleolab.ucn.btn_method"), 0);
        control(80, 114, 64, 15, Component.translatable("p17.nucleolab.ucn.btn_energy"), 1);
        control(12, 131, 64, 15, Component.translatable("p17.nucleolab.ucn.btn_halbach"), 2);
        control(80, 131, 64, 15, Component.translatable("p17.nucleolab.ucn.btn_d2"), 3);
        control(12, 148, 132, 16, Component.translatable("p17.nucleolab.ucn.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int flags = v(0);
        boolean beam = (flags & 1) != 0;
        boolean hal = (flags & 2) != 0;
        boolean d2 = (flags & 4) != 0;
        boolean mono = (flags & 8) != 0;
        int eNeV = Math.max(50, v(1));

        var method = beam ? MeasurementMethod.COLD_BEAM_PROTON_TRAP : MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU;
        var res = UltracoldNeutronSimulator.evaluate(new UcnInput(method, eNeV, hal, d2, mono));

        label(g, Component.translatable(beam ? "p17.nucleolab.ucn.mode_beam" : "p17.nucleolab.ucn.mode_bottle"), 12, 28, 134, CYAN);
        label(g, Component.translatable("p17.nucleolab.ucn.vel_h",
                String.format("%.1f", res.neutronVelocityMs()),
                String.format("%.2f", res.maxJumpHeightMeters())), 12, 41, 134, GOLD);
        label(g, Component.translatable("p17.nucleolab.ucn.tau_delta",
                String.format("%.2f", res.measuredTauSeconds()),
                String.format("%.1f", res.bottleBeamDeltaSeconds())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("p17.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.ucnTrappedCleanly() ? GREEN : ALERT);

        // Right: Exponential Survival (Bottle) vs Cumulative Decay Proton (Beam) Curve!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("p17.nucleolab.ucn.plot_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] c = res.decayCurve24();
        var plot = new Plot(g);
        int col = beam ? 0xFFF59E0B : 0xFFA855F7;
        for (int i = 0; i < c.length - 1; i++) {
            int x1 = px + 6 + i * 6;
            int y1 = py + ph - 6 - (int) Math.round(c[i] * (ph - 22));
            int x2 = px + 6 + (i + 1) * 6;
            int y2 = py + ph - 6 - (int) Math.round(c[i + 1] * (ph - 22));
            plot.stroke(x1, y1, x2, y2, 1.8, col);
        }
        caption(g, Component.translatable("p17.nucleolab.ucn.hint"));
    }
}
