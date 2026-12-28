package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.advancedeng.ContainmentSafetyBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Defense-in-Depth Double Containment — animates 1:1 passive PRHR convection & catalytic PAR glow! */
final class ContainmentSafetyRenderer implements BlockEntityRenderer<ContainmentSafetyBlockEntity> {
    ContainmentSafetyRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(ContainmentSafetyBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(ContainmentSafetyBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.CONTAINMENT_DOME_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float drift = ((t + partial) % 40f) / 40f;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            // Monumental 1:1 passive natural-convection cooling curtain & catalytic PAR recombination halos!
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            int col = be.visualSafe() ? 0x34D399 : 0xF59E0B;
            PlantMeshHelper.box(out, p, -3.5f, 1.5f + drift * 7.0f, -3.5f, 3.5f, 2.0f + drift * 7.0f, 3.5f, col, 65);
            PlantMeshHelper.box(out, p, -1.8f, 10.5f, -1.8f, 1.8f, 12.2f, 1.8f, 0x38BDF8, 95); // Roof PRHR water glow
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.34f, 0.02f, -0.34f, 0.34f, 0.44f, 0.34f, 0x94A3B8, 80);
            PlantMeshHelper.box(out, p, -0.26f, 0.44f, -0.26f, 0.26f, 0.62f, 0.26f, 0xCBD5E1, 95);
            int coreCol = be.visualSafe() ? 0x10B981 : 0xF59E0B;
            PlantMeshHelper.box(out, p, -0.14f, 0.08f, -0.14f, 0.14f, 0.36f, 0.14f, coreCol, 190);
        }
        pose.popPose();
    }
}
