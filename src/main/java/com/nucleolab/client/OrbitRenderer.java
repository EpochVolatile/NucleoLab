package com.nucleolab.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.nucleolab.LabClientConfig;
import com.nucleolab.orbital.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.phys.AABB;
import static com.nucleolab.client.PlantMeshHelper.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** The rotating carriage is a light projection over the fixed access gallery.
 * Only client geometry moves. Never move occupants with a render tick. */
final class OrbitRenderer implements BlockEntityRenderer<Beacon> {
    private static final int ICE=0x76ecff,AMBER=0xffbc66,WHITE=0xe1fcff,BLUE=0x4783ec;
    OrbitRenderer(BlockEntityRendererProvider.Context ctx){}
    @Override public int getViewDistance(){return LabClientConfig.RANGE.get();}
    @Override public boolean shouldRender(Beacon b, net.minecraft.world.phys.Vec3 camera) {
        return b.getBlockState().is(Orbit.HUB.get())
                ? RenderReach.visible(getRenderBoundingBox(b),camera,getViewDistance())
                : BlockEntityRenderer.super.shouldRender(b,camera);
    }
    @Override public AABB getRenderBoundingBox(Beacon b){
        var cell=new AABB(b.getBlockPos());
        if(b.getBlockState().is(Orbit.HUB.get()))return cell.inflate(FlightPlan.RING+1,0,FlightPlan.RING+1).expandTowards(0,8,0);
        if(b.getBlockState().is(Orbit.DRIVE.get()))return cell.inflate(4,1,4);
        return cell.inflate(1);
    }
    private static void bead(VertexConsumer v,PoseStack.Pose p,double x,double y,double z,double r,int col,int alpha){
        box(v,p,(float)(x-r),(float)(y-r),(float)(z-r),(float)(x+r),(float)(y+r),(float)(z+r),col,alpha);
    }
    @Override public void render(Beacon b,float dt,PoseStack pose,MultiBufferSource buf,int light,int overlay){
        var s=b.getBlockState();
        if(!b.active())return;
        var v=buffer(buf);
        double ticks=LabClientConfig.MOTION.getAsBoolean()?OrbitMotion.time(b.getLevel().getGameTime(),dt):0;
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(180-s.getValue(HORIZONTAL_FACING).toYRot()));
        if(s.is(Orbit.HUB.get()))hub(v,pose,ticks);
        if(s.is(Orbit.DRIVE.get()))plume(v,pose,ticks);
        if(s.is(Orbit.GROWER.get()))crystal(v,pose,ticks,b.signal());
        if(s.is(Orbit.SENSOR.get()))sky(v,pose,ticks);
        if(s.is(Orbit.DOCK.get())){
            for(int i=0;i<5;i++)bead(v,pose.last(),i*.14-.28,1.08,0,.035,ICE,240);
        }
        pose.popPose();
    }
    private static void hub(VertexConsumer v,PoseStack pose,double ticks){
        var p=pose.last();
        globe(v,p,-.26f,1.02f,-.26f,.26f,1.54f,.26f,BLUE,124);
        for(int i=0;i<26;i++){
            double a=i*Math.PI/13+ticks*Math.PI/150;
            bead(v,p,.35*Math.cos(a),1.28+.24*Math.sin(a),.32*Math.sin(a),.017,i==0?AMBER:ICE,206);
        }
        // Four phase marks at two revolutions per minute, 20 m radius.
        int n=LabClientConfig.DETAIL.get()==1?48:96;
        for(int i=0;i<n;i++){
            var a=i*2*Math.PI/n+ticks*Math.PI/300;
            double x=FlightPlan.RING*Math.cos(a),z=FlightPlan.RING*Math.sin(a);
            boolean car=i%(n/4)==0;
            bead(v,p,x,7.14,z,car?.15:.056,car?AMBER:ICE,car?242:161);
            if(car)bead(v,p,x,7.43,z,.096,WHITE,255);
        }
    }
    private static void plume(VertexConsumer v,PoseStack pose,double ticks){
        // Ion-beam false colour. Finite length is for visibility only.
        var p=pose.last();
        box(v,p,-.22f,.28f,-1.74f,.22f,.72f,-.435f,BLUE,70);
        for(int i=0;i<10;i++)for(int j=0;j<4;j++){
            double a=Math.PI*i/5;
            double t=((ticks+i*3+9*j)%36)/36;
            double r=.185+.265*t;
            bead(v,p,r*Math.cos(a),.5+r*Math.sin(a),-.52-3.74*t,.072-.036*t,
                    t<.2?WHITE:t<.6?ICE:BLUE,(int)(215-132*t));
        }
    }
    private static void crystal(VertexConsumer v,PoseStack pose,double ticks,int signal){
        int kind=signal&7;
        float length=Math.min(16,(signal>>3)&31)/16f;
        boolean held=(signal&256)!=0;
        int c=switch(kind){case 0->0x9a76ee;case 1->0x7eddff;case 2->0x7286af;default->0xfbb65c;};
        if(!held)pose.mulPose(Axis.YP.rotation(OrbitMotion.crystal(ticks)));
        var p=pose.last();
        float base=.615f-.308f*length;
        float radius=(kind==2?.141f:.13f)*(.58f+.42f*Math.min(1,4*length));
        // A thin neck stays under the chuck. The exposed boule and its
        // faceted growth face move together, wholly inside the ampoule.
        drum(v,p,-.037f,.709f,-.037f,.037f,.78f,.037f,WHITE,247);
        drum(v,p,-radius*.6f,.673f,-radius*.6f,radius*.6f,.709f,radius*.6f,c,247);
        drum(v,p,-radius,base,-radius,radius,.673f,radius,c,239);
        for(int i=0;i<3;i++){
            float r=radius*(.88f-i*.22f);
            drum(v,p,-r,base-(i+1)*.014f,-r,r,base-i*.014f,r,c,217);
        }
        for(int i=0;i<4;i++){
            box(v,p,-.011f,base+.006f,radius-.002f,.01f,.667f,radius+.003f,i==0?WHITE:ICE,i==0?217:83);
            pose.mulPose(Axis.YP.rotationDegrees(90));
        }
        drum(v,p,-.181f,.19f,-.181f,.181f,.22f,.181f,held?BLUE:AMBER,181);
    }
    private static void sky(VertexConsumer v,PoseStack pose,double ticks){
        var p=pose.last();
        globe(v,p,-.28f,1.12f,-.28f,.28f,1.68f,.28f,BLUE,75);
        double phase=OrbitMotion.sky(ticks);
        for(int i=0;i<28;i++){
            double a=i*2.4+phase,y=(i-13.5)*.019,r=Math.sqrt(.0784-y*y);
            bead(v,p,r*Math.cos(a),1.4+y,r*Math.sin(a),i==7?.042:.012,i==7?AMBER:WHITE,225);
        }
    }
}
