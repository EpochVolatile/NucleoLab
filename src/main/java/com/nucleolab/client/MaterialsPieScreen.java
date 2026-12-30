package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Nuclear Materials Irradiation Damage (dpa) & Post-Irradiation Examination (PIE) Hot Cell Screen. */
final class MaterialsPieScreen extends MachineScreen {
    private LabButton alloyBtn, dpaBtn, runBtn;

    MaterialsPieScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "PIE", true);
    }

    @Override protected void init() {
        super.init();
        alloyBtn = control(12, 28, 124, 16, Component.empty(), 0);
        dpaBtn = control(12, 48, 124, 16, Component.empty(), 1);
        runBtn = control(12, 68, 124, 18, Component.translatable("ult.nucleolab.pie.btn_run"), 2);
    }

    @Override protected void updateControls() {
        var a = NuclearAlloy.values()[Math.floorMod(v(0), NuclearAlloy.values().length)];
        alloyBtn.setMessage(Component.literal(a.label + " ↻"));
        dpaBtn.setMessage(Component.translatable("ui2.nucleolab.pie_fluence", v(1), v(2)));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var a = NuclearAlloy.values()[Math.floorMod(v(0), NuclearAlloy.values().length)];
        var r = MaterialsPieSimulator.evaluate(new PieInput(a, v(1), v(2)));
        label(g, Component.translatable("ui2.nucleolab.slot_coupon"), 16, 178, 40, GOLD);
        label(g, fmt("ΔDBTT: +%.1f K · He: %.0f appm", r.deltaDbttK(), r.heliumAppm()), 12, 96, 124, CYAN);
        label(g, Readout.line("swelling", Readout.number("%.2f", r.voidSwellingPct())), 12, 112, 124, r.voidSwellingPct() < 5.0 ? GREEN : ALERT);
        label(g, Component.translatable("ult.nucleolab.status." + r.statusCode()), 12, 128, 124, r.survivedExposure() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.pie_dpa_title"), px + 4, py + 6, pw - 8, GOLD);
        int barW = Math.min(pw - 16, (int) Math.round((v(1) / 140.0) * (pw - 16)));
        g.fill(px + 8, py + 32, px + 8 + Math.max(4, barW), py + 48, r.survivedExposure() ? 0xff10b981 : 0xffef4444);
        label(g, Readout.line("damage", Readout.number("%.0f", a.maxSafeDpa)), px + 4, py + 58, pw - 8, CYAN);
        caption(g, Component.translatable("ult.nucleolab.pie.hint"));
    }
}
