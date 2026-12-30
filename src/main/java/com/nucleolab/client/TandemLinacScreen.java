package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator;
import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/** Tandem Van de Graaff & 2 K Niobium SRF Superconducting LINAC Screen. */
final class TandemLinacScreen extends MachineScreen {
    private LabButton modeBtn, valBtn, cryoBtn, syncBtn, fireBtn;

    TandemLinacScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "LINAC", true);
    }

    @Override protected void init() {
        super.init();
        modeBtn = control(12, 28, 124, 16, Component.empty(), 0);
        valBtn = control(12, 46, 60, 15, Component.empty(), 1);
        cryoBtn = control(76, 46, 60, 15, Component.empty(), 2);
        syncBtn = control(12, 64, 124, 15, Component.empty(), 3);
        fireBtn = control(12, 82, 124, 17, Component.translatable("acc.nucleolab.btn_fire"), 4);
    }

    @Override protected void updateControls() {
        int f = v(0);
        boolean linac = (f & 1) != 0;
        modeBtn.setMessage(Component.translatable(linac ? "ui2.nucleolab.stage_srf" : "ui2.nucleolab.stage_tandem"));
        valBtn.setMessage(Component.literal(linac ? v(3) + " MV/m" : v(1) + " MV"));
        cryoBtn.setMessage(Component.translatable(linac ? ((f & 2) != 0 ? "ui2.nucleolab.he2k_on" : "ui2.nucleolab.warm_err") : ((f & 2) != 0 ? "ui2.nucleolab.sf6_ok" : "ui2.nucleolab.no_sf6")));
        syncBtn.setMessage(linac ? Component.translatable((f & 4) != 0 ? "ui2.nucleolab.rf_sync_ok" : "ui2.nucleolab.rf_desync") : Component.translatable("ui2.nucleolab.q_stripper", v(2)));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        int f = v(0);
        boolean linac = (f & 1) != 0;
        label(g, Component.translatable("ui2.nucleolab.slot_foil_nb"), 16, 178, 36, CYAN);
        label(g, Component.translatable("ui2.nucleolab.slot_gas_he"), 52, 178, 36, GOLD);
        int px = 152, py = 36, pw = 154, ph = 84;
        g.fill(px, py, px + pw, py + ph, 0xff06101a);
        g.renderOutline(px, py, pw, ph, LINE);

        if (!linac) {
            var r = AcceleratorLadderSimulator.evaluateTandem(new TandemInput(v(1), v(2), (f & 8) != 0, (f & 2) != 0));
            label(g, fmt("E_out = %.1f MeV  [(1+%d)×%d MV]", r.outputEnergyMeV(), v(2), v(1)),
                    12, 106, 124, r.beamExtracted() ? GREEN : ALERT);
            label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()), 12, 122, 124, r.beamExtracted() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.tandem_stripper"), px + 4, py + 6, pw - 8, CYAN);
            g.fill(px + 10, py + 38, px + 74, py + 42, 0xfff59e0b);
            g.fill(px + 74, py + 24, px + 80, py + 56, (f & 8) != 0 ? 0xffcbd5e1 : 0xffef4444);
            g.fill(px + 80, py + 38, px + 144, py + 42, r.beamExtracted() ? 0xff38bdf8 : 0xff475569);
        } else {
            int cav = (f & 16) != 0 ? 12 : 0;
            var r = AcceleratorLadderSimulator.evaluateLinac(new LinacInput(Math.max(1, cav), v(3), (f & 2) != 0, (f & 4) != 0, cav > 0));
            label(g, fmt("E = %.0f MeV · β = %.3f", r.outputEnergyMeV(), r.relativisticBeta()),
                    12, 106, 124, r.beamExtracted() ? GREEN : ALERT);
            label(g, Component.translatable("acc.nucleolab.status." + r.statusCode()), 12, 122, 124, r.beamExtracted() ? GREEN : GOLD);
            label(g, Component.translatable("ui.nucleolab.linac_srf_stages"), px + 4, py + 6, pw - 8, CYAN);
            for (int c = 0; c < 6; c++) {
                int bx = px + 10 + c * 22;
                int bw = 8 + c * 2;
                g.fill(bx, py + 28, bx + bw, py + 54, r.beamExtracted() ? 0xff0ea5e9 : 0xff475569);
            }
            label(g, Readout.line("drift", Readout.number("%.1f", r.dtlDriftTubeSpacingCm())), px + 4, py + 66, pw - 8, GOLD);
        }
        caption(g, Component.translatable("acc.nucleolab.linac.hint"));
    }
}
