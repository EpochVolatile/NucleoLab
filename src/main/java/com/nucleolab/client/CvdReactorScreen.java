package com.nucleolab.client;

import com.nucleolab.detector.CvdReactorBlockEntity;
import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Console for the 3x3x3 Microwave Plasma CVD Diamond Reactor (scCVD vs pCVD synthesis). */
final class CvdReactorScreen extends MachineScreen {
    private static final int PLASMA = 0xffe879f9;
    private LabButton startBtn;

    CvdReactorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "CVD");
    }

    @Override protected void init() {
        super.init();
        control(12, 54, 24, 16, Component.literal("-1%"), 1);
        control(112, 54, 24, 16, Component.literal("+1%"), 2);
        control(12, 76, 24, 16, Component.literal("-30"), 3);
        control(112, 76, 24, 16, Component.literal("+30"), 4);
        startBtn = control(12, 102, 124, 18, Component.translatable("detector.nucleolab.cvd.btn_grow"), 0);
    }

    @Override protected void updateControls() {
        boolean running = v(2) != 0;
        boolean valid = v(5) != 0;
        startBtn.active = valid && !running && empty(2);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int ch4 = v(0);
        int tempC = v(1);
        int progress = v(3);
        int fe = v(4);
        boolean valid = v(5) != 0;
        int stIdx = Math.max(0, Math.min(CvdReactorBlockEntity.STATUS.size() - 1, v(6)));
        String status = CvdReactorBlockEntity.STATUS.get(stIdx);
        boolean willBeSc = v(7) != 0;

        label(g, Component.translatable("detector.nucleolab.cvd.status." + status),
                12, 31, 124, valid ? (status.equals("depositing") ? PLASMA : GREEN) : ALERT);
        center(g, fmt("CH4/H2: %d%%", ch4), 74, 58, 70, ch4 <= 4 ? CYAN : ALERT);
        center(g, fmt("%d °C", tempC), 74, 80, 70, (tempC >= 800 && tempC <= 950) ? GOLD : ALERT);

        bar(g, 12, 126, 124, progress / 100.0, PLASMA);
        label(g, fmt("FE: %d / 24000", fe), 12, 136, 124, fe >= CvdReactorBlockEntity.ENERGY_PER_TICK ? GREEN : GOLD);

        label(g, Component.translatable("detector.nucleolab.cvd.slot_gas"), 16, 178, 36, CYAN);
        label(g, Component.translatable("detector.nucleolab.cvd.slot_seed"), 52, 178, 36, PLASMA);
        label(g, Component.translatable("detector.nucleolab.slot.out"), 108, 178, 30, GREEN);

        // Right diagnostic panel
        int px = 152, py = 30, pw = 154;
        label(g, Component.translatable("detector.nucleolab.cvd.header"), px, py, pw, PLASMA);
        label(g, Component.translatable(willBeSc
                ? "detector.nucleolab.cvd.predict_sc" : "detector.nucleolab.cvd.predict_poly"),
                px, py + 15, pw, willBeSc ? GREEN : GOLD);
        paragraph(g, font, Component.translatable("detector.nucleolab.cvd.physics"),
                px, py + 32, pw, 86, PAPER);
    }
}
