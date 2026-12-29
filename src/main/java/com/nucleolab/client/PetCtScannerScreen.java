package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Clinical TOF PET/CT & SPECT 2D Axial Tomograph Console (with live 8x8 reconstructed slice heatmap!). */
final class PetCtScannerScreen extends MachineScreen {
    PetCtScannerScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "PET/CT", true);
    }

    private LabButton modalityButton;
    @Override protected void updateControls() { modalityButton.active=menu.hall(7)==0; }

    @Override protected void init() {
        super.init();
        modalityButton=control(12, 122, 64, 16, Component.translatable("med11.nucleolab.pet.btn_mod"), 0);
        control(80, 122, 64, 16, Component.translatable("med11.nucleolab.pet.btn_crys"), 1);
        control(12, 140, 64, 16, Component.translatable("med11.nucleolab.pet.btn_ct"), 2);
        control(80, 140, 64, 16, Component.translatable("med11.nucleolab.pet.btn_coin"), 3);
        control(12, 158, 64, 16, Component.translatable("med11.nucleolab.pet.btn_win"), 4);
        control(80, 158, 64, 16, Component.translatable("med11.nucleolab.pet.btn_scan"), 5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var mod = ImagingModality.values()[Math.floorMod(v(0), 2)];
        var crys = PetCrystal.values()[Math.floorMod(v(1), 2)];
        double winNs = Math.max(1.0, v(2) / 10.0);
        int flags = v(3);
        boolean ctOn = (flags & 1) != 0;
        boolean coinOn = (flags & 2) != 0;
        boolean hasPos = (flags & 4) != 0;
        boolean hasSp = (flags & 8) != 0;
        boolean mono = (flags & 16) != 0;

        var res = PetSpectTomographSimulator.evaluate(new ScanInput(
                mod, crys, hasPos, hasSp, ctOn, coinOn, winNs, mono));

        boolean measured=v(4)!=0 && res.diagnosticQualified();
        boolean missingBatch=menu.hall(12)==4 && (menu.hall(7)==1 || menu.hall(7)==3);
        // Model previews remain available for comparing settings before acquisition.
        label(g, Component.translatable(mod == ImagingModality.TOF_PET_CT
                ? "med11.nucleolab.pet.header_pet" : "med11.nucleolab.pet.header_spect"), 12, 28, 134, CYAN);
        label(g, Component.translatable("med11.nucleolab.pet.sens",
                String.format("%.3f", res.sensitivityPct())), 12, 42, 134, PAPER);
        label(g, Component.translatable("med11.nucleolab.pet.fwhm",
                String.format("%.1f", res.spatialResolutionMm()),
                String.format("%.2f", res.tofSnrGain())), 12, 54, 134, GOLD);
        label(g, Component.translatable("med11.nucleolab.pet.contrast",
                String.format("%.1f", res.tumorContrastRatio()),
                String.format("%.1f", winNs)), 12, 66, 134, CYAN);
        label(g, Component.translatable("med11.nucleolab.pet.flags",
                flag(ctOn),flag(coinOn)),12,78,134,MUTED);
        String state=missingBatch?(menu.hall(7)==1?"med11.nucleolab.pet.f18":"med11.nucleolab.pet.tc99m"):
                res.diagnosticQualified()&&!measured?"med11.nucleolab.pet.pending":"med11.nucleolab.status."+res.statusKey();
        paragraph(g,font,Component.translatable(state),12,92,134,28,measured?GREEN:missingBatch?GOLD:res.diagnosticQualified()?CYAN:ALERT);

        // Right: Live 8x8 reconstructed axial slice heatmap + hint
        int px = 154, py = 32, pw = 152, ph = 92;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        int mx = px + 44, my = py + 14;
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                double val = res.slice8x8()[y * 8 + x];
                int col = val > 0.78 ? 0xFFFEF08A : val > 0.56 ? 0xFFF97316
                        : val > 0.36 ? 0xFFEF4444 : val > 0.20 ? 0xFF3B82F6 : 0xFF0F172A;
                g.fill(mx + x * 8, my + y * 8, mx + x * 8 + 7, my + y * 8 + 7, col);
            }
        }
        label(g,Component.translatable(measured?"med11.nucleolab.pet.slice_title":"med11.nucleolab.pet.preview"),
                px+4,py+3,pw-8,measured?GOLD:MUTED);
        caption(g, Component.translatable("med11.nucleolab.pet.hint"));
    }

    private static Component flag(boolean on) {
        return Component.translatable(on?"med11.nucleolab.pet.on":"med11.nucleolab.pet.off");
    }
}
