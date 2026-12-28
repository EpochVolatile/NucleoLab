package com.nucleolab.client;

import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.nuclide.DecayMode;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.nuclide.NuclideSpec;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import static com.nucleolab.client.LabNotebookScreen.text;
import static com.nucleolab.client.LabUi.*;

/** Integer neutron/proton coordinates. Isomers share a cell and remain separately selectable. */
final class NuclideChart {
    private static final List<NuclideSpec> SPEC = NuclideRegistry.core().stream()
            .sorted(Comparator.comparingInt(NuclideSpec::neutronNumber).thenComparingInt(NuclideSpec::atomicNumberZ))
            .toList();
    private static final DecayMode[] LEGEND = {DecayMode.ALPHA, DecayMode.BETA_MINUS, DecayMode.BETA_PLUS,
            DecayMode.STABLE, DecayMode.ISOMERIC_TRANSITION};
    private int selected = SPEC.indexOf(NuclideRegistry.require("k40"));
    private boolean zoom;
    private int x, y, w, h, split;
    private int n0, z0, nRange, zRange;
    private int x0, y0, plotWidth, plotHeight;

    void init(LabNotebookScreen owner, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        split = w / 2;
        x0 = x + 24;
        y0 = y + h - 57;
        plotWidth = split - 35;
        plotHeight = y0 - y - 13;
        nRange = zoom ? 14 : 160;
        zRange = zoom ? 12 : 104;
        n0 = zoom ? Math.max(0, SPEC.get(selected).neutronNumber() - nRange / 2) : 0;
        z0 = zoom ? Math.max(0, SPEC.get(selected).atomicNumberZ() - zRange / 2) : 0;
        int bottom = y + h - 20;
        owner.button(x, bottom, split - 3, 20, text(zoom ? "chart.out" : "chart.in"), () -> zoom = !zoom);
        owner.button(x + split + 4, bottom, 30, 20, Component.literal("<"), () -> step(-1));
        owner.button(x + w - 30, bottom, 30, 20, Component.literal(">"), () -> step(1));
    }

    void step(int delta) { selected = Math.floorMod(selected + delta, SPEC.size()); }

    private int px(int n) { return x0 + Math.round((n - n0) * (float) plotWidth / nRange); }
    private int py(int z) { return y0 - Math.round((z - z0) * (float) plotHeight / zRange); }

    private boolean inside(double mx, double my) {
        return mx >= x && mx < x + split && my >= y && my <= y0 + 6;
    }

    private int nearest(double mx, double my) {
        if (!inside(mx, my)) return -1;
        double best = 49;
        int index = -1;
        for (int i = 0; i < SPEC.size(); i++) {
            var spec = SPEC.get(i);
            if (!visible(spec)) continue;
            double dx = mx - px(spec.neutronNumber()), dy = my - py(spec.atomicNumberZ());
            double d = dx * dx + dy * dy;
            if (d < best) { best = d; index = i; }
        }
        return index;
    }

    boolean select(double mx, double my) {
        int index = nearest(mx, my);
        if (index < 0) return false;
        if (index == selected && index + 1 < SPEC.size() && sameCell(index, index + 1)) index++;
        selected = index;
        return true;
    }

    boolean zoom(double mx, double my, double delta) {
        if (!inside(mx, my) || delta == 0) return false;
        int index = nearest(mx, my);
        if (!zoom && delta > 0 && index >= 0) selected = index;
        zoom = delta > 0;
        return true;
    }

    private static boolean sameCell(int i, int j) {
        var a = SPEC.get(i);
        var b = SPEC.get(j);
        return a.neutronNumber() == b.neutronNumber() && a.atomicNumberZ() == b.atomicNumberZ();
    }

    private boolean visible(NuclideSpec spec) {
        int n = spec.neutronNumber(), z = spec.atomicNumberZ();
        return n >= n0 && n <= n0 + nRange && z >= z0 && z <= z0 + zRange;
    }

    static int color(DecayMode mode) {
        return switch (mode) {
            case ALPHA -> 0xffffd34e;
            case BETA_MINUS -> 0xff368cf4;
            case BETA_PLUS -> 0xffed5454;
            case STABLE -> 0xff000000;
            case ISOMERIC_TRANSITION -> 0xffbf8aff;
            case ELECTRON_CAPTURE -> 0xff31ceb4;
            case SPONTANEOUS_FISSION -> 0xffdb802f;
        };
    }

    private static int mainColor(NuclideSpec spec) { return color(spec.branches().getFirst().mode()); }

    void draw(GuiGraphics g, Font font, PlayerDiscoveryData data, int mx, int my) {
        g.fill(x, y, x + split - 3, y + h - 24, INK);
        g.fill(x + split + 4, y, x + w, y + h - 24, INK);
        for (int n = 0; n <= nRange; n += zoom ? 2 : 20) {
            int u = px(n0 + n);
            g.fill(u, y0 - plotHeight, u + 1, y0, n == 0 ? MUTED : 0xff1f384c);
            if (n == 0 || n == nRange || (!zoom && n % 40 == 0)) {
                String label = Integer.toString(n0 + n);
                g.drawString(font, label, u - font.width(label) / 2, y0 + 5, MUTED, false);
            }
        }
        for (int z = 0; z <= zRange; z += zoom ? 2 : 20) {
            int v = py(z0 + z);
            g.fill(x0, v, x0 + plotWidth + 1, v + 1, z == 0 ? MUTED : 0xff1f384c);
            if (!zoom || z % 4 == 0) {
                String label = Integer.toString(z0 + z);
                g.drawString(font, label, x0 - 4 - font.width(label), v - 4, MUTED, false);
            }
        }
        g.drawString(font, "Z", x + 4, y + 1, CYAN, false);
        g.drawString(font, "N", x0 + plotWidth / 2 - 4, y0 + 5, CYAN, false);
        for (int i = 0; i < SPEC.size(); i++) {
            var spec = SPEC.get(i);
            if (!visible(spec) || i > 0 && sameCell(i - 1, i)) continue;
            int u = px(spec.neutronNumber()), v = py(spec.atomicNumberZ());
            int r = zoom ? Math.clamp(plotWidth / nRange / 2 - 1, 2, 5) : 2;
            g.fill(u - r, v - r, u + r + 1, v + r + 1, mainColor(spec));
            if (i + 1 < SPEC.size() && sameCell(i, i + 1)) {
                g.fill(u, v - r, u + r + 1, v + r + 1, mainColor(SPEC.get(i + 1)));
            }
            if (spec.stable()) g.renderOutline(u - r - 1, v - r - 1, 2 * r + 3, 2 * r + 3, MUTED);
        }
        var current = SPEC.get(selected);
        int u = px(current.neutronNumber()), v = py(current.atomicNumberZ());
        int r = zoom ? 7 : 4;
        g.renderOutline(u - r, v - r, 2 * r + 1, 2 * r + 1, PAPER);
        drawLegend(g, font);
        drawCard(g, font, current, data.discoveredNuclides().contains(current.id()));
        int index = nearest(mx, my);
        if (index >= 0) {
            String label = SPEC.get(index).label();
            if (index + 1 < SPEC.size() && sameCell(index, index + 1)) label += " / " + SPEC.get(index + 1).label();
            g.renderTooltip(font, Component.literal(label), mx, my);
        }
    }

    private void drawLegend(GuiGraphics g, Font font) {
        Component[] tags = {Component.literal("α"), Component.literal("β⁻"), Component.literal("β⁺"),
                text("chart.stable"), text("chart.legend_it")};
        int[] shares = {0, 15, 33, 51, 80, 100};
        for (int i = 0; i < LEGEND.length; i++) {
            int left = x + 4 + (split - 9) * shares[i] / 100;
            int end = x + 4 + (split - 9) * shares[i + 1] / 100;
            g.fill(left, y0 + 20, left + 6, y0 + 26, color(LEGEND[i]));
            if (LEGEND[i] == DecayMode.STABLE) g.renderOutline(left - 1, y0 + 19, 8, 8, MUTED);
            fit(g, font, tags[i], left + 9, y0 + 19, end - left - 10, PAPER);
        }
    }

    private void drawCard(GuiGraphics g, Font font, NuclideSpec spec, boolean identified) {
        int left = x + split + 12;
        int width = w - split - 20;
        g.fill(left, y + 8, left + 4, y + 19, mainColor(spec));
        g.drawString(font, spec.label(), left + 9, y + 10, PAPER, false);
        Component status = text(identified ? "chart.found" : "chart.missing");
        int size = Math.min(width - 58, font.width(status));
        fit(g, font, status, left + width - size, y + 10, size, identified ? GREEN : MUTED);
        fit(g, font, text("chart.numbers", spec.neutronNumber(), spec.atomicNumberZ(), spec.massNumberA()),
                left, y + 26, width, CYAN);
        var branch = spec.branches().getFirst();
        var mode = Component.translatable("decay.nucleolab." + branch.mode().name().toLowerCase(Locale.ROOT));
        fit(g, font, spec.stable() ? mode : text("chart.branch", mode, NuclideRegistry.require(branch.daughterId()).label()),
                left, y + 40, width, GOLD);
        g.fill(left, y + 52, left + width, y + 53, LINE);
        time(g, font, left, y + 58, width, "chart.physical", Component.literal(spec.realHalfLifeDisplay()));
        time(g, font, left, y + 71, width, "chart.game",
                spec.stable() ? text("chart.stable") : text("chart.time", (int) spec.gameHalfLifeSeconds()));
        paragraph(g, font, text("nuclide." + spec.id()), left, y + 87, width, h - 131, PAPER);
        fit(g, font, text("chart.hint"), left, y + h - 38, width, MUTED);
        String number = (selected + 1) + " / " + SPEC.size();
        g.drawString(font, number, x + split + 2 + (w - split - font.width(number)) / 2, y + h - 14, CYAN, false);
    }

    private static void time(GuiGraphics g, Font font, int left, int top, int width, String key, Component value) {
        int size = Math.min(width / 2, font.width(value));
        fit(g, font, text(key), left, top, width - size - 4, MUTED);
        fit(g, font, value, left + width - size, top, size, PAPER);
    }
}
