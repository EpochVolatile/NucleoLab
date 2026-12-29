package com.nucleolab.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.nucleolab.NucleoLab;
import com.nucleolab.expedition.Rover;
import com.nucleolab.expedition.Polar.Gear;
import com.nucleolab.physics.expedition.Traverse;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** All local coordinates are metres. A four by four array of hand-coloured 4 px material swatches. */
public final class RoverRenderer extends EntityRenderer<Rover> {
    private static final ResourceLocation SKIN=NucleoLab.id("textures/entity/survey_rover.png");
    private static final int TYRE=0, MESH=1, STEEL=2, RIM=3, IVORY=4, ORANGE=5, GOLD=6,
            RED=7, CLOTH=8, PANEL=9, SCREEN=10, LAMP=11, BELT=12, TEAL=13, FIN=14, COPPER=15;

    public RoverRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius=1.04f;
    }
    @Override public ResourceLocation getTextureLocation(Rover rover) { return SKIN; }

    @Override public void render(Rover car,float yaw,float dt,PoseStack pose,MultiBufferSource buffers,int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        var frame=new Paint(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN)),light);
        frame.hull(car.equipped(),car.charge()>0);
        for (int i:new int[]{-1,1}) {
            frame.seat(i);
            frame.wheel(i,-1,car,dt);
            frame.wheel(i,1,car,dt);
        }
        frame.antenna();
        frame.generator(car.module());
        frame.hardware(car,dt);
        pose.popPose();
        super.render(car,yaw,dt,pose,buffers,light);
    }

    private static final class Paint {
        private final PoseStack stack;
        private final VertexConsumer out;
        private final int worldLight;
        private int light;
        private float u0,v0,u1,v1;

        Paint(PoseStack pose,VertexConsumer buffer,int packed) { stack=pose;out=buffer;worldLight=packed; }
        private void point(float x,float y,float z,float u,float v,float a,float b,float c) {
            var pose=stack.last();
            out.addVertex(pose,x,y,z).setColor(255,255,255,255).setUv(u,v)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,a,b,c);
        }

        // Center and spans, with opposite faces wound outwards.
        private void piece(int shade,double x,double y,double z,double w,double h,double d) {
            u0=((shade&3)*4+.12f)/16;
            v0=((shade>>2)*4+.12f)/16;
            u1=u0+3.76f/16;
            v1=v0+3.76f/16;
            light=shade==SCREEN || shade==LAMP ? LightTexture.FULL_BRIGHT : worldLight;
            float a=(float)(x-w/2),b=(float)(y-h/2),c=(float)(z-d/2);
            float r=(float)(x+w/2),s=(float)(y+h/2),t=(float)(z+d/2);
            point(a,b,t,u0,v1,0,0,1);point(r,b,t,u1,v1,0,0,1);
            point(r,s,t,u1,v0,0,0,1);point(a,s,t,u0,v0,0,0,1);
            point(r,b,c,u0,v1,0,0,-1);point(a,b,c,u1,v1,0,0,-1);
            point(a,s,c,u1,v0,0,0,-1);point(r,s,c,u0,v0,0,0,-1);
            point(a,b,c,u0,v1,-1,0,0);point(a,b,t,u1,v1,-1,0,0);
            point(a,s,t,u1,v0,-1,0,0);point(a,s,c,u0,v0,-1,0,0);
            point(r,b,t,u0,v1,1,0,0);point(r,b,c,u1,v1,1,0,0);
            point(r,s,c,u1,v0,1,0,0);point(r,s,t,u0,v0,1,0,0);
            point(a,s,t,u0,v1,0,1,0);point(r,s,t,u1,v1,0,1,0);
            point(r,s,c,u1,v0,0,1,0);point(a,s,c,u0,v0,0,1,0);
            point(a,b,c,u0,v1,0,-1,0);point(r,b,c,u1,v1,0,-1,0);
            point(r,b,t,u1,v0,0,-1,0);point(a,b,t,u0,v0,0,-1,0);
        }
        private void hull(boolean drawer,boolean charged) {
            for (int side:new int[]{-1,1}) {
                piece(STEEL,side*.53,.404,0,.092,.088,3.10);
                piece(IVORY,side*.646,.50,0,.06,.13,1.48);
                piece(ORANGE,side*.681,.50,.08,.019,.084,.81);
                piece(GOLD,side*.697,.50,.49,.024,.085,.09);
                piece(STEEL,side*.47,.485,.91,.24,.08,.47);
                piece(PANEL,side*.49,.60,1.224,.25,.26,.46);
                piece(IVORY,side*.49,.737,1.225,.27,.044,.47);
                piece(charged?LAMP:MESH,side*.49,.63,1.47,.172,.108,.04);
                piece(RED,side*.51,.52,-1.527,.177,.105,.046);
                piece(TEAL,side*.515,.534,-1.266,.23,.145,.4);
                piece(RIM,side*.515,.623,-1.266,.24,.04,.42);
                piece(COPPER,side*.515,.661,-1.266,.045,.038,.154);
                piece(STEEL,side*.688,.42,.11,.10,.04,.64);
            }
            piece(RIM,0,.468,0,1.28,.071,1.76);
            for (int i=0;i<7;i++) piece(MESH,0,.508,.145+i*.09,1.14,.012,.046);
            piece(IVORY,0,.481,1.5,1.29,.116,.1);
            piece(RIM,0,.472,-1.50,1.25,.115,.10);
            piece(ORANGE,0,.5,1.557,.56,.065,.022);
            piece(STEEL,0,.492,1.17,.74,.1,.52);
            piece(PANEL,0,.56,1.2,.69,.09,.48);
            for (int i:new int[]{-1,1}) piece(RIM,.282*i,.664,1.205,.05,.19,.467);
            if (drawer) {
                piece(MESH,0,.671,1.20,.442,.161,.420);
                piece(IVORY,0,.674,1.421,.4826,.161,.024);
                piece(charged?SCREEN:RED,.092,.677,1.437,.086,.04,.012);
                piece(RED,-.078,.675,1.437,.043,.044,.012);
                for (int i:new int[]{-1,1}) piece(STEEL,i*.18,.679,1.452,.024,.11,.034);
            }
            piece(PANEL,0,.63,.05,.123,.26,.56);
            piece(RIM,0,.781,.03,.125,.051,.44);
            piece(STEEL,0,.88,.16,.045,.162,.043);
            piece(ORANGE,0,.975,.16,.145,.06,.06);
            piece(STEEL,0,.706,.489,.084,.385,.08);
            piece(IVORY,0,.935,.489,.362,.235,.092);
            piece(PANEL,0,.94,.434,.32,.178,.023);
            for (int i=0;i<4;i++) piece(charged?SCREEN:TEAL,.093-.064*i,.927,.416,.04,.025+.019*i,.018);
            piece(GOLD,.149,.858,.42,.031,.023,.03);
        }
        private void seat(int side) {
            double x=side*.37;
            piece(STEEL,x,.572,-.113,.46,.144,.385);
            piece(ORANGE,x,.647,-.113,.59,.047,.47);
            piece(CLOTH,x,.716,-.092,.55,.108,.483);
            piece(PANEL,x,.922,-.355,.573,.432,.086);
            piece(CLOTH,x,.944,-.318,.50,.358,.086);
            piece(TEAL,x,1.087,-.271,.50,.035,.012);
            for (int arm:new int[]{-1,1}) {
                piece(RIM,x+arm*.263,.93,-.378,.029,.411,.057);
                piece(BELT,x+arm*.133,.949,-.267,.045,.343,.018);
            }
            piece(IVORY,x,1.139,-.378,.555,.028,.057);
            piece(RED,x-side*.199,.77,-.037,.056,.068,.052);
        }
        private void wheel(int side,int axle,Rover car,float dt) {
            double x=side*Traverse.TRACK*.5, z=axle*Traverse.WHEELBASE*.5;
            double radius=Traverse.WHEEL/2;
            piece(STEEL,.72*side,.45,z,.42,.087,.08);
            piece(COPPER,.713*side,.595,z-.085,.085,.295,.075);
            piece(IVORY,.713*side,.695,z-.085,.09,.078,.085);
            stack.pushPose();
            stack.translate(x,radius,z);
            stack.mulPose(Axis.YP.rotationDegrees(Traverse.wheelYaw(car.steering(),axle)));
            // The bright segmented mudguard follows the knuckle, not the tread.
            for (int i=-2;i<=2;i++) {
                stack.pushPose();
                stack.mulPose(Axis.XP.rotationDegrees(i*22.5f));
                piece(i%2==0?ORANGE:GOLD,0,.45,0,.232,.052,.183);
                stack.popPose();
            }
            stack.mulPose(Axis.XP.rotationDegrees(car.wheelRotation(dt)));
            for (int i=0;i<16;i++) {
                stack.mulPose(Axis.XP.rotationDegrees(22.5f));
                piece(TYRE,0,.325,0,Traverse.WIDTH,.125,.150);
                piece(i%4==0?STEEL:MESH,(i%2==0?.026:-.026),.395,0,.168,.028,.09);
                piece(RIM,0,.247,0,.168,.06,.113);
                if (i%2==0) piece(STEEL,0,.161,0,.058,.147,.033);
            }
            piece(PANEL,0,0,0,.223,.204,.204);
            piece(GOLD,.116*side,0,0,.027,.141,.141);
            piece(STEEL,.139*side,0,0,.027,.064,.064);
            stack.popPose();
        }
        private void antenna() {
            double z=Traverse.MAST;
            piece(RIM,-.57,.682,z,.139,.095,.139);
            piece(MESH,-.57,1.100,z,.066,.846,.069);
            piece(ORANGE,-.57,1.337,z,.107,.058,.11);
            stack.pushPose();
            stack.translate(-.57,1.656,z-.025);
            stack.mulPose(Axis.XP.rotationDegrees(-19));
            piece(COPPER,0,0,-.074,.13,.13,.098);
            piece(IVORY,0,0,-.025,.19,.19,.048);
            for (int k=0;k<12;k++) {
                stack.mulPose(Axis.ZP.rotationDegrees(30));
                piece(IVORY,0,.137,.001,.090,.12,.037);
                piece(RIM,0,.203,.029,.114,.040,.038);
                piece(IVORY,0,.231,.054,.124,.023,.036);
                if (k%3==0) piece(PANEL,0,.103,.031,.016,.196,.016);
            }
            piece(STEEL,0,0,.078,.028,.028,.159);
            piece(GOLD,0,0,.167,.064,.064,.047);
            stack.popPose();
        }
        private void hardware(Rover car,float dt){
            if(car.has(Gear.ARM)){
                // Two clevises, a linear slide and the rotating fluted sample barrel.
                piece(PANEL,0,.627,1.501,.346,.18,.234);
                for(int s:new int[]{-1,1}){
                    piece(ORANGE,s*.168,.825,1.547,.074,.404,.103);
                    piece(STEEL,s*.167,.966,1.68,.041,.063,.237);
                    piece(GOLD,s*.168,.694,1.61,.067,.067,.032);
                }
                piece(TEAL,0,.975,1.672,.252,.142,.215);
                piece(MESH,0,.771,1.68,.133,.272,.135);
                stack.pushPose();
                stack.translate(0,car.drilling()?.39:.65,1.68);
                if(car.drilling())stack.mulPose(Axis.YP.rotationDegrees((car.tickCount+dt)*29));
                piece(STEEL,0,-.075,0,.11,.47,.11);
                for(int n=0;n<9;n++){
                    stack.mulPose(Axis.YP.rotationDegrees(35));
                    piece(n%2==0?GOLD:IVORY,0,.068-.045*n,0,.196,.041,.062);
                }
                piece(PANEL,0,-.323,0,.087,.064,.087);
                stack.popPose();
            }
            if(car.has(Gear.SHELL)){
                for(int s:new int[]{-1,1}){
                    piece(MESH,.678*s,.939,0,.096,.499,1.25);
                    for(int n=0;n<5;n++){
                        double z=.49-.244*n;
                        piece(n==0?TEAL:IVORY,.74*s,.949,z,.063,.369,.222);
                        piece(n==0?GOLD:STEEL,.773*s,.857,z,.012,.023,.202);
                    }
                    piece(ORANGE,.698*s,1.181,0,.118,.055,1.263);
                    piece(STEEL,.673*s,1.252,-.052,.094,.067,1.12);
                }
            }
            if(car.has(Gear.DISH)){
                piece(ORANGE,.615,.775,-1.128,.154,.192,.14);
                piece(RIM,.615,1.16,-1.128,.072,.719,.082);
                stack.pushPose();
                stack.translate(.611,1.579,-1.203);
                stack.mulPose(Axis.XP.rotationDegrees(-24));
                piece(PANEL,0,0,-.055,.176,.176,.154);
                piece(IVORY,0,0,.027,.228,.218,.037);
                for(int i=0;i<16;i++){
                    stack.mulPose(Axis.ZP.rotationDegrees(22.5f));
                    piece(RIM,0,.15,.027,.084,.141,.043);
                    piece(IVORY,0,.256,.061,.11,.097,.038);
                    piece(TEAL,0,.331,.10,.137,.062,.036);
                    if(i%4==0)piece(GOLD,0,.163,.11,.02,.316,.018);
                }
                piece(MESH,0,0,.114,.034,.034,.242);
                piece(SCREEN,0,0,.245,.073,.071,.064);
                stack.popPose();
            }
            if(car.has(Gear.JET)){
                for(int s:new int[]{-1,1}){
                    stack.pushPose();
                    stack.translate(s*.40,.60,-1.641);
                    piece(COPPER,0,0,.06,.276,.247,.15);
                    piece(PANEL,0,0,-.015,.288,.273,.118);
                    for(int i=0;i<12;i++){
                        stack.mulPose(Axis.ZP.rotationDegrees(30));
                        piece(STEEL,0,.167,0,.098,.06,.222);
                        piece(car.status()==Rover.Status.GLIDE?SCREEN:TEAL,0,.115,-.09,.057,.042,.092);
                    }
                    piece(car.status()==Rover.Status.GLIDE?LAMP:MESH,0,0,-.11,.113,.11,.091);
                    stack.popPose();
                }
            }
        }
        private void generator(int type) {
            piece(STEEL,0,.489,-1.16,.78,.105,.687);
            piece(MESH,0,.559,-1.16,.54,.035,.65);
            for (int i:new int[]{-1,1}) piece(COPPER,i*.352,.596,-1.16,.051,.134,.552);
            if (type==0) return;
            if (type<=3) {
                piece(IVORY,0,.65,-1.16,.58,.15,.58);
                piece(TEAL,0,.751,-1.16,.507,.055,.48);
                piece(PANEL,0,.665,-1.466,.34,.081,.032);
                piece(SCREEN,0,.662,-1.489,.125,.042,.028);
                return;
            }
            stack.pushPose();
            stack.translate(0,.867,-1.16);
            piece(MESH,0,0,0,.276,.276,.60);
            for (int i=0;i<8;i++) {
                stack.mulPose(Axis.ZP.rotationDegrees(45));
                piece(i%2==0 ? FIN : STEEL,0,.23,0,.034,.18,.568);
                piece(RIM,0,.309,0,.036,.022,.578);
                piece(COPPER,0,.134,0,.105,.044,.596);
            }
            for (int side:new int[]{-1,1}) {
                piece(PANEL,0,0,side*.306,.295,.295,.042);
                piece(GOLD,0,0,side*.324,.16,.16,.012);
            }
            stack.popPose();
        }
    }
}
