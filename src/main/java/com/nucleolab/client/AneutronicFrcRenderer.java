package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.civ22.AneutronicFrcBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Aneutronic D-He3 / p-B11 FRC — colliding high-beta plasmoids & direct copper collector! */
final class AneutronicFrcRenderer implements BlockEntityRenderer<AneutronicFrcBlockEntity> {
    AneutronicFrcRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(AneutronicFrcBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(20);
    }

    @Override public void render(AneutronicFrcBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.plasma(be,MonumentalKind.ANEUTRONIC_FRC_1TO1,partial,pose,buffers)) return;
        if (ChamberEffects.render(be, MonumentalKind.ANEUTRONIC_FRC_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float pulse = 0.04f * (float) Math.sin((t + partial) * 0.35);
        boolean ok = be.evaluate().cleanDirectNetGain();
        pose.pushPose();
        pose.translate(0.5, 1.20, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        // Direct inductive copper rings + glowing emerald-violet high-beta FRC plasmoid core!
        PlantMeshHelper.box(out, p, -0.32f, -0.06f, -0.14f, -0.22f, 0.18f, 0.14f, 0xD97706, 220);
        PlantMeshHelper.box(out, p, 0.22f, -0.06f, -0.14f, 0.32f, 0.18f, 0.14f, 0xD97706, 220);
        PlantMeshHelper.box(out, p, -0.14f - pulse, -0.04f, -0.10f, 0.14f + pulse, 0.16f, 0.10f,
                ok ? 0x34D399 : 0xEF4444, 250);
        pose.popPose();
    }
}
