package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.FuelRoute;
import com.nucleolab.physics.plant.NeutronSpectrum;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.physics.plant.ReactorPurpose;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Industrial master console for giant modular nuclear reactors (PWR, BWR, MSR, SFR, and future archetypes). */
public final class PlantReactorScreen extends MachineScreen {
    private LabButton coolantBtn, toggleBtn, scramBtn, resetBtn, interlockBtn, plugBtn, pumpBtn;

    public PlantReactorScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "2.0  /  PLANT");
    }

    private static Component coolantLabel(int flags,CoolantType coolant){
        // Production retains its original enum in storage, but the museum has no boiling cycle.
        return ((flags>>>9)&15)==com.nucleolab.command.VesselGallery.Exhibit.PRODUCTION.ordinal()+1
                ?Component.translatable("nucleolab.cycle.river"):tr("coolant."+coolant.id);
    }
    private static Component tr(String key, Object... args) {
        return Component.translatable("plant.nucleolab." + key, args);
    }

    @Override protected void init() {
        super.init();
        coolantBtn = control(152, 30, 82, 17, Component.empty(), 0);
        toggleBtn = control(237, 30, 70, 17, tr("start"), 3);
        control(152, 51, 36, 17, Component.literal("−5%"), 1);
        control(191, 51, 36, 17, Component.literal("+5%"), 2);
        pumpBtn = control(230, 51, 77, 17, tr("pump_hi"), 8);
        interlockBtn = control(152, 72, 75, 17, tr("interlock_on"), 6);
        scramBtn = addRenderableWidget(new LabButton(leftPos + 230, topPos + 72, 77, 17, tr("scram"), true, b -> {
            if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 4);
        }));
        resetBtn = control(152, 93, 75, 17, tr("reset"), 5);
        plugBtn = addRenderableWidget(new LabButton(leftPos + 230, topPos + 93, 77, 17, tr("drain_test"), false, b -> {
            if (minecraft != null && minecraft.gameMode != null) {
                var arch = ReactorArchetype.values()[Math.clamp(v(0), 0, ReactorArchetype.values().length - 1)];
                int btnId = (arch == ReactorArchetype.PHWR_CANDU || arch == ReactorArchetype.MAGNOX_AGR) ? 9 : 7;
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, btnId);
            }
        }));
    }

    @Override protected void updateControls() {
        var coolant = CoolantType.values()[Math.clamp(v(2), 0, CoolantType.values().length - 1)];
        var arch = ReactorArchetype.values()[Math.clamp(v(0), 0, ReactorArchetype.values().length - 1)];
        int mode = v(15);
        int flags = v(16);
        coolantBtn.setMessage(coolantLabel(flags,coolant));
        coolantBtn.active = mode == 0 && (flags & 0x1e00) == 0;
        toggleBtn.setMessage(tr(mode == 1 ? "stop" : "start"));
        toggleBtn.active = (flags & 8192) == 0 && (mode == 1 || (mode == 0 && v(4) <= 3));
        scramBtn.active = mode == 1;
        resetBtn.active = mode >= 2;
        interlockBtn.setMessage(tr((flags & 1) != 0 ? "interlock_on" : "interlock_off"));
        if (arch == ReactorArchetype.PHWR_CANDU || arch == ReactorArchetype.MAGNOX_AGR) {
            plugBtn.setMessage(tr("online_refuel"));
            plugBtn.active = (flags & 16) != 0 && mode == 1;
        } else {
            plugBtn.setMessage(tr("drain_test"));
            plugBtn.active = (flags & 4) != 0 && coolant == CoolantType.MOLTEN_SALT && mode != 3;
        }
        pumpBtn.setMessage(tr((flags & 16384) != 0 ? "pump_hi" : "pump_lo"));
        pumpBtn.active = (flags & 8192) == 0 && arch!=ReactorArchetype.SMR_INTEGRAL;
        interlockBtn.active = (flags & 8192) == 0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        var arch = ReactorArchetype.values()[Math.clamp(v(0), 0, ReactorArchetype.values().length - 1)];
        var spec = NeutronSpectrum.values()[Math.clamp(v(1), 0, 1)];
        var fuel = FuelRoute.values()[Math.clamp(v(3), 0, FuelRoute.values().length - 1)];
        String status = PlantReactorControllerBlockEntity.STATUS_CODES.get(
                Math.clamp(v(4), 0, PlantReactorControllerBlockEntity.STATUS_CODES.size() - 1));
        int flags = v(16);
        int mode = v(15);

        // Left telemetry panel: auto-classified reactor identity + live neutronics & thermal readouts
        var purpose = ReactorPurpose.values()[Math.clamp((flags >> 7) & 3, 0, ReactorPurpose.values().length - 1)];
        int unit = ((flags >> 9) & 15)-1;
        var types = com.nucleolab.command.VesselGallery.Exhibit.values();
        var model = unit>=0 && unit<types.length?types[unit]:null;
        label(g, model==null?tr("arch." + arch.id):Component.literal(model.displayName()), 14, 31, 122, CYAN);
        if ((flags & 8192)!=0) {
            label(g,Component.translatable("nucleolab.scale.interrupted"),14,43,122,ALERT);
            label(g,coolantLabel(flags,CoolantType.values()[v(2)]),14,54,122,MUTED);
        } else {
            var tags = Component.empty()
                    .append(tr("spectrum." + spec.name().toLowerCase(java.util.Locale.ROOT)))
                    .append(Component.literal((flags & 2) != 0 ? " · GIF IV" : ""))
                    .append(Component.literal(model!=null ? " · "+model.diameter+"×"+model.height+"×"+model.depth() : v(17) > 0 ? String.format(java.util.Locale.ROOT, " · %dx%dx%d", v(17), v(18), v(17)) : ""));
            label(g, tags, 14, 43, 122, GOLD);
            label(g, Component.empty().append(tr("fuel." + fuel.id)).append(Component.literal(" · "))
                    .append(tr("purpose." + purpose.id)), 14, 54, 122, MUTED);
        }
        double k = v(5) / 10000.0;
        int kColor = mode >= 2 ? ALERT : (k >= 0.98 && k <= 1.02 ? GREEN : k > 1.02 ? GOLD : CYAN);
        label(g, fmt("k_eff  %.4f", k), 14, 69, 122, kColor);
        bar(g, 14, 80, 122, (k - 0.65) / 0.45, kColor);

        label(g, fmt("%.1f K   %.2f MPa", v(6) / 10.0, v(7) / 100.0), 14, 90, 122, PAPER);
        var voidText = (flags & 64) != 0
                ? Readout.line("void_warn", Readout.number("%.1f", v(8) / 10.0), v(14))
                : Readout.line("void", Readout.number("%.1f", v(8) / 10.0), v(14));
        label(g, voidText, 14, 102, 122, (flags & 64) != 0 && v(14) > 10 ? ALERT : PAPER);
        label(g, Readout.line("rods", v(9), v(19)), 14, 114, 122, MUTED);
        var cycle=model!=null && (flags&32768)!=0?com.nucleolab.physics.plant.PlantCycle.valueOf(model.name()):null;
        if(cycle!=null && !cycle.generates())label(g,Component.translatable("nucleolab.cycle.heat"),14,128,122,GOLD);
        else label(g, Readout.line("turbine", v(10)), 14, 128, 122, v(10) > 100 ? GREEN : MUTED);
        label(g, fmt("+%d FE/t", v(11)), 14, 140, 122, v(11) > 0 ? GREEN : MUTED);

        double br = v(12) / 100.0;
        label(g, fmt("BR %.2f  ·  %d%%", br, v(13)), 14, 156, 122, br > 1.0 ? GOLD : MUTED);
        bar(g, 14, 168, 122, v(13) / 100.0, br > 1.0 ? GOLD : LINE);
        label(g, tr("bred_slot"), 14, 194, 88, MUTED);

        // Right diagnostic strip below control buttons
        int statusColor = mode >= 2 || v(4) >= 6 ? ALERT : (mode == 1 ? GREEN : GOLD);
        if((flags & 8192)!=0) {
            if(v(23)==-2)paragraph(g,font,Component.translatable("nucleolab.scale.offline",v(20),v(21),v(22)),152,114,155,35,ALERT);
            else if(v(23)<0) paragraph(g,font,Component.translatable("nucleolab.scale.paused"),152,114,155,28,ALERT);
            else {
                label(g,net.minecraft.world.level.block.Block.stateById(v(23)).getBlock().getName(),152,114,155,ALERT);
                label(g,fmt("XYZ  %d  %d  %d",v(20),v(21),v(22)),152,127,155,GOLD);
            }
        } else {
            paragraph(g, font, tr("status." + status), 152, 114, 155, 22, statusColor);
        }
    }
}
