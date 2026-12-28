package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.engfrontier.MsrChemistryBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Molten-Salt FLiBe Redox & He-Sparging Loop — rising helium bubbles in glowing emerald salt! */
final class MsrChemistryRenderer implements BlockEntityRenderer<MsrChemistryBlockEntity> {
    MsrChemistryRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(MsrChemistryBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(MsrChemistryBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.MSR_CHEMISTRY_LOOP_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float rise = (float) (((t + partial) * 0.06) % 1.0);
        boolean ok = be.evaluate().chemistryOptimal();
        pose.pushPose();
        pose.translate(0.5, 1.05, 0.5);
        var p = pose.last();
        PlantMeshHelper.drum(out, p, -0.18f, 0.02f, -0.18f, 0.18f, 0.46f, 0.18f, ok ? 0x22C55E : 0xF59E0B, 145);
        float y1 = 0.06f + rise * 0.36f;
        float y2 = 0.06f + ((rise + 0.5f) % 1.0f) * 0.36f;
        PlantMeshHelper.drum(out, p, -0.08f, y1, -0.04f, -0.02f, y1 + 0.06f, 0.02f, 0xE0F2FE, 250);
        PlantMeshHelper.drum(out, p, 0.03f, y2, -0.02f, 0.09f, y2 + 0.06f, 0.04f, 0xE0F2FE, 250);
        pose.popPose();
    }
}
