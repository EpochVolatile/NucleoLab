package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.cosmos.GwKilonovaBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 LIGO Interferometer & GW170817 Kilonova — pulses perpendicular laser beams & golden burst! */
final class GwKilonovaRenderer implements BlockEntityRenderer<GwKilonovaBlockEntity> {
    GwKilonovaRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(GwKilonovaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(GwKilonovaBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.LIGO_KILONOVA_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float glow = (float) (0.65 + 0.35 * Math.sin((t + partial) * 0.28));
        boolean ok = be.evaluate().multimessengerLocked();
        pose.pushPose();
        pose.translate(0.5, 1.08, 0.5);
        var p = pose.last();
        PlantMeshHelper.box(out, p, -0.30f, 0.04f, -0.26f, 0.30f, 0.10f, -0.18f, 0x38BDF8, (int) (220 * glow));
        PlantMeshHelper.box(out, p, -0.30f, 0.04f, -0.26f, -0.22f, 0.10f, 0.30f, 0x38BDF8, (int) (220 * glow));
        PlantMeshHelper.box(out, p, -0.02f, 0.06f, -0.02f, 0.20f, 0.26f, 0.20f, ok ? 0xFACC15 : 0xEF4444, 240);
        pose.popPose();
    }
}
