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
            float stroke=left>0?(float)Math.sin(Math.PI*Math.clamp(1-left/16,0,1))*.72f:0;
            float y=4.69f+stroke;
            drum(out,p,-.29f,y,-7.29f,.29f,5.98f,-6.71f,0x7b94a2,255);
            drum(out,p,-1.35f,y-.27f,-8.35f,1.35f,y,-5.65f,0xdca052,255);
            if(lab.sceneSignal()!=0&&left<=11){
                int kind=lab.sceneSignal()-1;
                for(int branch=0;branch<(kind==2?1:2);branch++)for(int j=0;j<38;j++){
                    float u=j/37f;
                    float x=(branch==0?1:-1)*1.21f*u;
                    float h=2.15f+(kind==1&&branch==1?-1:1)*u;
                    if(kind==0){
                        x=(branch==0?1:-1)*(.73f-.67f*u)*(1-(float)Math.cos(8*u));
                        h=2.25f+(.8f-.68f*u)*(float)Math.sin(8*u);
                    }else if(kind==2||kind==3&&branch==1)h=1.8f+1.2f*u*u;
                    float z=-6.3f-.74f*u;
                    box(out,p,x-.027f,h-.027f,z-.027f,x+.027f,h+.027f,z+.027f,
                            branch==0?0xfdffea:0xffd762,250);
                }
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