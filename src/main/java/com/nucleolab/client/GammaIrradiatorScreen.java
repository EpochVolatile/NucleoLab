package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class GammaIrradiatorScreen extends MachineScreen {
    private LabButton door;

    public GammaIrradiatorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "08  /  Co-60");
    }

    private static Component tr(String id) { return Component.translatable("apps.nucleolab." + id); }

    @Override protected void init() {
        super.init();
        door = control(208, 97, 81, 19, tr("close"), 0);
    }

    @Override protected void updateControls() {
        door.setMessage(tr(v(0) != 0 ? "open" : "close"));
        door.active = v(0) != 0 || v(4) != 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean on = v(0) == 1;
        boolean done = !empty(2);
        center(g, Component.literal("Co-60"), 31, 34, 44, MUTED);
        center(g, tr("load"), 89, 34, 54, MUTED);
        center(g, tr("out"), 271, 34, 41, MUTED);
        int color = on ? 0xffd5afff : done ? GREEN : MUTED;
        for (int i = 0; i < 3; i++) {
            int dx = on ? ((int) minecraft.level.getGameTime() / 2 + 7 * i) % 20 : 7 * i;
            g.fill(48 + dx, 58, 51 + dx, 64, on ? color : LINE);
        }
        g.fill(115, 33, 116, 90, LINE);
        label(g, tr("dose"), 125, 34, 113, MUTED);
        label(g, done ? tr("finished") : fmt("%.2f / %.2f kGy", v(1) / 1000.0, v(2) / 1000.0), 125, 48, 112, color);
        bar(g, 125, 62, 112, done ? 1 : v(1) / (double) Math.max(1, v(2)), color);
        label(g, fmt("γ   %.3f kGy/s", v(3) / 1000.0), 125, 75, 112, PAPER);
        label(g, tr(on ? "shielded" : "retracted"), 16, 80, 93, color);
        label(g, tr(done ? "take" : on ? "interlock" : "load_co"), 16, 104, 185, on ? GOLD : PAPER);
        note(g, tr("photon"), tr("food_note"));
    }
}
