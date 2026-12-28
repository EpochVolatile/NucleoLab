package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.nobel.SolarNeutrinoBlockEntity;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.ObservatoryMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Super-Kamiokande & SNO Neutrino Observatory — expands to glowing 41.4° Cherenkov ring inside 15m tank! */
final class SolarNeutrinoRenderer implements BlockEntityRenderer<SolarNeutrinoBlockEntity> {
    SolarNeutrinoRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(SolarNeutrinoBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(SolarNeutrinoBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.SUPER_K_TANK_1TO1);
        if(!com.nucleolab.LabClientConfig.CHAMBERS.get())return;
        boolean expanded = match != null && be.monumentalScale() && be.visualRing();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float pulse = 0.5f + 0.5f * (float) Math.sin((t + partial) * 0.20);
        int col = be.mode() == ObservatoryMode.SUPER_KAMIOKANDE_H2O ? 0x38BDF8 : 0x34D399;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            var c=match.offset();
            FacilityEffects.vent(be,FacilityEffects.Kind.RING,c.getX()+.5,c.getY()+6.5,c.getZ()+.5,4.2);
            pose.translate(0.5, 6.5, 0.5);
            var p = pose.last();
            for (int k = 0; k < 16; k++) {
                double a = k * Math.PI / 8.0;
                float rx = (float) (Math.cos(a) * 4.2);
                float rz = (float) (Math.sin(a) * 4.2);
                PlantMeshHelper.globe(out, p, rx - 0.28f, -0.35f, rz - 0.28f, rx + 0.28f, 0.35f, rz + 0.28f,
                        col, (int) (140 + 90 * pulse));
            }
        } else {
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            PlantMeshHelper.globe(out, p, -0.30f, 0.04f, -0.30f, 0.30f, 0.48f, 0.30f, 0x0EA5E9, 75);
            if (be.visualRing()) {
                PlantMeshHelper.drum(out, p, -0.22f, 0.22f, -0.22f, 0.22f, 0.30f, 0.22f, col, 225);
            }
        }
        pose.popPose();
    }
}
