package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.nobel.MossbauerTowerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Pound–Rebka 19 m Mössbauer Gravity Tower — renders 14.41 keV vertical gamma column shifting blue/red! */
final class MossbauerTowerRenderer implements BlockEntityRenderer<MossbauerTowerBlockEntity> {
    MossbauerTowerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(MossbauerTowerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(MossbauerTowerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.POUND_REBKA_TOWER_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.visualLocked();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float photonY = (((t + partial) % 32f) / 32f);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        if (expanded) {
            // 18-meter vertical 14.41 keV gamma ray falling downward & gaining gravitational energy Δf/f = +gH/c²!
            float py = 16.5f * (1.0f - photonY);
            int shiftCol = photonY < 0.5f ? 0xF87171 : 0x38BDF8; // Redshift up -> Blueshift falling down!
            PlantMeshHelper.drum(out, p, -0.06f, 0.2f, -0.06f, 0.06f, 16.8f, 0.06f, 0xA855F7, 110);
            PlantMeshHelper.drum(out, p, -0.18f, py, -0.18f, 0.18f, py + 0.55f, 0.18f, shiftCol, 240);
        } else {
            PlantMeshHelper.drum(out, p, -0.12f, 0.04f, -0.12f, 0.12f, 0.52f, 0.12f, 0x64748B, 140);
            if (be.visualLocked()) {
                float py = 0.45f * (1.0f - photonY);
                PlantMeshHelper.drum(out, p, -0.06f, py, -0.06f, 0.06f, py + 0.09f, 0.06f, 0x38BDF8, 240);
            }
        }
        pose.popPose();
    }
}
