package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.megascience.CosmicRibBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for LHAASO Ground PeV Air-Shower Array & HIAF B*rho Magnetic Fragment Separator! */
final class CosmicRibRenderer implements BlockEntityRenderer<CosmicRibBlockEntity> {
    CosmicRibRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(CosmicRibBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float drop = 0.72f - (((t + partial) % 24f) / 24f) * 0.66f;
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        if (!be.ribMode()) {
            // LHAASO 3x3 ground plastic scintillator tiles catching descending PeV shower!
            for (int gx = -1; gx <= 1; gx++) for (int gz = -1; gz <= 1; gz++) {
                PlantMeshHelper.box(out, p, gx * 0.26f - 0.09f, 0.02f, gz * 0.26f - 0.09f,
                        gx * 0.26f + 0.09f, 0.08f, gz * 0.26f + 0.09f, 0x38BDF8, 225);
            }
            PlantMeshHelper.box(out, p, -0.04f, drop, -0.04f, 0.04f, drop + 0.14f, 0.04f, 0xFEF08A, 235);
        } else {
            // HIAF curved dipole magnet arc separating exotic RIB fragments by B*rho!
            PlantMeshHelper.box(out, p, -0.34f, 0.12f, -0.22f, 0.34f, 0.42f, 0.22f, 0x7E22CE, 145);
            PlantMeshHelper.box(out, p, -0.38f, 0.24f, -0.04f, 0.38f, 0.30f, 0.04f, 0xE879F9, 235);
        }
        pose.popPose();
    }
}
