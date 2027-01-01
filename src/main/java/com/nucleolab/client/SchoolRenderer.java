package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.climate.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid="nucleolab",value=Dist.CLIENT)
public final class SchoolRenderer implements BlockEntityRenderer<ClimateUnit> {
    public SchoolRenderer(BlockEntityRendererProvider.Context context){}
    @SubscribeEvent public static void tint(ViewportEvent.ComputeFogColor e){
        var player=Minecraft.getInstance().player;
        if(player==null || e.getCamera().getFluidInCamera()!=net.minecraft.world.level.material.FogType.NONE)return;
        float a=player.getData(SkyReading.BAND)*.17f;
        if(a==0)return;
        float gray=(e.getRed()+e.getGreen()+e.getBlue())/3;
        e.setRed(e.getRed()*(1-a)+gray*1.12f*a);
        e.setGreen(e.getGreen()*(1-a)+gray*a);
        e.setBlue(e.getBlue()*(1-a)+gray*.78f*a);
    }
    @Override public AABB getRenderBoundingBox(ClimateUnit unit){return new AABB(unit.getBlockPos()).inflate(3);}
    @Override public void render(ClimateUnit unit,float delta,PoseStack pose,MultiBufferSource out,int light,int overlay){
        if(unit.kind==ClimateContent.Kind.PODIUM&&unit.village()>0){
            pose.pushPose();
            pose.translate(.5,1.43,.5);
            pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            pose.scale(-.012f,-.012f,.012f);
            var font=Minecraft.getInstance().font;
            var msg=com.nucleolab.town.Town.text("grade."+unit.village()).getString();
            font.drawInBatch(msg,-font.width(msg)/2f,0,unit.village()==1?0xffb9fff1:0xffffdc88,false,
                    pose.last().pose(),out,Font.DisplayMode.NORMAL,0xe9143441,0xf000f0);
            pose.popPose();
            return;
        }
        if(unit.kind==ClimateContent.Kind.BOILER && unit.getBlockState().getValue(ScienceBlock.Boiler.CLEAN)){
            pose.pushPose();
            pose.translate(.5,1.93,.5);
            pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            pose.scale(-.015f,-.015f,.015f);
            var font=Minecraft.getInstance().font;
            var msg=School.text("plaque").getString();
            font.drawInBatch(msg,-font.width(msg)/2f,0,0xffcaffed,false,pose.last().pose(),out,Font.DisplayMode.NORMAL,0xdd125055,0xf000f0);
            pose.popPose();
            return;
        }
        if(unit.kind!=ClimateContent.Kind.BOARD && unit.kind!=ClimateContent.Kind.TRACK)return;
        boolean board=unit.kind==ClimateContent.Kind.BOARD;
        for(Direction d:Direction.Plane.HORIZONTAL){
            if(!unit.getLevel().getBlockState(unit.getBlockPos().relative(d).above()).is(board?Blocks.WARPED_PLANKS:Blocks.ORANGE_TERRACOTTA))continue;
            pose.pushPose();
            pose.translate(.5+d.getStepX()*.468,2.95,.5+d.getStepZ()*.468);
            pose.mulPose(Axis.YP.rotationDegrees(-d.getOpposite().toYRot()));
            pose.scale(.020f,-.020f,.020f);
            String[] notes=board?new String[]{"核理启蒙   /   NUCLEAR LAB","α     β     γ     n","CO₂   →   ΔF   →   ΔT","减煤    ·    核能    ·    固碳"}:
                new String[]{"标准模型 / PARTICLES","u     c     t     |    d     s     b","e     μ     τ     |    νe   νμ   ντ","g     γ     W±    Z    H"};
            if(board&&!unit.referral().isEmpty()){
                notes=new String[]{com.nucleolab.oncology.Clinic.msg("notice").getString(),
                        "ID   /   "+unit.referral(),com.nucleolab.oncology.Clinic.msg(unit.requestedScan()).getString(),
                        com.nucleolab.oncology.Clinic.msg("read").getString()};
            }
            var font=Minecraft.getInstance().font;
            for(int i=0;i<notes.length;i++){
                String line=notes[i];
                font.drawInBatch(line,-font.width(line)/2f,6+i*22,i==0?0xffffe094:0xfff6fff1,false,
                    pose.last().pose(),out,Font.DisplayMode.NORMAL,0xa80b1927,0xf000f0);
            }
            pose.popPose();break;
        }
    }
}
