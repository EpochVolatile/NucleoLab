package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.nucleolab.frontier.HallConsole;
import net.minecraft.client.renderer.MultiBufferSource;
import static com.nucleolab.client.PlantMeshHelper.*;

/** Read the single server event time on both cameras. Moving parts stay inside the
 * vessel or overhead guide and never occupy the player's service aisle. */
final class StationMotion {
    private StationMotion() {}
    static boolean render(HallConsole lab,boolean bubble,float partial,PoseStack poses,MultiBufferSource buffers) {
        var face=lab.sceneAxis();
        if(face==null)return false;
        var out=buffer(buffers);
        poses.pushPose();
        poses.translate(.5,0,.5);
        poses.mulPose(Axis.YP.rotationDegrees(180-face.toYRot()));
        var p=poses.last();
        float left=lab.sceneEnd()-lab.getLevel().getGameTime()-partial;
        if(bubble){
            float stroke=left>0 && com.nucleolab.LabClientConfig.MOTION.get()?(float)Math.sin(Math.PI*Math.clamp(1-left/16,0,1))*.72f:0;
            float y=4.69f+stroke;
            drum(out,p,-.29f,y,-7.29f,.29f,5.98f,-6.71f,0x7b94a2,255);
            drum(out,p,-1.35f,y-.27f,-8.35f,1.35f,y,-5.65f,0xdca052,255);
            drum(out,p,-1.21f,y-.32f,-8.21f,1.21f,y-.27f,-5.79f,0x3e5361,255);
            drum(out,p,-.78f,y-.345f,-7.78f,.78f,y-.32f,-6.22f,0x607888,255);
            for(int i=0;i<8;i++){
                float x=(float)Math.cos(i*Math.PI/4),z=-7+(float)Math.sin(i*Math.PI/4);
                box(out,p,x-.075f,y-.39f,z-.075f,x+.075f,y-.32f,z+.075f,0xc88d4c,255);
            }
            if(lab.sceneSignal()!=0&&left<=11){
                poses.translate(0,2.2,-6.83);
                poses.scale(1.42f,1.55f,1.8f);
                EventDisplay.chamber((com.nucleolab.nobel.BubbleChamberBlockEntity)lab,partial,poses,out,lab.replaying());
            }
        }else if(lab.sceneSignal()!=0){
            float distance=Math.clamp((40-left)*.3f,0,12);
            float x=-5+Math.min(distance,7),z=-4-Math.max(distance-7,0);
            box(out,p,x-.08f,3.4f,z-.08f,x+.08f,4,z+.08f,0xb3c4cb,255);
            box(out,p,x-.42f,2.73f,z-.38f,x+.42f,3.41f,z+.38f,0xeea04d,235);
            box(out,p,x-.43f,2.9f,z-.4f,x+.43f,3.09f,z+.4f,0xf8f6ce,255);
        }
        poses.popPose();
        return true;
    }
}
