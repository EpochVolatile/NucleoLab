package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.quantumbio.NuclearMriSimulator;
import com.nucleolab.physics.quantumbio.NuclearMriSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 3.0 Tesla Superconducting MRI / NMR Scanner Suite Console (Non-Ionizing 1H Larmor!). */
final class NuclearMriScreen extends MachineScreen {
    private static final double[] FIELDS = {1.5, 3.0, 7.0};

    NuclearMriScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "MRI", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 110, 64, 15, Component.translatable("q21.nucleolab.mri.btn_seq"), 0);
        control(80, 110, 64, 15, Component.translatable("q21.nucleolab.mri.btn_field"), 1);
        control(12, 127, 64, 15, Component.translatable("q21.nucleolab.mri.btn_lhe"), 2);
        control(80, 127, 64, 15, Component.translatable("q21.nucleolab.mri.btn_cage"), 3);
        control(12, 144, 64, 15, Component.translatable("q21.nucleolab.mri.btn_ferro"), 4);
        control(80, 144, 64, 15, Component.translatable("q21.nucleolab.mri.btn_run"), 5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int sIdx = Math.floorMod(f & 3, PulseSequence.values().length);
        int bIdx = Math.floorMod((f >> 2) & 3, FIELDS.length);
        boolean lhe = (f & 16) != 0;
        boolean cage = (f & 32) != 0;
        boolean ferro = (f & 64) != 0;
        boolean mono = (f & 128) != 0;

        var seq = PulseSequence.values()[sIdx];
        double b0 = FIELDS[bIdx];
        var res = NuclearMriSimulator.evaluate(new MriInput(seq, b0, lhe, cage, ferro, mono));

        label(g, Component.translatable("q21.nucleolab.mri.seq." + seq.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("q21.nucleolab.mri.larmor",
                String.format("%.1f", b0), String.format("%.2f", res.larmorFreqMHz())), 12, 41, 134, GOLD);
        label(g, Component.translatable("q21.nucleolab.mri.contrast",
                String.format("%.0f", res.whiteMatterSignal() * 100.0),
                String.format("%.0f", res.csfFluidSignal() * 100.0)), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("q21.nucleolab.status." + res.statusCode()),
                12, 66, 134, 40, res.scanDiagnostic() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("q21.nucleolab.mri.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] fid = res.fidEchoCurve20();
        for (int i = 0; i < fid.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(fid[i] * (ph - 22)));
            int col = res.scanDiagnostic() ? (i >= 9 && i <= 13 ? 0xFFFACC15 : 0xFF38BDF8) : 0xFFEF4444;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("q21.nucleolab.mri.hint"));
    }
}
