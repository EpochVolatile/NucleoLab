package com.nucleolab.mixins;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
abstract class ChunkUnloadRetry {
    @Shadow @Final private Long2ObjectLinkedOpenHashMap<ChunkHolder> pendingUnloads;

    // 1.21.1 drains the unload queue without a time budget at shutdown. A ticket can
    // reclaim a holder between scheduling and its save callback. Retrying that old
    // callback while generation owns it can starve the very tasks that release it.
    @Inject(method = "scheduleUnload", at = @At("HEAD"), cancellable = true)
    private void nucleolab$skipReclaimed(long key, ChunkHolder holder, CallbackInfo callback) {
        if (pendingUnloads.get(key) != holder) {
            LogUtils.getLogger().debug("Discarding stale unload for {} (generation refs {})",
                    holder.getPos(), holder.getGenerationRefCount());
            callback.cancel();
        }
    }
}
