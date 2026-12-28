package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.metrology.IsoDosimetryRailBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for ISO 4037 Laser Calibration Rail + glowing 30x30x15 cm Water Slab Phantom! */
final class IsoRailRenderer implements BlockEntityRenderer<IsoDosimetryRailBlockEntity> {
    IsoRailRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(IsoDosimetryRailBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        // Precision steel laser calibration track + alignment beam
        PlantMeshHelper.box(out, p, -0.44f, 0.02f, -0.10f, 0.44f, 0.08f, 0.10f, 0x64748B, 235);
        PlantMeshHelper.box(out, p, -0.42f, 0.08f, -0.12f, -0.26f, 0.38f, 0.12f, 0xEF4444, 235);
        PlantMeshHelper.box(out, p, -0.26f, 0.22f, -0.015f, 0.24f, 0.25f, 0.015f, 0x22D3EE, 210);
        // Optional translucent PMMA Water Slab Phantom (30x30x15 cm)
        if (be.visualPhantom()) {
            PlantMeshHelper.box(out, p, 0.22f, 0.08f, -0.20f, 0.38f, 0.44f, 0.20f, 0x38BDF8, 120);
        }
        PlantMeshHelper.box(out, p, 0.18f, 0.18f, -0.06f, 0.22f, 0.30f, 0.06f, 0xFB7185, 240);
        pose.popPose();
    }
}
