package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.grand20.DoubleBetaBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 LEGEND-1000 / CDEX-1T Ge-76 LAr Cryostat — golden Ge-76 crystal inside shimmering cyan LAr veto! */
final class DoubleBetaRenderer implements BlockEntityRenderer<DoubleBetaBlockEntity> {
    DoubleBetaRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(DoubleBetaBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(DoubleBetaBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.LEGEND_GE76_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float bob = (float) (0.04 * Math.sin((t + partial) * 0.12));
        boolean ok = be.evaluate().sensitivityWorldClass();
        pose.pushPose();
        pose.translate(0.5, 1.10, 0.5);
        var p = pose.last();
        // Transparent blue Liquid Argon veto bath + suspended golden enriched Ge-76 detector string
        PlantMeshHelper.drum(out, p, -0.22f, 0.0f, -0.22f, 0.22f, 0.48f, 0.22f, 0x38BDF8, 115);
        PlantMeshHelper.drum(out, p, -0.10f, 0.10f + bob, -0.10f, 0.10f, 0.34f + bob, 0.10f, ok ? 0xFACC15 : 0x64748B, 250);
        pose.popPose();
    }
}
