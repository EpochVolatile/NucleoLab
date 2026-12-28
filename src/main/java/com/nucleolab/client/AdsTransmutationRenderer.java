package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.frontier.AdsTransmutationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for 1:1 ADS Subcritical Minor-Actinide Transmuter (Vertical 1 GeV Purple Proton Beam -> LBE Core!). */
final class AdsTransmutationRenderer implements BlockEntityRenderer<AdsTransmutationBlockEntity> {
    AdsTransmutationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(AdsTransmutationBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(AdsTransmutationBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.ADS_CORE_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float glow = 0.5f + 0.5f * (float) Math.sin((t + partial) * 0.22);
        boolean mon = expanded;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        float h = mon ? 7.5f : 1.2f;
        float coreR = mon ? 1.2f : 0.28f;
        PlantMeshHelper.drum(out, p, -coreR, 0.05f, -coreR, coreR, mon ? 2.4f : 0.55f, coreR, 0x0EA5E9, 95);
        if (be.visualActive()) {
            // Vertical 1 GeV SRF proton beam piercing from top into subcritical LBE spallation core!
            PlantMeshHelper.drum(out, p, -0.09f, 0.4f, -0.09f, 0.09f, h, 0.09f, 0xC084FC, 235);
            PlantMeshHelper.drum(out, p, -coreR * 0.65f, 0.3f, -coreR * 0.65f, coreR * 0.65f, mon ? 1.8f : 0.45f, coreR * 0.65f,
                    0xF472B6, (int) (130 + 60 * glow));
        }
        pose.popPose();
    }
}
