package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 18 MeV Negative-Ion (H-) Medical Cyclotron Radioisotope Vault Console. */
final class MedicalCyclotronScreen extends MachineScreen {
    MedicalCyclotronScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "H⁻", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 110, 64, 15, Component.translatable("e19.nucleolab.cyc.btn_target"), 0);
        control(80, 110, 64, 15, Component.translatable("e19.nucleolab.cyc.btn_foil"), 1);
        control(12, 127, 64, 15, Component.translatable("e19.nucleolab.cyc.btn_cool"), 2);
        control(80, 127, 64, 15, Component.translatable("e19.nucleolab.cyc.btn_vault"), 3);
        control(12, 144, 64, 15, Component.translatable("e19.nucleolab.cyc.btn_beam"), 4);
        control(80, 144, 64, 15, Component.translatable("e19.nucleolab.cyc.btn_run"), 5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int tIdx = Math.floorMod(f & 3, IsotopeTarget.values().length);
        boolean foil = (f & 4) != 0;
        boolean cool = (f & 8) != 0;
        boolean vault = (f & 16) != 0;
        boolean mono = (f & 32) != 0;
        int curUa = v(1) <= 0 ? 80 : v(1);

        var target = IsotopeTarget.values()[tIdx];
        var res = MedicalCyclotronSimulator.evaluate(new CyclotronInput(target, foil, cool, vault, curUa, mono));

        label(g, Component.translatable("e19.nucleolab.cyc.target." + target.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("e19.nucleolab.cyc.eff_act",
                String.format("%.1f", res.extractionEfficiencyPct()),
                String.format("%.2f", res.producedActivityGBq())), 12, 41, 134, GOLD);
        label(g, Component.translatable("e19.nucleolab.cyc.temp_dose",
                String.format("%.0f", res.foilTempC()),
                String.format("%.2f", res.vaultExteriorUSvH())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable(menu.hall(0)==com.nucleolab.frontier.HallConsole.INCOMPLETE && res.batchReady()
                        ?"facility.nucleolab.pipe":empty(0) && menu.hall(11)==0?"facility.nucleolab.dry":
                        "e19.nucleolab.status." + res.statusCode()),
                12, 66, 134, 40, res.batchReady() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("e19.nucleolab.cyc.plot", curUa), px + 4, py + 3, pw - 8, MUTED);
        double[] curve = res.buildupCurve20();
        for (int i = 0; i < curve.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(curve[i] * (ph - 22)));
            int col = res.batchReady() ? (target == IsotopeTarget.AC225_ALPHA ? 0xFFA855F7 : 0xFF38BDF8) : 0xFFEF4444;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("e19.nucleolab.cyc.hint"));
    }
}
