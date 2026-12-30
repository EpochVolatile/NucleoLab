package com.nucleolab.client;

import com.nucleolab.ic.IcContent;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.ic.NeutronDetectorSimulator;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.BonnerSphereSize;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronInput;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronSpectrumType;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Live Neutron Detection, Bonner Sphere Moderation, CLYC PSD & Gold-197 Activation Bench Screen. */
final class NeutronBenchScreen extends MachineScreen {
    private static final int EMERALD = 0xff34d399;
    private LabButton fieldBtn, bonnerBtn, atmBtn, actBtn;

    NeutronBenchScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "NEUT");
    }

    @Override protected void init() {
        super.init();
        fieldBtn = control(12, 30, 124, 16, Component.empty(), 1);
        bonnerBtn = control(12, 50, 74, 16, Component.empty(), 2);
        atmBtn = control(90, 50, 46, 16, Component.empty(), 3);
        actBtn = control(12, 72, 124, 18, Component.translatable("ic.nucleolab.neutron.btn_log"), 0);
    }

    @Override protected void updateControls() {
        int fm = Math.floorMod(v(0), 5);
        var bs = BonnerSphereSize.values()[Math.floorMod(v(1), BonnerSphereSize.values().length)];
        fieldBtn.active=v(6)==0;
        fieldBtn.setMessage(Component.translatable(v(6)==0?"ic.nucleolab.neutron.field_" + fm:
                v(6)<0?"nucleolab.ref.off":fm==1?"nucleolab.ref.thermal":"nucleolab.ref.fast"));
        bonnerBtn.setMessage(bs.inches == 0 ? Component.translatable("ui2.nucleolab.pe_bare") : Component.translatable("ui2.nucleolab.pe_in", bs.inches));
        bonnerBtn.active = !empty(1);
        atmBtn.setMessage(Component.literal(v(2) + " atm"));
        actBtn.active = !empty(0) && v(6)>=0;
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int fm = Math.floorMod(v(0), 5);
        var bs = BonnerSphereSize.values()[Math.floorMod(v(1), BonnerSphereSize.values().length)];
        int atm = Math.max(1, v(2));
        double worldN = v(3);
        double worldG = v(4);
        int irr = v(5);

        label(g, Component.translatable("ic.nucleolab.neutron.slot_det"), 12, 178, 30, EMERALD);
        label(g, Component.translatable("ic.nucleolab.neutron.slot_pe"), 42, 178, 30, CYAN);
        label(g, Component.translatable("detector.nucleolab.mca.slot_card"), 71, 178, 32, MUTED);
        label(g, Component.translatable("detector.nucleolab.mca.slot_out"), 110, 178, 28, GREEN);

        int px = 152, py = 44, pw = 154, ph = 72;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        var s0 = menu.getSlot(0).getItem();
        DetectorArchetype det = s0.is(IcContent.HE3_NEUTRON_TUBE.get()) || s0.is(IcContent.BF3_NEUTRON_TUBE.get())
                ? DetectorArchetype.HE3_PROPORTIONAL
                : s0.is(IcContent.FISSION_CHAMBER_PROBE.get()) ? DetectorArchetype.FISSION_CHAMBER
                : s0.is(IcContent.CLYC_PSD_PROBE.get()) ? DetectorArchetype.CLYC_PSD
                : s0.is(IcContent.GOLD_ACTIVATION_FOIL.get()) ? DetectorArchetype.ACTIVATION_FOIL : null;

        if(v(6)<0) {
            paragraph(g,font,Component.translatable("nucleolab.ref.help"),12,98,124,72,GOLD);
            center(g,Component.translatable("nucleolab.ref.off"),px+pw/2,py+30,pw-8,ALERT);
            return;
        }
        if (det == null) {
            paragraph(g, font, Component.translatable("ic.nucleolab.neutron.insert"), 12, 98, 124, 72, MUTED);
            center(g, Component.translatable("ic.nucleolab.neutron.no_det"), px + pw / 2, py + 30, pw - 8, MUTED);
            return;
        }

        var spec = switch (fm) {
            case 1 -> NeutronSpectrumType.THERMAL_0025EV;
            case 2, 4 -> NeutronSpectrumType.FISSION_2MEV;
            case 3 -> NeutronSpectrumType.FUSION_DT_14MEV;
            default -> worldN > 400.0 ? NeutronSpectrumType.FUSION_DT_14MEV : NeutronSpectrumType.FISSION_2MEV;
        };
        double flux = v(6)>0?((v(7)<<16)|(v(3)&65535)):fm == 0 ? worldN : fm == 1 ? 2_000 : fm == 2 ? 4_500 : fm == 3 ? 8_000 : 5_000;
        double gamma = v(6)>0?0:fm == 0 ? worldG : fm == 1 ? 15 : fm == 2 ? 180 : fm == 3 ? 350 : 25_000;
        var m = NeutronDetectorSimulator.evaluate(new NeutronInput(
                det, s0.is(IcContent.BF3_NEUTRON_TUBE.get()), atm, bs, spec, flux, gamma, v(6)>0?irr:Math.max(70, irr)));

        // Left telemetry
        label(g, Component.translatable("ic.nucleolab.neutron.status." + m.statusCode()),
                12, 98, 124, m.measurementValid() ? GREEN : ALERT);
        label(g, Readout.line("flux", Readout.number("%.0f", flux), Readout.number("%.0f", gamma)), 12, 112, 124, CYAN);
        label(g, Readout.line("moderation", Readout.number("%.0f", m.thermalModerationEfficiency() * 100.0), Readout.number("%.0f", m.trueNeutronCps())),
                12, 124, 124, EMERALD);
        String extra = det == DetectorArchetype.CLYC_PSD
                ? Readout.text("psd", Readout.number("%.2f", m.psdFigureOfMerit()))
                : det == DetectorArchetype.ACTIVATION_FOIL
                ? String.format(Locale.ROOT, "Au-198: %.0f Bq (411.8 keV)", m.inducedAu198Bq())
                : Readout.text("rejection", Readout.number("%.0e", m.gammaRejectionRatio()));
        label(g, Component.literal(extra), 12, 136, 124, GOLD);

        // Right visualization: CLYC 32-bin PSD histogram OR Bonner Sphere Response Bars (0"/2"/5"/10"/12")
        if (det == DetectorArchetype.CLYC_PSD) {
            label(g, Component.translatable("ui.nucleolab.clyc_psd_title"), px, 30, pw, EMERALD);
            double maxH = 10.0;
            for (double v : m.psdHistogram32()) if (v > maxH) maxH = v;
            for (int i = 0; i < m.psdHistogram32().length; i++) {
                int bx = px + 2 + i * (pw - 4) / m.psdHistogram32().length;
                int bw = Math.max(2, (pw - 4) / m.psdHistogram32().length - 1);
                int bh = Math.max(0, Math.min(ph - 4, (int) Math.round(m.psdHistogram32()[i] / maxH * (ph - 8))));
                int col = i < 13 ? GOLD : EMERALD;
                if (bh > 0) g.fill(bx, py + ph - 2 - bh, bx + bw, py + ph - 2, col);
            }
            label(g, Component.translatable("ui.nucleolab.clyc_psd_legend"), px, py + ph + 4, pw, MUTED);
        } else {
            label(g, Component.translatable("ui2.nucleolab.bonner_mod", spec.id), px, 30, pw, CYAN);
            var spheres = BonnerSphereSize.values();
            int barW = (pw - 18) / spheres.length;
            for (int i = 0; i < spheres.length; i++) {
                double r = NeutronDetectorSimulator.bonnerResponse(spheres[i], spec);
                int bx = px + 6 + i * (barW + 2);
                int bh = Math.max(2, (int) Math.round(r * (ph - 16)));
                boolean cur = spheres[i] == bs;
                g.fill(bx, py + ph - 12 - bh, bx + barW, py + ph - 12, cur ? EMERALD : 0xff2c5570);
                center(g, Component.literal(spheres[i].inches == 0 ? "0\"" : spheres[i].inches + "\""),
                        bx + barW / 2, py + ph - 10, barW + 4, cur ? GOLD : MUTED);
            }
            label(g, Readout.line("reconstructed", Readout.number("%.0f", m.reconstructedFluxNcm2s())),
                    px, py + ph + 4, pw, m.measurementValid() ? GREEN : GOLD);
        }
    }
}
