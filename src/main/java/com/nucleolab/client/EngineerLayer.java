package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.nucleolab.engineering.*;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.npc.Villager;

/** Helmet follows the head joint. The meter clips to the jacket, not the arms. */
@EventBusSubscriber(modid="nucleolab",value=net.neoforged.api.distmarker.Dist.CLIENT)
final class EngineerLayer extends RenderLayer<Villager,VillagerModel<Villager>> {
    EngineerLayer(VillagerRenderer renderer){super(renderer);}
    private static void boots(RoverRenderer.Paint paint,int side){
        double x=side*2.07;
        paint.piece(1,x,11.7,-2.28,4,3.92,7.4);
        paint.piece(2,x,12.3,-5.76,4.1,2.5,1.6);
        paint.piece(1,x,15.22,-4.8,3.93,5.5,3.7);
        paint.piece(9,x,16.39,-4.8,4,.76,3.79);
        paint.piece(0,x,18.78,-5.4,4,2.48,5.6);
    }
    private static boolean seated(Villager v){
        return v.getVehicle() instanceof com.nucleolab.expedition.Rover
                || v.getVehicle() instanceof com.nucleolab.ocean.Icebreaker;
    }
    // Vanilla villagers have straight legs even when riding. Only shorten the
    // coat on an occupied expedition seat and restore the shared model afterwards.
    private record Seat(Villager v,ModelPart left,ModelPart right,ModelPart coat,
                        boolean showLeft,boolean showRight,float length) {
        void restore(){left.visible=showLeft;right.visible=showRight;coat.yScale=length;}
    }
    private static Seat pose;
    private record Controls(Villager operator,ModelPart arms,boolean visible){}
    private static Controls controls;
    private static void restoreArms(){
        if(controls!=null){controls.arms.visible=controls.visible;controls=null;}
    }
    private static boolean atConsole(Villager v){
        if(!v.isNoAi()||v.isPassenger())return false;
        var p=v.blockPosition().relative(v.getDirection());
        return v.level().isLoaded(p)&&v.level().getBlockState(p).is(Engineering.CANNON.get());
    }
    private static void operate(RoverRenderer.Paint paint,PoseStack stack,float age){
        // The right glove feathers the trigger on the two-hand firing pendant.
        // Hold the instrument below the chest meter, clear of the rotating head.
        for(int side:new int[]{-1,1}){
            stack.pushPose();
            stack.translate(side*5.38,2.13,0);
            stack.mulPose(com.mojang.math.Axis.XP.rotation(-.38f));
            paint.piece(3,0,1.7,0,3.34,6.57,3.9);
            paint.piece(6,0,3.28,0,3.47,1.14,4.02);
            paint.piece(9,0,3.61,0,3.52,.42,4.04);
            stack.popPose();
            double press=side>0?.26*Math.sin(age*.79):0;
            stack.pushPose();
            stack.translate(side*5.25,6.4,-1.6);
            stack.mulPose(com.mojang.math.Axis.XP.rotation(-.1f+(float)press*.05f));
            paint.piece(3,0,0,-1.91,3.38,3.58,6.02);
            paint.piece(1,0,0,-4.49,3.43,3.32,1.26);
            paint.piece(0,-side*.27,press,-6.12,3.13,2.94,2.85);
            paint.piece(10,-side*1.44,-.66+press,-6.08,1.49,1.31,2.19);
            paint.piece(6,0,.27,-7.34,1.64,4.02,1.39);
            stack.popPose();
        }
        stack.pushPose();
        stack.translate(0,5.53,-8.74);
        stack.mulPose(com.mojang.math.Axis.XP.rotation(.6f));
        paint.piece(0,0,0,0,8.69,3.82,1.14);
        paint.piece(6,0,0,-.56,8.84,3.02,.32);
        paint.piece(1,-.91,0,-.77,5.13,2.30,.17);
        paint.piece(5,-1.73,0,-.89,2.81,.81,.2);
        paint.piece(9,2.73,0,-.87,1.22,1.25,.34);
        stack.popPose();
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    static void board(RenderLivingEvent.Pre<?,?> e){
        if(!(e.getEntity() instanceof Villager v) || !(e.getRenderer() instanceof VillagerRenderer renderer))return;
        if(pose!=null){pose.restore();pose=null;}
        restoreArms();
        if(!Crew.engineer(v)||v.isBaby())return;
        var root=renderer.getModel().root();
        if(atConsole(v)&&root.hasChild("arms")){
            var arms=root.getChild("arms");
            controls=new Controls(v,arms,arms.visible);
            arms.visible=false;
        }
        if(!seated(v))return;
        if(!root.hasChild("left_leg") || !root.hasChild("right_leg") || !root.hasChild("body")
                || !root.getChild("body").hasChild("jacket"))return;
        var jacket=root.getChild("body").getChild("jacket");
        var left=root.getChild("left_leg");
        var right=root.getChild("right_leg");
        pose=new Seat(v,left,right,jacket,left.visible,right.visible,jacket.yScale);
        jacket.yScale*=.61f;left.visible=false;right.visible=false;
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    static void leave(RenderLivingEvent.Post<?,?> e){
        if(pose!=null && e.getEntity()==pose.v){pose.restore();pose=null;}
        if(controls!=null&&e.getEntity()==controls.operator)restoreArms();
    }

    @Override public void render(PoseStack stack, MultiBufferSource buffers,int light,Villager v,
            float gait,float speed,float partial,float age,float yaw,float nod){
        if(!Crew.engineer(v)||v.isInvisible()||v.isBaby())return;
        var paint=WorksRenderer.paint(stack,buffers,light);
        int marker=v.getData(Engineering.BADGE.get());
        int grade=Math.max(1,marker&3),stage=marker>>2;
        stack.pushPose();
        getParentModel().getHead().translateAndRotate(stack);
        stack.scale(1/16f,1/16f,1/16f);
        paint.piece(0,0,-7.3,0,9.24,.72,9.26);
        paint.piece(10,0,-8,-.99,10,.82,12);
        paint.piece(9,0,-9.4,0,9.6,2.6,9.6);
        paint.piece(10,0,-10.9,0,7.8,1,8.1);
        paint.piece(9,0,-11.62,0,1.94,.68,7.55);
        paint.piece(3,0,-9.2,-4.93,3.6,1.95,.4);
        for(int i=0;i<grade;i++)paint.piece(8,(i-(grade-1)*.5)*1.04,-9.2,-5.21,.61,1.15,.23);
        for(int side:new int[]{-1,1}){
            paint.piece(0,side*4.9,-7,.2,1,3.8,1.42);
            paint.piece(3,side*5.04,-5.17,.2,1.65,2.5,2.74);
            paint.piece(6,side*5.91,-5.17,.2,.3,1.3,1.88);
        }
        stack.popPose();
        stack.pushPose();
        stack.scale(1/16f,1/16f,1/16f);
        for(int side:new int[]{1,-1}){
            paint.piece(10,side*2.88,1.97,-3.62,1.37,4.95,.34);
            paint.piece(8,side*2.88,2.68,-3.85,1.39,.76,.19);
            paint.piece(10,side*2.88,5.5,3.64,1.32,11,.34);
            paint.piece(8,side*2.88,4.75,3.87,1.33,.91,.19);
        }
        paint.piece(0,-1.7,2.11,-4.08,2.68,3.52,1.12);
        paint.piece(6,-1.7,.55,-4.68,1.45,.71,.22);
        paint.piece(5,-1.7,1.87,-4.67,2,1.1,.21);
        paint.piece(12,-2.13,3.03,-4.67,.62,.62,.21);
        if(seated(v)){
            for(int side:new int[]{-1,1}){
                // Bent trouser legs, reflective cuffs and boots in the foot well.
                boots(paint,side);
            }
        }
        if(controls!=null&&controls.operator==v)operate(paint,stack,age);
        if(stage>0){
            float y=-16.9f+(float)Math.sin(age*.15f)*.6f;
            paint.piece(0,0,y,0,6.48,6.48,.98);
            paint.piece(8,0,y,0,5.96,5.96,1.03);
            paint.piece(stage>1?12:10,0,y,0,1.6,4.4,1.12);
            paint.piece(stage>1?12:10,0,y,0,4.4,1.6,1.16);
        }
        stack.popPose();
    }
}
