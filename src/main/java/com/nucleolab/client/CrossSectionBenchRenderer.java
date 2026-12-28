package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.medicine.NeutronCrossSectionBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for Neutron Cross-Section & Doppler Broadening Lab (thermal-vibrating U-238 target nucleus & neutron beam). */
final class CrossSectionBenchRenderer implements BlockEntityRenderer<NeutronCrossSectionBlockEntity> {
    CrossSectionBenchRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(NeutronCrossSectionBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float vib = (be.fuelTempK() > 900 ? 0.055f : 0.015f) * (float) Math.sin((t + partial) * 0.85);
        float beamX = -0.40f + (((t + partial) % 20f) / 20f) * 0.80f;
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        // Vibrating compound nucleus target + thermal Doppler halo
        int haloCol = be.fuelTempK() >= 1000 ? 0xF59E0B : 0x38BDF8;
        float r = be.fuelTempK() >= 1000 ? 0.22f : 0.13f;
        PlantMeshHelper.box(out, p, -r + vib, 0.14f, -r, r + vib, 0.14f + 2 * r, r, haloCol, 105);
        PlantMeshHelper.box(out, p, -0.09f + vib, 0.24f, -0.09f, 0.09f + vib, 0.42f, 0.09f, 0xE2E8F0, 240);
        if (be.visualResonant()) {
            PlantMeshHelper.box(out, p, beamX - 0.05f, 0.30f, -0.04f, beamX + 0.05f, 0.36f, 0.04f, 0xFEF08A, 240);
        }
        pose.popPose();
    }
}
