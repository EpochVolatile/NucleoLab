package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.plant.CoolantPipeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Renders glowing, color-coded fluid stream & moving flow pulses inside transparent coolant pipes. */
public final class CoolantPipeRenderer implements BlockEntityRenderer<CoolantPipeBlockEntity> {
    public CoolantPipeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(CoolantPipeBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        float speed = be.flowSpeed();
        int rgb = be.colorRgb();
        var out = PlantMeshHelper.buffer(buffers);
        poses.pushPose();
        poses.translate(0.5, 0.5, 0.5);
        poses.scale(.65f, .65f, .65f);
        var pose = poses.last();
        int baseAlpha = speed > 0.05f ? 155 : 85;
        PlantMeshHelper.box(out, pose, -0.28f, -0.28f, -0.28f, 0.28f, 0.28f, 0.28f, rgb, baseAlpha);
        if (speed > 0.05f) {
            double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
            var dir = be.flowDirection();
            for (int i = 0; i < 2; i++) {
                float t = (float) (((time * (1.2 + speed * 1.4) + i * 0.5) % 1.0) - 0.5);
                float cx = dir.getStepX() * t * 0.72f;
                float cy = dir.getStepY() * t * 0.72f;
                float cz = dir.getStepZ() * t * 0.72f;
                PlantMeshHelper.box(out, pose, cx - 0.20f, cy - 0.20f, cz - 0.20f,
                        cx + 0.20f, cy + 0.20f, cz + 0.20f, 0xffffff, 195);
            }
        }
        poses.popPose();
    }
}
