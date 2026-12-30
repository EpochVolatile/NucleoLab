package com.nucleolab.client;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class RenderReach {
    private RenderReach() {}
    static boolean visible(AABB bounds, Vec3 eye, int range) {
        return bounds.distanceToSqr(eye) <= (double)range * range;
    }
}
