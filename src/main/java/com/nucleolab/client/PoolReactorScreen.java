package com.nucleolab.client;

import com.nucleolab.physics.reactor.ReactorCellType;
import com.nucleolab.physics.reactor.ReactorGrid;
import com.nucleolab.physics.reactor.XenonPoisonModel;
import com.nucleolab.reactor.PoolReactorMenu;
import com.nucleolab.reactor.ReactorControlActionPayload;
import com.nucleolab.reactor.ReactorControlActionPayload.Action;
import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.nucleolab.client.LabUi.*;
import static com.nucleolab.reactor.ReactorContent.*;

public final class PoolReactorScreen extends AbstractContainerScreen<PoolReactorMenu> {
    private static final int MAP_X = 11, MAP_Y = 40, MAP_WIDTH = 90;
    private final EnumMap<Action, LabButton> controls = new EnumMap<>(Action.class);
    private final XenonPlot history = new XenonPlot();

    public PoolReactorScreen(PoolReactorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 302;
        imageHeight = 232;
    }

    @Override protected void init() {
        super.init();
        control(10, 61, "withdraw", Action.WITHDRAW);
        control(74, 61, "insert", Action.INSERT);
        control(10, 125, "reset", Action.RESET);
        control(139, 83, "interlock_on", Action.TOGGLE_INTERLOCK);
        control(226, 66, "scram", Action.SCRAM);
        control(10, 100, "xenon_off", Action.TOGGLE_XENON);
        control(214, 78, "exchange", Action.EXCHANGE);
        controls.get(Action.TOGGLE_XENON).setTooltip(Tooltip.create(text("xenon_tip")));
        controls.get(Action.EXCHANGE).setTooltip(Tooltip.create(text("exchange_tip")));
    }

    private static Component text(String id, Object... values) {
        return Component.translatable("pool.nucleolab." + id, values);
    }

    private void control(int x, int w, String key, Action action) {
        int y = action == Action.TOGGLE_XENON || action == Action.EXCHANGE ? 164 : 138;
        var button = new LabButton(leftPos + x, topPos + y, w, 22, text(key), action == Action.SCRAM,
                b -> PacketDistributor.sendToServer(new ReactorControlActionPayload(menu.pos(), menu.containerId, action)));
        controls.put(action, addRenderableWidget(button));
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        var core = menu.reactor();
        boolean ready = core != null && core.assembled();
        boolean tripped = core != null && core.state().scramActive();
        boolean enabled = core != null && core.xenonEnabled();
        if (!enabled) history.clear();
        var mode = controls.get(Action.TOGGLE_XENON);
        mode.active = ready || enabled;
        mode.setMessage(text(enabled ? "xenon_on" : "xenon_off"));
        mode.selected(enabled);
        controls.get(Action.EXCHANGE).visible = enabled;
        controls.get(Action.EXCHANGE).active = enabled && ready && tripped && core.xenon().spent();
        controls.get(Action.RESET).visible = tripped;
        controls.get(Action.RESET).active = ready && core.state().coreTempKelvin() <= 520;
        controls.get(Action.INSERT).visible = controls.get(Action.WITHDRAW).visible = !tripped;
        controls.get(Action.INSERT).active = ready && core.insertion() < 1;
        controls.get(Action.WITHDRAW).active = ready && core.insertion() > 0;
        controls.get(Action.SCRAM).active = core != null && !tripped;
        controls.get(Action.TOGGLE_INTERLOCK).active = ready;
        controls.get(Action.TOGGLE_INTERLOCK).setMessage(text(core == null || core.interlock() ? "interlock_on" : "interlock_off"));
        super.render(g, mouseX, mouseY, partial);
        if (ready && !enabled) {
            int x = mouseX - leftPos - MAP_X, y = mouseY - topPos - MAP_Y;
            var grid = core.structure().grid();
            int pitch = MAP_WIDTH / grid.size();
            if (x >= 0 && y >= 0 && x < pitch * grid.size() && y < pitch * grid.size()) {
                g.renderTooltip(font, block(grid.cell(x / pitch, y / pitch)).getName(), mouseX, mouseY);
            }
        }
    }

    @Override protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        panel(g, leftPos, topPos, imageWidth, imageHeight);
        g.fill(leftPos + 9, topPos + 38, leftPos + 103, topPos + 132, INK);
        g.fill(leftPos + 9, topPos + 190, leftPos + 293, topPos + 225, INK);
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 10, 7, PAPER, false);
        var core = menu.reactor();
        if (core == null || core.structure() == null) {
            fit(g, font, text("waiting"), 14, 203, 274, MUTED);
            return;
        }
        var state = core.state();
        var layout = core.structure();
        String code = layout.valid() ? state.statusCode() : "incomplete";
        double k = state.keff();
        int color = !layout.valid() || state.scramActive() ? ALERT : k < 0.998 ? CYAN : k > 1.002 ? GOLD : GREEN;
        var status = text("state." + code);
        int right = 291;
        g.drawString(font, status, right - font.width(status), 7, color, false);
        if (layout.valid() && core.xenonEnabled()) {
            history.draw(g, font, minecraft.level.getGameTime(), core.xenon());
        } else {
            fit(g, font, text("map", layout.size(), layout.size()), 11, 27, MAP_WIDTH, MUTED);
            drawGrid(g, layout.grid());
        }
        pair(g, 28, Component.literal("k_eff"), format("%.5f", k), color);
        g.fill(113, 41, 193, 46, 0xff246b91);
        g.fill(193, 41, 211, 46, 0xff4dba85);
        g.fill(211, 41, 291, 46, 0xffbd7339);
        int cursor = 113 + (int) (177 * Math.clamp((k - 0.98) / 0.04, 0, 1));
        g.fill(cursor, 39, cursor + 2, 48, PAPER);
        pair(g, 54, text("temperature"), format("%.1f K", state.coreTempKelvin()), PAPER);
        bar(g, 113, 65, 178, (state.coreTempKelvin() - 300) / 220, state.coreTempKelvin() > 470 ? ALERT : GOLD);
        pair(g, 77, text("power"), format("%.2f MW", state.thermalPowerMW()), PAPER);
        bar(g, 113, 88, 178, state.thermalPowerMW() / 16, CYAN);
        pair(g, 99, text("electric"), format("%.1f FE/t", core.fePerTick()), GREEN);
        pair(g, 114, text("insertion"), format("%.0f%%", core.insertion() * 100), PAPER);
        bar(g, 113, 125, 178, core.insertion(), 0xffb7c9d5);
        var explanation = layout.valid() ? text("explain." + code) : layout.diagnosis();
        if (core.xenonEnabled()) {
            var lesson = core.xenon();
            var atoms = lesson.state();
            var phase = lesson.phase() == XenonPoisonModel.Phase.PAST_PEAK ? text("peak", format("%.4f", lesson.peak()))
                    : text(lesson.phase() == XenonPoisonModel.Phase.TRANSIENT ? "transient"
                    : state.scramActive() ? "idle" : "buildup");
            fit(g, font, phase, 116, 171, 92, lesson.phase() == XenonPoisonModel.Phase.PAST_PEAK ? GREEN : CYAN);
            fit(g, font, Component.literal("I-135  " + format("%.4f", atoms.iodine())), 14, 195, 85, GOLD);
            fit(g, font, Component.literal("Xe-135  " + format("%.4f", atoms.xenon())), 103, 195, 85, CYAN);
            fit(g, font, Component.literal("Δk Xe  " + format("%.6f", Math.abs(atoms.deltaK()) < .0000005 ? 0 : atoms.deltaK())), 195, 195, 93, PAPER);
            if (layout.valid() && code.equals("scram")) {
                explanation = text(switch (lesson.phase()) {
                    case BUILDING -> "insufficient";
                    case TRANSIENT -> "pit";
                    case PAST_PEAK -> "falling";
                });
            }
        } else {
            fit(g, font, text("optional"), 118, 171, 172, MUTED);
            fit(g, font, text("no_xenon"), 14, 195, 274, CYAN);
        }
        g.fill(14, 206, 288, 207, LINE);
        fit(g, font, explanation, 14, 212, 274, layout.valid() ? PAPER : GOLD);
    }

    private static String format(String pattern, double value) {
        return String.format(Locale.ROOT, pattern, value);
    }

    private void pair(GuiGraphics g, int y, Component title, String value, int color) {
        fit(g, font, title, 113, y, 108, MUTED);
        g.drawString(font, value, 291 - font.width(value), y, color, false);
    }

    private void drawGrid(GuiGraphics g, ReactorGrid grid) {
        int pitch = MAP_WIDTH / grid.size();
        for (int z = 0; z < grid.size(); z++) for (int x = 0; x < grid.size(); x++) {
            var cell = grid.cell(x, z);
            int left = MAP_X + x * pitch, top = MAP_Y + z * pitch;
            g.fill(left, top, left + pitch - 1, top + pitch - 1,
                    cell == ReactorCellType.WATER_COOLANT ? 0xff2377ae : 0xff213e52);
            if (cell == ReactorCellType.EMPTY || cell == ReactorCellType.WATER_COOLANT) continue;
            g.pose().pushPose();
            g.pose().translate(left + 1, top + 1, 0);
            float scale = (pitch - 3) / 16f;
            g.pose().scale(scale, scale, 1);
            g.renderItem(block(cell).asItem().getDefaultInstance(), 0, 0);
            g.pose().popPose();
        }
    }

    private static Block block(ReactorCellType cell) {
        return switch (cell) {
            case WATER_COOLANT -> Blocks.WATER;
            case GRAPHITE_MODERATOR -> GRAPHITE.get();
            case CONTROL_ROD -> CONTROL.get();
            case LEU_FUEL_ROD -> FUEL.get();
            case REFLECTOR -> WALL.get();
            case EMPTY -> Blocks.AIR;
        };
    }
}
