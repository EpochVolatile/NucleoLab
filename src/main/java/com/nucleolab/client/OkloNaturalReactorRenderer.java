package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.history.OkloNaturalReactorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Oklo 1.7 Ga Natural Fission Reactor — pulses emerald Cherenkov steam geyser! */
final class OkloNaturalReactorRenderer implements BlockEntityRenderer<OkloNaturalReactorBlockEntity> {
    OkloNaturalReactorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(OkloNaturalReactorBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(OkloNaturalReactorBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.OKLO_REACTOR_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float pulse = (float) (0.5 + 0.5 * Math.sin((t + partial) * 0.12));
        boolean crit = be.evaluate().naturalCriticalityAchieved();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        var p = pose.last();
        int coreCol = crit ? 0x22C55E : 0xB45309;
        PlantMeshHelper.box(out, p, -0.26f, 0.04f, -0.26f, 0.26f, 0.24f, 0.26f, coreCol, crit ? (int) (170 + 75 * pulse) : 110);
        if (crit) {
            float steamY = 0.28f + pulse * 0.45f;
            PlantMeshHelper.box(out, p, -0.14f, steamY, -0.14f, 0.14f, steamY + 0.24f, 0.14f, 0x38BDF8, 175);
        }
        pose.popPose();
    }
}
