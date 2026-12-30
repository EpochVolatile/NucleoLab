package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.megascience.OnionColliderSimulator;
import com.nucleolab.physics.megascience.OnionColliderSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** 1:1 Modular 6-Layer Onion Collider Hall Screen (BEPC-II / LHC / CEPC). */
final class OnionColliderScreen extends MachineScreen {
    private LabButton chBtn, hcalBtn, muBtn, runBtn;

    OnionColliderScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "LHC", true);
    }

    @Override protected void init() {
        super.init();
        chBtn = control(12, 28, 124, 16, Component.empty(), 0);
        hcalBtn = control(12, 48, 60, 15, Component.empty(), 1);
        muBtn = control(76, 48, 60, 15, Component.empty(), 2);
        runBtn = control(12, 68, 124, 18, Component.translatable("mega.nucleolab.onion.btn_run"), 3);
    }

    @Override protected void updateControls() {
        var ch = PhysicsChannel.values()[Math.floorMod(v(0), 3)];
        int f = v(1);
        chBtn.setMessage(Component.literal(ch.label + " ↻"));
        hcalBtn.setMessage(Component.translatable((f & 8) != 0 ? "ui2.nucleolab.hcal_on" : "ui2.nucleolab.hcal_off"));
        muBtn.setMessage(Component.translatable((f & 32) != 0 ? "ui2.nucleolab.muon_on" : "ui2.nucleolab.muon_off"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var ch = PhysicsChannel.values()[Math.floorMod(v(0), 3)];
        int f = v(1);
        var r = OnionColliderSimulator.evaluate(new OnionConfig(
                (f & 1) != 0, (f & 2) != 0, (f & 4) != 0, (f & 8) != 0, (f & 16) != 0, (f & 32) != 0, ch));
        label(g, Component.translatable("ui2.nucleolab.slot_vtx"), 14, 178, 28, CYAN);
        label(g, Component.literal("GEM"), 44, 178, 28, 0xff38bdf8);
        label(g, Component.literal("ECAL"), 74, 178, 28, GOLD);
        label(g, Component.literal("4T"), 104, 178, 28, 0xffa855f7);
        label(g, Readout.line("layers", r.installedLayers(), Readout.number("%.1f", r.reconstructedMassGeV())),
                12, 96, 124, r.eventReconstructed() ? GREEN : ALERT);
        label(g, Readout.line("mass", Readout.number("%.1f", r.massResolutionPct())), 12, 112, 124, CYAN);
        label(g, Component.translatable("mega.nucleolab.status." + r.statusCode()), 12, 128, 124, r.eventReconstructed() ? GREEN : ALERT);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        // Draw concentric 6-layer onion detector cross-section!
        int cx = px + pw / 2, cy = py + ph / 2;
        int[] cols = {0xff22d3ee, 0xff38bdf8, 0xfffacc15, 0xff34d399, 0xffa855f7, 0xfff43f5e};
        for (int i = 5; i >= 0; i--) {
            int rad = 8 + i * 6;
            boolean on = (f & (1 << i)) != 0;
            g.renderOutline(cx - rad, cy - rad, rad * 2, rad * 2, on ? cols[i] : 0xff1e293b);
        }
        caption(g, Component.translatable("mega.nucleolab.onion.hint"));
    }
}
