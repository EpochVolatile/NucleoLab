package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.particle.CyclotronBlockEntity;
import com.nucleolab.particle.TargetItem;
import com.nucleolab.physics.particle.CyclotronModel;
import com.nucleolab.physics.particle.CyclotronModel.Ion;
import com.nucleolab.physics.particle.TrackPoint;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class CyclotronScreen extends MachineScreen {
    private LabButton ion;
    private CyclotronModel.Beam beam;
    private List<TrackPoint> orbit = List.of();

    public CyclotronScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "13  /  RF");
    }

    private static net.minecraft.network.chat.MutableComponent tr(String id) { return Component.translatable("cyclotron.nucleolab." + id); }

    @Override protected void init() {
        super.init();
        ion = control(153, 61, 65, 17, tr("proton"), 0);
        ion.setTooltip(Tooltip.create(tr("cycle")));
        control(222, 61, 16, 17, Component.literal("−"), 1);
        control(290, 61, 16, 17, Component.literal("+"), 2);
        control(153, 82, 21, 17, Component.literal("−1"), 3);
        control(176, 82, 15, 17, Component.literal("−"), 4).setTooltip(Tooltip.create(Component.literal("−0.05 MHz")));
        control(268, 82, 15, 17, Component.literal("+"), 5).setTooltip(Tooltip.create(Component.literal("+0.05 MHz")));
        control(285, 82, 21, 17, Component.literal("+1"), 6);
    }

    @Override protected void updateControls() {
        var selected = Ion.values()[Math.clamp(v(0), 0, Ion.values().length - 1)];
        ion.setMessage(tr(selected.name().toLowerCase(Locale.ROOT)).append("  ↻"));
        var next = CyclotronModel.beam(selected, v(1) / 10.0, v(2) / 1000.0);
        if (!next.equals(beam)) {
            beam = next;
            orbit = CyclotronModel.orbit(beam);
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var target = menu.getSlot(0).getItem().getItem() instanceof TargetItem sample ? sample.target : null;
        boolean powered = v(4) >= CyclotronBlockEntity.COST;
        boolean complete = !empty(1);
        boolean tuned = beam.product(target).isPresent();
        boolean running = powered && tuned && !complete;
        var reaction = target == null ? tr(complete ? "collect" : "insert") : Component.literal(target.reaction);
        center(g, reaction, 229, 32, 96, PAPER);
        var detail = target != null ? fmt("≥ %.2f MeV", target.gameMinimumMeV)
                : complete ? menu.getSlot(1).getItem().getHoverName() : Component.literal("→");
        center(g, detail, 229, 45, 94, tuned || complete ? GREEN : GOLD);
        center(g, fmt("B %.1f T", v(1) / 10.0), 264, 66, 47, CYAN);
        center(g, fmt("RF %.2f MHz", v(2) / 1000.0), 229, 87, 73, PAPER);
        String status = complete ? "finished" : target == null ? "insert" : !powered ? "power"
                : beam.ion() != target.ion ? "wrong" : !tuned ? "detuned" : "running";
        label(g, tr(status), 154, 106, 145, running || complete ? GREEN : GOLD);
        bar(g, 154, 119, 151, complete ? 1 : v(3) / (double) CyclotronBlockEntity.CYCLE, GREEN);
        label(g, fmt("%d FE", v(4)), 154, 128, 77, MUTED);
        label(g, fmt("%d FE/t", running ? CyclotronBlockEntity.COST : 0), 240, 128, 65, CYAN);
        drawDees(g, partial, powered, running);
        g.fill(14, 150, 136, 151, LINE);
        label(g, fmt("f_c   %.3f MHz", beam.frequencyMHz()), 15, 157, 120, MUTED);
        label(g, tr("resonance"), 15, 172, 74, PAPER);
        label(g, fmt("%.1f%%", 100 * beam.efficiency()), 97, 172, 37, CYAN);
        bar(g, 15, 185, 119, beam.efficiency(), tuned ? GREEN : CYAN);
        label(g, fmt("E   %.2f MeV", beam.energyMeV()), 15, 199, 119, tuned ? GREEN : GOLD);
    }

    private void drawDees(GuiGraphics g, float partial, boolean powered, boolean running) {
        double time = minecraft.level.getGameTime() + partial;
        boolean flip = (int) (time / 6) % 2 == 1;
        int offset = orbit.isEmpty() ? 0 : (int) (time * 8 % orbit.size());
        var brush = new Plot(g);
        brush.ring(75, 87, 56, .85, LINE);
        for (int side : new int[]{-1, 1}) {
            boolean plus = (side > 0) == flip;
            int shade = !powered ? 0xff20303e : plus ? 0xff493126 : 0xff103b50;
            for (int i = -50; i <= 50; i++) {
                double w = Math.sqrt(2500 - i * i);
                brush.stroke(75 + side * 3, 87 + i, 75 + side * (3 + w), 87 + i, 1.05, shade);
            }
            int edge = !powered ? LINE : plus ? 0xffdc9356 : 0xff3baccc;
            brush.stroke(75 + side * 3, 37, 75 + side * 3, 137, 1, edge);
            for (int i = 0; i < 48; i++) {
                double a = i * Math.PI / 48;
                double b = (i + 1) * Math.PI / 48;
                brush.stroke(75 + side * (3 + 50 * Math.sin(a)), 87 - 50 * Math.cos(a),
                        75 + side * (3 + 50 * Math.sin(b)), 87 - 50 * Math.cos(b), 1, edge);
            }
        }
        for (int i = 1; i < orbit.size(); i++) {
            var a = orbit.get(i - 1);
            var b = orbit.get(i);
            int age = Math.floorMod(offset - i, orbit.size());
            int color = !powered ? LINE : age < 20 ? PAPER : running ? 0xffffcc70 : 0xff71c5d8;
            brush.stroke(75 + 50 * a.x(), 87 + 50 * a.z(), 75 + 50 * b.x(), 87 + 50 * b.z(),
                    powered && age < 4 ? 1.55 : .65, color);
        }
        g.flush();
        if (powered && !orbit.isEmpty()) {
            var p = orbit.get(offset);
            int x = (int) Math.round(75 + p.x() * 50), y = (int) Math.round(87 + p.z() * 50);
            g.fill(x - 2, y - 2, x + 2, y + 2, 0x6cfff086);
            g.fill(x - 1, y - 1, x + 1, y + 1, PAPER);
        }
    }
}
