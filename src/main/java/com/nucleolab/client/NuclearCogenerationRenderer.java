package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.civ22.NuclearCogenerationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Nuclear Desalination & District-Heating Plant — 3-loop barrier & pure freshwater cascade! */
final class NuclearCogenerationRenderer implements BlockEntityRenderer<NuclearCogenerationBlockEntity> {
    NuclearCogenerationRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(NuclearCogenerationBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(NuclearCogenerationBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.NUCLEAR_DESALINATION_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float flow = 0.05f * (float) Math.sin((t + partial) * 0.20);
        boolean ok = be.evaluate().safeZeroBqDelivery();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        var p = pose.last();
        // 3-loop intermediate barrier drum + crystal-clear 0.00 Bq/L drinking-water stream + warm district heat pipe!
        PlantMeshHelper.box(out, p, -0.26f, -0.02f, -0.14f, 0.26f, 0.14f, 0.14f, 0x94A3B8, 220);
        PlantMeshHelper.box(out, p, -0.18f, 0.16f + flow, -0.06f, 0.18f, 0.26f + flow, 0.06f,
                ok ? 0x38BDF8 : 0xEF4444, 245);
        pose.popPose();
    }
}
