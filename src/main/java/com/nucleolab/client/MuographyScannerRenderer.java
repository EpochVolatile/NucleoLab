package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.centennial.MuographyScannerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Cosmic-Ray Muography Telescope — animates downward cosmic muon tracks hitting 3 hodoscope planes! */
final class MuographyScannerRenderer implements BlockEntityRenderer<MuographyScannerBlockEntity> {
    MuographyScannerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(MuographyScannerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(MuographyScannerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.MUOGRAPHY_TELESCOPE_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.imaged();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float fall = (float) (((t + partial) * 0.14) % 1.0);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 4.0, 0.5);
            var p = pose.last();
            // 3 glowing scintillator coincidence planes + descending cosmic muon tracks!
            for (int plane = -1; plane <= 1; plane++) {
                float y = plane * 1.1f;
                PlantMeshHelper.box(out, p, -1.6f, y - 0.05f, -1.6f, 1.6f, y + 0.05f, 1.6f, 0x38BDF8, 120);
            }
            for (int r = -1; r <= 1; r++) {
                float y = 2.6f - fall * 4.8f;
                float x = r * 0.7f;
                PlantMeshHelper.box(out, p, x - 0.06f, y - 0.35f, -0.06f, x + 0.06f, y + 0.35f, 0.06f, 0xFACC15, 240);
            }
        } else {
            pose.translate(0.5, 1.05, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.25f, 0.05f, -0.25f, 0.25f, 0.12f, 0.25f, 0x38BDF8, 160);
            PlantMeshHelper.box(out, p, -0.25f, 0.28f, -0.25f, 0.25f, 0.35f, 0.25f, 0xFACC15, be.imaged() ? 220 : 90);
        }
        pose.popPose();
    }
}
