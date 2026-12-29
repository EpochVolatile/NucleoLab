package com.nucleolab.client;

import com.nucleolab.radiation.DosimeterItem;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import com.nucleolab.LabSounds;
import com.nucleolab.LabClientConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import static com.nucleolab.radiation.RadiationContent.*;

final class RadiationHud {
    private static final int[] COLORS = {0x89e2ff, 0xacf2cd, 0xffdb70, 0xff9658, 0xff646b};

    private RadiationHud() {}

    static void draw(GuiGraphics g, DeltaTracker time) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.screen != null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        boolean geiger = player.isHolding(GEIGER.get());
        boolean dosimeter = player.isHolding(DOSIMETER.get());
        if (!geiger && !dosimeter) return;

        var rate = player.getData(RADIATION).rate();
        int color = COLORS[rate.band().ordinal()];
        var zone = Component.translatable("meter.nucleolab." + rate.band().name().toLowerCase(Locale.ROOT));
        var top = Component.translatable("meter.nucleolab.rate", String.format(Locale.ROOT, "%.2f", rate.total()), zone);
        var meter = player.getMainHandItem().is(DOSIMETER.get()) ? player.getMainHandItem() : player.getOffhandItem();
        var bottom = dosimeter ? DosimeterItem.reading(meter) : Component.literal(String.format(Locale.ROOT,
                "α %.2f  β %.2f  γ %.2f  n %.2f", rate.alpha(), rate.beta(), rate.gamma(), rate.neutron()));
        var box = HudLayout.meter(g.guiWidth(), ToastSpace.width(), ToastSpace.top(),
                Math.max(mc.font.width(top), mc.font.width(bottom)));
        if (box.width() < 40) return;
        // Use absolute GUI coordinates. Subsequent overlays share this pose stack.
        int x = box.x(), y = box.y();
        g.fill(x, y, x + box.width(), y + 28, 0xcd0b1725);
        g.fill(x, y, x + 2, y + 28, 0xff000000 | color);
        LabUi.fit(g, mc.font, top, x + 7, y + 4, box.width() - 14, color);
        LabUi.fit(g, mc.font, bottom, x + 7, y + 16, box.width() - 14, 0xd9e6ee);
    }

    private static int cooldown;

    static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || !player.isHolding(GEIGER.get())) { cooldown = 0; return; }
        if (mc.isPaused()) return;
        double rate = player.getData(RADIATION).rate().total();
        if (cooldown > 0) { cooldown--; return; }
        double intensity = Math.min(1, Math.log1p(Math.max(0, rate)) / 6);
        double probability = 0.008 + intensity * 0.91;
        if (LabClientConfig.GEIGER.get() && LabClientConfig.CLICK_VOLUME.get() > 0
                && player.getRandom().nextDouble() < probability) {
            cooldown = intensity < 0.25 ? 5 : intensity < 0.65 ? 3 : 1;
            float gain = (float) (LabClientConfig.CLICK_VOLUME.get() * (0.55 + 0.45 * intensity));
            mc.getSoundManager().play(SimpleSoundInstance.forUI(LabSounds.CLICK.get(), 1.0f, gain));
        }
    }
}
