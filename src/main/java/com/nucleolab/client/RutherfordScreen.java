package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.particle.RutherfordScatteringModel.Foil;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.physics.particle.RutherfordScatteringModel.*;

public final class RutherfordScreen extends MachineScreen {
    private LabButton fire, clear;
    private int incident, hover = -1;
    private long flash;

    public RutherfordScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "12  /  1911");
    }

    private static Component tr(String id) { return Component.translatable("rutherford.nucleolab." + id); }

    @Override protected void init() {
        super.init();
        fire = control(153, 114, 92, 19, tr("fire"), 0);
        clear = control(248, 114, 57, 19, tr("clear"), 1);
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        int offset = mx - leftPos - 12;
        hover = my >= topPos + 160 && my <= topPos + 215 && offset >= 0 && offset < BINS * 7 ? offset / 7 : -1;
        super.render(g, mx, my, partial);
    }

    @Override protected void updateControls() {
        if (incident != v(1)) {
            incident = v(1);
            flash = minecraft.level.getGameTime();
        }
        fire.active = !empty(0);
        clear.active = incident > 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var foil = Foil.values()[Math.clamp(v(0), 0, Foil.values().length - 1)];
        center(g, tr(foil.name().toLowerCase(Locale.ROOT)), 229, 32, 96, GOLD);
        center(g, fmt("α  →  Z = %d", foil.z), 229, 45, 96, PAPER);
        label(g, tr("forward"), 154, 62, 85, CYAN);
        label(g, fmt("%d", v(4)), 244, 62, 59, CYAN);
        label(g, tr("back"), 154, 76, 85, GOLD);
        label(g, fmt("%d", v(2)), 244, 76, 59, GOLD);
        String hint = empty(0) ? "source" : foil == Foil.NONE ? "control" : v(2) > 0 ? "nucleus" : "watch";
        paragraph(g, font, tr(hint), 154, 90, 149, 22, MUTED);
        ring(g, partial);
        histogram(g);
    }

    private void ring(GuiGraphics g, float partial) {
        double elapsed = minecraft.level.getGameTime() + partial - flash;
        double glow = Math.max(0, 1 - elapsed / 35);
        var brush = new Plot(g);
        brush.ring(75, 87, 50, 1.8, LINE);
        brush.ring(75, 87, 45, .75, 0xff284356);
        brush.stroke(14, 87, 136, 87, .55, LINE);
        brush.stroke(75, 37, 75, 137, .55, LINE);
        for (int i = 0; i < 36; i++) {
            double angle = Math.toRadians(10 * i);
            double c = Math.cos(angle), s = Math.sin(angle);
            int bin = Math.min(i, 36 - i);
            int hits = bin < BINS ? v(4 + bin) : 0;
            brush.stroke(75 + 47 * c, 87 - 47 * s, 75 + 52 * c, 87 - 52 * s, .75, MUTED);
            if (hits <= 0 || (i > 18 && hits == 1)) continue;
            int color = bin > 9 ? GOLD : CYAN;
            double size = 1 + Math.min(2, Math.log10(1 + hits) / 2);
            brush.stroke(75 + 49 * c, 87 - 49 * s, 75 + 51 * c, 87 - 51 * s, size + 3 * glow, color);
        }
        if (!empty(0)) brush.stroke(15, 87, 72, 87, 1.45, 0xfff2b94c);
        int shown = hover >= 0 && v(4 + hover) != 0 ? hover * 10 : v(3);
        if (incident > 0) {
            double angle = Math.toRadians(shown);
            double x = 75 + 50 * Math.cos(angle), y = 87 - 50 * Math.sin(angle);
            brush.stroke(75, 87, 125, 87, 1.2, CYAN);
            brush.stroke(75, 87, x, y, 1.2, shown > 90 ? GOLD : PAPER);
            brush.ring(x, y, 3.5 + 4 * glow, .7, PAPER);
            if (glow > 0) {
                double s = (elapsed % 10) / 10;
                brush.stroke(75 + s * (x - 75), 87 + s * (y - 87), 75 + s * (x - 75) + .3,
                        87 + s * (y - 87), 2.8, PAPER);
            }
        }
        g.flush();
        if (!empty(1)) {
            g.fill(71, 83, 79, 91, 0x66ffb63a);
            g.fill(73, 85, 77, 89, GOLD);
        }
        label(g, Component.literal("90°"), 88, 29, 23, MUTED);
        label(g, Component.literal("0°"), 127, 64, 13, CYAN);
        label(g, Component.literal("α"), 13, 75, 10, GOLD);
        if (incident > 0) label(g, fmt("%d°", shown), 13, 30, 37, shown > 90 ? GOLD : PAPER);
    }

    private void histogram(GuiGraphics g) {
        g.fill(13, 143, 137, 144, LINE);
        label(g, hover >= 0 ? fmt("%d°   × %d", 10 * hover, v(4 + hover))
                : fmt("log(1+N)   Σ %d", incident), 14, 149, 121, PAPER);
        double scale = Math.max(1, Math.log1p(v(4)));
        for (int i = 0; i < BINS; i++) {
            int x = 12 + i * 7;
            int hits = v(i + 4);
            int height = (int) Math.ceil(40 * Math.log1p(hits) / scale);
            g.fill(x, 160, x + 6, 201, hover == i ? LINE : 0xff152d40);
            if (hits > 0) g.fill(x, 201 - height, x + 6, 201, i > 9 ? GOLD : CYAN);
        }
        label(g, Component.literal("0°"), 12, 206, 20, CYAN);
        center(g, Component.literal("90°"), 78, 206, 25, MUTED);
        label(g, Component.literal("170°"), 113, 206, 25, GOLD);
    }
}
