package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantumbio.RadiobiologyLabBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Heavy-Ion Radiobiology Microbeam — rotating double-helix & Bragg microbeam! */
final class RadiobiologyLabRenderer implements BlockEntityRenderer<RadiobiologyLabBlockEntity> {
    RadiobiologyLabRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(RadiobiologyLabBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(RadiobiologyLabBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.RADIOBIOLOGY_LAB_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        double ang = (t + partial) * 0.15;
        boolean ok = be.evaluate().therapeuticWindowPassed();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        var p = pose.last();
        for (int s = 0; s < 5; s++) {
            double a = ang + s * 0.9;
            float y = 0.04f + s * 0.09f;
            float x = (float) (Math.cos(a) * 0.13);
            float z = (float) (Math.sin(a) * 0.13);
            PlantMeshHelper.box(out, p, x - 0.04f, y, z - 0.04f, x + 0.04f, y + 0.06f, z + 0.04f, ok ? 0x22C55E : 0xF59E0B, 245);
            PlantMeshHelper.box(out, p, -x - 0.04f, y, -z - 0.04f, -x + 0.04f, y + 0.06f, -z + 0.04f, 0x38BDF8, 245);
        }
        pose.popPose();
    }
}
