package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.advancedeng.AerospaceNdtBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for Aerospace Heavy-Ion SEE & Industrial X-Ray vs Thermal Neutron Dual-Beam NDT Scanner. */
final class AerospaceNdtRenderer implements BlockEntityRenderer<AerospaceNdtBlockEntity> {
    AerospaceNdtRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(AerospaceNdtBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        PlantMeshHelper.box(out, p, -0.12f, 0.10f, -0.12f, 0.12f, 0.34f, 0.12f, 0x475569, 230); // Sample block
        int beamCol = be.ndtMode() ? 0x38BDF8 : 0xA855F7;
        if (be.visualPassed()) {
            PlantMeshHelper.box(out, p, -0.44f, 0.19f, -0.03f, 0.44f, 0.25f, 0.03f, beamCol, 175);
        }
        pose.popPose();
    }
}
