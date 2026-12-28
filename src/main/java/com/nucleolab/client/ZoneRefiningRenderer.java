package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.advanced.ZoneRefiningBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D renderer showing the quartz ingot tube & animated sweeping RF induction heating coil! */
final class ZoneRefiningRenderer implements BlockEntityRenderer<ZoneRefiningBlockEntity> {
    ZoneRefiningRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(ZoneRefiningBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float sweep = ((t + partial) % 80f) / 80f; // Repeats smooth head-to-tail unidirectional RF sweep!
        float coilX = -0.34f + sweep * 0.68f;

        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        // Horizontal quartz glass furnace tube + inner semiconductor ingot
        PlantMeshHelper.box(out, p, -0.40f, 0.08f, -0.09f, 0.40f, 0.24f, 0.09f, 0xA8E0FF, 85);
        int ingotRgb = be.visualMode() == 0 ? 0x94A3B8 : be.visualMode() == 2 ? 0x38BDF8 : 0xFACC15;
        PlantMeshHelper.box(out, p, -0.36f, 0.12f, -0.045f, 0.36f, 0.20f, 0.045f, ingotRgb, 235);
        // Sweeping glowing orange RF induction coil ring!
        int coilRgb = be.visualHot() ? 0xFF7B29 : 0xB87333;
        PlantMeshHelper.box(out, p, coilX - 0.04f, 0.05f, -0.12f, coilX + 0.04f, 0.27f, 0.12f, coilRgb, 230);
        pose.popPose();
    }
}
