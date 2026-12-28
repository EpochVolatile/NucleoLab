package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.precision.MuonG2RingBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Muon (g - 2) Magic-Momentum Storage Ring — orbits precessing golden muon spin packet! */
final class MuonG2RingRenderer implements BlockEntityRenderer<MuonG2RingBlockEntity> {
    MuonG2RingRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(MuonG2RingBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(9);
    }

    @Override public void render(MuonG2RingBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.render(be, MonumentalKind.MUON_G2_RING_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        double ang = (t + partial) * 0.22;
        boolean ok = be.evaluate().wiggleFitConverged();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        for (int s = 0; s < 6; s++) {
            double a = s * Math.PI / 3.0;
            float x = (float) (Math.cos(a) * 0.24);
            float z = (float) (Math.sin(a) * 0.24);
            PlantMeshHelper.box(out, p, x - 0.05f, -0.04f, z - 0.05f, x + 0.05f, 0.04f, z + 0.05f, 0x38BDF8, 180);
        }
        float mx = (float) (Math.cos(ang) * 0.24);
        float mz = (float) (Math.sin(ang) * 0.24);
        PlantMeshHelper.box(out, p, mx - 0.06f, -0.06f, mz - 0.06f, mx + 0.06f, 0.06f, mz + 0.06f,
                ok ? 0xFACC15 : 0xEF4444, 250);
        pose.popPose();
    }
}
