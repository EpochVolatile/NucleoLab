package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.plant.PressurizerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** Renders the 7m-tall animated pressurized liquid/steam meniscus column inside a 3x9x3 PWR Pressurizer. */
public final class PressurizerRenderer implements BlockEntityRenderer<PressurizerBlockEntity> {
    public PressurizerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public AABB getRenderBoundingBox(PressurizerBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 10, 0).inflate(2);
    }

    @Override public void render(PressurizerBlockEntity be, float partial, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        double time = (be.getLevel().getGameTime() % 24000 + partial) / 20.0;
        float bob = 0.08f * (float) Math.sin(time * 2.2);
        float colHeight = Math.max(3f, be.towerHeight() - 2f);
        float waterTop = Math.clamp((be.levelFraction() + bob) * colHeight, 0.5f, colHeight - 0.5f);
        var out = PlantMeshHelper.buffer(buffers);
        poses.pushPose();
        if (be.getLevel().getBlockState(be.getBlockPos().above(2)).isAir()) {
            // A front sight glass on a one-block pressure vessel.
            poses.translate(.5, .22, .038);
            poses.scale(.105f, .49f / colHeight, .075f);
        } else poses.translate(.5, 1, .5);
        var pose = poses.last();
        // Pressurized liquid water column below + bright white saturated steam cushion above
        PlantMeshHelper.box(out, pose, -0.42f, 0.0f, -0.42f, 0.42f, waterTop, 0.42f, 0x38a6ff, 185);
        PlantMeshHelper.box(out, pose, -0.44f, waterTop - 0.08f, -0.44f, 0.44f, waterTop + 0.08f, 0.44f, 0xffffff, 230);
        PlantMeshHelper.box(out, pose, -0.38f, waterTop + 0.08f, -0.38f, 0.38f, colHeight, 0.38f, 0xd8f4ff, 110);
        poses.popPose();
    }
}
