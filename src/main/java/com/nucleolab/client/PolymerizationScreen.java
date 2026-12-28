package com.nucleolab.client;

import com.nucleolab.detector.PolymerizationBenchBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.DetectorFault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Console for the Organic Plastic Polymerization & Liquid Scintillation (LSC) Prep Bench. */
final class PolymerizationScreen extends MachineScreen {
    private LabButton modeBtn, annealBtn, startBtn;

    PolymerizationScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "POLY");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(14, 34, 122, 20, Component.empty(), 1);
        control(14, 68, 24, 18, Component.literal("-6"), 2);
        control(112, 68, 24, 18, Component.literal("+6"), 3);
        annealBtn = control(14, 96, 122, 18, Component.empty(), 4);
        startBtn = control(14, 122, 122, 20, Component.translatable("detector.nucleolab.btn.polymerize"), 0);
    }

    @Override protected void updateControls() {
        boolean lsc = v(0) != 0;
        modeBtn.setMessage(Component.translatable(lsc
                ? "detector.nucleolab.mode.lsc" : "detector.nucleolab.mode.plastic"));
        annealBtn.setMessage(Component.translatable(v(2) != 0
                ? "detector.nucleolab.btn.anneal_on" : "detector.nucleolab.btn.anneal_off"));
        annealBtn.active = !lsc && v(3) == 0;
        startBtn.active = v(3) == 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean lsc = v(0) != 0;
        int tempC = v(1);
        boolean running = v(3) != 0;
        int prog = v(4);
        boolean inert = v(5) != 0;

        center(g, lsc ? Component.translatable("detector.nucleolab.lsc_ambient") : fmt("%d °C", tempC),
                75, 73, 70, tempC >= 70 && tempC <= 100 ? GREEN : GOLD);

        label(g, Component.translatable("detector.nucleolab.slot.styrene"), 13, 178, 28, MUTED);
        label(g, Component.translatable("detector.nucleolab.slot.fluor"), 41, 178, 28, MUTED);
        label(g, Component.translatable("detector.nucleolab.slot.gas"), 69, 178, 32, inert ? GREEN : GOLD);
        label(g, Component.translatable("detector.nucleolab.slot.out"), 111, 178, 26, CYAN);

        int rx = 154, rw = 150;
        label(g, Component.translatable(inert
                ? "detector.nucleolab.poly.inert_ok" : "detector.nucleolab.poly.oxygen_warn"),
                rx, 34, rw, inert ? GREEN : ALERT);
        bar(g, rx, 48, rw, running ? prog / (double) PolymerizationBenchBlockEntity.PROCESS_TICKS : 0.0, CYAN);
        paragraph(g, font, Component.translatable(lsc
                ? "detector.nucleolab.poly.desc_lsc" : "detector.nucleolab.poly.desc_plastic"),
                rx, 60, rw, 52, PAPER);

        int faultOrd = v(6);
        if (faultOrd > 0 && faultOrd < DetectorFault.values().length) {
            label(g, Component.translatable("detector.nucleolab.fault." + DetectorFault.values()[faultOrd].id),
                    rx, 118, rw, GOLD);
        }
    }
}
