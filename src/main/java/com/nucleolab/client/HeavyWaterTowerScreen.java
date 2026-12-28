package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Heavy-Water (D2O) Girdler-Sulfide Isotope Separation Tower Console (32 C / 130 C H2S Exchange!). */
final class HeavyWaterTowerScreen extends MachineScreen {
    HeavyWaterTowerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "D2O", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 110, 64, 15, Component.translatable("civ22.nucleolab.d2o.btn_route"), 0);
        control(80, 110, 64, 15, Component.translatable("civ22.nucleolab.d2o.btn_cold"), 1);
        control(12, 127, 64, 15, Component.translatable("civ22.nucleolab.d2o.btn_hot"), 2);
        control(80, 127, 64, 15, Component.translatable("civ22.nucleolab.d2o.btn_h2s"), 3);
        control(12, 144, 64, 15, Component.translatable("civ22.nucleolab.d2o.btn_dist"), 4);
        control(80, 144, 64, 15, Component.translatable("civ22.nucleolab.d2o.btn_run"), 5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int rIdx = Math.floorMod(f & 3, IsotopeRoute.values().length);
        boolean cold = (f & 4) != 0;
        boolean hot = (f & 8) != 0;
        boolean h2s = (f & 16) != 0;
        boolean dist = (f & 32) != 0;
        boolean mono = (f & 64) != 0;

        var route = IsotopeRoute.values()[rIdx];
        var res = HeavyWaterSeparationSimulator.evaluate(new SeparationInput(route, cold, hot, h2s, dist, mono));

        label(g, Component.translatable("civ22.nucleolab.d2o.route." + route.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("civ22.nucleolab.d2o.purity",
                String.format("%.2f", res.productPurityPct()), String.format("%.2f", res.netAlphaRatio())), 12, 41, 134, GOLD);
        label(g, Component.translatable("civ22.nucleolab.d2o.mod",
                String.format("%.0f", res.moderationRatio()), String.format("%.2f", res.energyMwhPerKg())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("civ22.nucleolab.status." + res.statusCode()),
                12, 66, 134, 40, res.reactorGradeD2O() ? GREEN : res.productPurityPct() >= 99 ? GOLD : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("civ22.nucleolab.d2o.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] curve = res.enrichmentCurve20();
        for (int i = 0; i < curve.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(curve[i] * (ph - 22)));
            int col = res.reactorGradeD2O() ? (i >= 8 && i <= 11 ? 0xFFFACC15 : 0xFF38BDF8) : 0xFFEF4444;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("civ22.nucleolab.d2o.hint"));
    }
}
