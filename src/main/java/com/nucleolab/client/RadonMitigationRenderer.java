package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.applied.RadonMitigationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer projecting a spinning sub-slab exhaust fan & green/red radon plume status beacon! */
final class RadonMitigationRenderer implements BlockEntityRenderer<RadonMitigationBlockEntity> {
    RadonMitigationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(RadonMitigationBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        double a = ((t + partial) * (be.subSlabFan() ? 0.35 : 0.04)) % (Math.PI * 2.0);
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        var p = pose.last();
        int col = be.safeLocked() ? 0x22C55E : 0xEF4444;
        PlantMeshHelper.box(out, p, -0.14f, 0.0f, -0.14f, 0.14f, 0.22f, 0.14f, col, 180);
        float bx = (float) (Math.cos(a) * 0.22);
        float bz = (float) (Math.sin(a) * 0.22);
        PlantMeshHelper.box(out, p, bx - 0.04f, 0.24f, bz - 0.04f, bx + 0.04f, 0.32f, bz + 0.04f, 0x38BDF8, 220);
        PlantMeshHelper.box(out, p, -bx - 0.04f, 0.24f, -bz - 0.04f, -bx + 0.04f, 0.32f, -bz + 0.04f, 0x38BDF8, 220);
        pose.popPose();
    }
}
