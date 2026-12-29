package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.nucleolab.LabClientConfig;
import com.nucleolab.fuel.GasCentrifugeBlockEntity;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.oncology.Station;
import com.nucleolab.physics.feedback.Drive;
import com.nucleolab.power.SteamTurbineBlock;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

import static com.nucleolab.client.PlantMeshHelper.*;

/** One integrator per loaded shaft, never per pass, position or dimension ID. */
final class ShaftArt {
    private static final WeakHashMap<BlockEntity,Drive> SHAFTS=new WeakHashMap<>();

    static boolean nearby(BlockEntity be) {
        return be.getLevel()!=null && !be.isRemoved() && be.getBlockPos().closerToCenterThan(
                Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(),LabClientConfig.RANGE.get());
    }

    static float angle(BlockEntity be,float partial,Drive.Shaft shaft,double drive) {
        if (!LabClientConfig.MOTION.get()) return 0;
        var pos=be.getBlockPos();
        float datum=shaft==Drive.Shaft.FAN || shaft==Drive.Shaft.DRUM
                ? Math.floorMod(137*pos.getX()+73*pos.getZ()+pos.getY(),360):0;
        return datum + (float)SHAFTS.computeIfAbsent(be,k->new Drive(shaft)).sample(be.getLevel().getGameTime()+(double)partial,drive);
    }

    /** Forward-facing impeller on the Z axis. Blades have a brass leading edge and a
     * single copper index stripe so speed and sense remain legible in slow motion. */
    static void impeller(VertexConsumer out,PoseStack p,float phase,float radius,int count,float depth) {
        p.pushPose();
        p.mulPose(Axis.ZP.rotationDegrees(phase));
        p.scale(radius,radius,depth);
        for(int i=0;i<count;i++){
            p.pushPose();
            p.mulPose(Axis.ZP.rotationDegrees(i*360f/count));
            p.mulPose(Axis.YP.rotationDegrees(16));
            var m=p.last();
            box(out,m,-.18f,.12f,-.052f,.13f,.68f,.052f,0x53788a,255);
            box(out,m,-.09f,.58f,-.066f,.25f,.94f,.064f,0x98bdc7,255);
            box(out,m,.1f,.28f,-.069f,.17f,.88f,.066f,i==0?0xff9952:0xffdb8e,255);
            p.popPose();
        }
        box(out,p.last(),-.2f,-.2f,-.13f,.2f,.2f,.13f,0xc3814b,255);
        p.popPose();
    }

    static void exhaust(Station.Unit be,float partial,PoseStack p,MultiBufferSource buffers,int light,int overlay){
        if(!be.getBlockState().is(Clinic.FAN.get())||!nearby(be))return;
        Direction face=be.getBlockState().getValue(Station.FACE);
        p.pushPose();
        p.translate(.5,.5,.5);
        if(face.getAxis().isVertical())p.mulPose(Axis.XP.rotationDegrees(face==Direction.UP?90:-90));
        else p.mulPose(Axis.YP.rotationDegrees(180-face.toYRot()));
        p.translate(0,0,2.5/16);
        impeller(buffer(buffers),p,angle(be,partial,Drive.Shaft.FAN,be.spinning()?1:0),.398f,5,.16f);
        p.popPose();
    }

    static void small(SteamTurbineBlock.Entity be,float partial,PoseStack p,MultiBufferSource buffers,int light,int overlay){
        if(!nearby(be))return;
        float phase=angle(be,partial,Drive.Shaft.TURBINE,225*be.electricalLoad());
        var out=buffer(buffers);
        p.pushPose();
        p.translate(.5,.5,.07);
        impeller(out,p,phase,.185f,6,.22f);
        p.translate(0,0,.864);
        impeller(out,p,phase,.364f,8,.31f);
        p.popPose();
    }

    /** A segmented steel witness band and index stud on the exposed driving head. */
    static void collar(VertexConsumer out,PoseStack p,float phase,float radius,float height) {
        p.pushPose();
        p.mulPose(Axis.YP.rotationDegrees(phase));
        p.scale(radius,height,radius);
        drum(out,p.last(),-.94f,0,-.94f,.94f,.97f,.94f,0x233849,255);
        for (int i=0;i<8;i++) {
            p.mulPose(Axis.YP.rotationDegrees(45));
            box(out,p.last(),-.33f,.03f,.83f,.33f,1,.98f,i==0?0xbd632e:i%2==0?0x416373:0x364b58,255);
        }
        box(out,p.last(),-.15f,.97f,.06f,.15f,1.13f,.86f,0xffbd65,255);
        p.popPose();
    }

    static final class Drum implements BlockEntityRenderer<GasCentrifugeBlockEntity> {
        @Override public AABB getRenderBoundingBox(GasCentrifugeBlockEntity be){
            return new AABB(be.getBlockPos()).expandTowards(0,1.32,0);
        }
        @Override public void render(GasCentrifugeBlockEntity be,float partial,PoseStack p,MultiBufferSource buffers,int light,int overlay){
            if(!nearby(be))return;
            float phase=angle(be,partial,Drive.Shaft.DRUM,be.driven()?1:0);
            var out=buffer(buffers);
            p.pushPose();
            InstrumentDisplay.align(p,be);
            p.translate(-1.0/16,0,0);
            p.translate(0,.876,0);
            collar(out,p,phase,.183f,.108f);
            p.mulPose(Axis.YP.rotationDegrees(phase));
            for(int i=0;i<4;i++){
                p.mulPose(Axis.YP.rotationDegrees(90));
                box(out,p.last(),-.026f,-.45f,.244f,.026f,-.08f,.262f,i==0?0xe89344:0x427183,255);
            }
            p.popPose();
        }
    }
}
