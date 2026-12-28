package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantum.PenningTrapBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 7 T Penning Trap — expands into a 3D gold quadrupole trap & epicycloid ion orbit in 1:1 7x7x7 Hall! */
final class PenningTrapRenderer implements BlockEntityRenderer<PenningTrapBlockEntity> {
    PenningTrapRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(PenningTrapBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(PenningTrapBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.PENNING_TRAP_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.resonanceLocked();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        double ph = ((t + partial) * 0.18) % (Math.PI * 2.0);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 3.0, 0.5);
            var p = pose.last();
            // Gold hyperbolic quadrupole ring & orbiting exotic ion epicycloid!
            for (int i = 0; i < 16; i++) {
                double a = ph + i * (Math.PI * 2.0 / 16.0);
                float r = 1.15f + (float) Math.sin(a * 4.0) * 0.25f;
                float x = (float) (Math.cos(a) * r);
                float z = (float) (Math.sin(a) * r);
                PlantMeshHelper.box(out, p, x - 0.07f, -0.07f, z - 0.07f, x + 0.07f, 0.07f, z + 0.07f, 0xFACC15, 220);
            }
            float ix = (float) (Math.cos(ph * 3.0) * 0.45);
            float iz = (float) (Math.sin(ph * 3.0) * 0.45);
            PlantMeshHelper.box(out, p, ix - 0.14f, -0.14f, iz - 0.14f, ix + 0.14f, 0.14f, iz + 0.14f, 0x38BDF8, 250);
        } else {
            pose.translate(0.5, 1.05, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.24f, 0.06f, -0.24f, 0.24f, 0.34f, 0.24f, 0xFACC15, 70);
            if (be.resonanceLocked()) {
                float ix = (float) (Math.cos(ph * 2.0) * 0.15);
                float iz = (float) (Math.sin(ph * 2.0) * 0.15);
                PlantMeshHelper.box(out, p, ix - 0.05f, 0.16f, iz - 0.05f, ix + 0.05f, 0.26f, iz + 0.05f, 0x38BDF8, 240);
            }
        }
        pose.popPose();
    }
}
