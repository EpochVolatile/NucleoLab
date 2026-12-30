package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Tachometer & power-output console for the monumental 5x5x15..7x7x21 rotating turbine-generator. */
public final class GiantTurbineScreen extends MachineScreen {
    public GiantTurbineScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "2.0  /  TURBINE");
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("plant.nucleolab." + key, args);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean valid = v(0) == 1;
        int w = v(1), len = v(2), stages = v(3);
        int rpm = v(4);
        double steamK = v(5) / 10.0;
        double effPct = v(6) / 10.0;
        int feTick = v(7);
        int stored = v(8);
        double n16 = v(9) / 10.0;
        int flags = v(10);
        boolean bwr = (flags & 1) != 0;
        boolean tower = (flags & 2) != 0;
        int maxFe = Math.max(1, v(11));

        // Left pane: giant circular RPM tachometer dial
        center(g, tr("turbine.tachometer"), 85, 34, 130, PAPER);
        var plot = new Plot(g);
        plot.ring(85, 114, 48, 2.0, LINE);
        double frac = Math.clamp(rpm / 3600.0, 0.0, 1.0);
        double needleAng = Math.PI * 0.75 + frac * Math.PI * 1.5;
        plot.stroke(85, 114, 85 + Math.cos(needleAng) * 40, 114 + Math.sin(needleAng) * 40, 2.2,
                rpm > 100 ? GREEN : MUTED);
        g.flush();
        center(g, fmt("%d RPM", rpm), 85, 168, 120, rpm > 100 ? CYAN : MUTED);
        center(g, valid ? Readout.line("stages", w, w, len, stages) : tr("turbine.invalid"),
                85, 184, 138, valid ? GOLD : ALERT);
        bar(g, 20, 202, 130, frac, rpm > 3200 ? GOLD : CYAN);

        // Right pane: steam conditions, electrical export, condenser tower bonus & N-16 check
        label(g, tr("turbine.output"), 176, 36, 124, MUTED);
        label(g, fmt("+%d FE/t", feTick), 176, 48, 124, feTick > 0 ? GREEN : MUTED);
        label(g, Readout.line("efficiency", Readout.number("%.1f", steamK), Readout.number("%.1f", effPct)), 176, 66, 124, PAPER);
        label(g, fmt("%d / %d kFE", stored / 1000, maxFe / 1000), 176, 82, 124, CYAN);
        bar(g, 176, 94, 124, (double) stored / maxFe, GREEN);

        label(g, tr(tower ? "turbine.tower_on" : "turbine.tower_off"), 176, 112, 124, tower ? GREEN : GOLD);
        int radColor = n16 > 0.5 ? GOLD : GREEN;
        label(g, tr(bwr ? "turbine.n16_bwr" : "turbine.n16_clean", String.format(java.util.Locale.ROOT, "%.1f", n16)),
                176, 130, 124, radColor);
        paragraph(g, font, tr(bwr ? "turbine.note_bwr" : "turbine.note_clean"), 176, 148, 124, 62, MUTED);
    }
}
