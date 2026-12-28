package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.ic.AreaRadiationMonitorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D radiation warning strobe beacon atop the Area Radiation Monitor (ARM). */
final class ArmBeaconRenderer implements BlockEntityRenderer<AreaRadiationMonitorBlockEntity> {
    ArmBeaconRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(AreaRadiationMonitorBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (!FacilityEffects.near(be)) return;
        var out = PlantMeshHelper.buffer(buffers);
        int state = be.visualAlarmState(); // 0=green, 1=amber, 2=red alarm, 3=magenta/red damaged
        int rgb = state == 0 ? 0x34D399 : state == 1 ? 0xFACC15 : state == 2 ? 0xFF3B30 : 0xFF47D1;

        pose.pushPose();
        InstrumentDisplay.align(pose, be);
        var p = pose.last();
        PlantMeshHelper.drum(out,p,-.128f,.868f,-.19f,.128f,1.004f,.066f,rgb,235);
        if (state >= 2) PlantMeshHelper.drum(out,p,-.18f,.86f,-.24f,.18f,1.02f,.12f,rgb,85);
        pose.popPose();
    }
}
