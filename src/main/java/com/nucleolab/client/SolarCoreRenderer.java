package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.cosmos.SolarCoreBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Borexino Solar Core Fusion Observatory — pulses golden solar core plasma sphere! */
final class SolarCoreRenderer implements BlockEntityRenderer<SolarCoreBlockEntity> {
    SolarCoreRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(SolarCoreBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(SolarCoreBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.SOLAR_CORE_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float s = 0.18f + (float) Math.sin((t + partial) * 0.15) * 0.03f;
        var res = be.evaluate();
        int col = res.cnoPowerFractionPct() > 50.0 ? 0x38BDF8 : 0xF59E0B;
        pose.pushPose();
        pose.translate(0.5, 1.25, 0.5);
        var p = pose.last();
        PlantMeshHelper.globe(out, p, -s, -s, -s, s, s, s, col, 240);
        pose.popPose();
    }
}
