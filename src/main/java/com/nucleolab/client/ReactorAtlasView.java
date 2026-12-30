package com.nucleolab.client;

import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.plant.NeutronSpectrum;
import com.nucleolab.physics.plant.ReactorArchetype;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import static com.nucleolab.client.LabNotebookScreen.text;
import static com.nucleolab.client.LabUi.*;

/**
 * Sixth notebook tab: Orthogonal Reactor Engineering Atlas organizing all 11 real-world
 * reactor archetypes by neutron spectrum (Thermal vs Fast) and GIF Generation-IV status.
 */
final class ReactorAtlasView {
    private static final List<ReactorArchetype> THERMAL = ReactorArchetype.CATALOG.stream()
            .filter(a -> a.defaultSpectrum == NeutronSpectrum.THERMAL).toList();
    private static final List<ReactorArchetype> FAST = ReactorArchetype.CATALOG.stream()
            .filter(a -> a.defaultSpectrum == NeutronSpectrum.FAST).toList();

    private int x, y, width, height, leftPane;
    private ReactorArchetype selected = ReactorArchetype.PWR;

    void init(Consumer<AbstractWidget> add, PlayerDiscoveryData data, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
        this.leftPane = Math.min(204, w * 46 / 100);
        int colW = (leftPane - 14) / 2;
        int rowH = NotebookStrip.atlasPitch(h, Math.max(FAST.size(), THERMAL.size()));
        for (int i = 0; i < THERMAL.size(); i++) {
            var arch = THERMAL.get(i);
            add.accept(new CardButton(x + 4, y + 32 + i * rowH, colW, rowH - 2, arch,
                    data.reactorArchetypes().contains(arch.id)));
        }
        for (int i = 0; i < FAST.size(); i++) {
            var arch = FAST.get(i);
            add.accept(new CardButton(x + 10 + colW, y + 32 + i * rowH, colW, rowH - 2, arch,
                    data.reactorArchetypes().contains(arch.id)));
        }
    }

    void step(int delta) {
        int idx = ReactorArchetype.CATALOG.indexOf(selected);
        selected = ReactorArchetype.CATALOG.get(Math.floorMod(idx + delta, ReactorArchetype.CATALOG.size()));
    }

    void draw(GuiGraphics g, Font font, PlayerDiscoveryData data) {
        var found = data.reactorArchetypes();
        long liveFound = ReactorArchetype.CATALOG.stream().filter(a -> found.contains(a.id)).count();
        int split = x + leftPane + 4;
        int dx = split + 8, dw = x + width - dx - 7;
        int colW = (leftPane - 14) / 2;

        g.fill(x, y, x + leftPane, y + height, INK);
        fit(g, font, text("atlas.progress", liveFound, ReactorArchetype.CATALOG.size()), x + 5, y + 5, leftPane - 10, PAPER);
        bar(g, x + 5, y + 16, leftPane - 10, liveFound / (double) ReactorArchetype.CATALOG.size(), GREEN);
        fit(g, font, text("atlas.col_thermal"), x + 5, y + 22, colW, CYAN);
        fit(g, font, text("atlas.col_fast"), x + 11 + colW, y + 22, colW, 0xffc694ff);

        // Legend under the Fast column
        int legY = y + 38 + FAST.size() * NotebookStrip.atlasPitch(height, Math.max(FAST.size(), THERMAL.size()));
        if (legY + 34 < y + height) {
            g.fill(x + 10 + colW, legY, x + 16 + colW, legY + 6, GOLD);
            fit(g, font, text("atlas.legend_gif"), x + 19 + colW, legY - 1, colW - 10, GOLD);
            g.fill(x + 10 + colW, legY + 12, x + 16 + colW, legY + 18, GREEN);
            fit(g, font, text("atlas.legend_live"), x + 19 + colW, legY + 11, colW - 10, GREEN);
            g.fill(x + 10 + colW, legY + 24, x + 16 + colW, legY + 30, CYAN);
            fit(g, font, text("atlas.legend_part2"), x + 19 + colW, legY + 23, colW - 10, CYAN);
        }

        // Right detail panel
        var a = selected;
        boolean recorded = found.contains(a.id);
        int tint = a.defaultSpectrum == NeutronSpectrum.FAST ? 0xffc694ff : CYAN;
        g.fill(split, y, x + width, y + height, INK);
        g.fill(split, y, split + 2, y + height, a.genIV ? GOLD : tint);
        int ty = y + 7;
        fit(g, font, Component.translatable("plant.nucleolab.arch." + a.id), dx, ty, dw - 58, tint);
        var badge = text(recorded ? "atlas.recorded" : a.live ? "atlas.live" : "atlas.part2");
        int bw = Math.min(56, font.width(badge));
        fit(g, font, badge, dx + dw - bw, ty, bw, recorded ? GREEN : a.live ? CYAN : MUTED);
        g.fill(dx, ty + 12, dx + dw, ty + 13, LINE);

        ty += 18;
        var reference = switch (a) {
            case PWR, SMR_INTEGRAL -> text("atlas.site." + a.id);
            default -> Component.literal(a.referenceDesign);
        };
        fit(g, font, text("atlas.ref", reference), dx, ty, dw - (a.genIV ? 54 : 0), PAPER);
        if (a.genIV) {
            var gif = Component.literal("GIF Gen-IV");
            fit(g, font, gif, dx + dw - Math.min(52, font.width(gif)), ty, 52, GOLD);
        }
        ty += 14;
        fit(g, font, text("atlas.axes." + a.id), dx, ty, dw, GOLD);
        ty += 14;
        ty += paragraph(g, font, text("atlas.desc." + a.id), dx, ty, dw, (height - 62) * 58 / 100, PAPER) + 6;
        g.fill(dx, ty - 2, dx + dw, ty - 1, LINE);
        paragraph(g, font, text("atlas.safety." + a.id), dx, ty + 3, dw, y + height - ty - 8, MUTED);
    }

    private final class CardButton extends Button {
        private final ReactorArchetype arch;
        private final boolean recorded;

        CardButton(int x, int y, int w, int h, ReactorArchetype arch, boolean recorded) {
            super(x, y, w, h, text("atlas.short." + arch.id), b -> selected = arch, DEFAULT_NARRATION);
            this.arch = arch;
            this.recorded = recorded;
        }

        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            var font = Minecraft.getInstance().font;
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean active = arch == selected;
            int tint = arch.defaultSpectrum == NeutronSpectrum.FAST ? 0xffc694ff : CYAN;
            int bg = active ? 0xff294258 : isHoveredOrFocused() ? 0xff23415a
                    : recorded ? 0xff163345 : arch.live ? 0xff112536 : 0xff0d1a26;
            g.fill(x, y, getRight(), getBottom(), bg);
            g.renderOutline(x, y, w, h, active || isHoveredOrFocused() ? PAPER : recorded ? GREEN : LINE);
            if (arch.genIV) g.fill(x + 1, y + 1, x + 3, getBottom() - 1, GOLD);
            if (recorded) g.fill(getRight() - 5, y + 3, getRight() - 2, y + 6, GREEN);
            else if (arch.live) g.fill(getRight() - 5, y + 3, getRight() - 2, y + 6, tint);
            int textColor = recorded || active ? PAPER : arch.live ? tint : MUTED;
            fit(g, font, getMessage(), x + 6, y + (h - 8) / 2, w - 13, textColor);
        }
    }
}
