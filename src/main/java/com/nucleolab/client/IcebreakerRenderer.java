package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.*;
import com.nucleolab.ocean.Icebreaker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;

/** A small, open bridge, an arctic sheer line and visible twin generator hatches. */
public final class IcebreakerRenderer extends EntityRenderer<Icebreaker> {
    static final ResourceLocation PAINT=NucleoLab.id("textures/entity/sounder.png");
    private static final int RUBBER=0,NAVY=1,STEEL=2,ALLOY=3,WHITE=4,ORANGE=5,GOLD=6,RED=7,
            LEATHER=8,GLASS=9,SEA=10,BEACON=11,OXIDE=12,BLUE=13,ICE=14,BRONZE=15;
    public IcebreakerRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=1.24f;
    }
    @Override public ResourceLocation getTextureLocation(Icebreaker boat){return PAINT;}
    @Override public void render(Icebreaker boat,float yaw,float dt,PoseStack pose,MultiBufferSource buffers,int light){
        var mc=Minecraft.getInstance();
        double dist=boat.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition());
        boolean detail=dist<26*26, moving=LabClientConfig.MOTION.get() && dist<Math.pow(LabClientConfig.RANGE.get(),2);
        double time=moving?boat.tickCount+dt:0;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        if(moving && boat.isInWater())pose.translate(0,.011*Math.sin(time*.11),0);
        var hull=new Ship(pose,new RoverRenderer.Paint(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(PAINT)),light));
        hull.shell(boat,detail);
        hull.bridge(boat,detail);
        hull.plant(boat,time,detail);
        hull.gear(boat,time,detail);
        pose.popPose();
        super.render(boat,yaw,dt,pose,buffers,light);
    }
    private record Ship(PoseStack stack,RoverRenderer.Paint paint){
        void box(int tone,double x,double y,double z,double w,double h,double d){paint.piece(tone,x,y,z,w,h,d);}
        private static final double[][] STATIONS={
                {-3.27,-2.93,1.58,.20,1.55},{-2.93,-2.46,1.92,.14,1.55},
                {-2.46,-1.80,2.20,.12,1.61},{-1.80,1.24,2.42,.08,1.49},
                {1.24,1.77,2.29,.16,1.54},{1.77,2.19,2.07,.24,1.62},
                {2.19,2.57,1.78,.31,1.68},{2.57,2.87,1.46,.41,1.74},
                {2.87,3.11,1.14,.52,1.81},{3.11,3.31,.83,.63,1.88},{3.31,3.49,.51,.75,1.94}
        };
        void shell(Icebreaker b,boolean detail){
            for(var s:STATIONS){
                double w=s[2],y=s[4],z=(s[1]+s[0])/2,d=s[1]-s[0];
                box(OXIDE,0,(s[3]+.84)/2,z,w-.30,.84-s[3],d);
                box(RED,0,.84,z,w-.12,.25,d);
                box(NAVY,0,(.95+y)/2,z,w,y-.95,d);
                box(z<2.1?WHITE:ORANGE,0,y-.135,z,w+.028,.088,d);
                box(STEEL,0,y-.034,z,w+.046,.073,d);
                if(detail&&z>1.3){
                    box(ORANGE,0,y+.017,z,w*.55,.033,d);
                    for(int dir:new int[]{-1,1})box(GOLD,dir*w*.31,y+.014,z,.061,.03,d);
                }
            }
            // Slanted orange shoe at the bow, twin keels and a protected echo transducer.
            stack.pushPose();stack.translate(0,1.17,3.30);stack.mulPose(Axis.XP.rotationDegrees(19));
            box(ORANGE,0,0,0,.23,1.50,.18);
            box(b.lamp()?BEACON:ICE,0,.53,.10,.17,.15,.065);
            stack.popPose();
            box(STEEL,0,.11,.54,.45,.20,.6);
            box(b.lamp()?SEA:BLUE,0,.022,.54,.33,.08,.47);
            for(int dir:new int[]{-1,1}){
                box(RED,dir*.47,.09,-.52,.14,.15,3.65);
                box(ORANGE,dir*1.22,1.14,-.27,.06,.16,2.63);
                if(detail){
                    for(int i=0;i<3;i++){
                        double z=.71-i*.96;
                        box(RUBBER,dir*1.236,1.09,z,.12,.47,.16);
                        box(ALLOY,dir*1.241,1.15,z,.125,.085,.17);
                    }
                    for(int i=0;i<4;i++)box(ICE,dir*1.20,1.17,-1.22+.18*i,.085,.18,.07);
                    box(BRONZE,dir*.66,1.63,2.20,.13,.13,.15);
                }
            }
            box(ORANGE,0,1.85,2.83,.43,.13,.15);
            box(b.lamp()?BEACON:GLASS,0,1.84,2.923,.35,.1,.05);
        }
        void bridge(Icebreaker b,boolean detail){
            box(WHITE,0,1.69,1.03,1.87,.44,.35);
            box(NAVY,0,1.94,.92,1.84,.10,.44);
            box(ORANGE,0,1.78,1.226,1.72,.15,.045);
            box(GLASS,0,2.095,1.10,1.48,.23,.052);
            box(WHITE,0,2.224,1.10,1.74,.052,.08);
            for(int s:new int[]{-1,1}){
                box(LEATHER,s*.46,1.535,-.15,.66,.17,.69);
                box(NAVY,s*.46,1.71,-.54,.74,.59,.16);
                box(ORANGE,s*.46,1.83,-.63,.57,.12,.06);
                box(WHITE,s*.82,2.09,1.11,.092,.36,.09);
                box(WHITE,s*1.107,1.68,-.055,.11,.40,2.34);
                box(ORANGE,s*1.107,1.919,-.055,.127,.078,2.34);
                box(s>0?RED:BLUE,s*1.13,1.98,.84,.14,.09,.21);
                if(!detail)continue;
                box(b.charge()>0?SEA:GLASS,s*.43,1.96,.808,.51,.14,.095);
                box(NAVY,s*.43,1.97,.744,.37,.03,.04);
                box(WHITE,s*.63,1.97,.738,.045,.06,.045);
                box(BRONZE,s*.83,1.97,.74,.067,.20,.08);
                for(int j=0;j<5;j++)box(STEEL,s*1.158,1.76,-1.02+j*.52,.095,.45,.056);
                for(int i=0;i<3;i++)box(WHITE,s*(.87-i*.14),1.74+i*.07,1.55+i*.36,.06,.36,.06);
                stack.pushPose();
                stack.translate(s*.74,1.99,1.91);
                stack.mulPose(Axis.YP.rotationDegrees(-s*20));
                box(ALLOY,0,0,0,.081,.081,1.03);
                stack.popPose();
            }
            if(detail)for(int j=0;j<8;j++){
                stack.pushPose();stack.translate(.44,1.93,.584);stack.mulPose(Axis.ZP.rotationDegrees(j*45));
                box(RUBBER,0,.156,0,.136,.042,.068);stack.popPose();
            }
        }
        void plant(Icebreaker b,double time,boolean detail){
            box(WHITE,0,1.69,-1.86,1.94,.34,1.27);
            box(ORANGE,0,1.92,-1.77,1.79,.14,1.17);
            box(WHITE,0,2.14,-1.76,1.68,.30,1.09);
            box(NAVY,0,2.33,-1.76,1.79,.10,1.20);
            for(int s:new int[]{-1,1}){
                box(NAVY,s*.859,2.15,-1.69,.075,.21,.74);
                for(int n=0;n<5&&detail;n++)box(ALLOY,s*.905,2.13,-1.99+n*.15,.05,.17,.041);
                double x=s*.443;
                box(STEEL,x,2.407,-1.77,.60,.14,.82);
                box(STEEL,x,2.412,-1.77,.82,.13,.60);
                box(BRONZE,x,2.487,-1.77,.48,.058,.57);
                box(b.output()>0?SEA:b.reserve()>0?GOLD:RUBBER,x,2.519,-1.77,.28,.036,.29);
                box(b.output()>0?SEA:BLUE,x,2.07,-1.199,.45,.11,.06);
                if(detail){
                    box(BRONZE,x,2.01,-1.07,.095,.34,.27);
                    box(STEEL,x,1.69,-.97,.066,.45,.066);
                }
            }
            // Tapered communications mast with a rotating open radar bar.
            box(WHITE,0,2.95,-2.11,.16,1.24,.16);
            box(ORANGE,0,2.98,-2.11,.19,.13,.19);
            box(NAVY,0,3.32,-2.11,.73,.071,.09);
            box(BEACON,0,3.81,-2.11,.107,.13,.107);
            box(STEEL,0,3.63,-2.11,.052,.31,.052);
            stack.pushPose();stack.translate(0,3.49,-2.11);
            if(b.charge()>0)stack.mulPose(Axis.YP.rotationDegrees((float)(time*3.6%360)));
            box(WHITE,0,0,0,1.05,.097,.13);
            box(ORANGE,0,.063,0,.65,.033,.11);
            stack.popPose();
            box(NAVY,0,1.71,-2.75,1.16,.32,.55);
            if(b.equipped()){
                box(GOLD,0,1.91,-2.76,1.09,.16,.47);
                box(b.charge()>0?SEA:RUBBER,0,1.74,-3.044,.81,.105,.086);
            }
        }
        void gear(Icebreaker b,double time,boolean detail){
            for(int s:new int[]{-1,1}){
                box(ALLOY,s*.54,.52,-3.02,.16,.16,.68);
                stack.pushPose();stack.translate(s*.54,.54,-3.31);
                if(b.speed()!=0)stack.mulPose(Axis.ZP.rotationDegrees((float)(s*Math.signum(b.speed())*time*17%360)));
                box(GOLD,0,0,0,.18,.18,.23);
                for(int i=0;i<3;i++){
                    stack.mulPose(Axis.ZP.rotationDegrees(120));
                    box(BRONZE,0,.19,0,.14,.25,.075);
                }
                stack.popPose();
                if(!detail)continue;
                box(BRONZE,s*.55,1.76,-3.08,.082,.42,.088);
                box(WHITE,s*.55,1.99,-3.08,.126,.078,.128);
                box(ORANGE,s*.86,1.66,-2.54,.18,.26,.32);
                box(b.lamp()?BEACON:GLASS,s*.73,.68,2.37,.19,.18,.19);
            }
        }
    }
}
