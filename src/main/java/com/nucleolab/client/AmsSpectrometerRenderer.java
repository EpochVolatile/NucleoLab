package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.history.AmsSpectrometerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 5 MV Tandem AMS Facility — animates bent ultratrace ion beam through 90-degree magnet! */
final class AmsSpectrometerRenderer implements BlockEntityRenderer<AmsSpectrometerBlockEntity> {
    AmsSpectrometerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(AmsSpectrometerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(AmsSpectrometerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.AMS_FACILITY_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float glow = (float) (0.6 + 0.4 * Math.sin((t + partial) * 0.22));
        boolean locked = be.evaluate().ultratraceLocked();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        var p = pose.last();
        PlantMeshHelper.box(out, p, -0.32f, 0.08f, -0.06f, 0.06f, 0.18f, 0.06f, 0x38BDF8, (int) (180 * glow));
        PlantMeshHelper.box(out, p, 0.02f, 0.04f, -0.10f, 0.26f, 0.24f, 0.10f, 0xF59E0B, 220);
        PlantMeshHelper.box(out, p, 0.08f, 0.08f, 0.08f, 0.20f, 0.18f, 0.34f, locked ? 0x34D399 : 0xEF4444, (int) (235 * glow));
        pose.popPose();
    }
}
