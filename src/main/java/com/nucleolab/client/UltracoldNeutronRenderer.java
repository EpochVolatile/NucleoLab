package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.precision.UltracoldNeutronBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Ultracold Neutron Magnetic Bottle — levitates glowing trapped UCN cloud! */
final class UltracoldNeutronRenderer implements BlockEntityRenderer<UltracoldNeutronBlockEntity> {
    UltracoldNeutronRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(UltracoldNeutronBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(UltracoldNeutronBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.UCN_BOTTLE_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float bob = (float) Math.sin((t + partial) * 0.14) * 0.07f;
        boolean ok = be.evaluate().ucnTrappedCleanly();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        var p = pose.last();
        PlantMeshHelper.box(out, p, -0.26f, 0.02f, -0.26f, 0.26f, 0.14f, 0.26f, 0xA855F7, 175);
        PlantMeshHelper.box(out, p, -0.10f, 0.20f + bob, -0.10f, 0.10f, 0.36f + bob, 0.10f, ok ? 0x38BDF8 : 0xEF4444, 240);
        pose.popPose();
    }
}
