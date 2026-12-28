package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.collider.DetectorEvent;
import com.nucleolab.physics.collider.DetectorEvent.Geometry;
import com.nucleolab.physics.collider.DetectorEvent.Observation;
import com.nucleolab.physics.collider.EnergyTier;
import com.nucleolab.physics.collider.StandardModelParticle;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.collider.ColliderControllerBlockEntity.*;

public final class ColliderScreen extends MachineScreen {
    private static final int X = 85, Y = 105, MUON = 0xffd8a2ff, HADRON = 0xffff9762;
    private static final double TURN = Math.PI * 2;
    private static final DetectorEvent.Tag[] TAGS = DetectorEvent.Tag.values();
    private static final DetectorEvent.Pattern[] PATTERNS = DetectorEvent.Pattern.values();
    private final LabButton[] energies = new LabButton[6], answers = new LabButton[3];
    private LabButton fire;
    private EnergyTier tier;
    private int mode;
    private Observation observed;
    private Geometry geometry;

    public ColliderScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "16–17  /  EVENT");
    }

    private static Component tr(String key) { return Component.translatable("collider.nucleolab." + key); }

    @Override protected void init() {
        super.init();
        for (int i = 0; i < energies.length; i++) {
            double value = EnergyTier.ALL.get(i).sqrtSGeV;
            var label = i == 0 ? fmt("%.1f", value) : fmt("%.0f", value);
            energies[i] = control(172 + 45 * (i % 3), 44 + 18 * (i / 3), 42, 16, label, i);
            energies[i].setTooltip(Tooltip.create(tr("tier")));
        }
        fire = control(172, 81, 132, 18, tr("collide"), FIRE);
        for (int i = 0; i < 3; i++)
            answers[i] = control(172, 156 + 20 * i, 132, 18, Component.empty(), IDENTIFY + i);
    }

    private StandardModelParticle candidate(int i) {
        return StandardModelParticle.ALL.get(Math.clamp(v(5 + i), 0, StandardModelParticle.ALL.size() - 1));
    }

    @Override protected void updateControls() {
        tier = EnergyTier.ALL.get(Math.clamp(v(0), 0, energies.length - 1));
        mode = v(3);
        boolean ready = v(2) == 1 && mode != FIRING;
        for (int i = 0; i < energies.length; i++) {
            energies[i].selected(i == tier.ordinal());
            energies[i].active = ready;
        }
        fire.active = ready && v(1) >= tier.costFe;
        fire.setMessage(tr("collide").copy().append("   ·   " + tier.costFe + " FE"));
        for (int i = 0; i < 3; i++) {
            var button = answers[i];
            button.visible = mode >= PENDING;
            button.active = ready && mode == PENDING;
            if (!button.visible) continue;
            var p = candidate(i);
            String mark = i == v(9) ? "✓ " : i == v(8) ? "× " : "";
            button.setMessage(Component.literal(mark + p.symbol + "   ").append(StandardModelWall.name(p)));
            button.selected(i == v(9));
        }
        if (mode < PENDING) {
            observed = null;
            geometry = null;
        } else {
            var next = new Observation(PATTERNS[Math.clamp(v(10), 0, PATTERNS.length - 1)],
                    TAGS[Math.clamp(v(11), 0, TAGS.length - 1)], v(12), v(13)/1e6, v(14)/1e6, v(15)/1e6, v(16)/1e6);
            if (!next.equals(observed)) {
                observed = next;
                geometry = next.geometry();
            }
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        label(g, tr("view"), 15, 32, 100, MUTED);
        label(g, fmt("#%03d", v(4)), 121, 32, 35, CYAN);
        label(g, Component.literal("√s  /  GeV"), 173, 32, 62, PAPER);
        var stored = fmt("%d FE", v(1));
        label(g, stored, 303 - Math.min(64, font.width(stored)), 32, 64, v(1) >= tier.costFe ? GREEN : ALERT);
        detector(g, partial);
        int tracks = 0, muons = 0, em = 0, hcal = 0;
        if (geometry != null) {
            for (var track : geometry.tracks()) { tracks++; if (track.muon()) muons++; }
            for (var t : geometry.towers()) { if (t.layer() == DetectorEvent.Layer.ECAL) em++; else hcal++; }
        }
        legend(g, 15, 172, "tracker", tracks, GREEN);
        legend(g, 88, 172, "ecal", em, GOLD);
        legend(g, 15, 186, "hcal", hcal, HADRON);
        legend(g, 88, 186, "muon", muons, MUON);
        g.fill(14, 198, 156, 199, LINE);
        double missing = observed == null ? 0 : observed.missingEtGeV();
        label(g, tr("met"), 15, 205, 74, missing > 0 ? ALERT : MUTED);
        label(g, amount(missing), 91, 205, 64, missing > 0 ? ALERT : MUTED);

        if (v(2) == 0) {
            paragraph(g, font, tr("unsealed"), 174, 108, 129, 44, ALERT);
            return;
        }
        if (observed == null) {
            boolean low = v(1) < tier.costFe;
            paragraph(g, font, tr(mode == FIRING ? "firing" : low ? "low" : "ready"), 174, 113, 127, 37,
                    low && mode != FIRING ? GOLD : CYAN);
            paragraph(g, font, tr(mode == FIRING ? "pulse" : "empty"), 174, 160, 127, 41, MUTED);
            return;
        }
        double mass = observed.invariantMassGeV(), mt = observed.transverseMassGeV();
        label(g, tr(mass > 0 ? "mass" : mt > 0 ? "mt" : "energy"), 173, 105, 67, MUTED);
        label(g, amount(mass > 0 ? mass : mt > 0 ? mt : observed.energyGeV()), 243, 105, 61, GOLD);
        var tip = tr("tag." + observed.tag().name().toLowerCase(Locale.ROOT));
        paragraph(g, font, tip, 173, 118, 131, 23, PAPER);
        if (mode == PENDING) label(g, tr("identify"), 173, 144, 130, CYAN);
        else label(g, tr(mode == CORRECT ? "ok" : "miss").copy().append("  ·  ")
                .append(StandardModelWall.name(candidate(Math.clamp(v(9), 0, 2)))),
                173, 144, 131, mode == CORRECT ? GREEN : ALERT);
    }

    private static Component amount(double energy) {
        if (energy == 0) return Component.literal("0 GeV");
        return energy < 1 ? fmt("%.1f MeV", 1000 * energy) : fmt("%.1f GeV", energy);
    }

    private void legend(GuiGraphics g, int x, int y, String key, int count, int color) {
        g.fill(x, y + 1, x + 5, y + 7, color);
        label(g, tr(key), x + 8, y, 44, color);
        label(g, fmt("%d", count), x + 54, y, 14, count > 0 ? PAPER : MUTED);
    }

    private static void spoke(Plot plot, double phi, double a, double b, double w, int tint) {
        double c = Math.cos(phi), s = Math.sin(phi);
        plot.stroke(X + a*c, Y + a*s, X + b*c, Y + b*s, w, tint);
    }

    private static void cells(Plot plot, int n, int radius, double width, int tint) {
        double half = Math.PI * .42 / n;
        for (int i = 0; i < n; i++) {
            double a = i * TURN / n;
            double s = Math.sin(a), c = Math.cos(a), d = radius * Math.sin(half);
            plot.stroke(X + radius*c - s*d, Y + radius*s + c*d, X + radius*c + s*d, Y + radius*s - c*d, width, tint);
        }
    }

    private void detector(GuiGraphics g, float partial) {
        var plot = new Plot(g);
        for (int i = 0; i < 16; i++) spoke(plot, i * TURN / 16, 5, 62, .45, 0xff1f374a);
        for (int i = 1; i <= 4; i++) plot.ring(X, Y, i * 6, .65, 0xff2e625e);
        cells(plot, 48, 30, 6, 0xff665638);
        cells(plot, 40, 40, 8, 0xff68443c);
        for (int i = 0; i < 40; i++) spoke(plot, i*TURN/40, 34, 46, .55, INK);
        for (int i = 0; i < 48; i++) spoke(plot, i*TURN/48, 25, 34, .55, INK);
        plot.ring(X, Y, 48, 1, 0xff29475b);
        for (int r : new int[]{52, 56, 60}) cells(plot, 16, r, 1.8, 0xff644f83);
        if (mode == FIRING && minecraft.level != null) {
            double t = (minecraft.level.getGameTime() + partial) * .4;
            for (int i = 0; i < 9; i++) {
                spoke(plot, t - i*.1, 24, 27, 1.6, CYAN);
                spoke(plot, -t + i*.1, 45, 48, 1.6, GOLD);
            }
        }
        if (geometry != null) {
            for (var track : geometry.tracks()) {
                double px = X, py = Y;
                for (int i = 1; i <= 14; i++) {
                    double f = i / 14., a = track.phi() + f * track.bend();
                    double x = X + 25*f*Math.cos(a), y = Y + 25*f*Math.sin(a);
                    plot.stroke(px, py, x, y, .95, GREEN);
                    px = x; py = y;
                }
                if (track.muon()) {
                    double a = track.phi() + track.bend();
                    spoke(plot, a, 25, 62, 1.15, MUON);
                    for (int r : new int[]{52, 56, 60}) spoke(plot, a, r, r+.5, 3.2, PAPER);
                }
            }
            for (var tower : geometry.towers()) {
                boolean em = tower.layer() == DetectorEvent.Layer.ECAL;
                int from = em ? 26 : 36;
                double height = 2.5 + Math.min(1, Math.log1p(tower.energyGeV()) / 4) * (em ? 4.5 : 7.5);
                spoke(plot, tower.phi(), from, from + height, em ? 4.5 : 3.2, em ? GOLD : HADRON);
                spoke(plot, tower.phi(), from, from + height, 1.25, PAPER);
            }
            if (observed.missingEtGeV() > 0) {
                double a = geometry.missingPhi();
                double tipX = X + 57*Math.cos(a), tipY = Y + 57*Math.sin(a);
                spoke(plot, a, 0, 57, 1.9, ALERT);
                for (int sign : new int[]{-1, 1}) {
                    double b = a + sign*.53;
                    plot.stroke(tipX, tipY, tipX - 9*Math.cos(b), tipY - 9*Math.sin(b), 2.2, ALERT);
                }
            }
        }
        plot.ring(X, Y, 2, 1.8, PAPER);
        g.flush();
    }
}
