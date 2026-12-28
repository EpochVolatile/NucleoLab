package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.cosmos.SolarCoreFusionSimulator;
import com.nucleolab.physics.cosmos.SolarCoreFusionSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Borexino Solar Core pp-Chain & CNO Catalytic Fusion Observatory Console. */
final class SolarCoreScreen extends MachineScreen {
    SolarCoreScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "☉", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("c18.nucleolab.solar.btn_temp"), 0);
        control(80, 122, 64, 16, Component.translatable("c18.nucleolab.solar.btn_pure"), 1);
        control(12, 140, 64, 16, Component.translatable("c18.nucleolab.solar.btn_cno"), 2);
        control(80, 140, 64, 16, Component.translatable("c18.nucleolab.solar.btn_run"), 3);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean pure = (f & 1) != 0;
        boolean cno = (f & 2) != 0;
        boolean mono = (f & 4) != 0;
        int tempMK = Math.max(8, v(1));

        var res = SolarCoreFusionSimulator.evaluate(new SolarInput(tempMK, pure, cno, mono));

        label(g, Component.translatable("c18.nucleolab.solar.t_gamow",
                tempMK, String.format("%.1f", res.gamowPeakKeV())), 12, 28, 134, CYAN);
        label(g, Component.translatable("c18.nucleolab.solar.pp_cno",
                String.format("%.1f", res.ppPowerFractionPct()),
                String.format("%.1f", res.cnoPowerFractionPct())), 12, 42, 134, GOLD);
        label(g, Component.translatable("c18.nucleolab.solar.be7",
                String.format("%.2f", res.be7NeutrinoFluxScale())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("c18.nucleolab.status." + res.statusCode()),
                12, 70, 134, 46, (res.ppChainVerified() || res.cnoCycleVerified()) ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("c18.nucleolab.solar.plot_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] spec = res.gamowAndFlux24();
        for (int i = 0; i < spec.length; i++) {
            int bx = px + 6 + i * 6;
            int bh = Math.max(2, (int) Math.round(spec[i] * (ph - 22)));
            int col = i < 8 ? 0xFFFACC15 : (i < 15 ? 0xFF34D399 : 0xFF38BDF8);
            g.fill(bx, py + ph - 5 - bh, bx + 4, py + ph - 5, col);
        }
        caption(g, Component.translatable("c18.nucleolab.solar.hint"));
    }
}
