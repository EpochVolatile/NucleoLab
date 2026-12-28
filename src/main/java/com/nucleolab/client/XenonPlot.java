package com.nucleolab.client;

import com.nucleolab.physics.reactor.XenonPoisonModel;
import com.nucleolab.physics.reactor.XenonPoisonModel.Lesson;
import java.util.ArrayDeque;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import static com.nucleolab.client.LabUi.*;

/** Only the locally observed portion of the last two minutes is drawn. Both populations share one scale. */
final class XenonPlot {
    private record Reading(long tick, XenonPoisonModel.State state) {}
    private final ArrayDeque<Reading> samples = new ArrayDeque<>();

    void clear() { samples.clear(); }

    void draw(GuiGraphics g, Font font, long tick, Lesson lesson) {
        var last = samples.peekLast();
        if (last == null || tick < last.tick || tick >= last.tick + 10 || lesson.state().equals(XenonPoisonModel.State.EMPTY)
                && !last.state.equals(lesson.state())) {
            if (last != null && (tick < last.tick || lesson.state().equals(XenonPoisonModel.State.EMPTY))) clear();
            samples.addLast(new Reading(tick, lesson.state()));
        }
        long end = samples.getLast().tick;
        while (samples.getFirst().tick < end - 2400) samples.removeFirst();
        fit(g, font, Component.literal("I / Xe    120 s"), 11, 27, 90, MUTED);
        double scale = .01;
        for (var item : samples) scale = Math.max(scale, Math.max(item.state.iodine(), item.state.xenon()));
        for (int x = 14; x <= 98; x += 21) g.fill(x, 42, x + 1, 108, 0xff1b3142);
        for (int y = 43; y <= 107; y += 16) g.fill(14, y, 99, y + 1, 0xff1b3142);
        double px = 0, pi = 0, pxe = 0;
        var plot = new Plot(g);
        for (var item : samples) {
            double x = 98 - (end - item.tick) * 84.0 / 2400;
            double i = 106 - item.state.iodine() * 61 / scale;
            double xe = 106 - item.state.xenon() * 61 / scale;
            if (px != 0) {
                plot.stroke(px, pi, x, i, 1.15, GOLD);
                plot.stroke(px, pxe, x, xe, 1.15, CYAN);
            }
            px = x;
            pi = i;
            pxe = xe;
        }
        g.flush();
        g.fill(97, (int) pi - 1, 100, (int) pi + 2, GOLD);
        g.fill(97, (int) pxe - 1, 100, (int) pxe + 2, CYAN);
        double fraction = lesson.exposure() / Lesson.FULL_EXPOSURE;
        fit(g, font, Component.translatable("pool.nucleolab.exposure", (int) (100 * fraction) + "%"),
                14, 112, 85, lesson.spent() ? GREEN : MUTED);
        bar(g, 14, 124, 85, fraction, GREEN);
    }
}
