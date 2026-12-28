package com.nucleolab.client;

import com.nucleolab.NucleoLab;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** Revisit distant sections missed by the incremental visibility graph during streaming. */
@EventBusSubscriber(modid = NucleoLab.MODID, value = Dist.CLIENT)
public final class TerrainVisibility {
    private static final Refresh REFRESH = new Refresh();

    @SubscribeEvent public static void loaded(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide()) REFRESH.loaded();
    }

    @SubscribeEvent public static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) REFRESH.clear();
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (!REFRESH.due()) return;
        var client = Minecraft.getInstance();
        // Invalidate only visibility. Keep terrain meshes, lighting and chunk data.
        if (client.level != null) client.levelRenderer.needsUpdate();
    }

    static final class Refresh {
        private int quiet, pending;

        void loaded() {
            quiet = 6;
            if (pending == 0) pending = 40;
        }

        boolean due() {
            if (pending == 0 || (--pending > 0 && --quiet > 0)) return false;
            clear();
            return true;
        }

        void clear() {
            pending = quiet = 0;
        }
    }
}
