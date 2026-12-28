package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.history.ChicagoPileBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 1942 Chicago Pile-1 — animates Cadmium Zip Rod & SCRAM safety indicator! */
final class ChicagoPileRenderer implements BlockEntityRenderer<ChicagoPileBlockEntity> {
    ChicagoPileRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(ChicagoPileBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(ChicagoPileBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.CP1_PILE_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        var res = be.evaluate();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        var p = pose.last();
        PlantMeshHelper.box(out, p, -0.28f, 0.04f, -0.28f, 0.28f, 0.28f, 0.28f, 0x334155, 220);
        int rodCol = res.scramTripped() ? 0xEF4444 : (res.selfSustainingCritical() ? 0x34D399 : 0xF59E0B);
        float zShift = res.scramTripped() ? 0.0f : (res.selfSustainingCritical() ? 0.24f : 0.08f);
        PlantMeshHelper.box(out, p, -0.05f, 0.14f, -0.34f + zShift, 0.05f, 0.22f, 0.24f + zShift, rodCol, 240);
        pose.popPose();
    }
}
