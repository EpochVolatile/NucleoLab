package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantum.WuParityBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1957 Wu 10 mK Co-60 Parity Cryostat — shoots visible asymmetric β- shower opposite to spin J! */
final class WuParityRenderer implements BlockEntityRenderer<WuParityBlockEntity> {
    WuParityRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(WuParityBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(WuParityBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.WU_CRYOSTAT_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.parityLocked();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float drift = (float) (((t + partial) * 0.06) % 1.0);
        int dir = be.fieldPolarity() >= 0 ? -1 : 1; // A = -1: betas emit OPPOSITE to spin vector J!
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 3.0, 0.5);
            var p = pose.last();
            // Polarized Co-60 core
            PlantMeshHelper.globe(out, p, -0.22f, -0.22f, -0.22f, 0.22f, 0.22f, 0.22f, 0x38BDF8, 220);
            // Asymmetric beta- beam streaming along -J
            for (int i = 0; i < 6; i++) {
                float dy = dir * (0.35f + ((i * 0.35f + drift * 1.4f) % 1.8f));
                PlantMeshHelper.globe(out, p, -0.09f, dy - 0.09f, -0.09f, 0.09f, dy + 0.09f, 0.09f, 0xF43F5E, 230);
            }
            // Symmetric isotropic 1.17/1.33 MeV gammas (both +y and -y equal!)
            PlantMeshHelper.globe(out, p, -0.06f, 1.25f, -0.06f, 0.06f, 1.37f, 0.06f, 0xFACC15, 200);
            PlantMeshHelper.globe(out, p, -0.06f, -1.37f, -0.06f, 0.06f, -1.25f, 0.06f, 0xFACC15, 200);
        } else {
            pose.translate(0.5, 1.05, 0.5);
            var p = pose.last();
            PlantMeshHelper.drum(out, p, -0.20f, 0.04f, -0.20f, 0.20f, 0.42f, 0.20f, 0x38BDF8, 80);
            if (be.parityLocked()) {
                float y = 0.22f + dir * (0.14f + drift * 0.14f);
                PlantMeshHelper.globe(out, p, -0.05f, y - 0.05f, -0.05f, 0.05f, y + 0.05f, 0.05f, 0xF43F5E, 240);
            }
        }
        pose.popPose();
    }
}
