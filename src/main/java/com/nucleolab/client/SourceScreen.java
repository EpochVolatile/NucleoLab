package com.nucleolab.client;

import com.nucleolab.isotope.Isotopes.Stage;
import com.nucleolab.isotope.SourceBench.Status;
import com.nucleolab.isotope.SourceLot;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.apps.SourceModel.Medium;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.isotope.Isotopes.text;

/** The left column stays clear of the inventory even with a small GUI height. */
final class SourceScreen extends MachineScreen {
    private final Stage stage;
    private LabButton hold, resume, zero;

    SourceScreen(MachineMenu menu, Inventory inv, Component title, Stage stage) {
        super(menu, inv, title, switch (stage) {
            case RETURN -> "PTS / 01";
            case ASSAY -> "QC / 02";
            case PRESS -> "CELL / 03";
            case POWER -> "FE / DC";
            case GAUGE -> "I / I₀";
        }, true);
        this.stage = stage;
    }

    @Override protected void init() {
        super.init();
        if (stage.production()) {
            hold = control(15, 187, 56, 21, text("hold"), 0);
            resume = control(77, 187, 57, 21, text("resume"), 1);
        } else if (stage == Stage.GAUGE) zero = control(15, 187, 119, 21, text("zero"), 2);
    }
    @Override protected void updateControls() {
        if (stage.production()) {
            hold.active = v(10) == 0;
            resume.active = !hold.active;
        }
        if (zero != null) zero.active = phase() == Status.ZERO || phase() == Status.READING && v(11) == 0;
    }
    private Status phase() { return Status.values()[v(0)]; }
    private SourceLot lot() {
        if (stage.production() && !empty(menu.portCount() - 1))
            return SourceLot.read(menu.getSlot(menu.portCount() - 1).getItem());
        return SourceLot.read(menu.getSlot(0).getItem());
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var state = phase();
        var kind = v(3) == 0 ? null : Isotope.values()[v(3) - 1];
        boolean ok = state == Status.READING || state == Status.OUTPUT || state == Status.ONLINE || state == Status.RUNNING;
        int color = ok ? GREEN : state == Status.INVALID || state == Status.LOW ? ALERT : GOLD;
        center(g, text("state." + state.name().toLowerCase(Locale.ROOT)), 75, 33, 123, color);
        if (stage.production()) {
            if (stage == Stage.RETURN) center(g, fmt("→"), 75, 61, 18, CYAN);
            else {
                center(g, fmt("+"), 44, 61, 11, MUTED);
                center(g, fmt("→"), 88, 61, 17, CYAN);
            }
            center(g, text("ports." + stage.key), 75, 83, 121, MUTED);
            int done = state == Status.OUTPUT ? stage.duration : v(1);
            label(g, text("work", done * 100 / stage.duration), 16, 107, 118, PAPER);
            bar(g, 16, 121, 118, (double) done / stage.duration, GREEN);
            label(g, fmt("%d / %d FE", v(2), v(12)), 16, 140, 118, CYAN);
            bar(g, 16, 153, 118, (double) v(2) / v(12), CYAN);
            label(g, text("cost", stage.duration * stage.cost), 16, 169, 118, MUTED);
        } else if (stage == Stage.POWER) {
            center(g, text("output", String.format(Locale.ROOT, "%.4f", v(5) / 1e4)), 75, 85, 122, GREEN);
            label(g, text("buffer"), 16, 110, 118, MUTED);
            label(g, fmt("%d / %d FE", v(2), v(12)), 16, 125, 118, CYAN);
            bar(g, 16, 141, 118, v(2) / (double) v(12), CYAN);
            label(g, text("comparator", v(6)), 16, 161, 118, GOLD);
            paragraph(g, font, text("supply"), 16, 182, 117, 31, PAPER);
        } else {
            center(g, text("path"), 75, 86, 121, MUTED);
            String first = Medium.values()[v(11) % 16].name().toLowerCase(Locale.ROOT);
            String second = Medium.values()[v(11) / 16].name().toLowerCase(Locale.ROOT);
            boolean open = state == Status.READING || state == Status.ZERO || state == Status.CLEAR;
            center(g, open ? text("gap", text("medium." + first), text("medium." + second)) : fmt("—"),
                    75, 101, 121, PAPER);
            label(g, open && v(8) != 0 ? fmt("I / I₀   %d / %d", v(7), v(8)) : fmt("I / I₀   —"), 16, 119, 118, CYAN);
            bar(g, 16, 133, 118, v(9) / 1000., GOLD);
            label(g, v(8) == 0 ? fmt("T   —") : fmt("T   %.1f%%", v(9) / 10.), 16, 146, 118, PAPER);
            label(g, text("redstone", v(6)), 16, 164, 118, GOLD);
        }

        var lot = lot();
        label(g, lot == null ? text("record") : text("batch", lot.tag(), lot.isotope().label()), 155, 34, 148, CYAN);
        if (kind == null || stage == Stage.RETURN && state != Status.OUTPUT) {
            paragraph(g, font, text("tip." + stage.key), 155, 52, 146, 78, PAPER);
        } else {
            label(g, text("fraction", kind.label(), String.format(Locale.ROOT, "%.2f", v(4) / 100.)), 155, 51, 148, PAPER);
            bar(g, 155, 64, 147, v(4) / 1e4, CYAN);
            label(g, text("life", kind.physicalHalfLife(), (int) kind.gameSeconds()), 155, 80, 148, MUTED);
            paragraph(g, font, text("family." + kind.family.name().toLowerCase(Locale.ROOT)), 155, 99, 147, 35, GOLD);
        }
        caption(g, text("help." + stage.key));
    }
}
