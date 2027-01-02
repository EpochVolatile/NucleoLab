package com.nucleolab.client;

import com.nucleolab.fusion.TokamakControllerBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.fusion.FusionFuel;
import com.nucleolab.physics.fusion.TokamakSimulator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class TokamakScreen extends MachineScreen {
    private static final int MAGENTA = 0xffef93fa;
    private LabButton fuel, toggle, reset;
    private FusionFuel selected;
    private final double[][] curves = new double[2][101];

    public TokamakScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "15  /  LAWSON");
    }

    private static Component tr(String key) { return Component.translatable("fusion.nucleolab." + key); }

    @Override protected void init() {
        super.init();
        fuel = control(152, 31, 54, 17, Component.literal("D–T"), 0);
        fuel.setTooltip(Tooltip.create(tr("switch")));
        control(152, 52, 15, 17, Component.literal("−"), 1);
        control(210, 52, 15, 17, Component.literal("+"), 2);
        control(230, 52, 15, 17, Component.literal("−"), 3);
        control(291, 52, 15, 17, Component.literal("+"), 4);
        toggle = control(209, 31, 51, 17, tr("start"), 5);
        reset = control(263, 31, 43, 17, tr("reset"), 6);
        addRenderableWidget(new LabButton(leftPos + 150, topPos + 4, 68, 15,
                Component.translatable("westui.nucleolab.entry_btn"), false,
                b -> WestPulseScreen.requestOpen(menu.pos())));
    }

    @Override protected void updateControls() {
        var current = v(0) == 0 ? FusionFuel.DT : FusionFuel.D_HE3;
        if (current != selected) {
            selected = current;
            for (int i = 0; i < 2; i++) for (int t = 0; t <= 100; t++)
                curves[i][t] = yAt(TokamakSimulator.lawson(current, t, i == 0 ? 1 : 5));
        }
        fuel.setMessage(Component.literal(selected == FusionFuel.DT ? "D–T  ↻" : "D–³He  ↻"));
        fuel.active = v(3) == 0;
        toggle.setMessage(tr(v(3) == 1 ? "stop" : "start"));
        toggle.active = v(3) == 1 || v(3) == 0 && (v(4) == 0 || v(4) == 9);
        reset.active = v(3) == 2 && v(2) > 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean dt = selected == FusionFuel.DT;
        String status = TokamakControllerBlockEntity.STATUS.get(Math.clamp(v(4), 0, TokamakControllerBlockEntity.STATUS.size()-1));
        center(g, fmt("B %d T", v(2)), 188, 57, 39, CYAN);
        center(g, fmt("%d MW", v(1)), 268, 57, 40, GOLD);
        center(g, fmt("n %.2f   τ %.2f s   %.1f MW", v(6)/1000., v(7)/1000., v(9)/100.), 229, 74, 150, PAPER);
        int signal = v(3) >= 2 ? ALERT : v(10) >= 1000 ? GREEN : GOLD;
        label(g, tr(status), 153, 88, 97, signal);
        if (v(3) >= 2) label(g, tr("latched"), 251, 88, 54, ALERT);
        else label(g, fmt("%.1f/5 s", v(16)/20.), 258, 88, 46, signal);
        String tip = switch (status) {
            case "idle" -> dt ? "idle.dt" : "idle.he";
            case "gain", "burn" -> dt ? "tip." + status : "tip.he";
            case "vacuum", "cryo", "field" -> v(3) == 2 && v(2) > 0 ? "tip.reset" : "tip." + status;
            default -> "tip." + status;
        };
        paragraph(g, font, tr(tip), 153, 101, 152, 32, MUTED);
        bar(g, 153, 133, 152, v(16) / (double) TokamakControllerBlockEntity.HOLD_TICKS, GREEN);

        diagram(g);
        label(g, fmt("%.1f keV", v(5)/100.), 15, 132, 56, PAPER);
        label(g, fmt("nTτ %.1f", v(8)/100.), 76, 132, 61, CYAN);
        label(g, fmt("Q %.2f", v(10)/1000.), 15, 145, 55, signal);
        label(g, fmt("%+d FE/t", v(11)), 76, 145, 60, v(11) < 0 ? GOLD : GREEN);
        label(g, tr("limit"), 15, 158, 48, MUTED);
        bar(g, 65, 160, 39, v(12) / 1000., v(12) > 850 ? ALERT : CYAN);
        label(g, fmt("%.0f%%", v(12) / 10.), 108, 158, 28, PAPER);
        center(g, Component.literal("D"), 27, 175, 26, CYAN);
        center(g, Component.literal(dt ? "T" : "³He"), 70, 175, 30, dt ? MAGENTA : GOLD);
        center(g, Component.literal(dt ? "+ T" : "T"), 120, 175, 28, dt ? GOLD : MUTED);
        center(g, Component.literal("+"), 48, 195, 10, MUTED);
        center(g, Component.literal("→"), 95, 195, 16, GOLD);
        bar(g, 15, 212, 68, v(14)/(double) TokamakControllerBlockEntity.FUEL_TICKS, CYAN);
        bar(g, 108, 212, 24, v(13)/100., dt ? GOLD : MUTED);
    }

    @Override protected void renderTooltip(GuiGraphics g, int mx, int my) {
        super.renderTooltip(g, mx, my);
        if (isHovering(12, 211, 123, 8, mx, my)) g.renderTooltip(font, tr(v(0) == 0 ? "tip.bar" : "tip.pause"), mx, my);
        if (isHovering(76, 142, 60, 13, mx, my))
            g.renderTooltip(font, Component.translatable("fusion.nucleolab.bus", v(15)), mx, my);
    }

    private static double yAt(double product) {
        return 117 - Math.log10(Math.max(1, product)) * 19;
    }

    private void diagram(GuiGraphics g) {
        center(g, Component.literal("nTτ  [10²⁰ keV s/m³]"), 75, 32, 120, PAPER);
        label(g, Component.literal("Q = 1"), 31, 45, 40, GOLD);
        label(g, Component.literal("Q = 5"), 98, 45, 37, MAGENTA);
        for (int i = 0; i <= 3; i++) {
            int y = 117 - i * 19;
            g.fill(34, y, 135, y + 1, 0xff203c50);
            label(g, Component.literal(new String[]{"1", "10", "100", "1k"}[i]), 12, y - 4, 20, MUTED);
        }
        for (int x = 34; x <= 134; x += 25) g.fill(x, 60, x+1, 118, 0xff203c50);
        label(g, Component.literal("0"), 32, 120, 10, MUTED);
        label(g, Component.literal("T/keV"), 46, 120, 30, MUTED);
        center(g, Component.literal("50"), 84, 120, 16, MUTED);
        label(g, Component.literal("100"), 119, 120, 20, MUTED);
        var plot = new Plot(g);
        for (int i = 0; i < 2; i++) {
            var values = curves[i];
            int color = i == 0 ? GOLD : MAGENTA;
            plot.stroke(17 + i*67, 48, 26 + i*67, 48, 1.6, color);
            for (int t = 1; t <= 100; t++) {
                if (values[t-1] < 60 && values[t] < 60) continue;
                plot.stroke(33+t, Math.max(60, values[t-1]), 34+t, Math.max(60, values[t]), 1.1, color);
            }
        }
        g.flush();
        int x = 34 + Math.clamp((int) Math.round(v(5)/100.), 0, 100);
        int y = (int) Math.max(60, Math.round(yAt(v(8)/100.)));
        g.fill(x, y, x+1, 118, 0x996ee7fc);
        g.fill(34, y, x, y+1, 0x996ee7fc);
        g.fill(x-3, y-3, x+4, y+4, 0x7b65defe);
        g.fill(x-2, y-2, x+3, y+3, INK);
        g.fill(x-1, y-1, x+2, y+2, PAPER);
    }
}
