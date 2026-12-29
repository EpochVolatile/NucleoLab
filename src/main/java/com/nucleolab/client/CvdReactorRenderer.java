package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.detector.CvdReactorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D renderer showing the glowing H2/CH4 microwave plasma dome inside the 3x3x3 CVD reactor. */
final class CvdReactorRenderer implements BlockEntityRenderer<CvdReactorBlockEntity> {
    CvdReactorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(CvdReactorBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        if (!be.visualValid()) return;
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        var back = be.front().getOpposite();
        var out = PlantMeshHelper.buffer(buffers);

        pose.pushPose();
        pose.translate(0.5 + back.getStepX(), 1.0, 0.5 + back.getStepZ());
        var p = pose.last();

        // Molybdenum substrate stage & seed chip
        PlantMeshHelper.drum(out, p, -0.24f, 0.0f, -0.24f, 0.24f, 0.14f, 0.24f, 0x5A6978, 240);
        PlantMeshHelper.drum(out,p,-.37f,.85f,-.37f,.37f,.97f,.37f,0x7798B2,195);
        PlantMeshHelper.drum(out,p,-.24f,.78f,-.24f,.24f,.86f,.24f,0xD7F6FF,170);
        if (be.visualSeed() || be.visualRunning()) PlantMeshHelper.drum(out, p, -0.10f, 0.14f, -0.10f, 0.10f, 0.19f, 0.10f,
                be.visualSingleCrystal() ? 0xD8F8FF : 0xA894C9, 230);

        if (be.visualRunning()) {
            float pulse = 0.03f * (float) Math.sin((t + partial) * 0.4);
            // Outer magenta H2/CH4 microwave plasma ball
            PlantMeshHelper.drum(out, p, -0.32f - pulse, 0.20f, -0.32f - pulse,
                    0.32f + pulse, 0.72f + pulse, 0.32f + pulse, 0xE879F9, 105);
            // Bright white-violet core plasma directly above diamond seed
            PlantMeshHelper.drum(out, p, -0.18f, 0.24f, -0.18f, 0.18f, 0.56f, 0.18f, 0xF5D0FE, 210);
        }
        pose.popPose();
    }
}
