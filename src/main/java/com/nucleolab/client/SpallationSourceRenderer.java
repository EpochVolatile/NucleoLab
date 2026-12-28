package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.megascience.SpallationSourceBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for CSNS Spallation Neutron Source — expands to radial TOF neutron beamlines in 1:1 Monolith Hall! */
final class SpallationSourceRenderer implements BlockEntityRenderer<SpallationSourceBlockEntity> {
    SpallationSourceRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(SpallationSourceBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(SpallationSourceBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.CSNS_SPALLATION_1TO1);
        if(!com.nucleolab.LabClientConfig.CHAMBERS.get())return;
        boolean expanded = match != null && be.monumentalScale() && be.visualPulsing();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float rPulse = 0.08f + (((t + partial) % 20f) / 20f) * 0.34f;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        if (expanded) {
            float tof = 0.5f + (((t + partial) % 24f) / 24f) * 5.5f;
            PlantMeshHelper.box(out, p, -0.35f, 1.4f, -0.35f, 0.35f, 2.2f, 0.35f, 0x38BDF8, 175); // 20 K H2 cold core
            PlantMeshHelper.box(out, p, -6.0f, 1.72f, -0.09f, 6.0f, 1.90f, 0.09f, 0xFEF08A, 125); // X TOF beamline
            PlantMeshHelper.box(out, p, -0.09f, 1.72f, -6.0f, 0.09f, 1.90f, 6.0f, 0xFEF08A, 125); // Z TOF beamline
            PlantMeshHelper.box(out, p, tof - 0.25f, 1.66f, -0.18f, tof + 0.25f, 1.96f, 0.18f, 0x38BDF8, 235);
            PlantMeshHelper.bunch(out,p,0,1.82f,tof,0,-.14f);
            PlantMeshHelper.bunch(out,p,0,1.82f,-tof,0,.14f);
            PlantMeshHelper.box(out, p, -tof - 0.25f, 1.66f, -0.18f, -tof + 0.25f, 1.96f, 0.18f, 0x38BDF8, 235);
        } else {
            PlantMeshHelper.box(out, p, -0.20f, 0.14f, -0.14f, 0.20f, 0.42f, 0.14f, 0x475569, 240); // Tungsten target
            PlantMeshHelper.box(out, p, -0.26f, 0.06f, -0.22f, 0.26f, 0.50f, 0.22f, 0x38BDF8, 85);  // 20 K H2 moderator
            if (be.visualPulsing()) {
                PlantMeshHelper.box(out, p, -rPulse, 0.24f, -rPulse, rPulse, 0.32f, rPulse, 0xFEF08A, 150);
            }
        }
        pose.popPose();
    }
}
