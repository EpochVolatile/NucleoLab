package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.plant.CondenserBasinBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/**
 * Renders the monumental 15x21x15 hyperbolic cooling tower's interior descending condensation rain
 * hall, assisted fan and water droplet plume at the crown.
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
        if (!ShaftArt.nearby(be))return;
        float phase=ShaftArt.angle(be,partial,com.nucleolab.physics.feedback.Drive.Shaft.TOWER,plume);
        if (!be.fitted())return;
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        var out = PlantMeshHelper.buffer(buffers);
        int topY = be.visualHeight();
        float crownR = Math.max(3.5f, be.visualCrownRadius() - 0.8f);
        // Optional mechanical assist above the rain deck. Keep the service arch free.
        poses.pushPose();
        poses.translate(.5,4.94,.5);
        PlantMeshHelper.box(out,poses.last(),-5.4f,.46f,-.14f,5.4f,.65f,.14f,0x658195,255);
        PlantMeshHelper.box(out,poses.last(),-.14f,.46f,-5.4f,.14f,.65f,5.4f,0x658195,255);
        PlantMeshHelper.drum(out,poses.last(),-.37f,-.23f,-.37f,.37f,.67f,.37f,0xd59752,255);
        poses.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
        ShaftArt.impeller(out,poses,phase,3.88f,8,1.54f);
        poses.popPose();
        if (plume<=.04f || !com.nucleolab.LabClientConfig.PARTICLES.get())return;

        poses.pushPose();
        poses.translate(0.5, 0.0, 0.5);
        var pose = poses.last();

        // 1. Walkable base rain hall: shimmering condensed water pool + descending cooling droplets
        PlantMeshHelper.box(out, pose, -4.5f, 0.82f, -4.5f, 4.5f, 0.94f, 4.5f, 0x38a6ff, (int) (130 * plume));
        int drops = Math.max(2,Math.round(FacilityEffects.detail(16)*plume));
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
        // Request the fog texture last. Switching materials can end the shared
        // vertex buffer on the vanilla renderer.
        MistPlume.draw(poses,buffers,time,topY,crownR,plume);
    }
}
