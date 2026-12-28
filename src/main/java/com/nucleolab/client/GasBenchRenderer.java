package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.detector.GasDetectorTestBenchBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D renderer showing the mounted cylindrical gas tube & HV corona/spark on the test bench. */
final class GasBenchRenderer implements BlockEntityRenderer<GasDetectorTestBenchBlockEntity> {
    GasBenchRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(GasDetectorTestBenchBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!be.visualHasTube()) return;
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        var out = PlantMeshHelper.buffer(buffers);

        if(be.getBlockState().getValue(com.nucleolab.machine.LabFixtures.HEAD)>0){
            pose.pushPose();
            pose.translate(.5,0,.5);
            var front=be.getBlockState().getValue(com.nucleolab.machine.LabFixtures.FRONT);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-front.toYRot()));
            int color=be.visualBreakdown()?0xFF4D6D:be.visualCalibrated()?0x52E5A0:be.visualColorRgb();
            PlantMeshHelper.box(out,pose.last(),.25f,.50f,-.38f,.375f,.5625f,-.374f,color,230);
            pose.popPose();
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();

        // Insulator cradles
        PlantMeshHelper.box(out, p, -0.34f, 0.0f, -0.08f, -0.26f, 0.14f, 0.08f, 0xDCE4EC, 235);
        PlantMeshHelper.box(out, p, 0.26f, 0.0f, -0.08f, 0.34f, 0.14f, 0.08f, 0xDCE4EC, 235);
        // Horizontal gas detector cylinder (cathode shell)
        PlantMeshHelper.box(out, p, -0.32f, 0.10f, -0.11f, 0.32f, 0.32f, 0.11f, 0x3D4C5E, 220);
        // Thin glowing central tungsten anode wire / ionization glow
        int rgb = be.visualBreakdown() ? 0xFF4D6D : be.visualColorRgb();
        int alpha = be.visualBreakdown()
                ? (int) (150 + 100 * Math.abs(Math.sin((t + partial) * 0.9)))
                : (be.visualCalibrated() ? 190 : 120);
        PlantMeshHelper.box(out, p, -0.30f, 0.19f, -0.02f, 0.30f, 0.23f, 0.02f, rgb, alpha);
        if (be.visualBreakdown()) {
            PlantMeshHelper.box(out, p, -0.22f, 0.08f, -0.14f, 0.22f, 0.34f, 0.14f, 0xFF70A6, 85);
        }

        pose.popPose();
    }
}
