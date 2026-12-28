package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.history.OkloNaturalReactorSimulator;
import com.nucleolab.physics.history.OkloNaturalReactorSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Oklo (Gabon, 1.7 Ga) Natural Nuclear Fission Reactor Console. */
final class OkloNaturalReactorScreen extends MachineScreen {
    OkloNaturalReactorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "Ga", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("h16.nucleolab.oklo.btn_era"), 0);
        control(80, 122, 64, 16, Component.translatable("h16.nucleolab.oklo.btn_h2o"), 1);
        control(12, 140, 64, 16, Component.translatable("h16.nucleolab.oklo.btn_clay"), 2);
        control(80, 140, 64, 16, Component.translatable("h16.nucleolab.oklo.btn_run"), 3);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int flags = v(0);
        boolean h2o = (flags & 1) != 0;
        boolean clay = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;
        double ageGa = v(1) / 10.0;

        var res = OkloNaturalReactorSimulator.evaluate(new OkloInput(ageGa, h2o, clay, mono));

        label(g, Component.translatable("h16.nucleolab.oklo.era_enr",
                String.format("%.1f", ageGa), String.format("%.2f", res.u235EnrichmentPercent())), 12, 28, 134, CYAN);
        label(g, Component.translatable("h16.nucleolab.oklo.keff_pwr",
                String.format("%.3f", res.kEff()), String.format("%.0f", res.thermalPowerKw())), 12, 42, 134,
                res.naturalCriticalityAchieved() ? GREEN : GOLD);
        label(g, Component.translatable("h16.nucleolab.oklo.nd_mig",
                String.format("%.1f", res.nd142NaturalFractionPercent()),
                String.format("%.1f", res.fissionProductMigrationMeters())), 12, 54, 134, PAPER);
        paragraph(g, font, Component.translatable("h16.nucleolab.status." + res.statusCode()),
                12, 70, 134, 46, res.clayContainmentVerified() ? GREEN : ALERT);

        // Right: Live 24-Bin Natural Geyser Thermal Pulse Chart (30 min ON / 150 min OFF!)
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("h16.nucleolab.oklo.pulse_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] pulse = res.thermalPulse24();
        for (int i = 0; i < pulse.length; i++) {
            int bx = px + 6 + i * 6;
            int bh = Math.max(2, (int) Math.round(pulse[i] * (ph - 22)));
            int col = pulse[i] > 0.60 ? 0xFF22C55E : (pulse[i] > 0.25 ? 0xFF38BDF8 : 0xFF334155);
            g.fill(bx, py + ph - 5 - bh, bx + 4, py + ph - 5, col);
        }
        caption(g, Component.translatable("h16.nucleolab.oklo.hint"));
    }
}
