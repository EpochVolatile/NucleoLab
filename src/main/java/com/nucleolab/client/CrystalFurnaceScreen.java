package com.nucleolab.client;

import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.DetectorFault;
import com.nucleolab.physics.detector.GrowthRoute;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Console for the 3x5x3 Bridgman & Czochralski Single-Crystal Growth Furnace. */
final class CrystalFurnaceScreen extends MachineScreen {
    private LabButton targetBtn, annealBtn, growBtn;

    CrystalFurnaceScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "XTAL");
    }

    @Override protected void init() {
        super.init();
        targetBtn = control(14, 30, 122, 18, Component.empty(), 1);
        control(14, 62, 22, 16, Component.literal("-2"), 2);
        control(114, 62, 22, 16, Component.literal("+2"), 3);
        control(14, 84, 22, 16, Component.literal("-"), 4);
        control(114, 84, 22, 16, Component.literal("+"), 5);
        control(14, 106, 22, 16, Component.literal("-"), 6);
        control(114, 106, 22, 16, Component.literal("+"), 7);
        control(14, 128, 22, 16, Component.literal("-50"), 8);
        control(114, 128, 22, 16, Component.literal("+50"), 9);
        annealBtn = control(14, 149, 60, 18, Component.empty(), 10);
        growBtn = control(78, 149, 58, 18, Component.translatable("detector.nucleolab.btn.grow"), 0);
    }

    @Override protected void updateControls() {
        var arch = CrystalFurnaceControllerBlockEntity.TARGETS.get(
                Math.floorMod(v(0), CrystalFurnaceControllerBlockEntity.TARGETS.size()));
        targetBtn.setMessage(Component.translatable("detector.nucleolab.arch." + arch.id).append(" ↻"));
        annealBtn.setMessage(Component.translatable(v(6) != 0
                ? "detector.nucleolab.btn.anneal_on" : "detector.nucleolab.btn.anneal_off"));
        boolean running = v(7) != 0;
        growBtn.active = !running && v(12) == 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var arch = CrystalFurnaceControllerBlockEntity.TARGETS.get(
                Math.floorMod(v(0), CrystalFurnaceControllerBlockEntity.TARGETS.size()));
        boolean cz = arch.route == GrowthRoute.CZOCHRALSKI;
        int grad = v(1);
        double spd = v(2) / 10.0;
        int ppm = v(3);
        int melt = v(4);
        boolean growing = v(7) != 0;
        int prog = v(8);
        int fe = v(9);
        boolean inert = v(10) != 0;
        boolean puller = v(11) != 0;
        int stIdx = Math.max(0, Math.min(CrystalFurnaceControllerBlockEntity.STATUS.size() - 1, v(12)));
        String status = CrystalFurnaceControllerBlockEntity.STATUS.get(stIdx);

        label(g, Component.translatable(cz ? "detector.nucleolab.route.czochralski" : "detector.nucleolab.route.bridgman"),
                14, 50, 122, cz ? GOLD : CYAN);

        center(g, fmt("%d K/cm", grad), 75, 66, 74, PAPER);
        center(g, fmt("%.1f mm/h", spd), 75, 88, 74, PAPER);
        center(g, arch.requiresDopant() ? fmt("%d ppm", ppm) : Component.translatable("detector.nucleolab.undoped"),
                75, 110, 74, arch.requiresDopant() ? CYAN : MUTED);
        center(g, cz ? fmt("%d °C", melt) : Component.translatable("detector.nucleolab.bridgman_zone"),
                75, 132, 74, cz ? GOLD : MUTED);

        // Slot hint labels above the 4 side-by-side ports
        label(g, Component.translatable("detector.nucleolab.slot.raw"), 13, 178, 28, MUTED);
        label(g, Component.translatable("detector.nucleolab.slot.dopant"), 41, 178, 28, MUTED);
        label(g, Component.translatable("detector.nucleolab.slot.gas"), 69, 178, 32, inert ? GREEN : GOLD);
        label(g, Component.translatable("detector.nucleolab.slot.out"), 111, 178, 26, CYAN);

        // Right telemetry panel
        int rx = 154, rw = 150;
        label(g, Component.translatable("detector.nucleolab.furnace.status." + status),
                rx, 31, rw, status.equals("ready") || status.equals("growing") ? GREEN : GOLD);
        bar(g, rx, 44, rw, growing ? prog / (double) CrystalFurnaceControllerBlockEntity.GROW_TICKS : 0.0,
                cz ? GOLD : CYAN);
        label(g, fmt("FE %d / 80k  ·  %s", fe / 1000, inert ? "Ar/N2 OK" : "NO GAS!"),
                rx, 52, rw, inert ? PAPER : ALERT);
        label(g, Component.translatable(puller
                ? "detector.nucleolab.furnace.puller_ok" : "detector.nucleolab.furnace.puller_none"),
                rx, 64, rw, puller ? GREEN : (cz ? ALERT : MUTED));

        // Optimal target window hint for educational playability
        String hint = arch == com.nucleolab.physics.detector.DetectorArchetype.LYSO_CE
                ? "Opt: 2010°C · 25-35 K/cm · 0.8-2.0 mm/h · Ce 1500ppm"
                : arch == com.nucleolab.physics.detector.DetectorArchetype.BGO
                ? "Opt: 1055°C · 18-28 K/cm · 1.0-2.5 mm/h · Undoped"
                : "Opt: 12-22 K/cm · 1.0-3.0 mm/h · Tl 1000ppm + Ar/N2";
        paragraph(g, font, Component.literal(hint), rx, 78, rw, 30, CYAN);

        int faultOrd = v(13);
        if (faultOrd > 0 && faultOrd < DetectorFault.values().length) {
            var fault = DetectorFault.values()[faultOrd];
            label(g, Component.translatable("detector.nucleolab.fault." + fault.id), rx, 114, rw, ALERT);
        } else {
            label(g, Component.translatable("detector.nucleolab.furnace.tip"), rx, 114, rw, MUTED);
        }
    }
}
