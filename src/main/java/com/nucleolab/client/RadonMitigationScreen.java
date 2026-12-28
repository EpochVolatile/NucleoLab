package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.applied.RadonSafetySimulator;
import com.nucleolab.physics.applied.RadonSafetySimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual Indoor Radon-222 Mitigation & Lung-Dose ALARA Lab Console (WHO 100 / EPA 148 Bq/m³!). */
final class RadonMitigationScreen extends MachineScreen {
    RadonMitigationScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "Rn²²²", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 122, 64, 16, Component.translatable("app14.nucleolab.radon.btn_rock"), 0);
        control(80, 122, 64, 16, Component.translatable("app14.nucleolab.radon.btn_seal"), 1);
        control(12, 140, 64, 16, Component.translatable("app14.nucleolab.radon.btn_fan"), 2);
        control(80, 140, 64, 16, Component.translatable("app14.nucleolab.radon.btn_hrv"), 3);
        control(12, 158, 132, 16, Component.translatable("app14.nucleolab.radon.btn_test"), 4);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var rock = BedrockType.values()[Math.floorMod(v(0), BedrockType.values().length)];
        int flags = v(1);
        boolean seal = (flags & 1) != 0;
        boolean fan = (flags & 2) != 0;
        boolean hrv = (flags & 4) != 0;

        var res = RadonSafetySimulator.evaluate(new HomeInput(rock, seal, fan, hrv));

        label(g, Component.translatable("app14.nucleolab.radon.rock_" + rock.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("app14.nucleolab.radon.bq",
                String.format("%.0f", res.indoorRadonBqPerM3()),
                String.format("%.2f", res.annualLungDoseMSv())), 12, 42, 134, res.exceedsWho100() ? ALERT : GREEN);
        label(g, Component.translatable("app14.nucleolab.radon.limits"), 12, 54, 134, GOLD);
        paragraph(g, font, Component.translatable("app14.nucleolab.status." + res.statusKey()),
                12, 70, 134, 46, res.exceedsWho100() ? ALERT : GREEN);

        // Right: Live Basement Radon Bar Chart vs WHO (100) & EPA (148) Threshold Lines!
        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("app14.nucleolab.radon.chart_title"), px + 4, py + 3, pw - 8, MUTED);
        int baseY = py + ph - 10;
        int hRaw = (int) Math.round(Math.min(1.0, rock.unmitigatedBqPerM3 / 720.0) * 58.0);
        int hNow = (int) Math.round(Math.min(1.0, res.indoorRadonBqPerM3() / 720.0) * 58.0);
        int yWho = baseY - (int) Math.round((100.0 / 720.0) * 58.0);
        int yEpa = baseY - (int) Math.round((148.0 / 720.0) * 58.0);
        g.fill(px + 24, baseY - hRaw, px + 58, baseY, 0xFF64748B);
        g.fill(px + 86, baseY - hNow, px + 120, baseY, res.exceedsEpa148() ? 0xFFEF4444 : (res.exceedsWho100() ? 0xFFF59E0B : 0xFF22C55E));
        g.fill(px + 8, yWho, px + pw - 8, yWho + 1, 0xFF38BDF8);
        g.fill(px + 8, yEpa, px + pw - 8, yEpa + 1, 0xFFF43F5E);
        label(g, Component.translatable("app14.nucleolab.radon.bar_labels"), px + 18, py + ph - 9, pw - 20, MUTED);

        caption(g, Component.translatable("app14.nucleolab.radon.hint"));
    }
}
