package com.nucleolab.client;

import com.nucleolab.fusionlab.ZPinchControllerBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * Control console for the 1:1 13x7x13 Sandia Z-Pinch radial electromagnetic pulsed-power deck,
 * reporting exact SI azimuthal field B_theta = mu0*I/(2*pi*r) and magnetic pinch pressure P_B (MBar).
 */
public final class ZPinchScreen extends MachineScreen {
    private LabButton fuelBtn, fireBtn;

    public ZPinchScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "Z-PINCH");
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("zpinch.nucleolab." + key, args);
    }

    @Override protected void init() {
        super.init();
        fuelBtn = control(152, 28, 66, 16, Component.literal("D–T ↻"), 0);
        fireBtn = control(222, 28, 84, 16, tr("fire"), 5);
        control(152, 48, 16, 16, Component.literal("−"), 1);
        control(220, 48, 16, 16, Component.literal("+"), 2);
        control(240, 48, 16, 16, Component.literal("−"), 3);
        control(290, 48, 16, 16, Component.literal("+"), 4);
    }

    @Override protected void updateControls() {
        var f = FusionPlasmaFuel.values()[Math.clamp(v(0), 0, FusionPlasmaFuel.values().length - 1)];
        fuelBtn.setMessage(Component.literal(f == FusionPlasmaFuel.DT ? "D–T ↻"
                : f == FusionPlasmaFuel.D_HE3 ? "D–³He ↻" : "D–D ↻"));
        fireBtn.active = v(3) == 0 || v(3) == 2;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        String status = ZPinchControllerBlockEntity.STATUS.get(
                Math.clamp(v(3), 0, ZPinchControllerBlockEntity.STATUS.size() - 1));
        center(g, fmt("%d MA", v(1)), 194, 52, 48, CYAN);
        center(g, fmt("%.1f mm", v(2) / 10.0), 273, 52, 34, GOLD);

        int sig = v(3) == 2 ? GREEN : v(3) >= 3 ? ALERT : CYAN;
        label(g, tr("status." + status), 153, 70, 96, sig);
        label(g, tr("shots", v(13)), 251, 70, 55, PAPER);
        label(g, tr("spokes_caps", v(4), v(5)), 153, 84, 152, PAPER);
        label(g, tr("charge"), 153, 98, 56, MUTED);
        bar(g, 212, 100, 92, Math.min(1.0, v(6) / 1000.0), v(6) >= 1000 ? GREEN : CYAN);
        paragraph(g, font, tr("note_scaling"), 153, 112, 152, 26, MUTED);

        // Left exact SI pinch physics box
        g.fill(14, 28, 138, 124, INK);
        g.renderOutline(14, 28, 124, 96, LINE);
        center(g, tr("title_deck"), 76, 33, 118, CYAN);

        label(g, fmt("B_θ     %d T", v(7)), 20, 48, 114, CYAN);
        label(g, fmt("P_B     %.1f MBar", v(8) / 10.0), 20, 62, 114, v(8) >= 500 ? GREEN : GOLD);
        label(g, Readout.line("xray", Readout.number("%.2f", v(9) / 100.0)), 20, 76, 114, GOLD);
        label(g, fmt("E_fus   %.3f MJ", v(10) / 1000.0), 20, 90, 114, PAPER);
        label(g, fmt("Q_wall  %.4f", v(11) / 10000.0), 20, 104, 114, ALERT);

        var f = FusionPlasmaFuel.values()[Math.clamp(v(0), 0, FusionPlasmaFuel.values().length - 1)];
        label(g, tr("liner"), 15, 134, 120, PAPER);
        label(g, tr("formula"), 15, 148, 120, CYAN);
        center(g, Component.literal("D"), 27, 175, 26, CYAN);
        center(g, Component.literal(f == FusionPlasmaFuel.DT ? "T" : f == FusionPlasmaFuel.D_HE3 ? "³He" : "D"),
                70, 175, 30, f == FusionPlasmaFuel.DT ? GOLD : PAPER);
        center(g, Component.literal("+"), 48, 195, 10, MUTED);
    }
}
