package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.ic.RpsVotingCabinetBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Pure-NeoForge 3D renderer displaying live 2-out-of-3 RPS channel status lamps and SCRAM strobe bar. */
final class RpsCabinetRenderer implements BlockEntityRenderer<RpsVotingCabinetBlockEntity> {
    RpsCabinetRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public void render(RpsVotingCabinetBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        InstrumentDisplay.align(pose, be);
        pose.translate(0, .93, 0);
        pose.scale(1.20f,.36f,1);
        var p = pose.last();

        for (int i = 0; i < 3; i++) {
            float cx = -0.26f + i * 0.26f;
            int st = be.visualCh(i); // 0=offline, 1=healthy, 2=tripped, 3=faulted
            int rgb = st == 1 ? 0x34D399 : st == 2 ? 0xFF4757 : st == 3 ? 0xFACC15 : 0x334155;
            PlantMeshHelper.box(out, p, cx - 0.08f, 0.01f, -0.10f, cx + 0.08f, 0.14f, 0.10f, rgb, 235);
        }
        if (be.visualScram() || be.visualAlarm()) {
            int barRgb = be.visualScram() ? 0xFF3344 : 0xFACC15;
            PlantMeshHelper.box(out, p, -0.36f, 0.16f, -0.05f, 0.36f, 0.24f, 0.05f, barRgb, 220);
        }
        pose.popPose();
    }
}
