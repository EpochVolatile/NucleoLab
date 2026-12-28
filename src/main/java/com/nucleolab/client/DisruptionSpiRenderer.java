package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.grand20.DisruptionSpiBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 ITER Shattered-Pellet Disruption Mitigator — high-speed frozen neon-D2 shard cloud! */
final class DisruptionSpiRenderer implements BlockEntityRenderer<DisruptionSpiBlockEntity> {
    DisruptionSpiRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(DisruptionSpiBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(42);
    }

    @Override public void render(DisruptionSpiBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.plasma(be,MonumentalKind.SPI_MITIGATOR_1TO1,partial,pose,buffers)) return;
        if (ChamberEffects.render(be, MonumentalKind.SPI_MITIGATOR_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float fly = (float) (((t + partial) * 0.14) % 1.0);
        boolean ok = be.evaluate().vesselProtected();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        // Cryo gun barrel + flying white-cyan shattered ice shard cloud
        PlantMeshHelper.box(out, p, -0.32f, 0.02f, -0.07f, -0.04f, 0.16f, 0.07f, 0x334155, 230);
        float x = -0.02f + fly * 0.34f;
        int col = ok ? 0xE0F2FE : 0xEF4444;
        PlantMeshHelper.box(out, p, x, 0.05f, -0.05f, x + 0.09f, 0.14f, 0.05f, col, 250);
        PlantMeshHelper.box(out, p, x + 0.06f, 0.12f, 0.02f, x + 0.13f, 0.19f, 0.09f, ok ? 0x38BDF8 : 0xF97316, 235);
        pose.popPose();
    }
}
