package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.engfrontier.MedicalCyclotronBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 18 MeV H- Medical Cyclotron Vault — rotating cyan H- spiral & extracted proton target beam! */
final class MedicalCyclotronRenderer implements BlockEntityRenderer<MedicalCyclotronBlockEntity> {
    MedicalCyclotronRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(MedicalCyclotronBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(9);
    }

    @Override public void render(MedicalCyclotronBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.render(be, MonumentalKind.MEDICAL_CYCLOTRON_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        double ang = (t + partial) * 0.25;
        boolean ok = be.evaluate().batchReady();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        // Compact cyclotron magnet ring + revolving H- beam dot + extracted target line
        PlantMeshHelper.drum(out, p, -0.26f, -0.05f, -0.26f, 0.26f, 0.05f, 0.26f, 0x334155, 200);
        float bx = (float) (Math.cos(ang) * 0.20);
        float bz = (float) (Math.sin(ang) * 0.20);
        PlantMeshHelper.drum(out, p, bx - 0.06f, 0.06f, bz - 0.06f, bx + 0.06f, 0.16f, bz + 0.06f, ok ? 0x38BDF8 : 0xEF4444, 250);
        PlantMeshHelper.drum(out, p, 0.18f, 0.07f, -0.03f, 0.44f, 0.13f, 0.03f, ok ? 0xA855F7 : 0x64748B, 235);
        pose.popPose();
    }
}
