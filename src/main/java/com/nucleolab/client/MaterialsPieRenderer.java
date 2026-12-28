package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.advancedeng.MaterialsPieBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for PIE Materials Hot Cell Tensile Rig & Electron Microscope Beam. */
final class MaterialsPieRenderer implements BlockEntityRenderer<MaterialsPieBlockEntity> {
    MaterialsPieRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(MaterialsPieBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        PlantMeshHelper.box(out, p, -0.30f, 0.04f, -0.24f, 0.30f, 0.46f, 0.24f, 0xEAB308, 70); // Yellow lead-glass hood
        PlantMeshHelper.box(out, p, -0.16f, 0.14f, -0.04f, 0.16f, 0.22f, 0.04f, be.visualSurvived() ? 0x34D399 : 0xF43F5E, 235);
        pose.popPose();
    }
}
