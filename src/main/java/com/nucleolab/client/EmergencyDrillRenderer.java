package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.medicine.EmergencyDrillBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** 3D Renderer for Control Room Emergency Drill Console (pulsing red alarm klaxon -> calm green once SRO-licensed!). */
final class EmergencyDrillRenderer implements BlockEntityRenderer<EmergencyDrillBlockEntity> {
    EmergencyDrillRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(EmergencyDrillBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        boolean flash = ((t / 8L) % 2L) == 0L;
        pose.pushPose();
        InstrumentDisplay.align(pose, be);
        var p = pose.last();
        int beacon = be.alarmActive() ? (flash ? 0xEF4444 : 0x7F1D1D) : 0x10B981;
        PlantMeshHelper.box(out,p,-.42f,.875f,-.015f,.42f,.942f,.01f,beacon,230);
        pose.popPose();
    }
}
