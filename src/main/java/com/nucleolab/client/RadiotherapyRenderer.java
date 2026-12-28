package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.mojang.math.Axis;
import com.nucleolab.accelerator.RadiotherapyBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for the Rotating Proton / Carbon-12 Bragg-Peak Gantry — expands to an 8 m 360° C-Arm inside the 1:1 Hall! */
final class RadiotherapyRenderer implements BlockEntityRenderer<RadiotherapyBlockEntity> {
    RadiotherapyRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(RadiotherapyBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(RadiotherapyBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        // A fixed-port desk signals at the chair, never with a rotating head above the screen.
        if (be.fixedPort() || be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.PROTON_GANTRY_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        int beamCol = be.bnctMode() ? 0x34D399 : (be.modalityOrdinal() == 2 ? 0xA855F7 : 0x22D3EE);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        if (expanded) {
            // Monumental 1:1 8-meter rotating isocentric superconducting proton gantry sweeping around patient couch!
            pose.translate(0.5, 4.5, 0.5);
            float deg = (float) Math.sin((t + partial) * 0.03) * 110.0f;
            pose.mulPose(Axis.ZP.rotationDegrees(deg));
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.55f, 2.2f, -0.65f, 0.55f, 3.6f, 0.65f, 0x334155, 240); // Rotating SOBP nozzle
            PlantMeshHelper.box(out, p, -0.10f, 0.0f, -0.10f, 0.10f, 2.2f, 0.10f, beamCol, 225);  // Bragg beam stopping at isocenter!
            PlantMeshHelper.box(out, p, -0.22f, -0.14f, -0.22f, 0.22f, 0.14f, 0.22f, 0xFEF08A, 235); // Bragg peak hot-spot
        } else {
            float sway = (float) Math.sin((t + partial) * 0.08) * 0.22f;
            pose.translate(0.5, 1.0, 0.5);
            var p = pose.last();
            PlantMeshHelper.box(out, p, -0.32f, 0.06f, -0.14f, 0.32f, 0.14f, 0.14f, 0xE2E8F0, 235);
            PlantMeshHelper.box(out, p, -0.06f, 0.14f, -0.06f, 0.06f, 0.24f, 0.06f, 0xFB7185, 220);
            PlantMeshHelper.box(out, p, sway - 0.10f, 0.50f, -0.10f, sway + 0.10f, 0.68f, 0.10f, 0x334155, 240);
            PlantMeshHelper.box(out, p, sway * 0.3f - 0.025f, 0.19f, -0.025f, sway * 0.3f + 0.025f, 0.50f, 0.025f, beamCol, 220);
        }
        pose.popPose();
    }
}
