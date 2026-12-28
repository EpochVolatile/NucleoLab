package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator;
import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Tokamak Tungsten Monoblock Divertor Detachment & RMP ELM Control Console. */
final class DivertorPlasmaScreen extends MachineScreen {
    DivertorPlasmaScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "W", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("e19.nucleolab.div.btn_gas"), 0);
        control(80, 114, 64, 15, Component.translatable("e19.nucleolab.div.btn_rmp"), 1);
        control(12, 131, 64, 15, Component.translatable("e19.nucleolab.div.btn_water"), 2);
        control(80, 131, 64, 15, Component.translatable("e19.nucleolab.div.btn_armor"), 3);
        control(12, 148, 132, 16, Component.translatable("e19.nucleolab.div.btn_run"), 4);
    }

    @Override protected Component demonstrationSlot() { return specimen("tile"); }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int gIdx = Math.floorMod(f & 3, ImpurityGas.values().length);
        boolean rmp = (f & 4) != 0;
        boolean water = (f & 8) != 0;
        boolean armor = (f & 16) != 0;
        boolean mono = (f & 32) != 0;

        var gas = ImpurityGas.values()[gIdx];
        var res = DivertorHeatFluxSimulator.evaluate(new DivertorInput(gas, rmp, water, armor, mono));

        label(g, Component.translatable("e19.nucleolab.div.gas." + gas.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("e19.nucleolab.div.flux",
                String.format("%.1f", res.steadyHeatFluxMWm2()),
                String.format("%.1f", res.peakElmFluxMWm2())), 12, 41, 134, GOLD);
        label(g, Component.translatable("e19.nucleolab.div.temp_rad",
                String.format("%.0f", res.surfaceTempC()),
                String.format("%.0f", res.radiatedFractionPct())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("e19.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, (res.detachedSafe() && res.elmSuppressed()) ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("e19.nucleolab.div.plot"), px + 4, py + 3, pw - 8, MUTED);
        // 10 MW/m^2 engineering limit dashed guide line
        int limY = py + ph - 5 - (int) Math.round((10.0 / 25.0) * (ph - 22));
        g.fill(px + 4, limY, px + pw - 4, limY + 1, 0xFFF59E0B);
        double[] profile = res.strikeProfile20();
        for (int i = 0; i < profile.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(profile[i] * (ph - 22)));
            int col = profile[i] > 0.40 ? 0xFFEF4444 : 0xFF38BDF8;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("e19.nucleolab.div.hint"));
    }
}
