package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.frontier.NuclearRocketBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for 1:1 NERVA / DRACO Nuclear Thermal Rocket Test Stand (Supersonic LH2 Plasma Plume & Mach Diamonds!). */
final class NuclearRocketRenderer implements BlockEntityRenderer<NuclearRocketBlockEntity> {
    NuclearRocketRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(NuclearRocketBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(NuclearRocketBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.NTR_ROCKET_STAND_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float flicker = 0.08f * (float) Math.sin((t + partial) * 1.4);
        boolean mon = expanded;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, mon ? 4.5 : 1.0, 0.5);
        var p = pose.last();
        if (mon) {
            // Monumental 1:1 NERVA chamber glow & 5-meter downward supersonic LH2 plasma exhaust + Mach shock diamonds!
            PlantMeshHelper.drum(out, p, -0.9f, 0.4f, -0.9f, 0.9f, 2.2f, 0.9f, 0x38BDF8, 120);
            if (be.visualFiring()) {
                PlantMeshHelper.drum(out, p, -0.55f - flicker, -3.4f, -0.55f - flicker, 0.55f + flicker, 0.3f, 0.55f + flicker, 0x22D3EE, 175);
                PlantMeshHelper.drum(out, p, -0.28f, -3.2f, -0.28f, 0.28f, 0.2f, 0.28f, 0xF8FAFC, 235);
                for (float dy : new float[]{-0.8f, -1.8f, -2.8f}) {
                    PlantMeshHelper.drum(out, p, -0.40f, dy - 0.12f, -0.40f, 0.40f, dy + 0.12f, 0.40f, 0xFEF08A, 220);
                }
            }
        } else {
            PlantMeshHelper.drum(out, p, -0.24f, 0.36f, -0.24f, 0.24f, 0.72f, 0.24f, 0x475569, 235);
            if (be.visualFiring()) {
                PlantMeshHelper.drum(out, p, -0.14f, 0.02f, -0.14f, 0.14f, 0.36f + flicker, 0.14f, 0x38BDF8, 220);
            }
        }
        pose.popPose();
    }
}
