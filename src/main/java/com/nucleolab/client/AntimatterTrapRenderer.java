package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.cosmos.AntimatterTrapBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 CERN ALPHA-g Antihydrogen Gravity Drop Tower — shows downward-falling glowing H-bar cloud! */
final class AntimatterTrapRenderer implements BlockEntityRenderer<AntimatterTrapBlockEntity> {
    AntimatterTrapRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(AntimatterTrapBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(9);
    }

    @Override public void render(AntimatterTrapBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.render(be, MonumentalKind.ALPHA_G_TOWER_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float drop = (float) (((t + partial) * 0.08) % 1.0);
        boolean ok = be.evaluate().gravityOrCptVerified();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        PlantMeshHelper.drum(out, p, -0.14f, 0.02f, -0.14f, 0.14f, 0.58f, 0.14f, 0x38BDF8, 120);
        float y = 0.50f - drop * 0.42f;
        PlantMeshHelper.globe(out, p, -0.09f, y, -0.09f, 0.09f, y + 0.12f, 0.09f, ok ? 0xF43F5E : 0x64748B, 250);
        pose.popPose();
    }
}
