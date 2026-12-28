package com.nucleolab.client;

import com.nucleolab.physics.nuclide.DecayEngine;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.nuclide.RadiationType;
import com.nucleolab.sample.NuclideAnalyzerMenu;
import com.nucleolab.sample.NuclideSampleComponent;
import com.nucleolab.sample.NuclideSampleItem;
import com.nucleolab.sample.SampleContent;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static com.nucleolab.client.LabUi.*;

public final class NuclideAnalyzerScreen extends AbstractContainerScreen<NuclideAnalyzerMenu> {
    private Button analyze;

    public NuclideAnalyzerScreen(NuclideAnalyzerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 232;
        imageHeight = 210;
    }

    @Override
    protected void init() {
        super.init();
        analyze = addRenderableWidget(new LabButton(leftPos + 9, topPos + 69, 66, 18,
                Component.translatable("analyzer.nucleolab.scan"), false, button -> {
            if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
        }));
    }

    private NuclideSampleComponent sample() {
        return menu.getSlot(0).getItem().get(SampleContent.COMPONENT.get());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        analyze.active = sample() != null;
        super.render(g, mouseX, mouseY, partial);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        panel(g, leftPos, topPos, imageWidth, imageHeight);
        g.fill(leftPos + 82, topPos + 27, leftPos + 223, topPos + 103, INK);
        for (var slot : menu.slots) {
            int x = leftPos + slot.x - 1, y = topPos + slot.y - 1;
            g.fill(x, y, x + 18, y + 18, INK);
            g.renderOutline(x, y, 18, 18, slot.index == 0 ? CYAN : LINE);
        }
        g.renderOutline(leftPos + 27, topPos + 30, 30, 30, LINE);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int x, int y) {
        g.drawString(font, title, 9, 7, PAPER, false);
        g.drawString(font, playerInventoryTitle, 36, 113, MUTED, false);
        var sample = sample();
        if (sample == null) {
            g.drawWordWrap(font, Component.translatable("analyzer.nucleolab.insert"), 92, 44, 118, MUTED);
            return;
        }
        var spec = NuclideRegistry.require(sample.primaryNuclideId());
        var label = sample.identified() ? Component.literal(spec.label()) : Component.translatable("analyzer.nucleolab.unknown");
        fit(g, font, label, 89, 32, 70, CYAN);
        fit(g, font, Component.translatable("analyzer.nucleolab.rate"), 164, 32, 54, MUTED);
        var channels = DecayEngine.instantaneousSourceStrength(sample.composition());
        double a = channels.get(RadiationType.ALPHA);
        double b = channels.get(RadiationType.BETA_MINUS) + channels.get(RadiationType.BETA_PLUS);
        double c = channels.get(RadiationType.GAMMA);
        double max = Math.max(1e-12, Math.max(a, Math.max(b, c)));
        channel(g, 45, "α", a, max, GOLD);
        channel(g, 57, "β", b, max, 0xff72c3ff);
        channel(g, 69, "γ", c, max, 0xffd1a1ff);
        if (sample.identified()) {
            fit(g, font, NuclideSampleItem.fraction(sample), 89, 81, 129, PAPER);
            sample.leadingDaughter().ifPresent(id -> fit(g, font,
                    Component.translatable("sample.nucleolab.daughter", NuclideRegistry.require(id).label()), 89, 92, 129, MUTED));
        }
    }

    private void channel(GuiGraphics g, int y, String symbol, double value, double max, int color) {
        g.drawString(font, symbol, 89, y, color, false);
        bar(g, 101, y + 1, 73, value / max, color);
        fit(g, font, Component.literal(String.format(Locale.ROOT, "%.2f", value)), 179, y, 39, PAPER);
    }
}
