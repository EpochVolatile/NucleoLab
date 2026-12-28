package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.medicine.PetCtScannerBlockEntity;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.ImagingModality;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Clinical TOF PET/CT & SPECT Scanner — expands to 1:1 511 keV back-to-back LOR ring in 7x5x9 Suite! */
final class PetCtScannerRenderer implements BlockEntityRenderer<PetCtScannerBlockEntity> {
    PetCtScannerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(PetCtScannerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(PetCtScannerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.PET_CT_SUITE_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.visualScanning();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        double ang = ((t + partial) * 0.22) % (Math.PI * 2.0);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 2.2, 0.5);
            var p = pose.last();
            // Back-to-back 511 keV annihilation Line-of-Response (LOR) flashing across the 1:1 LYSO ring!
            float lx = (float) (Math.cos(ang) * 2.2);
            float ly = (float) (Math.sin(ang) * 2.0);
            int col = be.modality() == ImagingModality.TOF_PET_CT ? 0x22D3EE : 0xFACC15;
            PlantMeshHelper.box(out, p, -0.14f, -0.14f, -0.14f, 0.14f, 0.14f, 0.14f, 0xFEF08A, 245);
            PlantMeshHelper.box(out, p, Math.min(-lx, lx) - 0.05f, Math.min(-ly, ly) - 0.05f, -0.05f,
                    Math.max(-lx, lx) + 0.05f, Math.max(-ly, ly) + 0.05f, 0.05f, col, 160);
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            int ringCol = be.modality() == ImagingModality.TOF_PET_CT ? 0x38BDF8 : 0xF59E0B;
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4.0;
                float rx = (float) (Math.cos(a) * 0.28);
                float ry = 0.30f + (float) (Math.sin(a) * 0.24);
                PlantMeshHelper.box(out, p, rx - 0.06f, ry - 0.06f, -0.10f, rx + 0.06f, ry + 0.06f, 0.10f, ringCol, 210);
            }
            if (be.visualScanning()) {
                PlantMeshHelper.box(out, p, -0.26f, 0.28f, -0.02f, 0.26f, 0.32f, 0.02f, 0xFEF08A, 240);
            }
        }
        pose.popPose();
    }
}
