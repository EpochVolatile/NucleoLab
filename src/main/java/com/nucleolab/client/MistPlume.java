package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.LabClientConfig;
import com.nucleolab.NucleoLab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** A load-dependent column of condensed droplets. Shared 16-pixel sprite,
 * bounded per frame, no particle entities or server broadcasts. */
final class MistPlume {
    private static final RenderType MIST=RenderType.entityTranslucentEmissive(
            NucleoLab.id("textures/effect/condensate.png"),false);
    private static int remaining;
    private MistPlume(){}

    static void frame(int detail){remaining=detail*96;}

    static void draw(PoseStack poses,MultiBufferSource buffers,double seconds,int height,float rim,float load){
        if(remaining<=0 || load<=.04f)return;
        var mc=Minecraft.getInstance();
        int detail=mc.getFps()>0 && mc.getFps()<36?1:LabClientConfig.DETAIL.get();
        int count=Math.min(remaining,12+12*detail);
        remaining-=count;
        var facing=mc.gameRenderer.getMainCamera().rotation();
        var out=buffers.getBuffer(MIST);
        for(int i=0;i<count;i++){
            double u=(seconds/8+i*.61803399)%1;
            double a=i*2.40+.55*Math.sin(u*5+i*.3);
            double offset=rim*(.13+.48*((i*31)%17)/16.)*(1+.34*u);
            float alpha=(float)(Math.min(1,14*u)*(1-u*u)*Math.sqrt(load));
            if(alpha<.11f)continue;
            float radius=(float)((1.25+.12*(i%5)+1.95*u)*(.71+.48*load));
            poses.pushPose();
            poses.translate(.5+offset*Math.cos(a)+4*u*u,height-.88+u*(5+9*load),
                    .5+offset*Math.sin(a)+1.5*u*u);
            poses.mulPose(facing);
            var p=poses.last();
            int opacity=(int)((detail==1?151:128)*alpha);
            vertex(out,p,-radius, radius,0,0,opacity);
            vertex(out,p,-radius,-radius,0,1,opacity);
            vertex(out,p, radius,-radius,1,1,opacity);
            vertex(out,p, radius, radius,1,0,opacity);
            poses.popPose();
        }
    }
    private static void vertex(VertexConsumer out,PoseStack.Pose p,float x,float y,float u,float v,int alpha){
        // A droplet cloud scatters sky light. A camera-facing normal would shade
        // it like a solid vertical wall, giving steam a soot-grey tint.
        out.addVertex(p,x,y,0).setColor(247,252,255,alpha).setUv(u,v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0).setNormal(0,1,0);
    }
}
