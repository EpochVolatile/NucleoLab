package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.medicine.EmergencyDrillSimulator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Control Room Emergency Operating Procedure (EOP) Drill Simulator Console! */
final class EmergencyDrillScreen extends MachineScreen {
    private final LabButton[] actionBtns = new LabButton[4];

    EmergencyDrillScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "EOP", true);
    }

    @Override protected void init() {
        super.init();
        for (int i = 0; i < 4; i++) {
            actionBtns[i] = control(12, 68 + i * 20, 132, 18, Component.empty(), i);
        }
        control(12, 150, 132, 16, Component.translatable("med11.nucleolab.drill.btn_next"), 4);
    }

    @Override protected void updateControls() {
        var sc = EmergencyDrillSimulator.byIndex(v(0));
        for (int i = 0; i < 4; i++) {
            actionBtns[i].setMessage(Component.translatable(sc.actionKey(i)));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int idx = v(0);
        int mask = v(1);
        int res = v(2);
        int lastId = Math.max(1, v(3));
        int passed = Integer.bitCount(mask);
        var sc = EmergencyDrillSimulator.byIndex(idx);

        label(g, Component.translatable("med11.nucleolab.drill.banner",
                sc.id(), EmergencyDrillSimulator.SCENARIOS.size(), passed), 12, 28, 134, passed >= 4 ? GREEN : ALERT);
        paragraph(g, font, Component.translatable(sc.titleKey()), 12, 40, 132, 26, GOLD);

        int px = 152, py = 32, pw = 154, ph = 90;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        paragraph(g, font, Component.translatable(sc.telemetryKey()), px + 4, py + 5, pw - 8, 30, PAPER);
        if (res != 0) {
            label(g, Component.translatable(res == 1 ? "med11.nucleolab.drill.pass" : "med11.nucleolab.drill.fail"),
                    px + 4, py + 38, pw - 8, res == 1 ? GREEN : ALERT);
            paragraph(g, font, Component.translatable("drill.nucleolab.s" + lastId + ".debrief"),
                    px + 4, py + 50, pw - 8, 36, CYAN);
        } else {
            paragraph(g, font, Component.translatable("med11.nucleolab.drill.ready"), px + 4, py + 44, pw - 8, 40, MUTED);
        }
        center(g, Component.translatable("med11.nucleolab.drill.output"), 75, 175, 126, CYAN);
        caption(g, Component.translatable("med11.nucleolab.drill.hint"));
    }
}
