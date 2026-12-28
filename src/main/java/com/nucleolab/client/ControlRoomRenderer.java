package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.ic.ControlRoomConsoleBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D elevated Main Control Room SCADA Mimic Wall Panel above the console. */
final class ControlRoomRenderer implements BlockEntityRenderer<ControlRoomConsoleBlockEntity> {
    ControlRoomRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(ControlRoomConsoleBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        int alert = be.visualAlertLevel();
        int borderRgb = alert == 3 ? 0xFF3B30 : alert == 2 ? 0xFACC15 : alert == 1 ? 0x34D399 : 0x38BDF8;

        pose.pushPose();
        InstrumentDisplay.align(pose, be);
        var p = pose.last();
        // Live indicators along the lower edge of the three monitors.
        PlantMeshHelper.box(out,p,-.18f,.63f,.053f,.18f,.676f,.060f,borderRgb,236);
        PlantMeshHelper.box(out,p,-.48f,.63f,-.132f,-.27f,.674f,-.127f,0x38BDF8,215);
        PlantMeshHelper.box(out,p,.27f,.63f,-.132f,.48f,.674f,-.127f,
                alert >= 2 ? 0xFF5555 : 0x34D399,215);
        pose.popPose();
    }
}
