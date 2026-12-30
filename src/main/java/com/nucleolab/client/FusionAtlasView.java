package com.nucleolab.client;

import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.fusionlab.ConfinementCategory;
import com.nucleolab.physics.fusionlab.FusionArchetype;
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
 * Seventh notebook tab: Fusion Experimental Facilities Atlas cataloging all 10 real-world
 * fusion routes (7 MCF, 2 ICF, 1 CRAFT Engineering Platform) with domestic & international
 * reference facilities and an explicit reminder that these are scientific/engineering devices,
 * not commercial utility power stations.
 */
final class FusionAtlasView {
    private static final int MAGENTA = 0xffef93fa;
    private static final int EMERALD = 0xff5effd8;
    private static final List<FusionArchetype> MCF = FusionArchetype.CATALOG.stream()
            .filter(a -> a.category == ConfinementCategory.MAGNETIC).toList();
    private static final List<FusionArchetype> OTHER = FusionArchetype.CATALOG.stream()
            .filter(a -> a.category != ConfinementCategory.MAGNETIC).toList();

    private int x, y, width, height, leftPane;
    private FusionArchetype selected = FusionArchetype.TOKAMAK_SUPERCONDUCTING;

    void init(Consumer<AbstractWidget> add, PlayerDiscoveryData data, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
        this.leftPane = Math.min(204, w * 46 / 100);
        int colW = (leftPane - 14) / 2;
        int rowH = Math.max(16, (h - 38) / Math.max(7, MCF.size()));
        for (int i = 0; i < MCF.size(); i++) {
            var arch = MCF.get(i);
            add.accept(new CardButton(x + 4, y + 32 + i * rowH, colW, rowH - 2, arch,
                    data.fusionArchetypes().contains(arch.id)));
        }
        for (int i = 0; i < OTHER.size(); i++) {
            var arch = OTHER.get(i);
            add.accept(new CardButton(x + 10 + colW, y + 32 + i * rowH, colW, rowH - 2, arch,
                    data.fusionArchetypes().contains(arch.id)));
        }
    }

    void step(int delta) {
        int idx = FusionArchetype.CATALOG.indexOf(selected);
        selected = FusionArchetype.CATALOG.get(Math.floorMod(idx + delta, FusionArchetype.CATALOG.size()));
    }

    void draw(GuiGraphics g, Font font, PlayerDiscoveryData data) {
        var found = data.fusionArchetypes();
        long liveCount = FusionArchetype.CATALOG.stream().filter(a -> a.live).count();
        long recorded = FusionArchetype.CATALOG.stream().filter(a -> found.contains(a.id)).count();
        int split = x + leftPane + 4;
        int dx = split + 8, dw = x + width - dx - 7;
        int colW = (leftPane - 14) / 2;

        g.fill(x, y, x + leftPane, y + height, INK);
        fit(g, font, text("fatlas.progress", recorded, FusionArchetype.CATALOG.size(), liveCount),
                x + 5, y + 5, leftPane - 10, PAPER);
        bar(g, x + 5, y + 16, leftPane - 10, recorded / (double) FusionArchetype.CATALOG.size(), MAGENTA);
        fit(g, font, text("fatlas.col_mcf"), x + 5, y + 22, colW, MAGENTA);
        fit(g, font, text("fatlas.col_other"), x + 11 + colW, y + 22, colW, GOLD);

        int rowH = Math.max(16, (height - 38) / Math.max(7, MCF.size()));
        int legY = y + 38 + OTHER.size() * rowH;
        if (legY + 46 < y + height) {
            g.fill(x + 10 + colW, legY, x + 16 + colW, legY + 6, MAGENTA);
            fit(g, font, text("fatlas.legend_mcf"), x + 19 + colW, legY - 1, colW - 10, MAGENTA);
            g.fill(x + 10 + colW, legY + 12, x + 16 + colW, legY + 18, GOLD);
            fit(g, font, text("fatlas.legend_icf"), x + 19 + colW, legY + 11, colW - 10, GOLD);
            g.fill(x + 10 + colW, legY + 24, x + 16 + colW, legY + 30, EMERALD);
            fit(g, font, text("fatlas.legend_eng"), x + 19 + colW, legY + 23, colW - 10, EMERALD);
            g.fill(x + 10 + colW, legY + 36, x + 16 + colW, legY + 42, GREEN);
            fit(g, font, text("fatlas.legend_recorded"), x + 19 + colW, legY + 35, colW - 10, GREEN);
        }

        // Right detail pane
        var a = selected;
        boolean rec = found.contains(a.id);
        int tint = tintFor(a);
        g.fill(split, y, x + width, y + height, INK);
        g.fill(split, y, split + 2, y + height, tint);
        int ty = y + 7;
        fit(g, font, Component.translatable("fusionlab.nucleolab.arch." + a.id), dx, ty, dw - 58, tint);
        var badge = text(rec ? "atlas.recorded" : a.live ? "atlas.live" : "fatlas.part2");
        int bw = Math.min(56, font.width(badge));
        fit(g, font, badge, dx + dw - bw, ty, bw, rec ? GREEN : a.live ? CYAN : MUTED);
        g.fill(dx, ty + 12, dx + dw, ty + 13, LINE);

        ty += 17;
        fit(g, font, text("fatlas.non_commercial"), dx, ty, dw, GOLD);
        ty += 12;
        ty += paragraph(g, font, text("fatlas.ref", text("fatlas.site." + a.id)), dx, ty, dw, 17, PAPER) + 2;
        fit(g, font, text("fatlas.axes." + a.id), dx, ty, dw, CYAN);
        ty += 13;
        ty += paragraph(g, font, text("fatlas.desc." + a.id), dx, ty, dw, (height - 74) * 58 / 100, PAPER) + 5;
        g.fill(dx, ty - 2, dx + dw, ty - 1, LINE);
        paragraph(g, font, text("fatlas.challenge." + a.id), dx, ty + 3, dw, y + height - ty - 8, MUTED);
    }

    private static int tintFor(FusionArchetype a) {
        return switch (a.category) {
            case MAGNETIC -> a == FusionArchetype.STELLARATOR ? EMERALD : MAGENTA;
            case INERTIAL -> GOLD;
            case ENGINEERING -> CYAN;
        };
    }

    private final class CardButton extends Button {
        private final FusionArchetype arch;
        private final boolean recorded;

        CardButton(int x, int y, int w, int h, FusionArchetype arch, boolean recorded) {
            super(x, y, w, h, text("fatlas.short." + arch.id), b -> selected = arch, DEFAULT_NARRATION);
            this.arch = arch;
            this.recorded = recorded;
        }

        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            var font = Minecraft.getInstance().font;
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            boolean active = arch == selected;
            int tint = tintFor(arch);
            int bg = active ? 0xff294258 : isHoveredOrFocused() ? 0xff23415a
                    : recorded ? 0xff1c2b45 : arch.live ? 0xff142236 : 0xff0d1824;
            g.fill(x, y, getRight(), getBottom(), bg);
            g.renderOutline(x, y, w, h, active || isHoveredOrFocused() ? PAPER : recorded ? GREEN : LINE);
            g.fill(x + 1, y + 1, x + 3, getBottom() - 1, tint);
            if (recorded) g.fill(getRight() - 5, y + 3, getRight() - 2, y + 6, GREEN);
            else if (arch.live) g.fill(getRight() - 5, y + 3, getRight() - 2, y + 6, tint);
            int textColor = recorded || active ? PAPER : arch.live ? tint : MUTED;
            fit(g, font, getMessage(), x + 6, y + (h - 8) / 2, w - 13, textColor);
        }
    }
}
