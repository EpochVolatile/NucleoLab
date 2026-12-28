package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.apps.GeneratorElutionModel;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class MedicalGeneratorScreen extends MachineScreen {
    private LabButton collect;
    private int parent = -1, daughter = -1;
    private final double[] forecast = new double[45];

    public MedicalGeneratorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "07  /  Tc-99m");
    }

    private static Component tr(String id) { return Component.translatable("apps.nucleolab." + id); }

    @Override protected void init() {
        super.init();
        collect = control(221, 97, 68, 19, tr("elute"), 0);
    }

    @Override protected void updateControls() {
        collect.active = empty(1) && v(1) >= GeneratorElutionModel.MINIMUM_BATCH;
        if (parent != v(0) || daughter != v(1)) {
            parent = v(0);
            daughter = v(1);
            var mixture = Map.of("mo99", (double) parent, "tc99m", (double) daughter);
            for (int i = 0; i < forecast.length; i++) {
                forecast[i] = parent + daughter == 0 ? 0
                        : GeneratorElutionModel.grow(mixture, i * 5).getOrDefault("tc99m", 0.0);
            }
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        center(g, Component.literal("Mo-99"), 31, 34, 42, MUTED);
        center(g, fmt("%d", parent), 31, 78, 43, GOLD);
        center(g, Component.literal("Tc-99m"), 271, 34, 44, MUTED);
        center(g, fmt("%d", daughter), 271, 78, 43, CYAN);
        label(g, tr("forecast"), 62, 33, 180, PAPER);
        for (int i = 0; i <= 4; i++) g.fill(63 + i * 44, 47, 64 + i * 44, 86, 0xff213747);
        for (int i = 0; i < 3; i++) g.fill(63, 47 + i * 19, 240, 48 + i * 19, LINE);
        if (parent + daughter > 0) {
            double max = 1;
            for (double n : forecast) max = Math.max(max, n);
            int previous = 85 - (int) Math.round(36 * forecast[0] / max);
            for (int i = 1; i < forecast.length; i++) {
                int y = 85 - (int) Math.round(36 * forecast[i] / max);
                int x = 63 + i * 4;
                g.fill(x - 3, y, x + 1, 85, 0x442696b6);
                LabUi.line(g, x - 4, previous, x, y, CYAN);
                previous = y;
            }
            int now = 85 - (int) Math.round(36 * forecast[0] / max);
            g.fill(62, now - 1, 65, now + 2, GOLD);
        }
        label(g, tr("now"), 62, 88, 35, GOLD);
        label(g, Component.literal("+220 s"), 208, 88, 34, MUTED);
        label(g, tr(!empty(1) ? "take" : empty(0) ? "load_mo" : collect.active ? "ready" : "growing"),
                16, 105, 198, collect.active ? GREEN : GOLD);
        note(g, tr("column"), tr("column_note"));
    }
}
