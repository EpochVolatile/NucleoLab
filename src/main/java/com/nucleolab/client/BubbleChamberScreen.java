package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.nobel.BubbleChamberSimulator;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Superheated Liquid-Hydrogen Bubble Chamber Console (Spiraling Pair-Production, Λ0 Vee & Gargamelle NC!). */
final class BubbleChamberScreen extends MachineScreen {
    BubbleChamberScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "LH₂", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("nobel12.nucleolab.bubble.btn_event"), 0);
        control(80, 122, 64, 16, Component.translatable("nobel12.nucleolab.bubble.btn_piston"), 1);
        control(12, 140, 64, 16, Component.translatable("nobel12.nucleolab.bubble.btn_bfield"), 2);
        control(80, 140, 64, 16, Component.translatable("nobel12.nucleolab.bubble.btn_temp"), 3);
        control(12, 158, 132, 16, Component.translatable("nobel12.nucleolab.bubble.btn_expand"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean physical=menu.hall(7)==28, review=physical && menu.hall(8)>0;
        var ev = BubbleEventKind.values()[Math.floorMod(review?menu.hall(8)-1:v(0), BubbleEventKind.values().length)];
        int tempK = Math.max(20,review?menu.hall(14):v(1));
        double bT = (review?menu.hall(13):v(2)) / 10.0;
        int flags = v(3);
        boolean expanded = (flags & 1) != 0;
        boolean hasH2 = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;

        var res = BubbleChamberSimulator.evaluate(new ChamberInput(ev, tempK, expanded||review, bT, hasH2||review, mono));

        label(g, Component.translatable("nobel12.nucleolab.bubble.ev_" + ev.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("nobel12.nucleolab.bubble.stats",
                tempK, String.format("%.1f", bT)), 12, 42, 134, PAPER);
        label(g, Component.translatable("nobel12.nucleolab.bubble.radius",
                res.gyroradiusMeters() > 100 ? "∞" : String.format("%.2f", res.gyroradiusMeters()),
                String.format("%.1f", res.bubbleDensityPerCm())), 12, 54, 134, GOLD);
        paragraph(g, font, Component.translatable("nobel12.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.eventIdentified() ? GREEN : ALERT);

        // Right: Live bubble-chamber dark-field photograph canvas
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff050b14);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("nobel12.nucleolab.bubble.photo_title"), px + 4, py + 3, pw - 8, MUTED);
        if (res.eventIdentified() && (!physical||review||menu.hall(0)==2&&menu.hall(11)<=6)) {
            int cx = px + 40, cy = py + 50;
            for (int i = 0; i < 42; i++) {
                double s = i * 0.14;
                if (ev == BubbleEventKind.PAIR_PRODUCTION_EE) {
                    double r = Math.max(4.0, 26.0 - i * 0.48);
                    int x1 = cx + (int) (Math.sin(s) * r) + i;
                    int y1 = cy - (int) ((1.0 - Math.cos(s)) * r * 0.65);
                    int x2 = cx + (int) (Math.sin(s) * r) + i;
                    int y2 = cy + (int) ((1.0 - Math.cos(s)) * r * 0.65);
                    if (x1 < px + pw - 3 && y1 > py + 14 && y1 < py + ph - 3) g.fill(x1, y1, x1 + 2, y1 + 2, 0xFF38BDF8);
                    if (x2 < px + pw - 3 && y2 > py + 14 && y2 < py + ph - 3) g.fill(x2, y2, x2 + 2, y2 + 2, 0xFFF43F5E);
                } else if (ev == BubbleEventKind.LAMBDA_NEUTRAL_VEE) {
                    int x1 = cx + 18 + i * 2;
                    int y1 = cy - (int) (i * 0.65);
                    int y2 = cy + (int) (i * 0.90);
                    if (x1 < px + pw - 3 && y1 > py + 14) g.fill(x1, y1, x1 + 2, y1 + 2, 0xFFFACC15);
                    if (x1 < px + pw - 3 && y2 < py + ph - 3) g.fill(x1, y2, x1 + 2, y2 + 2, 0xFF34D399);
                } else if(ev==BubbleEventKind.CHARGED_CURRENT) {
                    int x=cx+2*i;
                    g.fill(x,cy-i/3,x+2,cy-i/3+2,0xFF2DD4BF);
                    if(i<28)g.fill(x,cy+i, x+2,cy+i+2,0xFFFFAB66);
                } else {
                    int x1 = cx + 22 + i * 2;
                    int y1 = cy + (int) (Math.sin(s * 0.6) * (16.0 - i * 0.25));
                    if (x1 < px + pw - 3 && y1 > py + 14 && y1 < py + ph - 3) g.fill(x1, y1, x1 + 2, y1 + 2, 0xFFA855F7);
                }
            }
        }
        caption(g, Component.translatable("nobel12.nucleolab.bubble.hint"));
    }
}
