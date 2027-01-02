package com.nucleolab.client;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

final class LabUi {
    static final int PAPER = 0xffe7f3f7;
    static final int MUTED = 0xffa4bbc9;
    static final int CYAN = 0xff6ee7fc;
    static final int GOLD = 0xffffc969;
    static final int ALERT = 0xffff736b;
    static final int GREEN = 0xff84dbb1;
    static final int INK = 0xff0b1927;
    static final int LINE = 0xff365268;
    static final int PANEL = 0xff142a3b;

    private LabUi() {}

    static void line(GuiGraphics g, double ax, double ay, double bx, double by, int color) {
        stroke(g, ax, ay, bx, by, 1, color);
    }

    static void stroke(GuiGraphics g, double ax, double ay, double bx, double by, double thickness, int color) {
        double dx = bx - ax, dy = by - ay;
        g.pose().pushPose();
        g.pose().translate(ax + 0.5, ay + 0.5, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(dy, dx)));
        g.pose().translate(-thickness / 2, -thickness / 2, 0);
        g.pose().scale((float) (Math.hypot(dx, dy) + thickness), (float) thickness, 1);
        g.fill(0, 0, 1, 1, color);
        g.pose().popPose();
    }

    static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xff070e16);
        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y + h - 1, x + w, y + h, 0xff628698);
        g.fill(x + w - 1, y + 2, x + w, y + h, 0xff628698);
        g.renderOutline(x, y, w, h, LINE);
        g.fill(x, y, x + w, y + 2, CYAN);
        g.fill(x + 1, y + 2, x + w - 1, y + 21, INK);
    }

    static void bar(GuiGraphics g, int x, int y, int width, double fraction, int color) {
        g.fill(x, y, x + width, y + 5, 0xff07141e);
        int filled = (int) Math.round(Math.clamp(fraction, 0, 1) * width);
        if (filled > 0) g.fill(x, y, x + filled, y + 5, color);
    }

    static int paragraph(GuiGraphics g, Font font, Component text, int x, int y, int width, int height, int color) {
        float scale = 1;
        var lines = wrap(font, text, width);
        while (lines.size() * 11 * scale > height && scale > 0.55f) {
            scale -= 0.025f;
            lines = wrap(font, text, (int) (width / scale));
        }
        g.pose().pushPose();
        g.pose().translate(Math.round(x), Math.round(y), 0);
        scale = Math.min(scale, (float) height / Math.max(1, lines.size() * 11));
        g.pose().scale(scale, scale, 1);
        int row = 0;
        for (var line : lines) {
            g.drawString(font, line, 0, row, color, false);
            row += 11;
        }
        g.pose().popPose();
        return (int) Math.ceil(row * scale);
    }

    // Mixed Chinese prose and Latin symbols should wrap between ideographs, not only at spaces.
    private static List<FormattedCharSequence> wrap(Font font, Component text, int width) {
        String plain = text.getString();
        if (plain.codePoints().noneMatch(Character::isIdeographic)) return font.split(text, width);
        var breaks = BreakIterator.getLineInstance(Locale.SIMPLIFIED_CHINESE);
        breaks.setText(plain);
        var lines = new ArrayList<FormattedCharSequence>();
        int start = 0;
        while (start < plain.length()) {
            int end = start + Math.max(1, font.plainSubstrByWidth(plain.substring(start), width).length());
            if (end < plain.length()) {
                int bound = breaks.preceding(end + 1);
                if (bound > start) end = bound;
            }
            lines.add(Component.literal(plain.substring(start, end).strip()).getVisualOrderText());
            start = end;
        }
        return lines;
    }

    static void fit(GuiGraphics g, Font font, Component text, int x, int y, int width, int color) {
        int safeWidth = Math.max(1, width);
        float scale = Math.min(1f, (float) safeWidth / Math.max(1, font.width(text)));
        g.pose().pushPose();
        g.pose().translate(x, y + Math.round((1 - scale) * 4), 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }
}
