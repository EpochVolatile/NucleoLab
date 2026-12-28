package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.grand20.DoubleBetaDecaySimulator;
import com.nucleolab.physics.grand20.DoubleBetaDecaySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 LEGEND-1000 / CDEX-1T 0vbb Neutrinoless Double-Beta Ge-76 LAr Cryostat Console. */
final class DoubleBetaScreen extends MachineScreen {
    DoubleBetaScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "0νββ", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("g20.nucleolab.bb.btn_ge76"), 0);
        control(80, 114, 64, 15, Component.translatable("g20.nucleolab.bb.btn_deep"), 1);
        control(12, 131, 64, 15, Component.translatable("g20.nucleolab.bb.btn_lar"), 2);
        control(80, 131, 64, 15, Component.translatable("g20.nucleolab.bb.btn_psd"), 3);
        control(12, 148, 132, 16, Component.translatable("g20.nucleolab.bb.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean ge76 = (f & 1) != 0;
        boolean deep = (f & 2) != 0;
        boolean lar = (f & 4) != 0;
        boolean psd = (f & 8) != 0;
        boolean mono = (f & 16) != 0;

        var res = DoubleBetaDecaySimulator.evaluate(new DoubleBetaInput(ge76, deep, lar, psd, mono));

        label(g, Component.translatable(ge76 ? "g20.nucleolab.bb.ge_enr" : "g20.nucleolab.bb.ge_nat"), 12, 28, 134, CYAN);
        label(g, Component.translatable("g20.nucleolab.bb.limit",
                String.format("%.1f", res.halfLifeLimitLog10Yr()),
                String.format("%.1f", res.effectiveMajoranaMassMeV())), 12, 41, 134, GOLD);
        label(g, Component.translatable("g20.nucleolab.bb.bg",
                String.format("%.1e", res.backgroundIndexCtsKeVKgYr())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("g20.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.sensitivityWorldClass() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("g20.nucleolab.bb.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] spec = res.spectrum20();
        for (int i = 0; i < spec.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(spec[i] * (ph - 22)));
            int col = i == 16 ? (res.sensitivityWorldClass() ? 0xFFFACC15 : 0xFFEF4444) : 0xFF38BDF8;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("g20.nucleolab.bb.hint"));
    }
}
