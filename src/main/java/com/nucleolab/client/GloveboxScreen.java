package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.DetectorFault;
import com.nucleolab.physics.detector.PhotodetectorType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Dry Inert Glovebox for optical silicone coupling, Al/Be hermetic sealing, and PMT/SiPM mounting. */
final class GloveboxScreen extends MachineScreen {
    private LabButton assembleBtn;

    GloveboxScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "GLOVE");
    }

    @Override protected void init() {
        super.init();
        assembleBtn = control(14, 190, 90, 22, Component.translatable("detector.nucleolab.btn.assemble"), 0);
    }

    @Override protected void updateControls() {
        assembleBtn.active = v(9) != 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean hasCrystal = v(0) != 0;
        int pdOrd = Math.max(0, Math.min(PhotodetectorType.values().length - 1, v(1)));
        var sensor = PhotodetectorType.values()[pdOrd];
        boolean coupled = v(2) != 0;
        boolean sealed = v(3) != 0;
        boolean lightTight = v(4) != 0;
        double fwhm = v(5) / 10.0;
        int collPct = v(6);
        int npe = v(7);
        int faultOrd = Math.max(0, Math.min(DetectorFault.values().length - 1, v(8)));
        var fault = DetectorFault.values()[faultOrd];

        label(g, Component.translatable("detector.nucleolab.glove.title"), 14, 32, 122, CYAN);
        label(g, Component.translatable(coupled ? "detector.nucleolab.glove.grease_ok" : "detector.nucleolab.glove.grease_no"),
                14, 48, 122, coupled ? GREEN : GOLD);
        label(g, Component.translatable(sealed ? "detector.nucleolab.glove.seal_ok" : "detector.nucleolab.glove.seal_no"),
                14, 62, 122, sealed ? GREEN : GOLD);
        label(g, Component.translatable(lightTight ? "detector.nucleolab.glove.dark_ok" : "detector.nucleolab.glove.dark_no"),
                14, 76, 122, lightTight ? GREEN : GOLD);
        label(g, Component.translatable("detector.nucleolab.sensor." + sensor.id),
                14, 92, 122, sensor == PhotodetectorType.NONE ? ALERT : PAPER);

        paragraph(g, font, Component.translatable("detector.nucleolab.glove.slot_hint"), 14, 110, 122, 38, MUTED);

        int rx = 154, rw = 150;
        label(g, Component.translatable("detector.nucleolab.glove.preview"), rx, 32, rw, GOLD);
        if (hasCrystal && sensor != PhotodetectorType.NONE) {
            label(g, fmt("FWHM @ 662 keV: %s", fwhm >= 99.0 ? "--" : String.format(java.util.Locale.ROOT, "%.1f%%", fwhm)),
                    rx, 48, rw, fwhm < 10.0 ? GREEN : fwhm < 18.0 ? GOLD : ALERT);
            label(g, fmt("Light Coll: %d%%  ·  Npe: %d", collPct, npe), rx, 62, rw, CYAN);
            bar(g, rx, 76, rw, Math.min(1.0, collPct / 100.0), coupled ? CYAN : GOLD);
            label(g, Component.translatable("detector.nucleolab.fault." + fault.id),
                    rx, 88, rw, fault == DetectorFault.READY ? GREEN : ALERT);
            paragraph(g, font, Component.translatable("detector.nucleolab.glove.tip"), rx, 102, rw, 34, MUTED);
        } else {
            paragraph(g, font, Component.translatable("detector.nucleolab.glove.empty"), rx, 48, rw, 80, PAPER);
        }
    }
}
