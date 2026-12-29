package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.metrology.NeutronCalibrationBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

/** 3D Renderer for ISO 8529 Neutron Shadow Cone Hall — expands to full low-scatter calibration beamline in 1:1 Hall! */
final class NeutronCalibrationRenderer implements BlockEntityRenderer<NeutronCalibrationBlockEntity> {
    NeutronCalibrationRenderer(BlockEntityRendererProvider.Context context) {}

    // Coordinates inside the three clear cover blocks are relative to the zero mark.
    // The server controls the distance. Nothing is placed in a player's aisle as the head slides.
    private static boolean coveredRail(NeutronCalibrationBlockEntity be,PoseStack pose,MultiBufferSource buffers){
        var level=be.getLevel();
        if(level==null)return false;
        var origin=be.getBlockPos();
        var base=level.getBlockState(origin.below());
        if(!base.is(net.minecraft.world.level.block.Blocks.ORANGE_GLAZED_TERRACOTTA)
                && !base.is(net.minecraft.world.level.block.Blocks.LIME_GLAZED_TERRACOTTA))return false;
        var dir=base.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        var zero=origin.relative(dir,2);
        var state=level.getBlockState(zero);
        if(!(state.getBlock() instanceof com.nucleolab.machine.ArcSection.Field)
                ||!com.nucleolab.machine.ArcSection.key(state).startsWith("field_nzero_"))return false;
        if(be.thermalMode())return true;
        float z=be.detectorDistanceCm()*.01f;
        var out=PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        pose.translate(.5,.5,.5);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-dir.toYRot()));
        pose.translate(0,0,2);
        var p=pose.last();
        for(int sign:new int[]{-1,1}){
            float x=sign*.28f;
            PlantMeshHelper.box(out,p,x-.04f,-.43f,.52f,x+.04f,-.37f,3.45f,0x8197A8,255);
        }
        PlantMeshHelper.box(out,p,-.38f,-.37f,z-.19f,.38f,-.27f,z+.19f,0x24568F,255);
        PlantMeshHelper.box(out,p,-.08f,-.27f,z-.08f,.08f,-.1f,z+.08f,0xDEE6E7,255);
        PlantMeshHelper.box(out,p,-.13f,-.14f,z-.14f,.13f,.14f,z+.14f,0x2CB8C9,255);
        PlantMeshHelper.box(out,p,-.16f,-.16f,z-.032f,.16f,.16f,z+.032f,0xFCBD3F,255);
        if(be.visualCone()){
            float step=Math.min(.1f,(z-.5f)/5);
            for(int i=0;i<5;i++){
                float a=.035f+.021f*i;
                PlantMeshHelper.box(out,p,-a,-a,.34f+step*i,a,a,.34f+step*(i+1),i<2?0x526371:0x1C9489,255);
            }
        }
        pose.popPose();
        return true;
    }

    @Override public int getViewDistance() { return 96; }

    @Override public AABB getRenderBoundingBox(NeutronCalibrationBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(15, 3, 15).expandTowards(0, 20, 0);
    }

    @Override public void render(NeutronCalibrationBlockEntity be, float partial, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (be.halted() || !FacilityEffects.near(be)) return;
        if (coveredRail(be,pose,buffers))return;
        var match = LandmarkScene.draw(be, partial, pose, buffers, MonumentalKind.METROLOGY_HALL_1TO1);
        boolean expanded = match != null && be.monumentalScale();
        var out = PlantMeshHelper.buffer(buffers);
        pose.pushPose();
        if (expanded) LandmarkScene.align(pose, match, 0);
        pose.translate(0.5, 1.0, 0.5);
        var p = pose.last();
        if (expanded) {
            // Long low-scatter neutron calibration axis + shadow cone silhouette across the elevated grating
            PlantMeshHelper.box(out, p, -4.5f, 0.52f, -0.05f, 4.5f, 0.62f, 0.05f, 0xFACC15, 110);
            if (be.visualCone()) {
                PlantMeshHelper.box(out, p, -1.2f, 0.35f, -0.25f, -0.2f, 0.78f, 0.25f, 0x475569, 235);
                PlantMeshHelper.box(out, p, -0.2f, 0.25f, -0.40f, 1.0f, 0.88f, 0.40f, 0x10B981, 225);
            }
        } else {
            PlantMeshHelper.box(out, p, -0.38f, 0.0f, -0.06f, -0.28f, 0.36f, 0.06f, 0xFACC15, 240);
            PlantMeshHelper.box(out, p, 0.26f, 0.0f, -0.10f, 0.40f, 0.42f, 0.10f, 0x38BDF8, 220);
            if (be.visualCone()) {
                PlantMeshHelper.box(out, p, -0.16f, 0.14f, -0.08f, -0.02f, 0.30f, 0.08f, 0x475569, 240);
                PlantMeshHelper.box(out, p, -0.02f, 0.10f, -0.14f, 0.14f, 0.34f, 0.14f, 0x10B981, 235);
            }
        }
        pose.popPose();
    }
}
