package com.nucleolab.client;

import com.nucleolab.climate.InfoPanelNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.nucleolab.client.LabUi.*;

/** Interactive structured instrument console GUI with telemetry bars and server action buttons. */
public final class InfoPanelScreen extends Screen {
    private static final int W = 324;
    private InfoPanelNet.Panel data;
    private int left, top, boxH;

    private InfoPanelScreen(InfoPanelNet.Panel data) {
        super(data.title());
        this.data = data;
    }

    public static void bind() {
        InfoPanelNet.clientOpener = pkt -> {
            var mc = Minecraft.getInstance();
            if (mc.screen instanceof InfoPanelScreen current
                    && !pkt.handlerKey().isEmpty()
                    && current.data.handlerKey().equals(pkt.handlerKey())
                    && current.data.pos().equals(pkt.pos())) {
                current.data = pkt;
                current.rebuildWidgets();
            } else {
                mc.setScreen(new InfoPanelScreen(pkt));
            }
        };
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
    }

    private int colorOf(int code) {
        return switch (code) {
            case InfoPanelNet.GREEN -> GREEN;
            case InfoPanelNet.GOLD -> GOLD;
            case InfoPanelNet.ALERT -> ALERT;
            default -> CYAN;
        };
    }

    @Override protected void init() {
        int meterH = data.meters().size() * 22;
        int lineH = data.lines().size() * 19;
        int footerH = data.footer().getString().isEmpty() ? 0 : 16;
        int btnRowH = data.buttons().isEmpty() ? 24 : 28;
        boxH = Math.clamp(46 + meterH + lineH + footerH + btnRowH, 128, 256);
        left = (width - W) / 2;
        top = (height - boxH) / 2;

        int by = top + boxH - 26;
        int count = data.buttons().size();
        if (count == 0) {
            addRenderableWidget(new LabButton(left + W - 74, by, 64, 18,
                    Component.translatable("schoolui.nucleolab.close"), false, b -> onClose()));
        } else {
            int closeW = 54;
            int avail = W - 20 - closeW - 6;
            int gap = 4;
            int bw = Math.max(52, (avail - gap * (count - 1)) / count);
            for (int i = 0; i < count; i++) {
                var spec = data.buttons().get(i);
                int id = spec.id();
                var btn = new LabButton(left + 10 + i * (bw + gap), by, bw, 18,
                        spec.label(), spec.emergency(), b -> sendAction(id));
                btn.active = spec.active();
                addRenderableWidget(btn);
            }
            addRenderableWidget(new LabButton(left + W - 10 - closeW, by, closeW, 18,
                    Component.translatable("schoolui.nucleolab.close"), false, b -> onClose()));
        }
    }

    private void sendAction(int id) {
        if (data.handlerKey().isEmpty()) return;
        PacketDistributor.sendToServer(new InfoPanelNet.Action(data.pos(), data.handlerKey(), id));
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        super.render(g, mx, my, partial);
        int x = left, y = top;
        int accentColor = colorOf(data.accent());
        panel(g, x, y, W, boxH);
        g.fill(x, y, x + W, y + 2, accentColor);
        fit(g, font, data.title(), x + 10, y + 7, 185, PAPER);
        fit(g, font, data.subtitle(), x + 200, y + 7, 114, accentColor);

        int footerH = data.footer().getString().isEmpty() ? 0 : 16;
        int bodyBottom = y + boxH - 32 - footerH;
        g.fill(x + 10, y + 25, x + W - 10, bodyBottom, INK);

        int ry = y + 31;
        for (var mt : data.meters()) {
            if (ry + 18 > bodyBottom) break;
            int mc = colorOf(mt.accent());
            fit(g, font, mt.label(), x + 16, ry, 145, MUTED);
            fit(g, font, mt.value(), x + 168, ry, 140, mc);
            bar(g, x + 16, ry + 11, W - 32, mt.fraction(), mc);
            ry += 22;
        }
        for (var line : data.lines()) {
            if (ry + 15 > bodyBottom) break;
            g.fill(x + 16, ry, x + W - 16, ry + 15, 0xff0d1e2c);
            g.fill(x + 16, ry, x + 18, ry + 15, accentColor);
            fit(g, font, line, x + 23, ry + 3, W - 44, PAPER);
            ry += 19;
        }
        if (footerH > 0) {
            fit(g, font, data.footer(), x + 12, bodyBottom + 4, W - 24, GOLD);
        }
        for (var widget : renderables) widget.render(g, mx, my, partial);
    }
}
