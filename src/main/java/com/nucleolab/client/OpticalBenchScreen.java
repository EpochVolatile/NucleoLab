package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Console for Optical Cutting, Grinding, Polishing and BaSO4 Reflector Coating. */
final class OpticalBenchScreen extends MachineScreen {
    private LabButton polishBtn;

    OpticalBenchScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "OPT");
    }

    @Override protected void init() {
        super.init();
        polishBtn = control(16, 120, 118, 22, Component.translatable("detector.nucleolab.btn.polish"), 0);
    }

    @Override protected void updateControls() {
        polishBtn.active = v(0) != 0 && empty(2);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean hasIngot = v(0) != 0;
        int quality = v(1);
        boolean cracked = v(2) != 0;
        boolean polished = v(3) != 0;
        boolean coated = v(4) != 0;
        boolean hasBaso4 = v(5) != 0;
        int last = v(6);

        label(g, Component.translatable("detector.nucleolab.opt.header"), 16, 36, 118, CYAN);
        if (hasIngot) {
            label(g, Readout.line("quality", quality), 16, 54, 118, cracked ? ALERT : GREEN);
            bar(g, 16, 66, 118, quality / 100.0, cracked ? ALERT : CYAN);
            label(g, Component.translatable(polished ? "detector.nucleolab.tip.polished_yes" : "detector.nucleolab.tip.polished_no"),
                    16, 78, 118, polished ? GREEN : MUTED);
            label(g, Component.translatable(coated ? "detector.nucleolab.tip.reflector_yes" : "detector.nucleolab.tip.reflector_no"),
                    16, 92, 118, coated ? GREEN : MUTED);
        } else {
            paragraph(g, font, Component.translatable("detector.nucleolab.opt.empty"), 16, 54, 118, 48, MUTED);
        }

        label(g, Component.translatable("detector.nucleolab.slot.ingot"), 18, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.slot.baso4"), 52, 178, 42, hasBaso4 ? GREEN : GOLD);
        label(g, Component.translatable("detector.nucleolab.slot.out"), 109, 178, 28, CYAN);

        int rx = 154, rw = 150;
        paragraph(g, font, Component.translatable("detector.nucleolab.opt.physics"), rx, 34, rw, 74, PAPER);
        if (last == 1) label(g, Component.translatable("detector.nucleolab.opt.done_full"), rx, 114, rw, GREEN);
        else if (last == 2) label(g, Component.translatable("detector.nucleolab.opt.done_bare"), rx, 114, rw, GOLD);
        else if (last == 3) label(g, Component.translatable("detector.nucleolab.fault.crystal_cracked"), rx, 114, rw, ALERT);
    }
}
