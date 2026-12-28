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
        long t = be.getLevel().getGameTime();
        double ph = ((t + partial) * 0.14) % (Math.PI * 2.0);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 3.0, 0.5);
            var p = pose.last();
            for (int i = 0; i < 16; i++) {
                double a = ph + i * 0.36;
                float r = 1.6f - i * 0.08f;
                float x = (float) (Math.cos(a) * r);
                float z = (float) (Math.sin(a) * r);
                PlantMeshHelper.box(out, p, x - 0.07f, -0.07f, z - 0.07f, x + 0.07f, 0.07f, z + 0.07f, 0x38BDF8, 220);
                PlantMeshHelper.box(out, p, -x - 0.07f, 0.35f, z - 0.07f, -x + 0.07f, 0.49f, z + 0.07f, 0xF43F5E, 220);
            }
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.30f, 0.06f, -0.30f, 0.30f, 0.44f, 0.30f, 0x38BDF8, 70);
            if (be.visualTracks()) {
                for (int i = 0; i < 6; i++) {
                    double a = ph + i * 0.7;
                    float x = (float) (Math.cos(a) * 0.18);
                    float z = (float) (Math.sin(a) * 0.18);
                    PlantMeshHelper.box(out, p, x - 0.03f, 0.22f, z - 0.03f, x + 0.03f, 0.28f, z + 0.03f, 0xE0F2FE, 240);
                }
            }
        }
        pose.popPose();
    }
}
