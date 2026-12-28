package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.frontier.KilopowerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Kilopower Lunar Micro-Reactor with 5-Meter Unfolding Glowing T^4 Umbrella Radiator Canopy! */
final class KilopowerRenderer implements BlockEntityRenderer<KilopowerBlockEntity> {
    KilopowerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(KilopowerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(4.0, 6.0, 4.0);
    }

    @Override public void render(KilopowerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.hasArray() || !FacilityEffects.near(be)) return;
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        // Central U-Mo fast core + Na heat-pipe mast
        PlantMeshHelper.drum(out, p, -0.22f, 0.0f, -0.22f, 0.22f, 0.65f, 0.22f, 0x475569, 240);
        PlantMeshHelper.drum(out, p, -0.10f, 0.65f, -0.10f, 0.10f, 2.60f, 0.10f, 0x94A3B8, 240);
        if (be.visualDeployed()) {
            // 4.4-meter wide glowing cherry-amber umbrella radiator wings rejecting heat by T^4 into lunar vacuum!
            PlantMeshHelper.drum(out, p, -2.2f, 2.55f, -2.2f, 2.2f, 2.68f, 2.2f, 0xF97316, 170);
            PlantMeshHelper.drum(out, p, -1.6f, 2.68f, -1.6f, 1.6f, 2.76f, 1.6f, 0xFBBF24, 180);
        } else {
            PlantMeshHelper.drum(out, p, -0.24f, 1.2f, -0.24f, 0.24f, 2.55f, 0.24f, 0x64748B, 230);
        }
        pose.popPose();
    }
}
