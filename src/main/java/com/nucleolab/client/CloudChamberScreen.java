package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.particle.CloudChamberBlockEntity;
import com.nucleolab.physics.particle.CloudChamberTrackSolver;
import com.nucleolab.physics.particle.ParticleSpecies;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class CloudChamberScreen extends MachineScreen {
    private static final ParticleSpecies[] SPECIES = { ParticleSpecies.ALPHA, ParticleSpecies.ELECTRON,
            ParticleSpecies.POSITRON, ParticleSpecies.COSMIC_MUON };
    private static final String[] SYMBOL = {"α", "β⁻", "β⁺", "μ"};
    private static final int[] COLOR = {GOLD, CYAN, 0xffff998f, PAPER};
    private int hovered = -1;

    public CloudChamberScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "10–11  /  B");
    }

    private static Component tr(String key) { return Component.translatable("cloud.nucleolab." + key); }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        int row = my - topPos - 75;
        hovered = mx >= leftPos + 172 && mx < leftPos + 310 && row >= 0 && row < 60 ? row / 15 : -1;
        super.render(g, mx, my, partial);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean active = v(0) != 0;
        int field = v(1);
        double now = minecraft.level.getGameTime() + partial;
        g.fill(9, 27, 141, 159, 0xff030912);
        g.renderOutline(8, 26, 134, 134, active ? 0xff36788c : LINE);
        for (int i = 1; i < 8; i++) {
            int p = i * 16;
            g.fill(11 + p, 29, 12 + p, 157, 0xff0b1b2a);
            g.fill(11, 29 + p, 139, 30 + p, 0xff0b1b2a);
        }
        for (int i = 0; i <= 16; i++) {
            int x = 11 + i * 8;
            int dy = i % 4 == 0 ? 4 : 2;
            g.fill(x, 27, x + 1, 27 + dy, LINE);
            g.fill(x, 159 - dy, x + 1, 159, LINE);
        }
        if (active && minecraft.level.getBlockEntity(menu.pos()) instanceof CloudChamberBlockEntity chamber) {
            var brush = new Plot(g);
            brush.ring(75, 93, 49, .44, 0xff183448);
            for (var trail : CloudTrails.at(chamber, now)) {
                int index = trail.track().species().ordinal();
                double fade = trail.opacity(now);
                if (hovered >= 0 && index != hovered) fade *= 0.25;
                double width = trail.track().species().width;
                int rgb = COLOR[index] & 0xffffff;
                trail.draw(now, 75, 93, 61, width * .5 + .9, brush.strip(((int) (38 * fade) << 24) | rgb));
                trail.draw(now, 75, 93, 61, width * .5, brush.strip(((int) (255 * Math.sqrt(fade)) << 24) | rgb));
            }
            g.flush();
            g.fill(34, 91, 38, 95, PAPER);
            g.fill(35, 92, 37, 94, INK);
        } else {
            center(g, tr("warm"), 75, 89, 121, GOLD);
        }
        label(g, tr(active ? "active" : "waiting"), 182, 33, 120, active ? GREEN : GOLD);
        label(g, fmt("B   %s%.1f T  %s", field > 0 ? "+" : "", CloudChamberTrackSolver.field(field),
                field == 0 ? "·" : field > 0 ? "↑" : "↓"), 182, 46, 122, CYAN);
        label(g, tr(!active ? "ice" : v(2) == 1 ? "sky" : "covered"), 154, 61, 150, MUTED);
        g.fill(153, 72, 305, 73, LINE);
        for (int i = 0; i < 4; i++) {
            int y = 78 + 15 * i;
            if (i == hovered) g.fill(151, y - 3, 307, y + 10, PANEL);
            label(g, Component.literal(SYMBOL[i]), 155, y, 18, COLOR[i]);
            label(g, tr(SPECIES[i].id()), 175, y, 88, v(3 + i) == 0 ? MUTED : PAPER);
            var count = fmt("%d", v(3 + i));
            label(g, count, 303 - Math.min(38, font.width(count)), y, 38, COLOR[i]);
        }
        int focus = hovered >= 0 ? hovered : v(7) - 1;
        if (hovered < 0 && active && focus >= 0) {
            int next = Math.floorMod((int) (now / 78), 4);
            if (v(3 + next) > 0) focus = next;
        }
        String hint = !active ? "cool" : focus < 0 ? "source" : SPECIES[focus].id();
        label(g, tr(hint), 14, 165, 122, focus >= 0 && active ? COLOR[focus] : GOLD);
        paragraph(g, font, tr(hint + "_note"), 14, 178, 122, 37, PAPER);
    }
}
