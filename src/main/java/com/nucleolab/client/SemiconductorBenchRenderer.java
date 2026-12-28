package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.detector.SemiconductorTestBenchBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D renderer showing the mounted semiconductor TO-can package, die, and Guard Ring on the I-V bench. */
final class SemiconductorBenchRenderer implements BlockEntityRenderer<SemiconductorTestBenchBlockEntity> {
    SemiconductorBenchRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(SemiconductorTestBenchBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!be.visualHasChip()) return;
        var out = PlantMeshHelper.buffer(buffers);

        if(be.getBlockState().getValue(com.nucleolab.machine.LabFixtures.HEAD)>0){
            pose.pushPose();
            pose.translate(.5,0,.5);
            var front=be.getBlockState().getValue(com.nucleolab.machine.LabFixtures.FRONT);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-front.toYRot()));
            int color=be.visualFaulted()?0xFF4D6D:be.visualCalibrated()?0x52E5A0:be.visualColorRgb();
            PlantMeshHelper.box(out,pose.last(),.25f,.50f,-.38f,.375f,.5625f,-.374f,color,230);
            pose.popPose();
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();

        // Ceramic socket base & outer Guard Ring collar
        PlantMeshHelper.box(out, p, -0.24f, 0.0f, -0.24f, 0.24f, 0.08f, 0.24f, 0xDCE6EE, 240);
        PlantMeshHelper.box(out, p, -0.19f, 0.08f, -0.19f, 0.19f, 0.12f, 0.19f, 0xE6B34C, 235);
        // Active semiconductor die (Gold SBD / Blue Si PIN / Violet CVD Diamond)
        int rgb = be.visualFaulted() ? 0xFF4D6D : be.visualColorRgb();
        PlantMeshHelper.box(out, p, -0.12f, 0.12f, -0.12f, 0.12f, 0.16f, 0.12f, rgb, 230);
        // Status bias glow above die
        PlantMeshHelper.box(out, p, -0.06f, 0.16f, -0.06f, 0.06f, 0.22f, 0.06f,
                be.visualCalibrated() ? 0x52E5A0 : rgb, 150);

        pose.popPose();
    }
}
