package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 100% Bilingual 1:1 Thorium-229 (8.3557 eV, 148.38 nm) VUV Solid-State Nuclear Optical Clock Console. */
final class ThoriumClockScreen extends MachineScreen {
    ThoriumClockScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "Th", true);
    }

    @Override protected void init() {
        super.init();
        control(12, 110, 64, 15, Component.translatable("q21.nucleolab.clk.btn_ref"), 0);
        control(80, 110, 64, 15, Component.translatable("q21.nucleolab.clk.btn_comb"), 1);
        control(12, 127, 64, 15, Component.translatable("q21.nucleolab.clk.btn_uhv"), 2);
        control(80, 127, 64, 15, Component.translatable("q21.nucleolab.clk.btn_caf2"), 3);
        control(12, 144, 64, 15, Component.translatable("q21.nucleolab.clk.btn_cryo"), 4);
        control(80, 144, 64, 15, Component.translatable("q21.nucleolab.clk.btn_run"), 5);
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        int rIdx = Math.floorMod(f & 3, ClockReference.values().length);
        boolean comb = (f & 4) != 0;
        boolean uhv = (f & 8) != 0;
        boolean caf2 = (f & 16) != 0 && menu.getSlot(0).getItem().is(com.nucleolab.quantumbio.QuantumBioContent.TH229_CAF2_CRYSTAL.get()) && (menu.hall(7)!=26||menu.hall(12)==0);
        boolean cryo = (f & 32) != 0;
        boolean mono = (f & 64) != 0;

        var ref = ClockReference.values()[rIdx];
        var res = ThoriumNuclearClockSimulator.evaluate(new ClockInput(ref, comb, uhv, caf2, cryo, mono));

        label(g, Component.translatable("q21.nucleolab.clk.ref." + ref.id), 12, 28, 134, CYAN);
        label(g, Component.translatable("q21.nucleolab.clk.ev_nm",
                String.format("%.4f", res.transitionEnergyEv()),
                String.format("%.2f", res.wavelengthNm())), 12, 41, 134, GOLD);
        label(g, Component.translatable("q21.nucleolab.clk.stab",
                String.format("%.1f", res.stabilityNegLog10()),
                String.format("%.2f", res.gravityHeightMm())), 12, 53, 134, PAPER);
        paragraph(g, font, Component.translatable("q21.nucleolab.status." + res.statusCode()),
                12, 66, 134, 40, res.nuclearLockAchieved() ? GREEN : ALERT);

        int px = 152, py = 32, pw = 154, ph = 86;
        g.fill(px, py, px + pw, py + ph, 0xff06101c);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("q21.nucleolab.clk.plot"), px + 4, py + 3, pw - 8, MUTED);
        double[] trace = res.combResonance20();
        for (int i = 0; i < trace.length; i++) {
            int bx = px + 6 + i * 7;
            int bh = Math.max(2, (int) Math.round(trace[i] * (ph - 22)));
            int col = res.nuclearLockAchieved() ? 0xFFA855F7 : 0xFF38BDF8;
            g.fill(bx, py + ph - 5 - bh, bx + 5, py + ph - 5, col);
        }
        caption(g, Component.translatable("q21.nucleolab.clk.hint"));
    }
}
