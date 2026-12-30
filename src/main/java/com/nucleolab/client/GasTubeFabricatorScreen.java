package com.nucleolab.client;

import com.nucleolab.detector.GasTubeFabricatorBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.DetectorArchetype;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Console for Gas-Filled Detector Fabrication, Anode Centering, Vacuum Bakeout & Leak Check. */
final class GasTubeFabricatorScreen extends MachineScreen {
    private LabButton targetBtn, polishBtn, bakeBtn, leakBtn, buildBtn;

    GasTubeFabricatorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "GAS");
    }

    @Override protected void init() {
        super.init();
        targetBtn = control(14, 30, 122, 18, Component.empty(), 1);
        polishBtn = control(14, 52, 60, 16, Component.empty(), 2);
        bakeBtn = control(76, 52, 60, 16, Component.empty(), 5);
        control(14, 72, 20, 16, Component.literal("-"), 3);
        control(116, 72, 20, 16, Component.literal("+"), 4);
        leakBtn = control(14, 92, 60, 16, Component.empty(), 6);
        control(76, 92, 18, 16, Component.literal("-"), 7);
        control(118, 92, 18, 16, Component.literal("+"), 8);
        buildBtn = control(14, 190, 90, 20, Component.translatable("detector.nucleolab.gas.btn_build"), 0);
    }

    @Override protected void updateControls() {
        var arch = GasTubeFabricatorBlockEntity.TARGETS.get(
                Math.floorMod(v(0), GasTubeFabricatorBlockEntity.TARGETS.size()));
        targetBtn.setMessage(Component.translatable("detector.nucleolab.arch." + arch.id).append(" ↻"));
        polishBtn.setMessage(Component.translatable(v(1) != 0 ? "ui2.nucleolab.pol_on" : "ui2.nucleolab.burr_err"));
        bakeBtn.setMessage(Component.translatable(v(3) != 0 ? "ui2.nucleolab.bake_on" : "ui2.nucleolab.wet_err"));
        leakBtn.setMessage(Component.translatable(v(4) != 0 ? "ui2.nucleolab.leak_ok" : "ui2.nucleolab.leak_err"));
        buildBtn.active = v(9) != 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var arch = GasTubeFabricatorBlockEntity.TARGETS.get(
                Math.floorMod(v(0), GasTubeFabricatorBlockEntity.TARGETS.size()));
        int cent = v(2);
        int ch4 = v(5);
        boolean ins = v(6) != 0;
        boolean guard = v(7) != 0;
        boolean gas = v(8) != 0;

        center(g, Readout.line("anode", cent), 75, 76, 78, cent >= 85 ? GREEN : ALERT);
        center(g, fmt("%d%%", ch4), 106, 96, 22, Math.abs(ch4 - 10) <= 2 ? CYAN : GOLD);

        paragraph(g, font, Component.translatable("detector.nucleolab.gas.fab_slots"), 14, 114, 122, 34, MUTED);

        int rx = 154, rw = 150;
        label(g, Component.translatable("detector.nucleolab.arch." + arch.id), rx, 32, rw, CYAN);
        label(g, Component.translatable(ins ? "detector.nucleolab.gas.ins_ok" : "detector.nucleolab.gas.ins_no"),
                rx, 46, rw, ins ? GREEN : ALERT);
        label(g, Component.translatable(guard ? "detector.nucleolab.gas.guard_ok" : "detector.nucleolab.gas.guard_missing"),
                rx, 58, rw, guard ? GREEN : (arch == DetectorArchetype.IONIZATION_CHAMBER ? ALERT : MUTED));
        label(g, Component.translatable(gas ? "detector.nucleolab.gas.fill_ok" : "detector.nucleolab.gas.fill_none"),
                rx, 70, rw, gas ? GREEN : GOLD);
        String hintKey = arch == DetectorArchetype.IONIZATION_CHAMBER ? "detector.nucleolab.gas.hint_ion"
                : arch == DetectorArchetype.PROPORTIONAL_COUNTER ? "detector.nucleolab.gas.hint_prop"
                : "detector.nucleolab.gas.hint_gm";
        paragraph(g, font, Component.translatable(hintKey), rx, 84, rw, 52, PAPER);
    }
}
