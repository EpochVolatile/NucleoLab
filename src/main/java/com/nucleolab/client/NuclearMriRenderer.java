package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.quantumbio.NuclearMriBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 3.0 T Superconducting MRI Bore — precessing 1H proton Larmor dipole vector! */
final class NuclearMriRenderer implements BlockEntityRenderer<NuclearMriBlockEntity> {
    NuclearMriRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(NuclearMriBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(9);
    }

    @Override public void render(NuclearMriBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (ChamberEffects.render(be, MonumentalKind.MRI_3T_SUITE_1TO1,
                be.monumentalScale(), partial, pose, buffers)) return;
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        double ang = (t + partial) * 0.28;
        boolean ok = be.evaluate().scanDiagnostic();
        pose.pushPose();
        pose.translate(0.5, 1.15, 0.5);
        ChamberHardware.stand(pose, out);
        var p = pose.last();
        // Clean clinical white-cyan MRI ring + precessing golden proton spin arrow!
        PlantMeshHelper.drum(out, p, -0.26f, -0.04f, -0.26f, 0.26f, 0.08f, 0.26f, 0xE2E8F0, 210);
        float sx = (float) (Math.cos(ang) * 0.14);
        float sz = (float) (Math.sin(ang) * 0.14);
        PlantMeshHelper.drum(out, p, sx - 0.05f, 0.12f, sz - 0.05f, sx + 0.05f, 0.36f, sz + 0.05f, ok ? 0x38BDF8 : 0xEF4444, 250);
        pose.popPose();
    }
}
