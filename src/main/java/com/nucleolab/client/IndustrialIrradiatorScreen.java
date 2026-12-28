package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.applied.GammaSterilizationSimulator;
import com.nucleolab.physics.applied.GammaSterilizationSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Industrial Co-60 Panoramic Gamma Sterilization Plant Console (kGy Mapping & 0 Bq Induced Proof!). */
final class IndustrialIrradiatorScreen extends MachineScreen {
    IndustrialIrradiatorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "kGy", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("app14.nucleolab.gamma.btn_batch"), 0);
        control(80, 122, 64, 16, Component.translatable("app14.nucleolab.gamma.btn_rack"), 1);
        control(12, 140, 64, 16, Component.translatable("app14.nucleolab.gamma.btn_maze"), 2);
        control(80, 140, 64, 16, Component.translatable("app14.nucleolab.gamma.btn_dwell"), 3);
        control(12, 158, 132, 16, Component.translatable("app14.nucleolab.gamma.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var batch = ProductBatch.values()[Math.floorMod(v(0), ProductBatch.values().length)];
        double hrs = v(1) / 10.0;
        int flags = v(2);
        boolean raised = (flags & 1) != 0;
        boolean maze = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;

        var res = GammaSterilizationSimulator.evaluate(new PlantInput(batch, raised, maze, hrs, mono));

        label(g, Component.translatable("app14.nucleolab.gamma.batch_" + batch.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("app14.nucleolab.gamma.dose",
                String.format("%.1f", res.absorbedDoseKGy()), String.format("%.2f", res.doseUniformityRatio())), 12, 42, 134, GOLD);
        label(g, Component.translatable("app14.nucleolab.gamma.zero_bq",
                String.format("%.2f", res.hallEscapeUSvPerH())), 12, 54, 134, GREEN);
        paragraph(g, font, Component.translatable("app14.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.batchCertified() ? GREEN : ALERT);

        // Right: Live Co-60 Concrete Labyrinth Maze + Dose Window Bar!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("app14.nucleolab.gamma.map_title"), px + 4, py + 3, pw - 8, MUTED);
        int maxBar = pw - 16;
        int minX = px + 8 + (int) Math.round(Math.min(1.0, batch.minKGy / 80.0) * maxBar);
        int maxX = px + 8 + (int) Math.round(Math.min(1.0, batch.maxKGy / 80.0) * maxBar);
        int curX = px + 8 + (int) Math.round(Math.min(1.0, res.absorbedDoseKGy() / 80.0) * maxBar);
        g.fill(px + 8, py + 28, px + 8 + maxBar, py + 44, 0xFF1E293B);
        g.fill(minX, py + 28, Math.max(minX + 4, maxX), py + 44, 0xFF15803D);
        g.fill(curX - 2, py + 24, curX + 2, py + 48, res.batchCertified() ? 0xFFFACC15 : 0xFFEF4444);
        // Induced radioactivity bar — ALWAYS 0.0 Bq!
        label(g, Component.translatable("app14.nucleolab.gamma.induced_bar"), px + 8, py + 56, pw - 16, GREEN);
        g.fill(px + 8, py + 68, px + 8 + maxBar, py + 76, 0xFF0F291E);
        g.fill(px + 8, py + 68, px + 10, py + 76, 0xFF22C55E);

        caption(g, Component.translatable("app14.nucleolab.gamma.hint"));
    }
}
