package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.quantum.BindingEnergySimulator.ReactionChannel;
import com.nucleolab.quantum.BindingEnergyBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer projecting a glowing Bethe–Weizsäcker B/A hill hologram above the Binding Energy Bench! */
final class BindingEnergyRenderer implements BlockEntityRenderer<BindingEnergyBlockEntity> {
    BindingEnergyRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(BindingEnergyBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float bob = (float) Math.sin((t + partial) * 0.08) * 0.04f;
        pose.pushPose();
        pose.translate(0.5, 1.10 + bob, 0.5);
        var p = pose.last();
        int col = be.channel() == ReactionChannel.IRON_WALL_FUSION ? 0xEF4444 : 0x38BDF8;
        float[] heights = {0.08f, 0.28f, 0.36f, 0.42f, 0.38f, 0.34f, 0.30f};
        for (int i = 0; i < heights.length; i++) {
            float x = -0.30f + i * 0.10f;
            int barCol = i == 3 ? (be.channel() == ReactionChannel.IRON_WALL_FUSION ? 0xEF4444 : 0xFACC15) : col;
            PlantMeshHelper.box(out, p, x - 0.03f, 0.0f, -0.04f, x + 0.03f, heights[i], 0.04f, barCol, be.analyzed() ? 220 : 120);
        }
        pose.popPose();
    }
}
