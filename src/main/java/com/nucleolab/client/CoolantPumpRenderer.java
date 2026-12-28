package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.plant.CoolantPumpBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/**
 * Renders a monumental 3x5x3 centrifugal primary coolant pump's spinning 2.6m steel flywheel
 * above the housing plus a 6-blade glowing fluid impeller rotating inside.
 */
public final class CoolantPumpRenderer implements BlockEntityRenderer<CoolantPumpBlockEntity> {
    public CoolantPumpRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(CoolantPumpBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(2.5, 4.5, 2.5);
    }

    @Override public void render(CoolantPumpBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        float rpm = be.rpm();
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        float angleDeg = (float) ((time * rpm * 0.45) % 360.0);
        var out = PlantMeshHelper.buffer(buffers);

        poses.pushPose();
        // The full shaft belongs inside a tower. A free-standing pump has its own motor.
        if (be.getLevel().getBlockState(be.getBlockPos().above(2)).isAir()) {
            poses.translate(.5, .276, .5);
            poses.scale(.26f, .21f, .26f);
        } else poses.translate(.5, .5, .5);
        poses.mulPose(Axis.YP.rotationDegrees(angleDeg));
        var pose = poses.last();

        // Central vertical heavy drive shaft spanning 3.6m up to the flywheel crown
        PlantMeshHelper.box(out, pose, -0.18f, -0.6f, -0.18f, 0.18f, 3.35f, 0.18f, 0xb8cbd6, 255);
        // 6-blade glowing impeller inside pump chamber
        for (int i = 0; i < 3; i++) {
            poses.pushPose();
            poses.mulPose(Axis.YP.rotationDegrees(i * 60f));
            PlantMeshHelper.box(out, poses.last(), -0.85f, -0.25f, -0.08f, 0.85f, 0.25f, 0.08f, be.colorRgb(), 220);
            poses.popPose();
        }
        // Monumental 2.6m diameter heavy steel flywheel atop the 3x5x3 pump tower!
        for (int i = 0; i < 4; i++) {
            poses.pushPose();
            poses.mulPose(Axis.YP.rotationDegrees(i * 45f));
            var p = poses.last();
            PlantMeshHelper.box(out, p, -1.28f, 3.05f, -0.16f, 1.28f, 3.45f, 0.16f, 0x526778, 255);
            PlantMeshHelper.box(out, p, -1.32f, 3.12f, -0.20f, -1.08f, 3.40f, 0.20f, 0xffc969, 255);
            PlantMeshHelper.box(out, p, 1.08f, 3.12f, -0.20f, 1.32f, 3.40f, 0.20f, 0xffc969, 255);
            poses.popPose();
        }
        poses.popPose();
    }
}
