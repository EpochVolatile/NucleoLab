package com.nucleolab.client;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Semiconductor Cleanroom Lithography, Metallization, Passivation & Packaging Bench Screen. */
final class SemiconductorFabScreen extends MachineScreen {
    private LabButton fabBtn, cleanBtn, auBtn, rhoBtn, leakBtn;

    SemiconductorFabScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "FAB");
    }

    @Override protected void init() {
        super.init();
        cleanBtn = control(12, 32, 60, 16, Component.empty(), 1);
        auBtn = control(76, 32, 60, 16, Component.empty(), 2);
        rhoBtn = control(12, 52, 60, 16, Component.empty(), 3);
        leakBtn = control(76, 52, 60, 16, Component.empty(), 4);
        fabBtn = control(12, 74, 124, 18, Component.translatable("detector.nucleolab.semi.btn_fab"), 0);
    }

    @Override protected void updateControls() {
        cleanBtn.setMessage(Component.translatable(v(0) != 0 ? "ui2.nucleolab.clean_ok" : "ui2.nucleolab.touched_err"));
        auBtn.setMessage(Component.literal("Au:" + v(1) + "nm"));
        rhoBtn.setMessage(Component.translatable(v(2) != 0 ? "ui2.nucleolab.hi_rho" : "ui2.nucleolab.lo_rho"));
        leakBtn.setMessage(Component.translatable(v(3) != 0 ? "ui2.nucleolab.leak_ok" : "ui2.nucleolab.unseal_err"));
        fabBtn.active = !empty(0) && !empty(1) && empty(5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        label(g, Component.translatable("detector.nucleolab.semi.fab_slots"), 12, 144, 126, MUTED);

        var wafer = menu.getSlot(0).getItem();
        String tierKey = wafer.is(DetectorContent.N_TYPE_SILICON_WAFER.get()) ? "sbd"
                : wafer.is(DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER.get()) ? "pin"
                : (wafer.is(DetectorContent.SC_CVD_DIAMOND_WAFER.get()) || wafer.is(DetectorContent.POLY_CVD_DIAMOND_WAFER.get()))
                ? "diamond" : "empty";

        label(g, Component.translatable(empty(2)
                ? "detector.nucleolab.semi.pass_no" : "detector.nucleolab.semi.pass_ok"),
                12, 98, 124, empty(2) ? GOLD : GREEN);
        label(g, Component.translatable(empty(3)
                ? "detector.nucleolab.gas.guard_missing" : "detector.nucleolab.gas.guard_ok"),
                12, 110, 124, empty(3) ? ALERT : GREEN);
        label(g, Component.translatable(empty(4)
                ? "detector.nucleolab.gas.ins_no" : "detector.nucleolab.gas.ins_ok"),
                12, 122, 124, empty(4) ? ALERT : GREEN);

        int px = 152, py = 30, pw = 154;
        label(g, Component.translatable("detector.nucleolab.semi.fab_header"), px, py, pw, CYAN);
        paragraph(g, font, Component.translatable("detector.nucleolab.semi.hint_" + tierKey),
                px, py + 16, pw, 102, PAPER);
    }
}
