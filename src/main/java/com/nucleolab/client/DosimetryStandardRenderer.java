package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.metrology.DosimetryStandardBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for Primary Dosimetry Standards: FAIC parallel plates, Graphite Sphere, or Water Calorimeter tank! */
final class DosimetryStandardRenderer implements BlockEntityRenderer<DosimetryStandardBlockEntity> {
    DosimetryStandardRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(DosimetryStandardBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        int m = Math.floorMod(be.modeOrdinal(), 3);
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        if (m == 0) { // Free-Air Ionization Chamber parallel HV/collector plates
            PlantMeshHelper.box(out, p, -0.34f, 0.04f, -0.22f, 0.34f, 0.42f, 0.22f, 0x94A3B8, 65);
            PlantMeshHelper.box(out, p, -0.26f, 0.10f, -0.14f, 0.26f, 0.14f, 0.14f, 0xFACC15, 230);
            PlantMeshHelper.box(out, p, -0.26f, 0.30f, -0.14f, 0.26f, 0.34f, 0.14f, 0x38BDF8, 230);
        } else if (m == 1) { // High-Purity Spherical Graphite Cavity Chamber
            PlantMeshHelper.box(out, p, -0.05f, 0.0f, -0.05f, 0.05f, 0.16f, 0.05f, 0xCBD5E1, 240);
            PlantMeshHelper.box(out, p, -0.18f, 0.16f, -0.18f, 0.18f, 0.52f, 0.18f, 0x334155, 240);
            PlantMeshHelper.box(out, p, -0.20f, 0.30f, -0.20f, 0.20f, 0.36f, 0.20f, 0xF59E0B, 220);
        } else { // Water Absorbed-Dose Calorimeter tank + precision thermistor probe
            PlantMeshHelper.box(out, p, -0.30f, 0.02f, -0.30f, 0.30f, 0.48f, 0.30f, 0x38BDF8, 95);
            PlantMeshHelper.box(out, p, -0.04f, 0.12f, -0.04f, 0.04f, 0.56f, 0.04f, 0xEF4444, 240);
        }
        pose.popPose();
    }
}
