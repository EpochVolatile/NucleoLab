package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.grand20.DisruptionMitigationSimulator;
import com.nucleolab.physics.grand20.DisruptionMitigationSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 ITER 20 K Shattered-Pellet Disruption & Runaway-Electron Mitigation (SPI) Console. */
final class DisruptionSpiScreen extends MachineScreen {
    DisruptionSpiScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "SPI", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("g20.nucleolab.spi.btn_mode"), 0);
        control(80, 114, 64, 15, Component.translatable("g20.nucleolab.spi.btn_cryo"), 1);
        control(12, 131, 64, 15, Component.translatable("g20.nucleolab.spi.btn_mix"), 2);
        control(80, 131, 64, 15, Component.translatable("g20.nucleolab.spi.btn_trig"), 3);
        control(12, 148, 132, 16, Component.translatable("g20.nucleolab.spi.btn_run"), 4);
    }

    @Override protected Component demonstrationSlot() { return specimen("pellet"); }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int mIdx = Math.floorMod(f & 3, InjectionMethod.values().length);
        boolean cryo = (f & 4) != 0;
        boolean mix = (f & 8) != 0;
        boolean trig = (f & 16) != 0;
        boolean mono = (f & 32) != 0;

        var method = InjectionMethod.values()[mIdx];
        var res = DisruptionMitigationSimulator.evaluate(new DisruptionInput(method, cryo, mix, trig, mono));

        label(g, Component.translatable("g20.nucleolab.spi.mode." + method.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("g20.nucleolab.spi.re_rosen",
                String.format("%.2f", res.runawayCurrentMA()),
                String.format("%.2f", res.rosenbluthRatio())), 12, 41, 134, GOLD);
        label(g, Component.translatable("g20.nucleolab.spi.rad_force",
                String.format("%.0f", res.radiatedFractionPct()),
                String.format("%.0f", res.wallForceMN())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("g20.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.vesselProtected() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("g20.nucleolab.spi.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] quench = res.currentQuench20();
        for (int i = 0; i < quench.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(quench[i] * (ph - 22)));
            int col = res.vesselProtected() ? 0xFF22C55E : (i > 6 ? 0xFFEF4444 : 0xFFF59E0B);
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("g20.nucleolab.spi.hint"));
    }
}
