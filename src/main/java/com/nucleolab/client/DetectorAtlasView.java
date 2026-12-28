package com.nucleolab.client;

import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.DetectorFamily;
import java.util.List;
import java.util.Locale;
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
 * Eighth notebook tab: Unified 3-Generation Radiation Detector Atlas spanning
 * Gas-Filled (3), Scintillation (6), and 77 K Semiconductor HPGe (1).
 */
final class DetectorAtlasView {
    private static final List<DetectorArchetype> LEFT_COL = DetectorArchetype.CATALOG.stream()
            .filter(a -> a.family.isScintillator() || a.family == DetectorFamily.GAS_FILLED).toList();
    private static final List<DetectorArchetype> RIGHT_COL = DetectorArchetype.CATALOG.stream()
            .filter(a -> a.family == DetectorFamily.SEMICONDUCTOR
                    || a.family == DetectorFamily.NEUTRON
                    || a.family == DetectorFamily.DOSIMETRY).toList();

    private int x, y, width, height, leftPane;
    private DetectorArchetype selected = DetectorArchetype.NAI_TL;

    void init(Consumer<AbstractWidget> add, PlayerDiscoveryData data, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
        this.leftPane = Math.min(204, w * 46 / 100);
        int colW = (leftPane - 14) / 2;
        int maxRows = Math.max(LEFT_COL.size(), RIGHT_COL.size());
        int rowH = Math.max(12, (h - 38) / maxRows);
        for (int i = 0; i < LEFT_COL.size(); i++) {
            var arch = LEFT_COL.get(i);
            add.accept(new CardButton(x + 4, y + 31 + i * rowH, colW, rowH - 1, arch,
                    data.detectorArchetypes().contains(arch.id)));
        }
        for (int i = 0; i < RIGHT_COL.size(); i++) {
            var arch = RIGHT_COL.get(i);
            add.accept(new CardButton(x + 10 + colW, y + 31 + i * rowH, colW, rowH - 1, arch,
                    data.detectorArchetypes().contains(arch.id)));
        }
    }

    void step(int delta) {
        int idx = DetectorArchetype.CATALOG.indexOf(selected);
        selected = DetectorArchetype.CATALOG.get(Math.floorMod(idx + delta, DetectorArchetype.CATALOG.size()));
    }

    void draw(GuiGraphics g, Font font, PlayerDiscoveryData data) {
        var found = data.detectorArchetypes();
        long liveCount = DetectorArchetype.liveCount();
        long recorded = DetectorArchetype.CATALOG.stream().filter(a -> found.contains(a.id)).count();
        int split = x + leftPane + 4;
        int dx = split + 8, dw = x + width - dx - 7;
        int colW = (leftPane - 14) / 2;

        g.fill(x, y, x + leftPane, y + height, INK);
        fit(g, font, text("datlas.progress", recorded, DetectorArchetype.CATALOG.size(), liveCount),
                x + 5, y + 5, leftPane - 10, PAPER);
        bar(g, x + 5, y + 16, leftPane - 10, recorded / (double) DetectorArchetype.CATALOG.size(), CYAN);
        fit(g, font, text("datlas.col_scint"), x + 5, y + 22, colW, CYAN);
        fit(g, font, text("datlas.col_other"), x + 11 + colW, y + 22, colW, GOLD);

        var a = selected;
        boolean rec = found.contains(a.id);
        int tint = tintFor(a);
        g.fill(split, y, x + width, y + height, INK);
        g.fill(split, y, split + 2, y + height, tint);

        int ty = y + 7;
        fit(g, font, Component.translatable("detector.nucleolab.arch." + a.id), dx, ty, dw - 58, tint);
        var badge = text(rec ? "atlas.recorded" : a.live ? "atlas.live" : "datlas.part2");
        int bw = Math.min(56, font.width(badge));
        fit(g, font, badge, dx + dw - bw, ty, bw, rec ? GREEN : a.live ? CYAN : MUTED);
        g.fill(dx, ty + 12, dx + dw, ty + 13, LINE);

        ty += 17;
        String stats = a.family.isScintillator()
                ? String.format(Locale.ROOT, "ρ=%.2f g/cm³ · Z=%.0f · %.0f ph/MeV · %.0f ns · %.0f nm",
                        a.densityGcm3, a.effectiveZ, a.nominalLightYieldPhPerMeV, a.decayTimeNs, a.emissionWavelengthNm)
                : String.format(Locale.ROOT, "ρ=%.3f g/cm³ · Z=%.0f · FWHM≈%s",
                        a.densityGcm3, a.effectiveZ,
                        a.intrinsicFwhm662Percent > 0 ? String.format(Locale.ROOT, "%.2f%%", a.intrinsicFwhm662Percent) : "Count-Only");
        fit(g, font, Component.literal(stats), dx, ty, dw, GOLD);
        ty += 13;
        fit(g, font, text("datlas.apps", a.referenceApps), dx, ty, dw, PAPER);
        ty += 13;
        ty += paragraph(g, font, text("datlas.desc." + a.id), dx, ty, dw, (height - 76) * 56 / 100, PAPER) + 5;
        g.fill(dx, ty - 2, dx + dw, ty - 1, LINE);
        paragraph(g, font, text("datlas.risk." + a.id), dx, ty + 3, dw, y + height - ty - 8, MUTED);
    }

    private static int tintFor(DetectorArchetype a) {
        if (a.family == DetectorFamily.GAS_FILLED) return GOLD;
        if (a.family == DetectorFamily.SEMICONDUCTOR) return 0xffc084fc;
        if (a.family == DetectorFamily.NEUTRON) return 0xff34d399;
        if (a.family == DetectorFamily.DOSIMETRY) return 0xfffb7185;
        return 0xff000000 | a.emissionRgb;
    }

    private final class CardButton extends Button {
        private final DetectorArchetype arch;
        private final boolean recorded;

        CardButton(int x, int y, int w, int h, DetectorArchetype arch, boolean recorded) {
            super(x, y, w, h, text("datlas.short." + arch.id), b -> selected = arch, DEFAULT_NARRATION);
            this.arch = arch;
            this.recorded = recorded;
        }

        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float partial) {
            boolean active = selected == arch;
            int bg = active ? 0xff1c364d : isHoveredOrFocused() ? 0xff14293b : 0xff0c1a28;
            int border = active ? CYAN : recorded ? GREEN : arch.live ? LINE : 0xff273545;
            g.fill(getX(), getY(), getX() + width, getY() + height, bg);
            g.renderOutline(getX(), getY(), width, height, border);
            g.fill(getX() + 1, getY() + 1, getX() + 3, getY() + height - 1, tintFor(arch));
            int textColor = recorded ? GREEN : arch.live ? PAPER : MUTED;
            fit(g, Minecraft.getInstance().font, getMessage(), getX() + 6, getY() + (height - 8) / 2, width - 8, textColor);
        }
    }
}
