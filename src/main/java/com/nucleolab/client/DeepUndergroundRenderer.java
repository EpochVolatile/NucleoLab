package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.megascience.DeepUndergroundBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for JUNO 20-kt Neutrino Sphere & PandaX Xe-136 TPC — expands to 7 m glowing sphere inside 1:1 Cavern! */
final class DeepUndergroundRenderer implements BlockEntityRenderer<DeepUndergroundBlockEntity> {
    DeepUndergroundRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(DeepUndergroundBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(DeepUndergroundBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.JUNO_SPHERE_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float glow = (float) (0.5 + 0.5 * Math.sin((t + partial) * 0.14));
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 5.0, 0.5);
            var p = pose.last();
            int col = be.pandaXMode() ? 0x0EA5E9 : 0xF59E0B;
            PlantMeshHelper.globe(out, p, -3.2f, -3.2f, -3.2f, 3.2f, 3.2f, 3.2f, col, (int) (70 + 35 * glow));
            // Prompt positron + delayed Gd-157 neutron capture flash inside acrylic sphere!
            float fx = (float) Math.sin((t + partial) * 0.09) * 1.6f;
            float fy = (float) Math.cos((t + partial) * 0.11) * 1.4f;
            PlantMeshHelper.globe(out, p, fx - 0.35f, fy - 0.35f, -0.35f, fx + 0.35f, fy + 0.35f, 0.35f, 0xFEF08A, 220);
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            if (!be.pandaXMode()) {
                PlantMeshHelper.globe(out, p, -0.34f, 0.04f, -0.34f, 0.34f, 0.72f, 0.34f, 0xF59E0B, (int) (115 + 35 * glow));
                PlantMeshHelper.drum(out, p, -0.38f, 0.32f, -0.38f, 0.38f, 0.44f, 0.38f, 0x1E293B, 140);
            } else {
                PlantMeshHelper.drum(out, p, -0.26f, 0.04f, -0.26f, 0.26f, 0.52f, 0.26f, 0x0EA5E9, 125);
                PlantMeshHelper.drum(out, p, -0.26f, 0.52f, -0.26f, 0.26f, 0.68f, 0.26f, 0xE0F2FE, (int) (130 + 60 * glow));
            }
        }
        pose.popPose();
    }
}
