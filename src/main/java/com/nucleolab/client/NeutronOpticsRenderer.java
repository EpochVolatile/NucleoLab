package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.precision.NeutronOpticsBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the 1:1 Cold-Neutron SANS Diffractometer — animates glowing matter-wave beam & Bragg rings! */
final class NeutronOpticsRenderer implements BlockEntityRenderer<NeutronOpticsBlockEntity> {
    NeutronOpticsRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(NeutronOpticsBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(NeutronOpticsBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.NEUTRON_SANS_1TO1);
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float glow = (float) (0.6 + 0.4 * Math.sin((t + partial) * 0.2));
        boolean ok = be.evaluate().braggPeakResolved();
        pose.pushPose();
        pose.translate(0.5, 1.08, 0.5);
        var p = pose.last();
        PlantMeshHelper.box(out, p, -0.34f, 0.06f, -0.04f, 0.14f, 0.14f, 0.04f, 0x38BDF8, (int) (200 * glow));
        PlantMeshHelper.box(out, p, 0.16f, -0.06f, -0.22f, 0.24f, 0.26f, 0.22f, ok ? 0x34D399 : 0x64748B, 215);
        pose.popPose();
    }
}
