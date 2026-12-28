package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Interplanetary MMRTG & Free-Piston Stirling Thermal-Vacuum Bay Console (Voyager 45-Yr Curve!). */
final class SpaceRtgBayScreen extends MachineScreen {
    SpaceRtgBayScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "RTG", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("app14.nucleolab.rtg.btn_iso"), 0);
        control(80, 122, 64, 16, Component.translatable("app14.nucleolab.rtg.btn_conv"), 1);
        control(12, 140, 64, 16, Component.translatable("app14.nucleolab.rtg.btn_vac"), 2);
        control(80, 140, 64, 16, Component.translatable("app14.nucleolab.rtg.btn_yr"), 3);
        control(12, 158, 132, 16, Component.translatable("app14.nucleolab.rtg.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var iso = RtgIsotope.values()[Math.floorMod(v(0), RtgIsotope.values().length)];
        var conv = ConverterType.values()[Math.floorMod(v(1), ConverterType.values().length)];
        int yr = Math.clamp(v(2), 0, 50);
        int flags = v(3);
        boolean vac = (flags & 1) != 0;
        boolean fuel = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;

        var res = RtgThermoelectricSimulator.evaluate(new RtgBayInput(iso, conv, vac, yr, fuel, mono));

        label(g, Component.translatable("app14.nucleolab.rtg.iso_" + iso.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("app14.nucleolab.rtg.stats",
                yr, String.format("%.0f", res.electricWattsAtYear()), (int) Math.round(conv.efficiency * 100.0)), 12, 42, 134, GOLD);
        label(g, Component.translatable("app14.nucleolab.rtg.shield",
                String.format("%.0f", res.thermalWattsAtYear()), String.format("%.0f", res.specificShieldPenaltyKg())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("app14.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.deepSpaceQualified() ? GREEN : ALERT);

        // Right: Live 50-Year Deep-Space Power Decay Curve (Voyager / Perseverance / Stirling)!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("app14.nucleolab.rtg.curve_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] c = res.powerCurve25();
        double maxW = Math.max(150.0, c[0] * 1.05);
        for (int i = 0; i < c.length; i++) {
            int bx = px + 8 + i * 5;
            int bh = (int) Math.round(Math.clamp(c[i] / maxW, 0.0, 1.0) * 58.0);
            boolean activeYr = Math.abs(i * 2 - yr) <= 1;
            int col = activeYr ? 0xFFFACC15 : (conv == ConverterType.FREE_PISTON_STIRLING ? 0xFF34D399 : 0xFF38BDF8);
            if (iso == RtgIsotope.SR90_LIGHTHOUSE) col = 0xFFEF4444;
            g.fill(bx, py + ph - 6 - bh, bx + 4, py + ph - 6, col);
        }
        caption(g, Component.translatable("app14.nucleolab.rtg.hint"));
    }
}
