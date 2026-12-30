package com.nucleolab.client;

import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.HpgeDetectorSimulator;
import com.nucleolab.sample.SampleContent;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * 77 K Liquid-Nitrogen Cooled HPGe Semiconductor Spectrometer Screen.
 * Supports toggling between the full 0-2048 keV ultra-sharp gamma spectrum and the
 * 180-192 keV high-resolution doublet zoom window comparing HPGe (~0.85 keV FWHM)
 * against a broad ghosted NaI(Tl) (~22 keV FWHM) curve to resolve U-235 vs Ra-226!
 */
final class HpgeSpectrometerScreen extends MachineScreen {
    private static final int VIOLET = 0xffc084fc;
    private boolean zoomDoublet = true;
    private LabButton hvBtn, idBtn, zoomBtn, typeBtn, cryoBtn, vacBtn;

    HpgeSpectrometerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "HPGe");
    }

    @Override protected void init() {
        super.init();
        hvBtn = control(12, 114, 124, 16, Component.empty(), 0);
        idBtn = control(12, 134, 124, 16, Component.translatable("detector.nucleolab.mca.identify"), 1);
        typeBtn = control(12, 154, 40, 14, Component.empty(), 2);
        cryoBtn = control(54, 154, 40, 14, Component.empty(), 3);
        vacBtn = control(96, 154, 40, 14, Component.empty(), 4);
        zoomBtn = addRenderableWidget(new LabButton(leftPos + 252, topPos + 28, 56, 14,
                Component.translatable("ui2.nucleolab.hpge_zoom"), false, b -> {
            zoomDoublet = !zoomDoublet;
            b.setMessage(Component.translatable(zoomDoublet ? "ui2.nucleolab.hpge_zoom" : "ui2.nucleolab.hpge_full"));
        }));
    }

    @Override protected void updateControls() {
        double tempK = v(0) / 10.0;
        boolean hv = v(2) != 0;
        boolean valid = v(3) != 0;
        boolean vac = v(6) != 0;
        boolean cold = vac && tempK <= HpgeDetectorSimulator.MAX_OPERATING_TEMP_K;
        hvBtn.setMessage(Component.translatable(hv
                ? "detector.nucleolab.hpge.hv_on" : cold
                ? "detector.nucleolab.hpge.hv_off" : "detector.nucleolab.hpge.hv_locked"));
        hvBtn.active = valid && cold;
        idBtn.active = valid && cold && hv && !empty(1);
        typeBtn.setMessage(Component.translatable(v(7) == 0 ? "ui2.nucleolab.hpge_p" : "ui2.nucleolab.hpge_n"));
        cryoBtn.setMessage(Component.translatable(v(8) == 0 ? "ui2.nucleolab.cryo_ln2" : "ui2.nucleolab.cryo_elec"));
        vacBtn.setMessage(Component.translatable(vac ? "ui2.nucleolab.vac_ok" : "ui2.nucleolab.vac_pump"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        double tempK = v(0) / 10.0;
        int ln2 = v(1);
        boolean hv = v(2) != 0;
        boolean valid = v(3) != 0;
        boolean shielded = v(4) != 0;
        int stIdx = Math.max(0, Math.min(HpgeCryostatBlockEntity.STATUS.size() - 1, v(5)));
        String status = HpgeCryostatBlockEntity.STATUS.get(stIdx);
        boolean vac = v(6) != 0;
        var cType = HpgeDetectorSimulator.HpgeCrystalType.values()[Math.floorMod(v(7), 2)];
        var cMode = HpgeDetectorSimulator.HpgeCryoMode.values()[Math.floorMod(v(8), 2)];
        var cfg = new HpgeDetectorSimulator.HpgeDewarConfig(cType, cMode, vac, true, true);

        label(g, Component.translatable("detector.nucleolab.hpge.slot_ln2"), 12, 178, 30, CYAN);
        label(g, Component.translatable("detector.nucleolab.mca.slot_src"), 42, 178, 30, GOLD);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 71, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 110, 178, 28, GREEN);

        // Cryo telemetry on left pane
        boolean cold = vac && tempK <= HpgeDetectorSimulator.MAX_OPERATING_TEMP_K;
        boolean flight = v(9) != 0;
        label(g, Component.translatable("detector.nucleolab.hpge.status." +
                        (flight && "ready_77k".equals(status) ? "orbital" : status)),
                12, 31, 124, cold && valid ? (flight ? VIOLET : GREEN) : ALERT);
        label(g, fmt("Ge: %.1f K · %s", tempK, vac ? Readout.text("vacuum") : Readout.text("vacuum_loss")), 12, 44, 124, cold ? CYAN : ALERT);
        bar(g, 12, 56, 124, ln2 / (double) HpgeCryostatBlockEntity.MAX_LN2_MB, CYAN);

        var sampleComp = menu.getSlot(1).getItem().get(SampleContent.COMPONENT.get());
        Map<String, Double> comp = sampleComp != null ? sampleComp.composition() : Map.of();
        var res = HpgeDetectorSimulator.simulate(tempK, hv && valid, shielded, cfg, comp, flight);

        Component leakText = res.thermalLeakageNanoAmps() > 999.0
                ? Readout.line("leak_high", Readout.number("%.1e", res.thermalLeakageNanoAmps()))
                : Readout.line("leak", Readout.number("%.2f", res.thermalLeakageNanoAmps()));
        label(g, leakText, 12, 64, 124, cold ? GREEN : ALERT);
        label(g, cold && valid ? fmt("662 · %.2f keV / %.3f%%", res.fwhmKeVAt662(), res.fwhmPercentAt662())
                        : Component.literal("ΔE (662 keV)  —"),
                12, 76, 124, cold && valid ? VIOLET : MUTED);
        label(g, Component.translatable(shielded
                ? "detector.nucleolab.hpge.vault" : "detector.nucleolab.hpge.bare"),
                12, 88, 124, shielded ? GREEN : GOLD);
        String idStr = res.identifiedNuclideId().isEmpty()
                ? "ID  —"
                : "ID: " + res.identifiedNuclideId().toUpperCase(Locale.ROOT);
        label(g, Component.literal(idStr), 12, 100, 124,
                !res.identifiedNuclideId().isEmpty() ? GREEN : (cold ? CYAN : ALERT));

        // Right pane: Ultra-High-Resolution HPGe Spectrum / 180-192 keV Doublet Zoom
        int px = 152, py = 45, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        boolean showZoom = zoomDoublet && (res.doubletResolved() || comp.isEmpty());
        label(g, Component.translatable(showZoom ? "ui2.nucleolab.hpge_doublet" : "ui2.nucleolab.hpge_range"),
                px, 30, 98, VIOLET);

        if (!res.hvBiasEngaged()) {
            center(g, Component.translatable(!valid ? "detector.nucleolab.hpge.status." + status : cold
                    ? "detector.nucleolab.hpge.engage_hv" : "detector.nucleolab.hpge.cool_first"),
                    px + pw / 2, py + 32, pw - 8, cold ? GOLD : ALERT);
            return;
        }

        if (showZoom) {
            // Draw ghosted broad NaI(Tl) reference envelope in amber so the 35x resolution leap is unmistakable!
            double maxVal = 40.0;
            for (double c : res.doubletZoom120()) if (c > maxVal) maxVal = c;
            for (double c : res.naiReferenceZoom120()) if (c > maxVal) maxVal = c;

            var plot = new Plot(g);
            for (int i = 0; i < HpgeDetectorSimulator.ZOOM_BINS - 1; i++) {
                double x1 = px + 2 + i * (pw - 4) / (double) (HpgeDetectorSimulator.ZOOM_BINS - 1);
                double x2 = px + 2 + (i + 1) * (pw - 4) / (double) (HpgeDetectorSimulator.ZOOM_BINS - 1);
                double ny1 = py + ph - 2 - (res.naiReferenceZoom120()[i] / maxVal) * (ph - 8);
                double ny2 = py + ph - 2 - (res.naiReferenceZoom120()[i + 1] / maxVal) * (ph - 8);
                plot.stroke(x1, ny1, x2, ny2, 1.1, 0x88ffc969);
                double hy1 = py + ph - 2 - (res.doubletZoom120()[i] / maxVal) * (ph - 8);
                double hy2 = py + ph - 2 - (res.doubletZoom120()[i + 1] / maxVal) * (ph - 8);
                plot.stroke(x1, hy1, x2, hy2, 1.6, VIOLET);
            }
            // Reference hairline markers at U-235 (185.7) and Ra-226 (186.2)
            int ux = px + 2 + (int) Math.round((185.715 - 180.0) / 12.0 * (pw - 4));
            int rx = px + 2 + (int) Math.round((186.211 - 180.0) / 12.0 * (pw - 4));
            g.fill(ux, py + 2, ux + 1, py + ph - 2, 0x6655ffaa);
            g.fill(rx, py + 2, rx + 1, py + ph - 2, 0x66ff6688);
            label(g, Component.literal("U235:185.7  Ra226:186.2"), px + 4, py + 3, pw - 8, GOLD);
            label(g, Component.translatable("ui.nucleolab.hpge_vs_nai_legend",
                    String.format(Locale.ROOT, "%.2f", res.fwhmKeVAt186())), px, py + ph + 4, pw, MUTED);
        } else {
            double maxVal = 40.0;
            for (double c : res.fullSpectrum256()) if (c > maxVal) maxVal = c;
            for (int sx = 0; sx < pw - 2; sx++) {
                int b0 = sx * 256 / (pw - 2);
                int b1 = Math.min(255, (sx + 1) * 256 / (pw - 2));
                double val = 0.0;
                for (int b = b0; b <= b1; b++) val = Math.max(val, res.fullSpectrum256()[b]);
                int h = Math.max(0, Math.min(ph - 3, (int) Math.round((val / maxVal) * (ph - 4))));
                if (h > 0) g.fill(px + 1 + sx, py + ph - 1 - h, px + 2 + sx, py + ph - 1, VIOLET);
            }
            if (!res.peaks().isEmpty()) {
                var top = res.peaks().get(0);
                label(g, fmt("%.2f keV · R662 %.3f%%", top.energyKeV(), res.fwhmPercentAt662()),
                        px, py + ph + 4, pw, GREEN);
            } else {
                label(g, Component.translatable("ui.nucleolab.hpge_77k_baseline"), px, py + ph + 4, pw, CYAN);
            }
        }
    }
}
