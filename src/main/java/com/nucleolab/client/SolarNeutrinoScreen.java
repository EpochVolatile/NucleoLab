package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Super-Kamiokande & SNO Heavy-Water Cherenkov Neutrino Observatory Console (live 12x12 PMT Ring!). */
final class SolarNeutrinoScreen extends MachineScreen {
    SolarNeutrinoScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "ν-RING", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("nobel12.nucleolab.sno.btn_mode"), 0);
        control(80, 122, 64, 16, Component.translatable("nobel12.nucleolab.sno.btn_chan"), 1);
        control(12, 140, 64, 16, Component.translatable("nobel12.nucleolab.sno.btn_zenith"), 2);
        control(80, 140, 64, 16, Component.translatable("nobel12.nucleolab.sno.btn_depth"), 3);
        control(12, 158, 132, 16, Component.translatable("nobel12.nucleolab.sno.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var mode = ObservatoryMode.values()[Math.floorMod(v(0), 2)];
        var ch = RingChannel.values()[Math.floorMod(v(1), 4)];
        int zen = v(2);
        int flags = v(3);
        boolean deep = (flags & 1) != 0;
        boolean water = (flags & 2) != 0;
        boolean d2o = (flags & 4) != 0;
        boolean mono = (flags & 8) != 0;

        var res = SolarNeutrinoSimulator.evaluate(new NeutrinoObsInput(mode, ch, water, d2o, deep, zen, mono));

        label(g, Component.translatable("nobel12.nucleolab.sno.mode_" + mode.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("nobel12.nucleolab.sno.ch_" + ch.id), 12, 40, 134, GOLD);
        label(g, Component.translatable("nobel12.nucleolab.sno.angle",
                String.format("%.1f", res.cherenkovAngleDeg()), zen), 12, 52, 134, PAPER);
        label(g, Component.translatable("nobel12.nucleolab.sno.flux",
                String.format("%.0f", res.survivalProbability() * 100.0),
                String.format("%.0f", res.measuredSolarFluxFraction() * 100.0)), 12, 64, 134, CYAN);
        paragraph(g, font, Component.translatable("nobel12.nucleolab.status." + res.statusKey()),
                12, 78, 134, 42, res.nobelDiscoveryLocked() ? GREEN : ALERT);

        // Right: Live 12x12 Golden PMT Cherenkov Ring Hit Map
        int px = 152, py = 30, pw = 154, ph = 92;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("nobel12.nucleolab.sno.ring_title"), px + 4, py + 3, pw - 8, GOLD);
        int ox = px + 41, oy = py + 15;
        boolean sharp = ch == RingChannel.MUON_SHARP_RING;
        for (int y = 0; y < 12; y++) {
            for (int x = 0; x < 12; x++) {
                double val = res.pmtRing12x12()[y * 12 + x];
                int col = val > 0.72 ? (sharp ? 0xFF34D399 : 0xFF38BDF8)
                        : val > 0.42 ? 0xFF0EA5E9
                        : val > 0.18 ? 0xFF1D4ED8 : 0xFF0F172A;
                g.fill(ox + x * 6, oy + y * 6, ox + x * 6 + 5, oy + y * 6 + 5, col);
            }
        }
        caption(g, Component.translatable("nobel12.nucleolab.sno.hint"));
    }
}
