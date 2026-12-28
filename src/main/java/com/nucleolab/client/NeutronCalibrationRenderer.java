package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.metrology.NeutronCalibrationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for ISO 8529 Neutron Shadow Cone Hall — expands to full low-scatter calibration beamline in 1:1 Hall! */
final class NeutronCalibrationRenderer implements BlockEntityRenderer<NeutronCalibrationBlockEntity> {
    NeutronCalibrationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(NeutronCalibrationBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(NeutronCalibrationBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.METROLOGY_HALL_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        if (expanded) {
            // Long low-scatter neutron calibration axis + shadow cone silhouette across the elevated grating
            PlantMeshHelper.box(out, p, -4.5f, 0.52f, -0.05f, 4.5f, 0.62f, 0.05f, 0xFACC15, 110);
            if (be.visualCone()) {
                PlantMeshHelper.box(out, p, -1.2f, 0.35f, -0.25f, -0.2f, 0.78f, 0.25f, 0x475569, 235);
                PlantMeshHelper.box(out, p, -0.2f, 0.25f, -0.40f, 1.0f, 0.88f, 0.40f, 0x10B981, 225);
            }
        } else {
            PlantMeshHelper.box(out, p, -0.38f, 0.0f, -0.06f, -0.28f, 0.36f, 0.06f, 0xFACC15, 240);
            PlantMeshHelper.box(out, p, 0.26f, 0.0f, -0.10f, 0.40f, 0.42f, 0.10f, 0x38BDF8, 220);
            if (be.visualCone()) {
                PlantMeshHelper.box(out, p, -0.16f, 0.14f, -0.08f, -0.02f, 0.30f, 0.08f, 0x475569, 240);
                PlantMeshHelper.box(out, p, -0.02f, 0.10f, -0.14f, 0.14f, 0.34f, 0.14f, 0x10B981, 235);
            }
        }
        pose.popPose();
    }
}
