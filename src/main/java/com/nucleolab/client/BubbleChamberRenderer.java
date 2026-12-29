package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.nobel.BubbleChamberBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Superheated Liquid-H2 Bubble Chamber — expands to spiraling 3D e+e- tracks inside 7x7x7 Hall! */
final class BubbleChamberRenderer implements BlockEntityRenderer<BubbleChamberBlockEntity> {
    BubbleChamberRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(BubbleChamberBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(BubbleChamberBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if(StationMotion.render(be,true,partial,pose,buffers))return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.BUBBLE_CHAMBER_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.visualTracks();
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        if (expanded) {
            LandmarkScene.align(pose, match, 0);
            pose.translate(.5,2.36,.5);
            pose.scale(1.46f,1.58f,1.7f);
        } else {
            pose.translate(.5,1,.5);
            PlantMeshHelper.box(out,pose.last(),-.30f,.06f,-.30f,.30f,.44f,.30f,0x38BDF8,70);
            pose.translate(0,.21,0);
            pose.scale(.33f,.27f,.51f);
        }
        if (be.visualTracks())EventDisplay.chamber(be,partial,pose,out,false);
        pose.popPose();
    }
}
