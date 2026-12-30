package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** SSRF / HEPS Synchrotron Light Source & XFEL Screen. */
final class SynchrotronLightScreen extends MachineScreen {
    private LabButton devBtn, angBtn, monoBtn, runBtn;

    SynchrotronLightScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "SSRF", true);
    }

    @Override protected void init() {
        super.init();
        devBtn = control(12, 28, 124, 16, Component.empty(), 0);
        angBtn = control(12, 48, 60, 15, Component.empty(), 1);
        monoBtn = control(76, 48, 60, 15, Component.empty(), 2);
        runBtn = control(12, 68, 124, 18, Component.translatable("mega.nucleolab.ssrf.btn_run"), 3);
    }

    @Override protected void updateControls() {
        if(v(3)>0){
            devBtn.setMessage(Component.literal("e⁻  "+v(3)+" MeV  +50"));
            angBtn.setMessage(Component.literal("−50 MeV"));
            monoBtn.setMessage(Component.translatable((v(2)&1)!=0?"beam.nucleolab.aligned":"beam.nucleolab.steer"));
            runBtn.setMessage(Component.translatable("beam.nucleolab.flash"));
            return;
        }
        var dev = InsertionDevice.values()[Math.floorMod(v(0), 3)];
        devBtn.setMessage(Component.translatable("ui2.nucleolab.sr_device", dev.name()));
        angBtn.setMessage(Component.literal("θ_B=" + v(1) + "°"));
        monoBtn.setMessage(Component.translatable((v(2) & 1) != 0 ? "ui2.nucleolab.si111_ok" : "ui2.nucleolab.si111_off"));
    }

    private void spectrum(GuiGraphics g){
        var r=com.nucleolab.physics.megascience.FlashSpectrum.at(v(3));
        label(g,Component.translatable("ui2.nucleolab.slot_undul"),16,178,34,CYAN);
        label(g,fmt("λ = %.3f nm",r.wavelengthNm()),12,96,124,CYAN);
        label(g,fmt("Eγ = %.2f eV",r.photonEv()),12,112,124,GOLD);
        String status=v(4)<0?"fault":(v(2)&2)==0?"need_array":(v(2)&1)==0?"steer":v(4)>0?"live":"ready";
        label(g,Component.translatable("beam.nucleolab."+status),12,128,124,v(4)>0?GREEN:GOLD);
        g.fill(152,36,306,120,0xff06101a);
        g.renderOutline(152,36,154,84,LINE);
        label(g,Component.literal("FLASH1 · 6 × 4.5 m"),158,43,144,CYAN);
        for(int j=0;j<24;j++){
            int x=158+j*6;
            g.fill(x,59,x+5,65,j%2==0?CYAN:GOLD);
            g.fill(x,76,x+5,82,j%2==0?GOLD:CYAN);
        }
        for(int i=0;i<144;i++){
            int y=70+(int)Math.round(3*Math.sin(i*Math.PI/6));
            g.fill(158+i,y,159+i,y+1,v(4)>0?GREEN:LINE);
        }
        label(g,Component.literal("λu 27.3 mm · K 1.23"),158,90,144,PAPER);
        label(g,Component.literal("λ ∝ 1 / γ²"),158,104,144,CYAN);
        caption(g,Component.translatable("beam.nucleolab.flash_tip"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        if(v(3)>0){spectrum(g);return;}
        var dev = InsertionDevice.values()[Math.floorMod(v(0), 3)];
        double eGeV = dev == InsertionDevice.XFEL_SASE ? 8.0 : 3.5;
        var r = SynchrotronLightSimulator.evaluate(new LightSourceInput(
                eGeV, dev, (v(2) & 2) != 0, v(1), (v(2) & 1) != 0));
        label(g, Component.translatable("ui2.nucleolab.slot_undul"), 16, 178, 34, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_cryst"), 54, 178, 34, GOLD);
        label(g, fmt("E_γ = %.2f keV · K = %.2f", r.photonEnergyKeV(), r.deflectionParamK()), 12, 96, 124, CYAN);
        label(g, Readout.line("brilliance", Readout.number("%.1f", r.brillianceLog10())), 12, 112, 124, r.crystalStructureResolved() ? GREEN : GOLD);
        label(g, Component.translatable("mega.nucleolab.status." + r.statusCode()), 12, 128, 124, r.crystalStructureResolved() ? GREEN : GOLD);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        label(g, Component.translatable("ui.nucleolab.ssrf_beamline"), px + 4, py + 6, pw - 8, CYAN);
        int barW = Math.min(pw - 16, (int) Math.round(((r.brillianceLog10() - 10.0) / 25.0) * (pw - 16)));
        g.fill(px + 8, py + 34, px + 8 + Math.max(4, barW), py + 52, dev == InsertionDevice.XFEL_SASE ? 0xffa855f7 : 0xff38bdf8);
        label(g, Readout.line("bragg", Readout.number("%.2f", r.photonEnergyKeV())), px + 4, py + 60, pw - 8, GOLD);
        caption(g, Component.translatable("mega.nucleolab.ssrf.hint"));
    }
}
