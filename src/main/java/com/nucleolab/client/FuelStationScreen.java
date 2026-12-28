package com.nucleolab.client;

import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fuel.GasCentrifugeBlockEntity;
import com.nucleolab.fuel.SpentFuelAssemblyItem;
import com.nucleolab.fuel.VitrificationKilnBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.reactor.CentrifugeCascadeModel;
import com.nucleolab.physics.reactor.DecayHeatModel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class FuelStationScreen extends MachineScreen {
    public FuelStationScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, menu.getType() == FuelContent.CENTRIFUGE_MENU.type.get() ? "14  /  I"
                : menu.getType() == FuelContent.RACK_MENU.type.get() ? "14  /  II" : "14  /  III");
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("fuel.nucleolab." + key, args);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        if (menu.getType() == FuelContent.CENTRIFUGE_MENU.type.get()) centrifuge(g, partial);
        else if (menu.getType() == FuelContent.RACK_MENU.type.get()) rack(g);
        else kiln(g);
    }

    private void centrifuge(GuiGraphics g, float partial) {
        var batch = CentrifugeCascadeModel.BATCH;
        boolean done = !empty(1) || !empty(2);
        boolean running = !done && !empty(0) && v(1) >= GasCentrifugeBlockEntity.COST;
        label(g, tr("feed"), 16, 34, 90, MUTED);
        label(g, fmt("U-235  %.2f%%", 100 * batch.feed().fraction235()), 16, 85, 80, PAPER);
        var rotor = new Plot(g);
        rotor.stroke(47, 65, 82, 65, 1.3, MUTED);
        rotor.ring(100, 65, 18, 1.5, LINE);
        rotor.ring(100, 65, 14, 1.2, CYAN);
        double theta = running ? (minecraft.level.getGameTime() + partial) * .22 : .5;
        for (int n = 0; n < 3; n++) {
            double a = theta + n * 2 * Math.PI / 3;
            rotor.stroke(100, 65, 100 + 10 * Math.cos(a), 65 + 10 * Math.sin(a), 2.5, PAPER);
        }
        for (int sign : new int[]{-1, 1}) {
            int y = 65 + 20 * sign, color = sign == -1 ? GOLD : CYAN;
            rotor.stroke(118, 65, 136, y, 1.3, color);
            rotor.stroke(136, y, 143, y, 1.3, color);
        }
        g.flush();
        stream(g, 34, "pellet", batch.enriched(), GOLD);
        stream(g, 74, "tails", batch.depleted(), CYAN);
        power(g, GasCentrifugeBlockEntity.TICKS, GasCentrifugeBlockEntity.COST, done, !empty(0));
        note(g, tr("balance"), tr("mass_note"));
    }

    private void stream(GuiGraphics g, int y, String key, CentrifugeCascadeModel.Stream stream, int color) {
        label(g, tr(key), 149, y, 54, color);
        label(g, fmt("%.2f%%", 100 * stream.fraction235()), 208, y, 45, PAPER);
        label(g, tr("share", fmt("%.2f%%", 100 * stream.mass())), 149, y + 12, 106, MUTED);
        bar(g, 149, y + 23, 102, stream.mass(), color);
    }

    private void power(GuiGraphics g, int ticks, int cost, boolean done, boolean loaded) {
        boolean running = !done && loaded && v(1) >= cost;
        label(g, fmt("%d FE", v(1)), 15, 108, 57, MUTED);
        bar(g, 77, 110, 82, done ? 1 : v(0) / (double) ticks, GREEN);
        label(g, tr(done ? "collect" : !loaded ? "load" : running ? "active" : "no_power"), 166, 108, 69,
                running || done ? GREEN : GOLD);
        label(g, fmt("%d FE/t", running ? cost : 0), 242, 108, 48, CYAN);
    }

    private void rack(GuiGraphics g) {
        boolean wet = v(0) != 0;
        var stack = menu.getSlot(0).getItem();
        double heat = SpentFuelAssemblyItem.heat(stack);
        boolean cool = SpentFuelAssemblyItem.cooled(stack);
        int color = !wet ? ALERT : cool ? GREEN : CYAN;
        label(g, tr(wet ? "wet" : "dry"), 16, 34, 111, wet ? CYAN : ALERT);
        if (!empty(0)) {
            label(g, tr("heat", SpentFuelAssemblyItem.state(heat), fmt("%.2f%%", 100 * heat)), 131, 34, 155, color);
        }
        for (int i = 0; i <= 4; i++) g.fill(66 + i * 54, 48, 67 + i * 54, 93, LINE);
        for (int y : new int[]{48, 70, 92}) g.fill(66, y, 283, y + 1, LINE);
        var line = new Plot(g);
        double last = 1;
        for (int i = 1; i <= 108; i++) {
            double value = DecayHeatModel.step(1, true, DecayHeatModel.WET_SECONDS * i / 108.0);
            line.stroke(64 + 2 * i, 92 - 44 * last, 66 + 2 * i, 92 - 44 * value, 1.15, GOLD);
            last = value;
        }
        if (!empty(0)) {
            double x = 66 + 216 * DecayHeatModel.wetSeconds(heat) / DecayHeatModel.WET_SECONDS;
            line.stroke(x, 48, x, 92, 1, color);
            line.ring(x, 92 - 44 * heat, 3, 1.5, PAPER);
        }
        g.flush();
        label(g, fmt("γ  %.3f µSv/h", v(1) / 1000.0), 16, 108, 116, color);
        label(g, tr("time", fmt("%.1f", empty(0) ? 0 : Math.max(0, DecayHeatModel.wetSeconds(heat))),
                DecayHeatModel.WET_SECONDS), 143, 108, 146, PAPER);
        note(g, tr("residual"), tr(!wet ? "to_water" : cool ? "to_kiln" : "rack_note"));
    }

    private void kiln(GuiGraphics g) {
        boolean done = !empty(3);
        boolean loaded = !empty(0) && !empty(1) && !empty(2);
        for (int i = 0; i < 3; i++) {
            center(g, tr(switch (i) { case 0 -> "cooled"; case 1 -> "glass"; default -> "borax"; }),
                    31 + 62 * i, 35, 44, empty(i) ? GOLD : PAPER);
            if (i < 2) center(g, Component.literal("+"), 62 + 62 * i, 58, 14, MUTED);
        }
        center(g, tr("sealed"), 268, 35, 48, CYAN);
        g.fill(177, 60, 243, 64, LINE);
        g.fill(177, 60, 177 + (done ? 66 : v(0) * 66 / VitrificationKilnBlockEntity.TICKS), 64, GOLD);
        line(g, 237, 55, 244, 62, GOLD);
        line(g, 237, 69, 244, 62, GOLD);
        label(g, tr(done ? "retains" : "kiln_input"), 16, 86, 271, done ? GREEN : MUTED);
        power(g, VitrificationKilnBlockEntity.TICKS, VitrificationKilnBlockEntity.COST, done, loaded);
        note(g, tr("disposal"), tr("kiln_note"));
    }
}
