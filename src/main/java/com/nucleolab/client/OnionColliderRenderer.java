package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 6-Layer Onion Collider — expands to full 1:1 9-meter collision tracks inside the 11x11x13 Hall! */
final class OnionColliderRenderer implements BlockEntityRenderer<OnionColliderBlockEntity> {
    OnionColliderRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(OnionColliderBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(OnionColliderBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.ONION_COLLIDER_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        int layers = Math.max(1, be.visualLayers());
        int[] cols = {0x22D3EE, 0x38BDF8, 0xFACC15, 0x34D399, 0xA855F7, 0xF43F5E};
        long t = be.getLevel().getGameTime();
        float pulse = 0.5f + 0.5f * (float) Math.sin((t + partial) * 0.25);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            // Monumental 1:1 interaction point collision vertex + concentric detector beams & penetrating muon tracks!
            pose.translate(0.5, 5.5, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -5.0f, -0.08f, -0.08f, 5.0f, 0.08f, 0.08f, 0x38BDF8, 190); // Beam pipe
            PlantMeshHelper.box(out, p, -0.25f, -0.25f, -0.25f, 0.25f, 0.25f, 0.25f, 0xFFFBEB, (int) (170 + 80 * pulse));
            // 2 back-to-back Higgs diphoton ECAL sprays + penetrating outer muon tracks
            PlantMeshHelper.box(out, p, -0.10f, -2.6f, -0.10f, 0.10f, 2.6f, 0.10f, 0xFACC15, (int) (130 + 70 * pulse));
            PlantMeshHelper.box(out, p, -0.06f, -0.06f, -4.4f, 0.06f, 0.06f, 4.4f, 0xF43F5E, 175);
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            for (int i = 0; i < Math.min(6, layers); i++) {
                float r = 0.08f + i * 0.055f;
                PlantMeshHelper.box(out, p, -0.34f, 0.36f - r, -r, 0.34f, 0.36f + r, r, cols[i], i == 0 ? 220 : 65);
            }
        }
        pose.popPose();
    }
}
