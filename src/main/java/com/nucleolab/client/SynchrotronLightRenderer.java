package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.megascience.SynchrotronLightBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for SSRF/HEPS/XFEL Synchrotron Light Source — expands to coherent tangent X-ray beamline in 1:1 Hall! */
final class SynchrotronLightRenderer implements BlockEntityRenderer<SynchrotronLightBlockEntity> {
    SynchrotronLightRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(SynchrotronLightBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(SynchrotronLightBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.SSRF_UNDULATOR_1TO1);
        if(!com.nucleolab.LabClientConfig.CHAMBERS.get())return;
        boolean expanded = match != null && be.monumentalScale() && be.visualShining();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        if (expanded) {
            double ang = ((t + partial) * 0.35) % (Math.PI * 2.0);
            float bx = (float) (Math.cos(ang) * 5.8);
            float bz = (float) (Math.sin(ang) * 5.8);
            PlantMeshHelper.box(out, p, bx - 0.20f, 1.1f, bz - 0.20f, bx + 0.20f, 1.45f, bz + 0.20f, 0x38BDF8, 240);
            PlantMeshHelper.bunch(out,p,bx,1.27f,bz,bz*.027f,-bx*.027f);
            // Coherent tangent X-ray beam into Bragg optics hutch
            PlantMeshHelper.box(out, p, -6.2f, 1.22f, -0.06f, 6.2f, 1.34f, 0.06f, 0xE0F2FE, 210);
        } else {
            for (int i = 0; i < 6; i++) {
                float x0 = -0.36f + i * 0.12f;
                int col = (i % 2 == 0) ? 0xEF4444 : 0x3B82F6;
                PlantMeshHelper.box(out, p, x0, 0.08f, -0.14f, x0 + 0.09f, 0.20f, 0.14f, col, 235);
                PlantMeshHelper.box(out, p, x0, 0.30f, -0.14f, x0 + 0.09f, 0.42f, 0.14f, (i % 2 == 0) ? 0x3B82F6 : 0xEF4444, 235);
            }
            if (be.visualShining()) {
                PlantMeshHelper.box(out, p, -0.44f, 0.23f, -0.025f, 0.44f, 0.27f, 0.025f, 0xE0F2FE, 240);
            }
        }
        pose.popPose();
    }
}
