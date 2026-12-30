package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.SiliconGrowthMethod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Upstream Semiconductor Purification Furnace: 12N Ge Zone Refining & CZ vs Crucible-Free FZ Silicon. */
final class ZoneRefiningScreen extends MachineScreen {
    private LabButton modeBtn, passDown, passUp, cropBtn, runBtn;

    ZoneRefiningScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "ZONE");
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 30, 124, 16, Component.empty(), 0);
        passDown = control(12, 50, 28, 16, Component.literal("-1"), 1);
        passUp = control(44, 50, 28, 16, Component.literal("+1"), 2);
        cropBtn = control(76, 50, 60, 16, Component.empty(), 3);
        runBtn = control(12, 70, 124, 18, Component.translatable("adv.nucleolab.zone.btn_run"), 4);
    }

    @Override protected void updateControls() {
        int m = Math.floorMod(v(0), 3);
        modeBtn.setMessage(Component.translatable("adv.nucleolab.zone.mode_" + m));
        passDown.active = m == 0;
        passUp.active = m == 0;
        cropBtn.active = m == 0;
        cropBtn.setMessage(Component.translatable(v(2) != 0 ? "ui2.nucleolab.crop_on" : "ui2.nucleolab.crop_off"));
        runBtn.active = !empty(0) && empty(1);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int m = Math.floorMod(v(0), 3);
        int passes = Math.max(1, v(1));
        boolean crop = v(2) != 0;

        label(g, Component.translatable("adv.nucleolab.zone.slot_in"), 16, 178, 42, CYAN);
        label(g, Component.translatable("detector.nucleolab.slot.out"), 92, 178, 36, GREEN);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (m == 0) {
            var ge = UpstreamProcessSimulator.evaluateZoneRefining(passes, crop);
            label(g, Readout.line("passes", passes, Readout.number("%.1f", ge.purityNines())), 12, 94, 124, GOLD);
            label(g, Component.translatable("adv.nucleolab.zone.status." + ge.statusCode()),
                    12, 108, 124, ge.hpgeGrade12N() ? GREEN : ALERT);
            paragraph(g, font, Component.translatable("adv.nucleolab.zone.hint_ge"), 12, 124, 124, 50, MUTED);

            label(g, Component.translatable("ui.nucleolab.pfann_curve"), px, 29, pw, GOLD);
            double[] prof = ge.ingotProfile24();
            for (int i = 0; i < prof.length; i++) {
                int bx = px + 4 + i * (pw - 8) / prof.length;
                int bw = Math.max(2, (pw - 8) / prof.length - 1);
                double norm = Math.clamp((prof[i] - 9.0) / 8.5, 0.05, 1.0);
                int bh = (int) Math.round(norm * (ph - 10));
                int col = i >= 19 ? (crop ? 0xff475569 : ALERT) : (prof[i] <= 10.2 ? GREEN : CYAN);
                g.fill(bx, py + ph - 4 - bh, bx + bw, py + ph - 4, col);
            }
            label(g, Component.translatable(crop ? "ui2.nucleolab.tail_cropped" : "ui2.nucleolab.tail_uncropped"),
                    px, py + ph + 4, pw, ge.hpgeGrade12N() ? GREEN : ALERT);
        } else {
            var si = UpstreamProcessSimulator.evaluateSiliconGrowth(
                    m == 2 ? SiliconGrowthMethod.FZ_CRUCIBLE_FREE : SiliconGrowthMethod.CZ_QUARTZ_CRUCIBLE);
            label(g, Readout.line("resistivity", Readout.number("%.0f", si.resistivityOhmCm())), 12, 94, 124, si.suitableForPinAndSdd() ? GREEN : GOLD);
            label(g, Readout.line("oxygen", Readout.number("%.1e", si.oxygenCm3())), 12, 108, 124, CYAN);
            paragraph(g, font, Component.translatable(m == 2 ? "adv.nucleolab.zone.hint_fz" : "adv.nucleolab.zone.hint_cz"),
                    12, 124, 124, 50, MUTED);

            label(g, Component.translatable("ui.nucleolab.cz_vs_fz"), px, 29, pw, CYAN);
            // Visual log-resistivity bar comparison
            g.fill(px + 12, py + 18, px + 52, py + 28, GOLD);
            label(g, Component.translatable("ui.nucleolab.cz_grade"), px + 58, py + 19, 92, GOLD);
            g.fill(px + 12, py + 44, px + 140, py + 54, GREEN);
            label(g, Component.translatable("ui.nucleolab.fz_grade"), px + 12, py + 58, 134, GREEN);
        }
    }
}
