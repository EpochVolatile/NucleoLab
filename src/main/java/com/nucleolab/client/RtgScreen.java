package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.apps.RtgModel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class RtgScreen extends MachineScreen {
    public RtgScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "09  /  RTG");
    }

    private static Component tr(String id) { return Component.translatable("apps.nucleolab." + id); }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int id = v(0);
        center(g, tr("core"), 31, 35, 41, MUTED);
        center(g, Component.literal(id == 0 ? "—" : id == 1 ? "Pu-238" : "Sr-90"), 31, 81, 43, CYAN);
        g.fill(57, 33, 58, 94, LINE);
        label(g, tr("heat"), 67, 34, 89, GOLD);
        label(g, fmt("%.1f", v(1) / 10.0), 67, 48, 75, PAPER);
        bar(g, 67, 62, 86, v(1) / 2000.0, GOLD);
        center(g, Component.literal("→"), 171, 49, 15, CYAN);
        center(g, fmt("%.1f%%", RtgModel.EFFICIENCY * 100), 171, 61, 30, MUTED);
        label(g, tr("electric"), 190, 34, 95, CYAN);
        label(g, fmt("%.2f FE/t", v(2) / 100.0), 190, 48, 95, PAPER);
        bar(g, 190, 62, 96, v(2) / 1200.0, CYAN);
        label(g, tr("external"), 67, 81, 115, MUTED);
        label(g, fmt("%.3f µSv/h", v(3) / 1000.0), 190, 81, 96, id == 2 ? GOLD : GREEN);
        label(g, fmt("%d / %d FE", v(4), v(5)), 16, 104, 119, PAPER);
        bar(g, 141, 105, 145, v(4) / (double) Math.max(v(5), 1), GREEN);
        note(g, tr("contrast"), tr(id == 0 ? "load_core" : id == 1 ? "pu_note" : "sr_note"));
    }
}
