package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.centennial.TritiumFuelPlantBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 9x13x9 Cryogenic 24 K Tritium Distillation Tower — glowing cryogenic isotope separation trays! */
final class TritiumFuelPlantRenderer implements BlockEntityRenderer<TritiumFuelPlantBlockEntity> {
    TritiumFuelPlantRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(TritiumFuelPlantBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(TritiumFuelPlantBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.TRITIUM_TOWER_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.cycleClosed();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float rise = (float) (((t + partial) * 0.08) % 1.0);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            pose.translate(0.5, 1.5, 0.5);
            var p = pose.last();
            // Towering 24 K cryogenic fractional distillation core with rising H2/D2/T2 separation stages!
            PlantMeshHelper.drum(out, p, -0.45f, 0.0f, -0.45f, 0.45f, 10.0f, 0.45f, 0x0EA5E9, 95);
            for (int tray = 0; tray < 6; tray++) {
                float y = 0.8f + tray * 1.55f + rise * 0.35f;
                int col = tray < 2 ? 0xFACC15 : (tray < 4 ? 0x22C55E : 0x38BDF8);
                PlantMeshHelper.drum(out, p, -0.85f, y, -0.85f, 0.85f, y + 0.18f, 0.85f, col, 225);
            }
        } else {
            pose.translate(0.5, 1.05, 0.5);
            var p = pose.last();
            PlantMeshHelper.drum(out, p, -0.18f, 0.04f, -0.18f, 0.18f, 0.46f, 0.18f, be.cycleClosed() ? 0x22C55E : 0x38BDF8, 160);
        }
        pose.popPose();
    }
}
