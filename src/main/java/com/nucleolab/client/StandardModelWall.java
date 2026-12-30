package com.nucleolab.client;

import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.collider.EnergyTier;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.collider.StandardModelParticle.Family;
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
import static com.nucleolab.physics.collider.StandardModelParticle.*;

/** The three matter columns follow generations. Force carriers occupy column four, H stands alone. */
final class StandardModelWall {
    private static final List<StandardModelParticle> GRID = List.of(
            UP, CHARM, TOP, PHOTON, HIGGS_BOSON,
            DOWN, STRANGE, BOTTOM, GLUON,
            ELECTRON, MUON, TAU, W_BOSON,
            ELECTRON_NEUTRINO, MUON_NEUTRINO, TAU_NEUTRINO, Z_BOSON);
    private int x, y, pitch, stride, width, height;
    private StandardModelParticle selected = HIGGS_BOSON;

    void init(Consumer<AbstractWidget> add, PlayerDiscoveryData data, int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        width = w;
        height = h;
        stride = (h - 27) / 4;
        pitch = Math.min(w / 9, 52);
        for (int i = 0; i < GRID.size(); i++) {
            int row = i == 0 ? 0 : (i - 1) / 4;
            int col = i < 5 ? i : (i - 5) % 4;
            var particle = GRID.get(i);
            add.accept(new Tile(x + col * pitch, y + 20 + row * stride, pitch - 2, stride - 2, particle,
                    data.standardModel().contains(particle.id())));
        }
    }

    void step(int delta) { selected = GRID.get(Math.floorMod(GRID.indexOf(selected) + delta, GRID.size())); }

    private static int color(Family family) {
        return switch (family) {
            case QUARK -> 0xffd7a5ff;
            case LEPTON -> GREEN;
            case GAUGE -> CYAN;
            case SCALAR -> GOLD;
        };
    }

    private static String force(StandardModelParticle p) {
        return switch (p.family) {
            case QUARK -> "quark";
            case LEPTON -> p.neutrino() ? "weak" : "lepton";
            case GAUGE -> switch (p) {
                case W_BOSON -> "lepton";
                case Z_BOSON -> "weak";
                default -> p.id();
            };
            case SCALAR -> "higgs";
        };
    }

    static Component name(StandardModelParticle p) { return text("sm.name." + p.id()); }
    static Component hint(StandardModelParticle p) { return text("sm.hint." + p.id()); }

    void draw(GuiGraphics g, Font font, PlayerDiscoveryData data) {
        var found = data.standardModel();
        int half = pitch * 5;
        int split = x + half + 4;
        int dx = split + 7, w = x + width - dx - 7;
        long count = GRID.stream().filter(p -> found.contains(p.id())).count();
        g.fill(x - 1, y, x + half, y + height, INK);
        fit(g, font, text("sm.progress", count), x + 4, y + 5, half - 7, PAPER);
        bar(g, x + 4, y + height - 6, half - 8, count / (double) GRID.size(), GREEN);
        int k = 0;
        for (var f : Family.values()) {
            int u = x + 4 * pitch + 3, v = y + 26 + stride + k++ * (stride * 3 - 9) / 4;
            g.fill(u, v, u + pitch - 9, v + 2, color(f));
            paragraph(g, font, text("sm." + f.name().toLowerCase(Locale.ROOT)), u, v + 4, pitch - 8, Math.min(20, (stride * 3 - 9) / 4 - 6), color(f));
        }
        var p = selected;
        boolean recorded = found.contains(p.id());
        int tint = color(p.family);
        g.fill(split, y, x + width, y + height, INK);
        g.fill(split, y, split + 2, y + height, tint);
        int ty = y + 7;
        fit(g, font, name(p), dx, ty, w - 41, tint);
        var mark = text(recorded ? "sm.found" : "sm.study");
        fit(g, font, mark, dx + w - Math.min(39, font.width(mark)), ty, 39, recorded ? GREEN : MUTED);
        g.fill(dx, ty + 12, dx + w, ty + 13, LINE);
        fit(g, font, text("sm.mass"), dx, ty + 18, w, MUTED);
        var mass = p.neutrino() ? text("sm.mix") : Component.literal(p.massText() + "/c²");
        fit(g, font, mass, dx, ty + 30, w, PAPER);
        fit(g, font, text("sm.charge", p.chargeText()), dx, ty + 44, w * 55 / 100, PAPER);
        String spin = p.spin() == .5 ? "1/2" : Integer.toString((int) p.spin());
        fit(g, font, text("sm.spin", spin), dx + w * 58 / 100, ty + 44, w * 42 / 100, PAPER);
        var year = switch (p) {
            case UP, DOWN -> "sm.evidence";
            case STRANGE, PHOTON -> "sm.proposal";
            default -> "sm.year";
        };
        fit(g, font, text(year, p.discoveryYear), dx, ty + 57, w, PAPER);
        fit(g, font, text("sm.forces"), dx, ty + 74, w, MUTED);
        fit(g, font, text("sm.forces." + force(p)), dx, ty + 86, w, tint);
        var first = EnergyTier.ALL.stream().filter(t -> t.allows(p)).findFirst().orElseThrow();
        String value = first == EnergyTier.LOW ? "0.1" : Integer.toString((int) first.sqrtSGeV);
        fit(g, font, text("sm.tier", value, first.costFe), dx, ty + 100, w, PAPER);
        ty += Math.max(114, height - 78);
        fit(g, font, text("sm.signature"), dx, ty, w, MUTED);
        paragraph(g, font, hint(p), dx, ty + 12, w, y + height - ty - 15, PAPER);
    }

    private final class Tile extends Button {
        private final StandardModelParticle particle;
        private final boolean recorded;

        Tile(int x, int y, int size, int tall, StandardModelParticle particle, boolean recorded) {
            super(x, y, size, tall, name(particle), b -> selected = particle, DEFAULT_NARRATION);
            setTooltip(net.minecraft.client.gui.components.Tooltip.create(name(particle)));
            this.particle = particle;
            this.recorded = recorded;
        }

        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            var font = Minecraft.getInstance().font;
            int x = getX(), y = getY(), size = getWidth(), tall = getHeight();
            int tint = color(particle.family);
            boolean active = particle == selected;
            int bg = active ? 0xff294258 : isHoveredOrFocused() ? 0xff23415a : recorded ? 0xff172e43 : 0xff102333;
            g.fill(x, y, getRight(), getBottom(), bg);
            g.renderOutline(x, y, size, tall, active || isHoveredOrFocused() ? PAPER : recorded ? tint : LINE);
            g.fill(x + 1, y + 1, getRight() - 1, y + 3, tint);
            if (recorded) g.fill(getRight() - 6, y + 5, getRight() - 3, y + 8, tint);
            var symbol = Component.literal(particle.symbol);
            float s = Math.min((tall - 21) / 8f, (size - 9f) / font.width(symbol));
            g.pose().pushPose();
            g.pose().translate(x + (size - font.width(symbol) * s) * .5, y + 4 + (tall - 19 - 8*s)*.5, 0);
            g.pose().scale(s, s, 1);
            g.drawString(font, symbol, 0, 0, recorded || active ? tint : MUTED, false);
            g.pose().popPose();
            if (font.width(getMessage()) * .65 > size - 5) {
                paragraph(g, font, getMessage(), x + 3, getBottom() - 16, size - 6, 15, recorded ? PAPER : MUTED);
            } else {
                int label = Math.min(size - 5, font.width(getMessage()));
                fit(g, font, getMessage(), x + (size - label) / 2, getBottom() - 11, label, recorded ? PAPER : MUTED);
            }
        }
    }
}
