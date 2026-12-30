package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.LabClientConfig;
import com.nucleolab.NucleoLab;
import com.nucleolab.engineering.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Twin trunnions carry an induction ram. Interpolate only the two angular
 * coordinates. The beam originates at the current muzzle and ends at the paid cell. */
final class WorksRenderer implements BlockEntityRenderer<Works> {
    private static final ResourceLocation PALETTE=NucleoLab.id("textures/entity/works.png");
    WorksRenderer(BlockEntityRendererProvider.Context context){}
    static RoverRenderer.Paint paint(PoseStack pose,MultiBufferSource source,int light){
        return new RoverRenderer.Paint(pose,source.getBuffer(RenderType.entityCutoutNoCull(PALETTE)),light);
    }
    @Override public AABB getRenderBoundingBox(Works w) {
        var b=new AABB(w.getBlockPos()).expandTowards(0,.8,0);
        return w.lastShot()==null?b:b.minmax(new AABB(w.lastShot()));
    }
    private static Vec3 aim(Works gun,BlockPos target){
        return Trunnion.direction(gun.getBlockPos(),gun.getBlockState(),target);
    }
    private static float yaw(Vec3 d){return (float)Math.atan2(d.x,d.z);}
    private static float pitch(Vec3 d){return (float)-Math.atan2(d.y,d.horizontalDistance());}
    @Override public void render(Works w,float sub,PoseStack stack,MultiBufferSource buffers,int light,int overlay){
        if(w.design()!=WorksBlock.Design.CANNON||w.getLevel()==null
                ||!w.getLevel().getBlockState(w.getBlockPos().above()).is(NucleoLab.STATION_TOP.get()))return;
        float age=(w.getLevel().getGameTime()-w.flash())+sub;
        var prev=aim(w,w.previous());
        var dir=aim(w,w.lastShot());
        float u=Mth.clamp(age*.41f,0,1);
        u=u*u*(3-2*u);
        float yaw=Mth.rotLerp(u,yaw(prev)*Mth.RAD_TO_DEG,yaw(dir)*Mth.RAD_TO_DEG)*Mth.DEG_TO_RAD;
        float tilt=Trunnion.tilt(Mth.lerp(u,pitch(prev),pitch(dir)));
        float kick=age>=0&&age<3?.039f*(float)Math.sin(Math.PI*age/3):0;
        boolean pulse=age>=0&&age<=4&&w.lastShot()!=null&&LabClientConfig.PARTICLES.getAsBoolean();
        var arm=paint(stack,buffers,light);
        stack.pushPose();
        stack.translate(.5,Trunnion.HEIGHT,.5);
        stack.mulPose(Axis.YP.rotation(yaw));
        arm.piece(0,0,-.219,0,.56,.082,.48);
        arm.piece(1,0,-.183,0,.61,.05,.375);
        for(int k=0;k<8;k++){
            stack.pushPose();
            stack.mulPose(Axis.YP.rotationDegrees(45*k));
            arm.piece(k%2==0?9:3,0,-.225,.302,.235,.055,.048);
            stack.popPose();
        }
        for(int k:new int[]{1,-1}){
            arm.piece(3,.202*k,-.069,0,.103,.297,.325);
            arm.piece(1,.244*k,-.14,-.059,.077,.098,.205);
            arm.piece(6,.21*k,-.073,-.183,.075,.162,.055);
            arm.piece(6,.268*k,0,0,.089,.232,.226);
            arm.piece(6,.268*k,0,0,.082,.274,.136);
            arm.piece(6,.268*k,0,0,.082,.136,.274);
            arm.piece(1,.327*k,0,0,.044,.159,.157);
            arm.piece(9,.36*k,0,0,.027,.081,.086);
            arm.piece(10,.203*k,-.05,-.131,.1,.082,.049);
        }
        stack.mulPose(Axis.XP.rotation(tilt));
        arm.piece(6,0,0,0,.412,.086,.09);
        arm.piece(0,0,0,-.163,.29,.24,.323);
        arm.piece(0,0,0,-.163,.21,.282,.298);
        for(int k:new int[]{-1,1}){
            arm.piece(9,.16*k,.074,-.245,.049,.059,.168);
            arm.piece(1,.164*k,-.035,-.237,.047,.063,.202);
        }
        arm.piece(3,0,0,-.252,.283,.212,.167);
        arm.piece(1,0,0,-.348,.172,.15,.057);
        arm.piece(5,0,0,-.381,.128,.07,.02);
        arm.piece(6,0,.159,-.134,.104,.063,.252);
        arm.piece(9,0,.201,-.134,.056,.027,.151);
        arm.piece(2,0,0,.057,.286,.25,.21);
        arm.piece(0,0,0,.224,.156,.152,.18);
        stack.translate(0,0,-kick);
        for(int i=0;i<3;i++){
            arm.piece(i==1?11:9,0,0,.193+i*.056,.254,.185,.033);
            arm.piece(i==1?11:9,0,0,.193+i*.056,.183,.256,.033);
        }
        arm.piece(1,0,0,.368,.19,.19,.12);
        for(int k=0;k<8;k++){
            stack.pushPose();
            stack.mulPose(Axis.ZP.rotationDegrees(k*45));
            arm.piece(6,0,.119,.383,.11,.077,.085);
            arm.piece(0,0,.111,.435,.095,.052,.04);
            arm.piece(pulse?11:3,0,.113,.459,.055,.018,.009);
            stack.popPose();
        }
        arm.piece(4,0,0,.423,.159,.16,.042);
        arm.piece(pulse?5:4,0,0,.455,.116,.114,.025);
        stack.popPose();
        if(!pulse)return;
        var start=new Vec3(0,0,.46-kick).xRot(-tilt).yRot(yaw);
        var ray=dir.subtract(start);
        float length=(float)ray.length();
        if(length<.04f)return;
        stack.pushPose();
        stack.translate(.5+start.x,Trunnion.HEIGHT+start.y,.5+start.z);
        stack.mulPose(Axis.YP.rotation(yaw(ray)));
        stack.mulPose(Axis.XP.rotation(pitch(ray)));
        var out=PlantMeshHelper.buffer(buffers);
        int alpha=(int)(230*(1-age/6));
        PlantMeshHelper.box(out,stack.last(),-.023f,-.023f,0,.023f,.023f,length,0x81fbff,alpha);
        PlantMeshHelper.box(out,stack.last(),-.058f,-.058f,0,.058f,.058f,length,0x1eb5df,alpha/3);
        float t=Mth.clamp(age/3,0,1)*length;
        for(int i=1;i<=3;i++){
            float z=t-i*.28f;
            if(z>0)PlantMeshHelper.box(out,stack.last(),-.043f,-.043f,Math.max(0,z-.077f),.043f,.043f,z,0xffdd81,180);
        }
        PlantMeshHelper.box(out,stack.last(),-.073f,-.073f,Math.max(0,t-.25f),.073f,.073f,t+.08f,0xffcb49,240);
        for(int i=0;i<4;i++){
            stack.mulPose(Axis.ZP.rotationDegrees(90));
            PlantMeshHelper.box(out,stack.last(),.13f,-.024f,length-.06f,.31f,.024f,length+.06f,0xffdb70,alpha);
        }
        stack.popPose();
    }
}
