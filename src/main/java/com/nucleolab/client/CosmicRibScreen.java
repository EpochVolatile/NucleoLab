package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator;
import com.nucleolab.physics.megascience.CosmicAndRibSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** LHAASO PeV Cosmic-Ray EAS Array & HIAF/FRIB Radioactive Ion Beam / Superheavy Synthesis Screen. */
final class CosmicRibScreen extends MachineScreen {
    private LabButton modeBtn, opt1Btn, opt2Btn, runBtn;

    CosmicRibScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "RIB", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        opt1Btn = control(12, 48, 124, 16, Component.empty(), 1);
        opt2Btn = control(12, 68, 124, 16, Component.empty(), 2);
        runBtn = control(12, 88, 124, 18, Component.translatable("mega.nucleolab.rib.btn_run"), 3);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean rib = (f & 1) != 0;
        modeBtn.active=(f&32)==0;
        modeBtn.setMessage(Component.translatable(rib ? "ui2.nucleolab.fac_rib" : "ui2.nucleolab.fac_lhaaso"));
        if (!rib) {
            opt1Btn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.muon_veto_on" : "ui2.nucleolab.muon_veto_off"));
            opt2Btn.setMessage(Component.translatable((f & 4) != 0 ? "ui2.nucleolab.shower_gamma" : "ui2.nucleolab.shower_hadron"));
        } else {
            var tgt = RibTargetMode.values()[Math.floorMod(v(1), 3)];
            opt1Btn.setMessage(v(4)==2?Component.translatable("beam.nucleolab.reset"):
                    Component.translatable("ui2.nucleolab.rib_target", tgt.id.toUpperCase()));
            opt2Btn.setMessage(Readout.line("rigidity", Readout.number("%.2f", v(2) / 100.0)));
        }
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean rib = (f & 1) != 0;
        if(v(4)==2)label(g,Component.literal("U-238"),52,178,40,CYAN);
        else label(g, Component.translatable("ui2.nucleolab.slot_tile_ca"), 16, 178, 38, CYAN);
        String issue=(v(5)&1)!=0?"fault":v(4)!=2?null:(v(5)&4)!=0?"take":(v(5)&2)==0?"u_feed":null;
        label(g, Component.translatable("ui2.nucleolab.slot_out"), 104, 178, 30, GREEN);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!rib) {
            var r = CosmicAndRibSimulator.evaluateLhaaso(new LhaasoInput(v(3), (f & 2) != 0, 350.0, (f & 4) != 0));
            label(g, Readout.line("angular", Readout.number("%.2f", r.angularResolutionDeg()), Readout.number("%.0f", r.protonRejectionFactor())),
                    12, 112, 124, r.pevatronIdentified() ? GREEN : GOLD);
            label(g, Component.translatable(issue==null?"mega.nucleolab.status."+r.statusCode():"beam.nucleolab."+issue),
                    12,128,124,issue==null&&r.pevatronIdentified()?GREEN:GOLD);
            label(g, Component.translatable("ui.nucleolab.lhaaso_array"), px + 4, py + 6, pw - 8, CYAN);
            label(g, Readout.line("muons", Readout.number("%.3f", r.muonContentFraction() * 100)), px + 4, py + 26, pw - 8, GOLD);
            label(g, Readout.line("tiles", v(3)), px + 4, py + 44, pw - 8, PAPER);
        } else {
            var tgt = RibTargetMode.values()[Math.floorMod(v(1), 3)];
            var r = CosmicAndRibSimulator.evaluateRib(new RibInput(tgt, v(2) / 100.0, (f & 16) != 0));
            label(g, Readout.line("required", Readout.number("%.2f", r.requiredBrhoTm()), Readout.number("%.1f", r.rigidityMismatchPct())),
                    12, 112, 124, r.isotopeSeparated() ? GREEN : GOLD);
            label(g, Component.translatable(issue==null?"mega.nucleolab.status."+r.statusCode():"beam.nucleolab."+issue),
                    12,128,124,issue==null&&r.isotopeSeparated()?GREEN:GOLD);
            label(g, Component.literal(tgt.label), px + 4, py + 6, pw - 8, 0xffa855f7);
            label(g, fmt("Z=%d · A=%d · β=%.2f", tgt.z, tgt.a, tgt.beta), px + 4, py + 28, pw - 8, CYAN);
        }
        caption(g, Component.translatable(v(4)==2?"beam.nucleolab.hfrs_tip":
                v(4)==1?"beam.nucleolab.array_tip":"mega.nucleolab.rib.hint"));
    }
}
