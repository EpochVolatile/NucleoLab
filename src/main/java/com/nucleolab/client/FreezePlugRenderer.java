package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.plant.FreezePlugBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/**
 * Renders the MSR freeze-plug icy seal while frozen, and a cascading molten-salt waterfall +
 * glowing 5x5 underground subcritical drain pool when passive melt-drain is triggered!
 */
public final class FreezePlugRenderer implements BlockEntityRenderer<FreezePlugBlockEntity> {
    public FreezePlugRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(FreezePlugBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, -5, 0).inflate(4);
    }

    @Override public void render(FreezePlugBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        var out = PlantMeshHelper.buffer(buffers);
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        poses.pushPose();
        poses.translate(0.5, 0.0, 0.5);
        var pose = poses.last();
        if (!be.melted()) {
            // Solid frozen icy-cyan salt plug underneath the reactor throat
            float shimmer = 0.85f + 0.15f * (float) Math.sin(time * 3.0);
            PlantMeshHelper.box(out, pose, -0.36f, -0.25f, -0.36f, 0.36f, 0.1f, 0.36f, 0x7df2ff, (int) (210 * shimmer));
        } else {
            // Cascading incandescent molten salt stream down into the wide subcritical 7x4x7 drain hall!
            float pulse = 0.88f + 0.12f * (float) Math.sin(time * 5.0);
            PlantMeshHelper.box(out, pose, -0.34f, -3.2f, -0.34f, 0.34f, 0.05f, 0.34f, 0xff9a3c, (int) (225 * pulse));
            PlantMeshHelper.box(out, pose, -0.18f, -3.2f, -0.18f, 0.18f, 0.05f, 0.18f, 0xfff0b0, 240);
            float fillH = Math.max(0.35f, be.drainFill() * 1.45f);
            PlantMeshHelper.box(out, pose, -2.4f, -3.35f, -2.4f, 2.4f, -3.35f + fillH, 2.4f, 0xff8c2b, 215);
            PlantMeshHelper.box(out, pose, -2.2f, -3.35f + fillH - 0.12f, -2.2f, 2.2f, -3.35f + fillH, 2.2f, 0xffdd78, 235);
        }
        poses.popPose();
    }
}
