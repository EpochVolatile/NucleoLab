package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.plant.CondenserBasinBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/**
 * Renders the monumental 15x21x15 hyperbolic cooling tower's interior descending condensation rain
 * hall and supplies the crown position for the rising water-vapor particles.
 */
public final class CoolingTowerRenderer implements BlockEntityRenderer<CondenserBasinBlockEntity> {
    public CoolingTowerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(CondenserBasinBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 38, 0).inflate(10, 2, 10);
    }

    @Override public int getViewDistance() { return 96; }

    @Override public void render(CondenserBasinBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        float plume = be.plumeIntensity();
        if (be.getLevel() == null || plume <= 0.04f) return;
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        var out = PlantMeshHelper.buffer(buffers);
        int topY = be.visualHeight();
        float crownR = Math.max(3.5f, be.visualCrownRadius() - 0.8f);
        FacilityEffects.vent(be, FacilityEffects.Kind.PLUME, .5, topY + .9, .5, crownR * .84);

        poses.pushPose();
        poses.translate(0.5, 0.0, 0.5);
        var pose = poses.last();

        // 1. Walkable base rain hall: shimmering condensed water pool + descending cooling droplets
        PlantMeshHelper.box(out, pose, -4.5f, 0.82f, -4.5f, 4.5f, 0.94f, 4.5f, 0x38a6ff, (int) (130 * plume));
        int drops = FacilityEffects.detail(12);
        for (int i = 0; i < drops; i++) {
            double ang = i * (Math.PI * 2.0 / drops);
            float rad = 1.6f + (i % 3) * 1.15f;
            float rx = (float) Math.cos(ang) * rad;
            float rz = (float) Math.sin(ang) * rad;
            float fallY = 4.5f - (float) (((time * 1.8 + i * 0.27) % 1.0) * 3.6f);
            PlantMeshHelper.box(out, pose, rx - 0.08f, fallY - 0.35f, rz - 0.08f,
                    rx + 0.08f, fallY + 0.35f, rz + 0.08f, 0xb8f0ff, (int) (155 * plume));
        }

        poses.popPose();
    }
}
