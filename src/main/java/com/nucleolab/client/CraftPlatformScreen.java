package com.nucleolab.client;

import com.nucleolab.machine.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

/**
 * Qualification console for the 1:1 15x9x13 CRAFT (夸父) Fusion Engineering Research Platform.
 * Explicitly emphasizes that CRAFT is a non-burning engineering testbed qualifying magnets,
 * high-heat-flux tungsten divertors, and lithium tritium-breeding blankets.
 */
public final class CraftPlatformScreen extends MachineScreen {
    private LabButton toggleBtn;

    public CraftPlatformScreen(MachineMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, "ENGINEERING  /  CRAFT");
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("craft.nucleolab." + key, args);
    }

    @Override protected void init() {
        super.init();
        control(18, 52, 16, 15, Component.literal("−"), 0);
        control(92, 52, 16, 15, Component.literal("+"), 1);
        control(18, 92, 16, 15, Component.literal("−"), 2);
        control(92, 92, 16, 15, Component.literal("+"), 3);
        control(18, 132, 16, 15, Component.literal("−"), 4);
        control(92, 132, 16, 15, Component.literal("+"), 5);
        toggleBtn = control(18, 174, 90, 18, tr("toggle_on"), 6);
    }

    @Override protected void updateControls() {
        toggleBtn.setMessage(tr(v(0) == 1 ? "toggle_off" : "toggle_on"));
    }

    @Override protected void instrument(GuiGraphics g, float partial) {
        boolean active = v(0) == 1;
        int bays = v(11);
        boolean hasMag = (bays & 1) != 0, hasCryo = (bays & 2) != 0;
        boolean hasDiv = (bays & 4) != 0, hasBlk = (bays & 8) != 0;

        // Top warning banner: NOT a plasma-firing tokamak
        g.fill(14, 28, 306, 44, 0xff162936);
        g.renderOutline(14, 28, 292, 16, GOLD);
        center(g, tr("non_burning_banner"), 160, 32, 284, GOLD);

        // Left control column
        center(g, fmt("%d kA", v(1)), 63, 56, 52, CYAN);
        label(g, tr("lbl_current"), 18, 70, 96, MUTED);

        center(g, fmt("%d MW/m²", v(2)), 63, 96, 52, GOLD);
        label(g, tr("lbl_flux"), 18, 110, 96, MUTED);

        center(g, Readout.line("flow", Readout.number("%.1f", v(3) / 10.0)), 63, 136, 52, CYAN);
        label(g, tr("lbl_flow"), 18, 150, 96, MUTED);

        // Right 3-pillar engineering qualification cards
        drawPillar(g, 120, 50, tr("pillar_magnet"),
                hasMag && hasCryo ? Readout.line("margin", Readout.number("%.1f", v(4) / 10.0)) : tr(hasMag ? "need_cryo" : "need_mag_bay"),
                v(5) == 1, v(4) / 1000.0, CYAN);
        drawPillar(g, 120, 96, tr("pillar_divertor"),
                hasDiv ? Readout.line("tiles_peak", v(6), v(13)) : tr("need_div_bay"),
                v(7) == 1, Math.min(1.0, v(6) / 2400.0), v(6) > 2150 ? ALERT : GOLD);
        drawPillar(g, 120, 142, tr(menu.auxiliary(0)>0 ? "handling" : "pillar_blanket"),
                hasBlk ? Readout.line("blanket", Readout.number("%.2f", v(8) / 100.0), v(12)) : tr("need_blk_rig"),
                v(9) == 1, Math.min(1.0, v(8) / 135.0), GREEN);

        // Overall status footer
        boolean allPass = active && v(10) == 1;
        g.fill(120, 188, 306, 208, INK);
        g.renderOutline(120, 188, 186, 20, allPass ? GREEN : LINE);
        center(g, tr(allPass ? "all_pass" : active ? "testing" : "standby"), 213, 194, 178, allPass ? GREEN : GOLD);
    }

    private void drawPillar(GuiGraphics g, int x, int y, Component title, Component detail,
                            boolean pass, double frac, int color) {
        g.fill(x, y, x + 186, y + 40, INK);
        g.renderOutline(x, y, 186, 40, pass ? GREEN : LINE);
        label(g, title, x + 6, y + 5, 130, PAPER);
        label(g, tr(pass ? "pass" : "pending"), x + 140, y + 5, 42, pass ? GREEN : GOLD);
        label(g, detail, x + 6, y + 18, 174, color);
        bar(g, x + 6, y + 31, 174, Math.max(0.0, Math.min(1.0, frac)), pass ? GREEN : color);
    }
}
