package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.BadgeState;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.DosimeterKind;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Wearable TLD-100 Glow Curve / OSL Green-Laser Reader & 180-460 C Annealing Oven Screen. */
final class DosimetryReaderScreen extends MachineScreen {
    private LabButton tDown, tUp, readBtn, annealBtn;

    DosimetryReaderScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "TLD");
    }

    @Override protected void init() {
        super.init();
        tDown = control(12, 30, 38, 16, Component.literal("-40°C"), 0);
        tUp = control(54, 30, 38, 16, Component.literal("+40°C"), 1);
        readBtn = control(12, 50, 124, 16, Component.translatable("adv.nucleolab.dos.btn_read"), 2);
        annealBtn = control(12, 70, 124, 18, Component.translatable("adv.nucleolab.dos.btn_anneal"), 3);
    }

    @Override protected void updateControls() {
        boolean hasBadge = v(1) != 0;
        readBtn.active = hasBadge;
        annealBtn.active = hasBadge;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int ovenT = v(0);
        boolean hasBadge = v(1) != 0;

        label(g, Component.translatable("ui2.nucleolab.slot_badge"), 16, 178, 34, 0xfffb7185);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 52, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 98, 178, 30, GREEN);
        label(g, Readout.line("oven", ovenT), 96, 34, 46, ovenT > 420 ? ALERT : ovenT < 260 ? GOLD : GREEN);

        int px = 152, py = 42, pw = 154, ph = 78;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!hasBadge) {
            paragraph(g, font, Component.translatable("adv.nucleolab.dos.insert"), 12, 96, 124, 72, MUTED);
            center(g, Component.translatable("ui.nucleolab.insert_tld_osl"), px + pw / 2, py + 32, pw - 8, MUTED);
            return;
        }

        var kind = DosimeterKind.values()[Math.floorMod(v(2), DosimeterKind.values().length)];
        double acc = v(3) / 10.0;
        double res = v(4) / 10.0;
        boolean dmg = (v(5) & 1) != 0;
        int cycles = v(5) >> 1;
        var st = new BadgeState(kind, acc, res, dmg, cycles);
        var out = PassiveDosimetrySimulator.readBadge(st);

        label(g, Readout.line("reported", Readout.number("%.1f", out.reportedDoseMicroSv()), cycles),
                12, 94, 124, out.validReadout() ? GREEN : ALERT);
        label(g, Readout.line("true_value", Readout.number("%.1f", out.trueDoseMicroSv()), Readout.number("%.1f", out.phantomResidualMicroSv())),
                12, 108, 124, res > 5.0 ? GOLD : CYAN);
        label(g, Component.translatable("adv.nucleolab.dos.status." + out.statusCode()),
                12, 122, 124, dmg ? ALERT : out.validReadout() ? GREEN : GOLD);
        paragraph(g, font, Component.translatable("adv.nucleolab.dos.hint"), 12, 136, 124, 38, MUTED);

        label(g, Component.literal(kind == DosimeterKind.TLD_LIF
                ? Readout.text("glow") : Readout.text("osl")),
                px, 29, pw, kind == DosimeterKind.TLD_LIF ? 0xfffb7185 : GREEN);
        double[] curve = out.curve32();
        double maxH = 5.0;
        for (double c : curve) if (c > maxH) maxH = c;
        for (int i = 0; i < curve.length; i++) {
            int bx = px + 4 + i * (pw - 8) / curve.length;
            int bh = Math.max(0, Math.min(ph - 6, (int) Math.round((curve[i] / maxH) * (ph - 10))));
            if (bh > 0) g.fill(bx, py + ph - 3 - bh, bx + 3, py + ph - 3,
                    dmg ? ALERT : kind == DosimeterKind.TLD_LIF ? 0xfffb7185 : GREEN);
        }
        label(g, Component.translatable("ui.nucleolab.anneal_window_warn"), px, py + ph + 4, pw, MUTED);
    }
}
