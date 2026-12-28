package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.nobel.MossbauerGravitySimulator;
import com.nucleolab.physics.nobel.MossbauerGravitySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Mössbauer 14.41 keV Recoilless Resonance & Pound–Rebka Gravitational Redshift Tower Console! */
final class MossbauerTowerScreen extends MachineScreen {
    MossbauerTowerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "Δf/f", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("nobel12.nucleolab.moss.btn_lattice"), 0);
        control(80, 122, 64, 16, Component.translatable("nobel12.nucleolab.moss.btn_height"), 1);
        control(12, 140, 64, 16, Component.translatable("nobel12.nucleolab.moss.btn_piezo"), 2);
        control(80, 140, 64, 16, Component.translatable("nobel12.nucleolab.moss.btn_zeeman"), 3);
        control(12, 158, 132, 16, Component.translatable("nobel12.nucleolab.moss.btn_measure"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int hM = Math.max(1, v(0));
        double velUm = v(1) / 100.0;
        int flags = v(2);
        boolean solid = (flags & 1) != 0;
        boolean zeeman = (flags & 2) != 0;
        boolean hasCo57 = (flags & 4) != 0;
        boolean mono = (flags & 8) != 0;

        var res = MossbauerGravitySimulator.evaluate(new MossbauerInput(hasCo57, solid, hM, velUm, zeeman, mono));

        label(g, Component.translatable("nobel12.nucleolab.moss.header", hM, String.format("%.2f", velUm)), 12, 28, 134, CYAN);
        label(g, Component.translatable("nobel12.nucleolab.moss.shift",
                String.format("%.2f", res.gravitationalShift1e15()),
                String.format("%.2f", res.requiredVelocityUmPerSec())), 12, 42, 134, GOLD);
        label(g, Component.translatable("nobel12.nucleolab.moss.flm",
                String.format("%.2f", res.lambMossbauerFactor()),
                String.format("%.0f", res.resonanceTransmissionDipPct())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("nobel12.nucleolab.status." + res.statusKey()),
                12, 68, 134, 48, res.gravityRedshiftMeasured() ? GREEN : ALERT);

        // Right: Live 24-channel Mössbauer Velocity Transmission Dip Spectrum
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable(zeeman ? "nobel12.nucleolab.moss.spec_zeeman" : "nobel12.nucleolab.moss.spec_gr"),
                px + 4, py + 4, pw - 8, GOLD);
        int cx = px + 6, cy = py + 18, ch = 58;
        for (int i = 0; i < 24; i++) {
            double tr = res.spectrum24()[i];
            int bx = cx + i * 6;
            int yTop = cy + ch - (int) (tr * (ch - 4));
            g.fill(bx, yTop, bx + 4, cy + ch - 1, zeeman ? 0xFFA855F7 : 0xFF38BDF8);
        }
        caption(g, Component.translatable("nobel12.nucleolab.moss.hint"));
    }
}
