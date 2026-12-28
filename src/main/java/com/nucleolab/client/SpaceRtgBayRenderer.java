package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.applied.SpaceRtgBayBlockEntity;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.ConverterType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 MMRTG / Stirling Thermal-Vacuum Test Chamber — glowing Pu-238 radiator fins in 77 K vacuum! */
final class SpaceRtgBayRenderer implements BlockEntityRenderer<SpaceRtgBayBlockEntity> {
    SpaceRtgBayRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(SpaceRtgBayBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(SpaceRtgBayBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.MMRTG_CHAMBER_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.qualified();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float piston = be.converter() == ConverterType.FREE_PISTON_STIRLING
                ? (float) Math.sin((t + partial) * 0.45) * 0.16f : 0.0f;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 3.0, 0.5);
            var p = pose.last();
            // Red-hot glowing Pu-238 GPHS core + 8 radial spacecraft radiator fins!
            PlantMeshHelper.box(out, p, -0.35f, -0.75f, -0.35f, 0.35f, 0.75f, 0.35f, 0xF97316, 235);
            PlantMeshHelper.box(out, p, -1.25f, -0.60f, -0.06f, 1.25f, 0.60f, 0.06f, 0xFACC15, 200);
            PlantMeshHelper.box(out, p, -0.06f, -0.60f, -1.25f, 0.06f, 0.60f, 1.25f, 0xFACC15, 200);
            if (be.converter() == ConverterType.FREE_PISTON_STIRLING) {
                PlantMeshHelper.box(out, p, -0.22f, 0.85f + piston, -0.22f, 0.22f, 1.15f + piston, 0.22f, 0x34D399, 240);
            }
        } else {
            pose.translate(0.5, 1.05, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.18f, 0.04f, -0.18f, 0.18f, 0.40f, 0.18f, be.qualified() ? 0xF97316 : 0x64748B, 175);
        }
        pose.popPose();
    }
}
