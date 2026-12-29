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
        pose.pushPose();
        if (be.barrel()!=null && be.monumentalScale()) {
            // Controller (0,1,3). Centre the display on the beam axis, on the
            // observer side of the extracted endcap and its support bogies.
            var forward=be.barrel();
            pose.translate(.5,9.5,.5);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180-forward.toYRot()));
            boolean bogie=be.getLevel().getBlockState(be.getBlockPos().below())
                    .is(net.minecraft.world.level.block.Blocks.WHITE_GLAZED_TERRACOTTA);
            pose.translate(0,0,bogie?-.53:-2.2);
            pose.scale(6.4f,6.4f,3.6f);
        } else if (expanded) {
            LandmarkScene.align(pose, match, 0);
            pose.translate(.5,5.5,6.5);
            pose.scale(4.55f,4.55f,2.7f);
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            for (int i = 0; i < Math.min(6, layers); i++) {
                float r = 0.08f + i * 0.055f;
                PlantMeshHelper.box(out, p, -0.34f, 0.36f - r, -r, 0.34f, 0.36f + r, r, cols[i], i == 0 ? 220 : 65);
            }
            pose.translate(0,.42,-.48);
            pose.scale(.57f,.57f,.42f);
        }
        EventDisplay.barrel(be,partial,pose,out);
        pose.popPose();
    }
}
