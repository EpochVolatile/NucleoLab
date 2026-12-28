package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.advanced.BeamProfiler2DBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D vertical 2D MWPC/Triple-GEM beam profile frame atop beam_profiler_2d. */
final class BeamProfiler2DRenderer implements BlockEntityRenderer<BeamProfiler2DBlockEntity> {
    BeamProfiler2DRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(BeamProfiler2DBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        int rgb = be.visualFault() ? 0xFF3B30 : be.visualLocked() ? 0x34D399 : 0x38BDF8;
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        // Outer G10/Kapton detector frame + glowing 2D beam crosshair spot
        PlantMeshHelper.box(out, p, -0.34f, 0.02f, -0.04f, 0.34f, 0.66f, 0.04f, 0x1E293B, 220);
        PlantMeshHelper.box(out, p, -0.26f, 0.10f, -0.05f, 0.26f, 0.58f, 0.05f, 0x0D2233, 180);
        PlantMeshHelper.box(out, p, -0.09f, 0.25f, -0.06f, 0.09f, 0.43f, 0.06f, rgb, 230);
        pose.popPose();
    }
}
