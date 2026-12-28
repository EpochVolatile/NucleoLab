package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.centennial.TritiumFuelCycleSimulator;
import com.nucleolab.physics.centennial.TritiumFuelCycleSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Fusion Tritium Breeding (6Li(n,α)T) & 24 K Cryogenic Isotope Distillation Tower Console (15.0.0). */
final class TritiumFuelPlantScreen extends MachineScreen {
    TritiumFuelPlantScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "24 K", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("c15.nucleolab.tritium.btn_li6"), 0);
        control(80, 122, 64, 16, Component.translatable("c15.nucleolab.tritium.btn_pdag"), 1);
        control(12, 140, 64, 16, Component.translatable("c15.nucleolab.tritium.btn_temp"), 2);
        control(80, 140, 64, 16, Component.translatable("c15.nucleolab.tritium.btn_zrco"), 3);
        control(12, 158, 132, 16, Component.translatable("c15.nucleolab.tritium.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int enr = Math.max(7, v(0));
        int tK = Math.max(15, v(1));
        int flags = v(2);
        boolean pdAg = (flags & 1) != 0;
        boolean zrco = (flags & 2) != 0;
        boolean pebbles = (flags & 4) != 0;
        boolean mono = (flags & 8) != 0;

        var res = TritiumFuelCycleSimulator.evaluate(new FuelPlantInput(enr, pdAg, tK, zrco, pebbles, mono));

        label(g, Component.translatable("c15.nucleolab.tritium.enr", enr, tK), 12, 28, 134, CYAN);
        label(g, Component.translatable("c15.nucleolab.tritium.tbr",
                String.format("%.2f", res.tritiumBreedingRatio()),
                String.format("%.1f", res.dtPurityPct())), 12, 42, 134, res.tritiumBreedingRatio() >= 1.05 ? GREEN : ALERT);
        label(g, Component.translatable("c15.nucleolab.tritium.yield",
                String.format("%.0f", res.tritiumGramsPerDay())), 12, 54, 134, GOLD);
        paragraph(g, font, Component.translatable("c15.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.fuelCycleClosed() ? GREEN : ALERT);

        // Right: Live 6-Isotopologue Cryo-Distillation Column Chart (H2, HD, HT, D2, DT, T2)!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("c15.nucleolab.tritium.col_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] iso = res.isotopologue6();
        int[] cols = {0xFF64748B, 0xFF94A3B8, 0xFFA855F7, 0xFF38BDF8, 0xFF22C55E, 0xFFFACC15};
        for (int i = 0; i < 6; i++) {
            int bx = px + 14 + i * 22;
            int bh = (int) Math.round(Math.clamp(iso[i] / 0.50, 0.0, 1.0) * 54.0);
            g.fill(bx, py + ph - 12 - bh, bx + 14, py + ph - 12, cols[i]);
        }
        label(g, Component.translatable("c15.nucleolab.tritium.iso_labels"), px + 12, py + ph - 10, pw - 16, MUTED);
        caption(g, Component.translatable("c15.nucleolab.tritium.hint"));
    }
}
