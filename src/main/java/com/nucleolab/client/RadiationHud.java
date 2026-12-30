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
        ToastSpace.occupy(g.guiWidth(),box,28);
        // Use absolute GUI coordinates. Subsequent overlays share this pose stack.
        int x = box.x(), y = box.y();
        g.fill(x, y, x + box.width(), y + 28, 0xcd0b1725);
        g.fill(x, y, x + 2, y + 28, 0xff000000 | color);
        LabUi.fit(g, mc.font, top, x + 7, y + 4, box.width() - 14, color);
        LabUi.fit(g, mc.font, bottom, x + 7, y + 16, box.width() - 14, 0xd9e6ee);
    }

    private static final net.minecraft.util.RandomSource CLICKS = net.minecraft.util.RandomSource.create();

    static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.isPaused() || !player.isHolding(GEIGER.get())
                || !LabClientConfig.GEIGER.get() || LabClientConfig.CLICK_VOLUME.get() <= 0) return;
        double rate = player.getData(RADIATION).rate().total();
        int count = com.nucleolab.physics.feedback.Drive.pulses(rate, CLICKS.nextDouble());
        if (count == 0) return;
        // Keep all MC ticks independent. Bound simultaneous mixer voices in rare bursts.
        int voices = Math.min(4,count);
        double amplitude = .55 + .45 * com.nucleolab.physics.feedback.Drive.strength(rate);
        float gain = (float)(LabClientConfig.CLICK_VOLUME.get()*amplitude/Math.sqrt(voices));
        for (int i=0; i<voices; i++) {
            float pitch=.89f+.22f*CLICKS.nextFloat();
            mc.getSoundManager().play(SimpleSoundInstance.forUI(LabSounds.CLICK.get(), pitch, gain));
        }
    }
}
