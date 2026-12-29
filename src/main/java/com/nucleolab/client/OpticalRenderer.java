package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.LabClientConfig;
import com.nucleolab.ocean.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.phys.AABB;

/** A time coincidence lights up the three real submerged optical modules. */
final class OpticalRenderer implements BlockEntityRenderer<OpticalLine> {
    OpticalRenderer(BlockEntityRendererProvider.Context ctx){}
    @Override public AABB getRenderBoundingBox(OpticalLine be){return new AABB(be.getBlockPos()).expandTowards(0,8,0);}
    @Override public void render(OpticalLine be,float dt,PoseStack pose,MultiBufferSource out,int light,int overlay){
        if(!be.getBlockState().getValue(Mooring.LIVE)||!LabClientConfig.TRACKS.get()||be.getLevel()==null)return;
        var mc=Minecraft.getInstance();
        var at=mc.gameRenderer.getMainCamera().getPosition();
        if(be.getBlockPos().getCenter().distanceToSqr(at)>Math.pow(LabClientConfig.RANGE.get(),2))return;
        var ink=new RoverRenderer.Paint(pose,out.getBuffer(RenderType.entityCutoutNoCull(IcebreakerRenderer.PAINT)),LightTexture.FULL_BRIGHT);
        double phase=(be.getLevel().getGameTime()%40+dt)/40;
        for(int h=2;h<=6;h+=2){
            if(phase<h*.06||phase>h*.06+.37)continue;
            ink.piece(10,.5,h+.5,.5,.60,.06,.09);
            ink.piece(10,.5,h+.5,.5,.09,.06,.60);
            if(mc.getFps()>36&&LabClientConfig.DETAIL.get()>1)
                for(int i=0;i<8;i++){
                    double a=i*Math.PI/4;
                    double r=.30+.44*(phase-h*.06);
                    ink.piece(10,.5+Math.cos(a)*r,h+.5,.5+Math.sin(a)*r,.045,.045,.045);
                }
        }
    }
}
