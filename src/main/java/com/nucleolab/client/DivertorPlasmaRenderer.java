package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.engfrontier.DivertorPlasmaBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Tokamak Tungsten Monoblock Divertor — X-point radiative detachment cushion above W-184 tiles! */
final class DivertorPlasmaRenderer implements BlockEntityRenderer<DivertorPlasmaBlockEntity> {
    DivertorPlasmaRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(DivertorPlasmaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(DivertorPlasmaBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.plasma(be,MonumentalKind.DIVERTOR_TESTBED_1TO1,partial,pose,buffers)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.DIVERTOR_TESTBED_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float pulse = (float) (0.04 * Math.sin((t + partial) * 0.18));
        var res = be.evaluate();
        boolean safe = res.detachedSafe() && res.elmSuppressed();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        var p = pose.last();
        // Dark tungsten monoblock V-target cassette
        PlantMeshHelper.box(out, p, -0.28f, 0.02f, -0.18f, 0.28f, 0.12f, 0.18f, safe ? 0x475569 : 0xDC2626, 235);
        // Radiative detachment UV cushion (cool cyan when detached, searing orange-red when attached!)
        PlantMeshHelper.box(out, p, -0.20f, 0.18f + pulse, -0.12f, 0.20f, 0.42f + pulse, 0.12f, safe ? 0x38BDF8 : 0xF97316, 210);
        pose.popPose();
    }
}
