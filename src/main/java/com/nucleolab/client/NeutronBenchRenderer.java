package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.ic.NeutronDetectorBenchBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D renderer displaying the neutron detector & scalable polyethylene Bonner Moderator Sphere! */
final class NeutronBenchRenderer implements BlockEntityRenderer<NeutronDetectorBenchBlockEntity> {
    NeutronBenchRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(NeutronDetectorBenchBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        if (!be.visualHasDetector()) return;
        var out = PlantMeshHelper.buffer(buffers);

        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();

        // Central neutron tube / fission chamber / CLYC core
        PlantMeshHelper.drum(out, p, -0.07f, 0.04f, -0.07f, 0.07f, 0.44f, 0.07f, be.visualColorRgb(), 230);

        // Translucent milky-white polyethylene Bonner Sphere scaling with selected diameter (2", 5", 10", 12")!
        int inches = be.visualBonnerInches();
        if (inches > 0) {
            float r = 0.14f + (inches / 12.0f) * 0.24f; // 0.18 .. 0.38 m radius!
            float cy = 0.24f;
            PlantMeshHelper.drum(out, p, -r, cy - r, -r, r, cy + r, r, 0xE6F4FA, 95);
        }
        pose.popPose();
    }
}
