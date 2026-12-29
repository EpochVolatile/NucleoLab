package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.advancedeng.FuelCascadePurexBlockEntity;
import com.nucleolab.physics.advancedeng.FuelCascadePurexSimulator.FuelCycleMode;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for Closed Fuel Cycle — expands to multi-column UF6 rotors & pulsing PUREX TBP canyon in 1:1 Hall! */
final class FuelCascadePurexRenderer implements BlockEntityRenderer<FuelCascadePurexBlockEntity> {
    FuelCascadePurexRenderer(BlockEntityRendererProvider.Context context) {}

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(FuelCascadePurexBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(FuelCascadePurexBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.FUEL_CASCADE_1TO1);
        boolean expanded = match != null && be.monumentalScale() && be.visualActive();
        var out = PlantMeshHelper.buffer(buffers);
        long t = be.getLevel().getGameTime();
        float rotor = ShaftArt.angle(be,partial,com.nucleolab.physics.feedback.Drive.Shaft.DRUM,
                be.visualActive() && be.mode()==FuelCycleMode.UF6_CENTRIFUGE_CASCADE?1:0);
        float bob = com.nucleolab.LabClientConfig.MOTION.get()?0.04f * (float) Math.sin((t + partial) * 0.28):0;
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        int col = be.mode() == FuelCycleMode.UF6_CENTRIFUGE_CASCADE ? 0x38BDF8
                : be.mode() == FuelCycleMode.PUREX_MOX_REPROCESSING ? 0xF59E0B : 0xD97706;
        if (expanded) {
            float wave = be.mode()==FuelCycleMode.UF6_CENTRIFUGE_CASCADE?0:8*bob;
            for (int ix = -4; ix <= 4; ix += 2) {
                PlantMeshHelper.drum(out, p, ix - 0.16f, 0.2f, -0.16f, ix + 0.16f, 4.4f + wave * ((ix & 2) == 0 ? 1 : -1), 0.16f, col, 150);
                if(be.mode()==FuelCycleMode.UF6_CENTRIFUGE_CASCADE){
                    pose.pushPose();
                    pose.translate(ix,3.95,0);
                    ShaftArt.collar(out,pose,rotor+13*ix,.21f,.48f);
                    pose.popPose();
                }
            }
        } else {
            PlantMeshHelper.drum(out, p, -0.26f, 0.02f, -0.10f, -0.10f, 0.58f, 0.10f, 0x94A3B8, 220);
            PlantMeshHelper.drum(out, p, 0.10f, 0.02f, -0.10f, 0.26f, 0.58f, 0.10f, 0x94A3B8, 220);
            PlantMeshHelper.drum(out, p, -0.07f, 0.04f, -0.07f, 0.07f, 0.54f + (be.visualActive() ? bob : 0), 0.07f, col, 175);
            if(be.mode()==FuelCycleMode.UF6_CENTRIFUGE_CASCADE){
                pose.translate(0,.47,0);
                ShaftArt.collar(out,pose,rotor,.089f,.14f);
            }
        }
        pose.popPose();
    }
}
