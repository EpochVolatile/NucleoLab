package com.nucleolab.server;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Read-only section probe. Never request a ticket to complete an inspection. */
public final class LoadedArea {
    private LoadedArea() {}

    public static BlockPos missing(ServerLevel level, BlockPos a, BlockPos b) {
        int x0 = Math.min(a.getX(), b.getX()) >> 4;
        int z0 = Math.min(a.getZ(), b.getZ()) >> 4;
        int x1 = Math.max(a.getX(), b.getX()) >> 4;
        int z1 = Math.max(a.getZ(), b.getZ()) >> 4;
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                if (level.getChunkSource().getChunkNow(x, z) == null)
                    return new BlockPos(Math.max(x << 4, Math.min(a.getX(), b.getX())), a.getY(),
                            Math.max(z << 4, Math.min(a.getZ(), b.getZ())));
            }
        }
        return null;
    }
}
