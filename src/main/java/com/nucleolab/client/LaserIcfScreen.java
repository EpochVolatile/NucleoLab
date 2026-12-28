package com.nucleolab.client;

import com.nucleolab.fusionlab.LaserIcfControllerBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * Control console for the 1:1 11x11x11 Laser ICF Target Chamber (NIF / SG-III / LMJ scale),
 * highlighting Indirect Gold Hohlraum vs Direct Drive symmetry and contrasting scientific
 * Q_target = E_fus / E_laser (> 1 ignition) against engineering wall-plug Q_wall (~0.01).
 */
public final class LaserIcfScreen extends MachineScreen {
    private static final int VIOLET = 0xffc78cff;
    private LabButton modeBtn, fuelBtn, fireBtn;

    public LaserIcfScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "EXPERIMENTAL  /  ICF");
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("icf.nucleolab." + key, args);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(152, 28, 92, 16, tr("mode.indirect"), 0);
        fuelBtn = control(247, 28, 59, 16, Component.literal("D–T ↻"), 1);
        control(152, 48, 16, 16, Component.literal("−"), 2);
        control(226, 48, 16, 16, Component.literal("+"), 3);
        fireBtn = control(246, 48, 60, 16, tr("fire"), 4);
    }

    @Override protected void updateControls() {
        modeBtn.setMessage(tr(v(0) == 0 ? "mode.indirect" : "mode.direct"));
        var f = FusionPlasmaFuel.values()[Math.clamp(v(1), 0, FusionPlasmaFuel.values().length - 1)];
        fuelBtn.setMessage(Component.literal(f == FusionPlasmaFuel.DT ? "D–T ↻"
                : f == FusionPlasmaFuel.D_HE3 ? "D–³He ↻" : "D–D ↻"));
        fireBtn.active = v(3) == 0 || v(3) == 2 || v(3) == 3;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        String status = LaserIcfControllerBlockEntity.STATUS.get(
                Math.clamp(v(3), 0, LaserIcfControllerBlockEntity.STATUS.size() - 1));
        double laserMJ = v(2) / 100.0;
        double yieldMJ = v(7) / 100.0;
        double wallMJ = v(8);
        double qTarget = v(9) / 1000.0;
        double qWall = v(10) / 10000.0;
        double symPct = v(11) / 10.0;
        boolean ignited = v(13) == 1;

        center(g, fmt("%.2f MJ", laserMJ), 197, 52, 56, VIOLET);
        int sig = v(3) >= 4 ? ALERT : ignited ? GREEN : GOLD;
        label(g, tr("status." + status), 153, 70, 95, sig);
        label(g, tr("shots", v(15)), 250, 70, 56, PAPER);

        label(g, tr("beams_caps", v(4), v(5)), 153, 84, 152, CYAN);
        label(g, tr("symmetry", fmt("%.1f%%", symPct)), 153, 97, 152, symPct >= 85 ? GREEN : GOLD);
        label(g, tr("charge"), 153, 110, 58, MUTED);
        bar(g, 212, 112, 92, Math.min(1.0, v(6) / 1000.0), v(6) >= 1000 ? GREEN : VIOLET);
        label(g, tr("note_wall"), 153, 124, 152, MUTED);

        // Left chamber diagnostic diagram & Q_target vs Q_wall visual bar comparison
        g.fill(14, 28, 138, 124, INK);
        g.renderOutline(14, 28, 124, 96, LINE);
        center(g, tr("title_chamber"), 76, 33, 118, VIOLET);

        label(g, fmt("E_laser  %.2f MJ", laserMJ), 20, 48, 114, VIOLET);
        label(g, fmt("E_fus    %.2f MJ", yieldMJ), 20, 60, 114, ignited ? GREEN : GOLD);
        label(g, fmt("E_wall   %.0f MJ", wallMJ), 20, 72, 114, ALERT);

        // Explicit side-by-side Q_target vs Q_wall bars
        label(g, fmt("Q_target %.2f", qTarget), 20, 88, 66, ignited ? GREEN : GOLD);
        bar(g, 88, 90, 44, Math.min(1.0, qTarget / 2.0), ignited ? GREEN : GOLD);
        label(g, fmt("Q_wall   %.4f", qWall), 20, 102, 66, ALERT);
        bar(g, 88, 104, 44, Math.min(1.0, qWall / 0.1), ALERT);
        label(g, fmt("P_peak   %d GBar", v(12)), 20, 113, 114, CYAN);

        // Bottom left fuel slots
        var f = FusionPlasmaFuel.values()[Math.clamp(v(1), 0, FusionPlasmaFuel.values().length - 1)];
        label(g, tr("capsule"), 15, 134, 120, PAPER);
        label(g, tr(v(0) == 0 ? "hohlraum_active" : "direct_active"), 15, 148, 120, GOLD);
        center(g, Component.literal("D"), 27, 175, 26, CYAN);
        center(g, Component.literal(f == FusionPlasmaFuel.DT ? "T" : f == FusionPlasmaFuel.D_HE3 ? "³He" : "D"),
                70, 175, 30, f == FusionPlasmaFuel.DT ? VIOLET : GOLD);
        center(g, Component.literal("+"), 48, 195, 10, MUTED);
    }
}
