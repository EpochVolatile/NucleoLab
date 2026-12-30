package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** ISO 4037 Laser Calibration Rail + 30x30x15 cm Water Slab Phantom Hp(10) Screen. */
final class IsoDosimetryRailScreen extends StandardsScreen {
    private LabButton fieldBtn, distBtn, laserBtn, collBtn, calBtn, tubeBtn;

    IsoDosimetryRailScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "ISO");
    }

    @Override protected void init() {
        super.init();
        fieldBtn = control(12, 28, 124, 16, Component.empty(), 0);
        distBtn = control(12, 46, 60, 15, Component.empty(), 1);
        laserBtn = control(76, 46, 60, 15, Component.empty(), 2);
        collBtn = control(12, 64, 124, 15, Component.empty(), 3);
        tubeBtn = control(12, 147, 124, 16, Component.empty(), 5);
        calBtn = control(12, 82, 124, 17, Component.translatable("met.nucleolab.iso.btn_cal"), 4);
    }

    @Override protected void updateControls() {
        var fields = IsoReferenceField.values();
        var field = fields[Math.floorMod(v(0), fields.length)];
        int f = v(2);
        fieldBtn.setMessage(Component.translatable("ui2.nucleolab.iso_field", field.id.toUpperCase()));
        distBtn.setMessage(fmt("d=%.2fm", v(1) / 100.0));
        laserBtn.setMessage(Component.translatable((f & 2) != 0 ? "ui2.nucleolab.laser_ok" : "ui2.nucleolab.off_axis"));
        collBtn.setMessage(Component.translatable((f & 4) != 0 ? "ui2.nucleolab.coll_narrow" : "ui2.nucleolab.coll_none"));
        tubeBtn.visible = v(3)>0;
        tubeBtn.active = v(5)==1;
        tubeBtn.setMessage(Component.translatable("met.nucleolab.station.rail",v(3),Math.abs(v(4))));
        distBtn.active = fieldBtn.active = v(5)!=3 && v(5)!=2;
        laserBtn.active = collBtn.active = v(5)!=3;
        calBtn.active = v(5)<2 && (f & 9)==9 && !(v(3)>0 && v(1)>400);
    }

    @Override protected void measurement(GuiGraphics g, float partial) {
        var fields = IsoReferenceField.values();
        var field = fields[Math.floorMod(v(0), fields.length)];
        int f = v(2);
        boolean phantom = (f & 1) != 0;
        var r = DosimetryStandardsSimulator.evaluateIsoRail(new IsoRailInput(
                field, v(1) / 100.0, phantom, (f & 2) != 0, (f & 4) != 0));
        label(g, Component.translatable("ui2.nucleolab.slot_badge"), 12, 178, 30, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_slab"), 42, 178, 28, 0xff38bdf8);
        label(g, Component.translatable("ui2.nucleolab.slot_cert"), 72, 178, 28, GOLD);
        label(g, Component.translatable("ui2.nucleolab.slot_out"), 112, 178, 24, GREEN);
        label(g, fmt("K_a: %.1f mGy/h · B_slab: %.2fx", r.airKermaRateMgyH(), r.backscatterFactor()), 12, 104, 124, CYAN);
        label(g, Readout.line("personal", Readout.number("%.1f", r.trueHp10RateMsvH()), Readout.number("%.1f", r.measuredBadgeRateMsvH())),
                12, 118, 124, r.isoQualified() ? GREEN : ALERT);
        label(g, Component.translatable("met.nucleolab.status." + r.statusCode()),
                12, 132, 124, r.isoQualified() ? GREEN : GOLD);

        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);
        // Visualize ISO 4037 laser rail, source, distance, and Water Slab Phantom!
        g.fill(px + 8, py + 62, px + pw - 8, py + 66, 0xff475569);
        g.fill(px + 10, py + 34, px + 24, py + 62, 0xffef4444); // Reference irradiator head
        int travel = v(5)==0 ? 350 : v(3)>0 ? 400 : 600;
        int badgeX = px + 36 + (int) Math.round(((v(1) - (v(5)==0?50:v(3)>0?60:100)) / (double)travel) * 86);
        g.fill(px + 24, py + 46, badgeX, py + 48, (f & 2) != 0 ? 0xff22d3ee : 0xfff59e0b);
        if (phantom) {
            g.fill(badgeX + 4, py + 24, badgeX + 20, py + 62, 0xff0284c7); // 30x30x15 Water Slab Phantom
        }
        g.fill(badgeX, py + 40, badgeX + 5, py + 54, 0xfffb7185); // TLD/OSL Badge
        label(g, fmt("N = %.4f · U = ±%.1f%%", r.calibrationFactorN(), r.expandedUncertaintyPctK2()),
                px + 4, py + 4, pw - 8, r.isoQualified() ? GREEN : GOLD);
        if (v(5)!=0) {
            String status=v(5)==2?"fault":v(4)<0?"clear":v(5)==3?"busy":"ready";
            label(g,Component.translatable("met.nucleolab.station."+status),154,125,150,v(5)==1?GREEN:GOLD);
        }
        if (v(3)>0 && v(1)>400 && v(5)==1) {
            g.fill(px+2,py+2,px+pw-2,py+18,INK);
            g.fill(11,103,139,146,INK);
            label(g,Component.translatable("met.nucleolab.station.park"),14,114,120,GOLD);
        } else if (v(5)!=0 && (f&8)==0) {
            g.fill(px+2,py+2,px+pw-2,py+18,INK);
            g.fill(badgeX,py+40,badgeX+5,py+54,INK);
            g.fill(11,103,139,146,INK);
            label(g,Component.translatable("met.nucleolab.station.instrument"),14,114,120,GOLD);
        }
        if (v(5)==3) {
            g.fill(11,103,139,146,INK);
            g.fill(px+2,py+2,px+pw-2,py+18,INK);
            label(g,fmt("%.2f m → %.2f m",v(1)/100.0,Math.abs(v(4))/100.0),14,114,120,GOLD);
            label(g,Component.translatable("met.nucleolab.station."+(v(4)<0?"clear":"busy")),px+4,py+4,pw-8,GOLD);
        }
        caption(g, Component.translatable("met.nucleolab.iso.hint"));
    }
}
