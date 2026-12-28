package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.metrology.ManganeseBathBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for the 1-Meter Manganese Sulphate Bath (translucent pink MnSO4 sphere + central neutron source). */
final class ManganeseBathRenderer implements BlockEntityRenderer<ManganeseBathBlockEntity> {
    ManganeseBathRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(ManganeseBathBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float pulse = (float) (0.5 + 0.5 * Math.sin((t + partial) * 0.15));
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        int sphereColor = be.visualFilled() ? 0xF472B6 : 0x64748B;
        int alpha = be.visualFilled() ? (be.pumpOn() ? (int) (115 + 35 * pulse) : 110) : 70;
        PlantMeshHelper.globe(out, p, -0.34f, 0.04f, -0.34f, 0.34f, 0.72f, 0.34f, sphereColor, alpha);
        PlantMeshHelper.drum(out, p, -0.07f, 0.31f, -0.07f, 0.07f, 0.45f, 0.07f, 0xFACC15, 240);
        PlantMeshHelper.drum(out, p, -0.02f, 0.45f, -0.02f, 0.02f, 0.80f, 0.02f, 0xCBD5E1, 240);
        pose.popPose();
    }
}
