package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.applied.IndustrialIrradiatorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Co-60 Panoramic Gamma Sterilization Bunker — raises glowing blue Cherenkov Co-60 rack! */
final class IndustrialIrradiatorRenderer implements BlockEntityRenderer<IndustrialIrradiatorBlockEntity> {
    IndustrialIrradiatorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(IndustrialIrradiatorBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(IndustrialIrradiatorBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if(StationMotion.render(be,false,partial,pose,buffers))return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.GAMMA_BUNKER_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float pulse = (float) Math.sin((t + partial) * 0.14) * 0.05f;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, be.rackRaised() ? 3.2 + pulse : 1.0, 0.5);
            var p = pose.last();
            int col = be.rackRaised() ? 0x38BDF8 : 0x0284C7;
            // Co-60 pencil source plaque rack!
            for (int i = -2; i <= 2; i++) {
                float x = i * 0.28f;
                PlantMeshHelper.box(out, p, x - 0.05f, -0.9f, -0.05f, x + 0.05f, 0.9f, 0.05f, col, be.rackRaised() ? 235 : 130);
            }
        } else {
            pose.translate(0.5, 1.05, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.22f, 0.05f, -0.22f, 0.22f, 0.42f, 0.22f, be.rackRaised() ? 0x38BDF8 : 0x1E3A8A, 150);
        }
        pose.popPose();
    }
}
