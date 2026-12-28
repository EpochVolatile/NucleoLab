package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.civ22.HeavyWaterTowerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Girdler-Sulfide Heavy-Water Tower — dual Cold (32 C) & Hot (130 C) exchange columns! */
final class HeavyWaterTowerRenderer implements BlockEntityRenderer<HeavyWaterTowerBlockEntity> {
    HeavyWaterTowerRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(HeavyWaterTowerBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(9);
    }

    @Override public void render(HeavyWaterTowerBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.render(be, MonumentalKind.HEAVY_WATER_TOWER_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float bob = 0.04f * (float) Math.sin((t + partial) * 0.22);
        boolean ok = be.evaluate().reactorGradeD2O();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        // Twin Cold (cyan 32 C) & Hot (amber 130 C) Girdler-Sulfide exchange towers + enriched D2O draw-off bead!
        PlantMeshHelper.drum(out, p, -0.24f, -0.04f, -0.10f, -0.06f, 0.36f, 0.10f, 0x38BDF8, 225);
        PlantMeshHelper.drum(out, p, 0.06f, -0.04f, -0.10f, 0.24f, 0.36f, 0.10f, 0xF59E0B, 225);
        PlantMeshHelper.drum(out, p, -0.06f, 0.14f + bob, -0.06f, 0.06f, 0.26f + bob, 0.06f, ok ? 0x22C55E : 0xEF4444, 250);
        pose.popPose();
    }
}
