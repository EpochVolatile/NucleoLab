package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.precision.NeutronOpticsSimulator;
import com.nucleolab.physics.precision.NeutronOpticsSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Cold-Neutron Scattering & Ni-58 Supermirror SANS Diffractometer Console. */
final class NeutronOpticsScreen extends MachineScreen {
    NeutronOpticsScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "λn", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 114, 64, 15, Component.translatable("p17.nucleolab.sans.btn_sample"), 0);
        control(80, 114, 64, 15, Component.translatable("p17.nucleolab.sans.btn_temp"), 1);
        control(12, 131, 64, 15, Component.translatable("p17.nucleolab.sans.btn_m4"), 2);
        control(80, 131, 64, 15, Component.translatable("p17.nucleolab.sans.btn_pol"), 3);
        control(12, 148, 132, 16, Component.translatable("p17.nucleolab.sans.btn_run"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int flags = v(0);
        boolean m4 = (flags & 1) != 0;
        boolean pol = (flags & 2) != 0;
        boolean mono = (flags & 4) != 0;
        var tgt = SampleTarget.values()[Math.floorMod(v(1), SampleTarget.values().length)];
        int tempK = Math.max(15, v(2));

        var res = NeutronOpticsSimulator.evaluate(new OpticsInput(tgt, tempK, m4, pol, mono));

        label(g, Component.translatable("p17.nucleolab.sans.tgt_" + tgt.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("p17.nucleolab.sans.lambda_t",
                String.format("%.2f", res.deBroglieAngstrom()), tempK), 12, 41, 134, GOLD);
        label(g, Component.translatable("p17.nucleolab.sans.gain_c",
                String.format("%.0f", res.guideFluxGain()),
                String.format("%.1f", res.criticalAngleMrad())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("p17.nucleolab.status." + res.statusCode()),
                12, 67, 134, 42, res.braggPeakResolved() ? GREEN : ALERT);

        // Right: Live Bragg / SANS Momentum-Transfer Diffraction Spectrum I(Q)!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("p17.nucleolab.sans.plot_title"), px + 4, py + 3, pw - 8, MUTED);
        double[] pat = menu.hall(7)!=29 ? res.diffractionRing24() :
                com.nucleolab.physics.precision.SpecimenReadings.scattering(tgt.ordinal(),res.deBroglieAngstrom(),
                        menu.hall(12)==0 ? menu.hall(9):0);
        if(menu.hall(7)==29)label(g,Component.translatable("lab.nucleolab.holders"),12,178,129,CYAN);
        for (int i = 0; i < pat.length; i++) {
            int bx = px + 6 + i * 6;
            int bh = Math.max(2, (int) Math.round(pat[i] * (ph - 22)));
            int col = res.braggPeakResolved() ? (pat[i] > 0.55 ? 0xFF34D399 : 0xFF38BDF8) : 0xFF64748B;
            g.fill(bx, py + ph - 5 - bh, bx + 4, py + ph - 5, col);
        }
        caption(g, Component.translatable("p17.nucleolab.sans.hint"));
    }
}
