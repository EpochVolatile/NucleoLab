package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerInput;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 2D Accelerator Beam Profiler Screen: MWPC Multi-Wire & Triple-GEM 8x8 Heatmap. */
final class BeamProfiler2DScreen extends MachineScreen {
    private LabButton hvDown, hvUp, tensBtn, steerBtn, rateBtn, acqBtn;

    BeamProfiler2DScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "2D");
    }

    @Override protected void init() {
        super.init();
        hvDown = control(12, 30, 32, 16, Component.literal("-HV"), 0);
        hvUp = control(48, 30, 32, 16, Component.literal("+HV"), 1);
        tensBtn = control(84, 30, 52, 16, Component.empty(), 2);
        steerBtn = control(12, 50, 60, 16, Component.empty(), 3);
        rateBtn = control(76, 50, 60, 16, Component.empty(), 4);
        acqBtn = control(12, 70, 124, 18, Component.translatable("adv.nucleolab.beam.btn_acq"), 5);
    }

    @Override protected void updateControls() {
        int kind = v(0);
        int flags = v(4);
        tensBtn.active = kind == 1;
        tensBtn.setMessage(Component.translatable((flags & 1) != 0 ? "ui2.nucleolab.wire_ok" : "ui2.nucleolab.wire_sag"));
        steerBtn.setMessage(Component.translatable(v(2) == 10 ? "ui2.nucleolab.beam_ctr" : "ui2.nucleolab.off_axis"));
        rateBtn.setMessage(Component.literal((flags & 2) != 0 ? "1.2 MHz" : "50 kHz"));
        acqBtn.active = kind != 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int kind = v(0);
        int hv = v(1);
        double ox = (v(2) - 10) / 10.0;
        double oy = (v(3) - 10) / 10.0;
        int flags = v(4);
        boolean wireOk = (flags & 1) != 0;
        boolean mhz = (flags & 2) != 0;

        label(g, Component.translatable("ui2.nucleolab.slot_plane"), 16, 178, 34, CYAN);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 52, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 98, 178, 30, GREEN);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (kind == 0) {
            paragraph(g, font, Component.translatable("adv.nucleolab.beam.insert"), 12, 96, 124, 72, MUTED);
            center(g, Component.translatable("ui.nucleolab.insert_mwpc_gem"), px + pw / 2, py + 32, pw - 8, MUTED);
            return;
        }

        var tk = kind == 2 ? TrackerKind.TRIPLE_GEM : TrackerKind.MWPC_MULTIWIRE;
        var r = BeamTracker2DSimulator.evaluate(new TrackerInput(tk, hv, wireOk, ox, oy, mhz ? 1200.0 : 50.0));

        label(g, Readout.line("resolution", tk == TrackerKind.TRIPLE_GEM ? "GEM" : "MWPC", hv, Readout.number("%.2f", r.spatialResolutionMm())),
                12, 94, 124, r.sparkOrShortFault() ? ALERT : CYAN);
        label(g, Readout.line("centroid", Readout.number("%.2f", r.centroidX()), Readout.number("%.2f", r.centroidY())),
                12, 108, 124, r.beamCentered() ? GREEN : GOLD);
        label(g, Component.translatable("adv.nucleolab.beam.status." + r.statusCode()),
                12, 122, 124, (r.beamCentered() && !r.sparkOrShortFault() && !r.highRateSaturated()) ? GREEN : ALERT);
        paragraph(g, font, Component.translatable("adv.nucleolab.beam.hint"), 12, 136, 124, 38, MUTED);

        label(g, Component.translatable("ui.nucleolab.beam_heatmap_8x8"), px, 29, pw, CYAN);
        // Render 8x8 square heatmap centered in right panel
        int cell = 8;
        int gx = px + (pw - cell * 8) / 2;
        int gy = py + (ph - cell * 8) / 2;
        double[][] map = r.heatmap8x8();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int intensity = Math.clamp((int) Math.round(map[row][col] * 2.55), 0, 255);
                int rgb = r.sparkOrShortFault() ? (0xff000000 | (intensity << 16) | 0x201010)
                        : (0xff000000 | ((intensity / 3) << 16) | (intensity << 8) | Math.min(255, intensity + 40));
                g.fill(gx + col * cell, gy + row * cell, gx + (col + 1) * cell - 1, gy + (row + 1) * cell - 1, rgb);
            }
        }
        // Center alignment crosshair
        g.renderOutline(gx + 3 * cell, gy + 3 * cell, cell * 2, cell * 2, r.beamCentered() ? GREEN : GOLD);
    }
}
