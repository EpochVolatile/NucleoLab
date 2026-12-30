package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.quantum.WuParitySimulator;
import com.nucleolab.physics.quantum.WuParitySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1957 Chien-Shiung Wu 10 mK Co-60 Parity Violation Cryostat Console (B ↑ vs B ↓ Reversal!). */
final class WuParityScreen extends MachineScreen {
    WuParityScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "10mK", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("q13.nucleolab.wu.btn_temp"), 0);
        control(80, 122, 64, 16, Component.translatable("q13.nucleolab.wu.btn_flip_b"), 1);
        control(12, 140, 64, 16, Component.translatable("q13.nucleolab.wu.btn_boff"), 2);
        control(80, 140, 64, 16, Component.translatable("q13.nucleolab.wu.btn_measure"), 3);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int tmK = Math.max(5, v(0));
        int pol = v(1);
        int flags = v(2);
        boolean hasCo60 = (flags & 1) != 0;
        boolean mono = (flags & 4) != 0;

        var res = WuParitySimulator.evaluate(new WuInput(hasCo60, tmK / 1000.0, pol, mono));
        String bDir = pol > 0 ? "B ↑ (+z)" : (pol < 0 ? "B ↓ (-z)" : Readout.text("magnetic"));

        label(g, Component.translatable("q13.nucleolab.wu.header",
                tmK < 1000 ? (tmK + " mK") : String.format("%.1f K", tmK / 1000.0), bDir), 12, 28, 134, CYAN);
        label(g, Component.translatable("q13.nucleolab.wu.pol",
                (int) Math.round(res.nuclearPolarizationP() * 100.0),
                String.format("%+.1f", res.measuredAsymmetryPct())), 12, 42, 134, GOLD);
        label(g, Component.translatable("q13.nucleolab.wu.gamma_iso",
                String.format("%.2f", res.gammaSymmetryRatio())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("q13.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.parityViolationProven() ? GREEN : ALERT);

        // Right: Live Co-60 Beta (+z vs -z) Counter Bars vs Isotropic Gamma Thermometer!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("q13.nucleolab.wu.bars_title"), px + 4, py + 3, pw - 8, MUTED);
        int hUp = (int) Math.round(Math.clamp(res.betaCountAlongSpin() / 1700.0, 0.0, 1.0) * 56.0);
        int hDown = (int) Math.round(Math.clamp(res.betaCountOppositeSpin() / 1700.0, 0.0, 1.0) * 56.0);
        int hGam = 34; // Constant isotropic 1.00 reference!
        g.fill(px + 20, py + ph - 12 - hUp, px + 48, py + ph - 12, 0xFF38BDF8);
        g.fill(px + 64, py + ph - 12 - hDown, px + 92, py + ph - 12, 0xFFF43F5E);
        g.fill(px + 108, py + ph - 12 - hGam, px + 136, py + ph - 12, 0xFFFACC15);
        label(g, Component.translatable("q13.nucleolab.wu.bar_labels"), px + 16, py + ph - 10, pw - 20, MUTED);

        if(menu.hall(7)==22)label(g,Component.translatable("lab.nucleolab.wu"),12,178,124,CYAN);
        caption(g, Component.translatable("q13.nucleolab.wu.hint"));
    }
}
