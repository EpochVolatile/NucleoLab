package com.nucleolab.client;

import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.MagnetTechnology;
import com.nucleolab.physics.fusionlab.McfFacilitySimulator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * Control console for 1:1 monumental Magnetic Confinement Fusion experimental facilities.
 * Explicitly displays the experimental (non-commercial) status, Lawson triple product,
 * scientific Q_plasma vs engineering Q_wall, plasma current I_p, beta ceiling, divertor load,
 * RFP field reversal F, and Mirror loss-cone ratio R_m.
 */
public final class FusionFacilityScreen extends MachineScreen {
    private static final int MAGENTA = 0xffef93fa;
    private LabButton fuelBtn, toggleBtn, resetBtn;
    private FusionPlasmaFuel selectedFuel;
    private final double[][] curves = new double[2][101];

    public FusionFacilityScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "EXPERIMENTAL  /  MCF");
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("fusionlab.nucleolab." + key, args);
    }

    @Override protected void init() {
        super.init();
        fuelBtn = control(152, 28, 52, 16, Component.literal("D–D"), 0);
        toggleBtn = control(207, 28, 52, 16, tr("start"), 7);
        resetBtn = control(262, 28, 44, 16, tr("reset"), 8);

        control(152, 48, 14, 15, Component.literal("−"), 1);
        control(206, 48, 14, 15, Component.literal("+"), 2);
        control(226, 48, 14, 15, Component.literal("−"), 3);
        control(292, 48, 14, 15, Component.literal("+"), 4);
        control(152, 66, 14, 15, Component.literal("−"), 5);
        control(236, 66, 14, 15, Component.literal("+"), 6);
        addRenderableWidget(new LabButton(leftPos + 252, topPos + 66, 54, 15,
                Component.translatable("westui.nucleolab.entry_btn"), false,
                b -> WestPulseScreen.requestOpen(menu.pos())));
    }

    @Override protected void updateControls() {
        var fuels = FusionPlasmaFuel.values();
        var current = fuels[Math.clamp(v(2), 0, fuels.length - 1)];
        if (current != selectedFuel) {
            selectedFuel = current;
            for (int i = 0; i < 2; i++) {
                for (int t = 0; t <= 100; t++) {
                    curves[i][t] = yAt(McfFacilitySimulator.lawson(current, t, i == 0 ? 1.0 : 5.0));
                }
            }
        }
        String fLabel = switch (selectedFuel) {
            case DD -> "D–D ↻";
            case DT -> "D–T ↻";
            case D_HE3 -> "D–³He ↻";
        };
        fuelBtn.setMessage(Component.literal(fLabel));
        fuelBtn.active = v(6) == 0;
        toggleBtn.setMessage(tr(v(6) == 1 ? "stop" : "start"));
        toggleBtn.active = v(6) == 1 || v(6) == 0;
        resetBtn.active = v(6) == 2;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var arch = FusionArchetype.CATALOG.get(Math.clamp(v(0), 0, FusionArchetype.CATALOG.size() - 1));
        var mag = MagnetTechnology.values()[Math.clamp(v(1), 0, MagnetTechnology.values().length - 1)];
        String status = FusionFacilityControllerBlockEntity.STATUS.get(
                Math.clamp(v(7), 0, FusionFacilityControllerBlockEntity.STATUS.size() - 1));

        // Top right control values
        center(g, fmt("B %.1f T", v(3) / 10.0), 186, 52, 38, CYAN);
        center(g, fmt("%d MW", v(4)), 266, 52, 46, GOLD);
        if (arch == FusionArchetype.MAGNETIC_MIRROR) {
            center(g, fmt("Rm %.1f", v(5) / 10.0), 201, 70, 62, CYAN);
        } else {
            center(g, fmt("n %.2f", v(5) / 100.0), 201, 70, 62, CYAN);
        }

        // Archetype + experimental status badge
        int signal = v(6) == 2 ? ALERT : v(12) >= 1000 ? GREEN : v(6) == 1 ? CYAN : GOLD;
        label(g, Component.translatable("fusionlab.nucleolab.arch." + arch.id), 153, 85, 118, CYAN);
        label(g, fmt("%ds", v(23)), 274, 85, 32, PAPER);
        label(g, tr("status." + status), 153, 97, 94, signal);
        label(g, tr("exp_badge"), 248, 97, 58, GOLD);

        // Route-specific physics telemetry row
        if (arch == FusionArchetype.STELLARATOR) {
            label(g, tr("zero_ip_badge"), 153, 109, 152, GREEN);
        } else if (arch == FusionArchetype.REVERSED_FIELD_PINCH) {
            label(g, fmt("F %.2f  Ip %.1f MA", v(19) / 100.0, v(16) / 100.0), 153, 109, 152, v(19) < 0 ? GREEN : GOLD);
        } else if (arch == FusionArchetype.MAGNETIC_MIRROR) {
            label(g, Readout.line("loss", Readout.number("%.1f", v(20) / 10.0)), 153, 109, 152, CYAN);
        } else if (mag == MagnetTechnology.COPPER_PULSE) {
            label(g, Readout.line("coil", Readout.number("%.1f", v(16) / 100.0), Readout.number("%.0f", v(22) / 10.0)), 153, 109, 152,
                    v(22) > 750 ? ALERT : GOLD);
        } else {
            label(g, Readout.line("divertor", Readout.number("%.1f", v(16) / 100.0), Readout.number("%.1f", v(21) / 10.0)), 153, 109, 152, PAPER);
        }

        // Honest Wall-Plug vs Fusion Power readout
        label(g, Readout.line("pfus", Readout.number("%.1f", v(14) / 10.0)), 153, 121, 76, v(14) > 0 ? MAGENTA : MUTED);
        label(g, Readout.line("wall", Readout.number("%.0f", v(15) / 10.0)), 231, 121, 74, GOLD);
        bar(g, 153, 134, 152, mag == MagnetTechnology.COPPER_PULSE ? v(22) / 1000.0 : Math.min(1.0, v(12) / 5000.0),
                mag == MagnetTechnology.COPPER_PULSE ? (v(22) > 750 ? ALERT : GOLD) : signal);

        // Left side: Lawson diagram + dual Q_plasma / Q_wall + beta meter
        diagram(g);
        label(g, fmt("T %.1f keV", v(8) / 100.0), 15, 130, 58, PAPER);
        label(g, fmt("τ %.2f s", v(10) / 1000.0), 76, 130, 61, CYAN);
        label(g, fmt("Qp %.2f", v(12) / 1000.0), 15, 143, 58, signal);
        label(g, fmt("Qw %.2f", v(13) / 1000.0), 76, 143, 61, v(13) >= 1000 ? GREEN : GOLD);
        label(g, fmt("β %.1f%%", v(17) / 100.0), 15, 156, 48, PAPER);
        bar(g, 65, 158, 39, Math.min(1.0, v(18) / 1000.0), v(18) > 850 ? ALERT : CYAN);
        label(g, fmt("%.0f%%", v(18) / 10.0), 108, 156, 28, v(18) > 850 ? ALERT : MUTED);

        // Fuel slot headers
        center(g, Component.literal("D"), 27, 175, 26, CYAN);
        String second = selectedFuel == FusionPlasmaFuel.DT ? "T"
                : selectedFuel == FusionPlasmaFuel.D_HE3 ? "³He" : "D";
        center(g, Component.literal(second), 70, 175, 30, selectedFuel == FusionPlasmaFuel.DT ? MAGENTA : GOLD);
        center(g, Component.literal("+T"), 120, 175, 28, selectedFuel == FusionPlasmaFuel.DT ? GOLD : MUTED);
        center(g, Component.literal("+"), 48, 195, 10, MUTED);
        center(g, Component.literal("→"), 95, 195, 16, GOLD);
    }

    private static double yAt(double product) {
        return 117 - Math.log10(Math.max(1.0, product)) * 19.0;
    }

    private void diagram(GuiGraphics g) {
        center(g, Component.literal("nTτ  [10²⁰ keV s/m³]"), 75, 30, 120, PAPER);
        label(g, Component.literal("Q = 1"), 31, 43, 40, GOLD);
        label(g, Component.literal("Q = 5"), 98, 43, 37, MAGENTA);
        for (int i = 0; i <= 3; i++) {
            int y = 117 - i * 19;
            g.fill(34, y, 135, y + 1, 0xff203c50);
            label(g, Component.literal(new String[]{"1", "10", "100", "1k"}[i]), 12, y - 4, 20, MUTED);
        }
        for (int x = 34; x <= 134; x += 25) g.fill(x, 60, x + 1, 118, 0xff203c50);
        label(g, Component.literal("0"), 32, 119, 10, MUTED);
        label(g, Component.literal("T/keV"), 46, 119, 30, MUTED);
        center(g, Component.literal("50"), 84, 119, 16, MUTED);
        label(g, Component.literal("100"), 119, 119, 20, MUTED);
        var plot = new Plot(g);
        for (int i = 0; i < 2; i++) {
            var values = curves[i];
            int color = i == 0 ? GOLD : MAGENTA;
            plot.stroke(17 + i * 67, 46, 26 + i * 67, 46, 1.6, color);
            for (int t = 1; t <= 100; t++) {
                if (values[t - 1] < 60 && values[t] < 60) continue;
                plot.stroke(33 + t, Math.max(60, values[t - 1]), 34 + t, Math.max(60, values[t]), 1.1, color);
            }
        }
        g.flush();
        int px = 34 + Math.clamp((int) Math.round(v(8) / 100.0), 0, 100);
        int py = (int) Math.max(60, Math.round(yAt(v(11) / 100.0)));
        g.fill(px, py, px + 1, 118, 0x996ee7fc);
        g.fill(34, py, px, py + 1, 0x996ee7fc);
        g.fill(px - 3, py - 3, px + 4, py + 4, 0x7b65defe);
        g.fill(px - 2, py - 2, px + 3, py + 3, INK);
        g.fill(px - 1, py - 1, px + 2, py + 2, PAPER);
    }
}
