package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.accelerator.HotCellBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for the Lead-Glass Negative-Pressure Hot Cell with dual animated tele-manipulator arms! */
final class HotCellRenderer implements BlockEntityRenderer<HotCellBlockEntity> {
    HotCellRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(HotCellBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        float sway = (float) Math.sin((t + partial) * 0.12) * 0.08f;
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        // Iconic yellow high-density leaded glass Hot Cell containment chamber
        PlantMeshHelper.box(out, p, -0.40f, 0.02f, -0.34f, 0.40f, 0.58f, 0.34f, 0xEAB308, 85);
        // Dual articulated master-slave tele-manipulator arms inside the cell!
        PlantMeshHelper.box(out, p, -0.22f + sway, 0.16f, -0.05f, -0.14f + sway, 0.54f, 0.05f, 0xCBD5E1, 240);
        PlantMeshHelper.box(out, p, 0.14f - sway, 0.16f, -0.05f, 0.22f - sway, 0.54f, 0.05f, 0xCBD5E1, 240);
        PlantMeshHelper.box(out, p, -0.06f, 0.06f, -0.06f, 0.06f, 0.18f, 0.06f, 0x38BDF8, 225);
        pose.popPose();
    }
}
