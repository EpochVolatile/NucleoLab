package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.grand20.NepThrusterBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Deep-Space NEP Xenon Hall/Ion Thruster — glowing blue-violet xenon ion exhaust plume! */
final class NepThrusterRenderer implements BlockEntityRenderer<NepThrusterBlockEntity> {
    NepThrusterRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(NepThrusterBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(9);
    }

    @Override public void render(NepThrusterBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.render(be, MonumentalKind.NEP_THRUSTER_BAY_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float jet = (float) (0.06 * Math.sin((t + partial) * 0.35));
        boolean ok = be.evaluate().missionQualified();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        // Thruster ring + glowing blue Xenon ion plume
        PlantMeshHelper.drum(out, p, -0.20f, -0.06f, -0.20f, 0.20f, 0.14f, 0.20f, 0x475569, 235);
        PlantMeshHelper.drum(out, p, -0.11f, 0.14f, -0.11f, 0.11f, 0.52f + jet, 0.11f, ok ? 0x38BDF8 : 0xF59E0B, 215);
        PlantMeshHelper.drum(out, p, -0.06f, 0.16f, -0.06f, 0.06f, 0.62f + jet, 0.06f, ok ? 0xE0F2FE : 0xFDE047, 250);
        pose.popPose();
    }
}
