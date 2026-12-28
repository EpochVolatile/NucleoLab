package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.accelerator.TandemLinacBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer showing 2 K Nb SRF cavities / Tandem column — expands to glowing standing-wave RF tunnel in 1:1 Hall! */
final class TandemLinacRenderer implements BlockEntityRenderer<TandemLinacBlockEntity> {
    TandemLinacRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(TandemLinacBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(10, 2, 10).expandTowards(0, 20, 0);
    }

    @Override public void render(TandemLinacBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = ChamberEffects.locate(be, MonumentalKind.LINAC_RING_1TO1);
        if(!com.nucleolab.LabClientConfig.CHAMBERS.get())return;
        boolean expanded = match != null && be.monumentalScale() && be.visualActive();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float pulseX = -0.38f + (((t + partial) % 24f) / 24f) * 0.76f;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 7);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        int cellRgb = be.linacMode() ? 0x38BDF8 : 0xF59E0B;
        if (expanded) {
            float wave = -5.5f + (((t + partial) % 28f) / 28f) * 11.0f;
            PlantMeshHelper.box(out, p, -5.8f, 0.65f, -0.08f, 5.8f, 0.80f, 0.08f, cellRgb, 145);
            PlantMeshHelper.bunch(out,p,wave,.74f,0,-.19f,0);
            PlantMeshHelper.box(out, p, wave - 0.35f, 0.58f, -0.16f, wave + 0.35f, 0.88f, 0.16f, 0xE0F2FE, 240);
        } else {
            for (int i = 0; i < 4; i++) {
                float x0 = -0.36f + i * 0.20f;
                PlantMeshHelper.box(out, p, x0, 0.08f, -0.14f, x0 + 0.12f, 0.34f, 0.14f, cellRgb, 195);
            }
            PlantMeshHelper.box(out, p, -0.44f, 0.19f, -0.025f, 0.44f, 0.23f, 0.025f, 0x94A3B8, 120);
            if (be.visualActive()) {
                PlantMeshHelper.box(out, p, pulseX - 0.06f, 0.17f, -0.04f, pulseX + 0.06f, 0.25f, 0.04f, 0xE0F2FE, 240);
            }
        }
        pose.popPose();
    }
}
