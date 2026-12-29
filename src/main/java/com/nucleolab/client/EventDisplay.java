package com.nucleolab.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nucleolab.LabClientConfig;
import com.nucleolab.physics.feedback.EventTrace;
import com.nucleolab.physics.feedback.EventTrace.Point;
import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.BubbleEventKind;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.joml.Quaternionf;
import static com.nucleolab.client.PlantMeshHelper.box;

/** True 3D event displays. Bloom, if available, is supplied by the user's shaders.
 * Draw only the latest exposure, using synchronized game ticks. */
final class EventDisplay {
    private static int resolution, remaining;
    private EventDisplay() {}

    static void frame(RenderFrameEvent.Pre event) {
        if(Minecraft.getInstance().level==null){remaining=0;return;}
        int fps=Minecraft.getInstance().getFps();
        resolution=fps>0 && fps<36 ? 1 : LabClientConfig.DETAIL.get();
        MistPlume.frame(resolution);
        remaining=LabClientConfig.TRACKS.get() && LabClientConfig.CHAMBERS.get()?320*resolution:0;
    }
    static boolean enabled(BlockEntity owner) {
        return remaining>0 && ShaftArt.nearby(owner);
    }
    private static double age(BlockEntity be,long end,float partial) {
        if(end<=0 || !enabled(be))return -1;
        double ticks=100+(be.getLevel().getGameTime()-end)+(double)partial;
        return ticks<0 || ticks>=100?-1:ticks;
    }
    private static void dot(VertexConsumer out, PoseStack p,double x,double y,double z,float radius,int tint,int alpha){
        if(remaining<=0)return;
        remaining--;
        float a=(float)x,b=(float)y,c=(float)z;
        box(out,p.last(),a-radius,b-radius,c-radius,a+radius,b+radius,c+radius,tint,alpha);
    }

    private static void link(VertexConsumer out,PoseStack p,Point a,Point b,float width,int tint,int alpha) {
        if(remaining<=0)return;
        float x=(float)(b.x()-a.x()),y=(float)(b.y()-a.y()),z=(float)(b.z()-a.z());
        float d=(float)Math.sqrt(x*x+y*y+z*z);
        if (d<.0001f)return;
        p.pushPose();
        p.translate(a.x(),a.y(),a.z());
        p.mulPose(new Quaternionf().rotationTo(0,0,1,x/d,y/d,z/d));
        box(out,p.last(),-width,-width,-width*.33f,width,width,d+width*.33f,tint,alpha);
        p.popPose();
        remaining--;
    }

    static void barrel(com.nucleolab.megascience.OnionColliderBlockEntity be,float partial,
                       PoseStack p,VertexConsumer out){
        double age=age(be,be.eventEnd(),partial);
        if (age<0)return;
        var channel=be.channel();
        int steps=10+4*resolution, alpha=(int)Math.min(245,(100-age)*9);
        dot(out,p,0,0,0,.033f,0xfffce7,alpha);
        for(int n=0;n<EventTrace.tracks(channel) && remaining>0;n++){
            boolean photon=channel==PhysicsChannel.HIGGS_DIPHOTON;
            int tint=photon?0xffcc53:n%2==0?0x58f4ff:0xff72a4;
            Point prev=new Point(0,0,0);
            for(int i=1;i<=steps && remaining>0;i++) {
                double u=Math.min(i/(double)steps,age/12);
                var next=EventTrace.collision(channel,n,u);
                // The uncharged photon has no ionisation track. Dashes point to its ECAL cluster.
                if(!photon || (i&1)==0)link(out,p,prev,next,.010f,tint,alpha);
                if(i==steps || u>=age/12) {
                    dot(out,p,next.x(),next.y(),next.z(),.023f,tint,alpha);
                    if(photon && u==1)for(int k=-2;k<=2;k++)
                        dot(out,p,next.x()-.023*k,next.y()+.032*k,next.z()-.036*Math.abs(k),
                                .033f-.005f*Math.abs(k),k==0?0xfffee0:tint,alpha);
                    break;
                }
                prev=next;
            }
        }
    }

    static void chamber(com.nucleolab.nobel.BubbleChamberBlockEntity be,float partial,
                        PoseStack p,VertexConsumer out,boolean replay) {
        if(!enabled(be))return;
        double age=replay?45:age(be,be.eventEnd(),partial);
        if(age<0)return;
        var kind=be.sceneSignal()>0 ? BubbleEventKind.values()[Math.floorMod(be.sceneSignal()-1,
                BubbleEventKind.values().length)] : be.eventKind();
        int alpha=(int)Math.min(246,(100-age)*10);
        int steps=18+resolution*10;
        for(int n=0;n<EventTrace.tracks(kind) && remaining>0;n++){
            int color=n==0?0x85f7ff:0xffbd50;
            var prev=new Point(0,0,0);
            for(int i=1;i<=steps && remaining>0;i++){
                double u=Math.min(i/(double)steps,age/15);
                var q=EventTrace.bubble(kind,n,replay?be.sceneField()*.1:be.fieldTesla(),u);
                link(out,p,prev,q,.009f,color,alpha/2);
                dot(out,p,q.x(),q.y(),q.z(),i%3==0?.021f:.014f,i%3==0?0xfff7e4:color,alpha);
                if(u>=age/15)break;
                prev=q;
            }
        }
    }

    static void cloud(VertexConsumer out,PoseStack p,CloudTrails.Trail trail,double now,int band) {
        if(remaining<=0 || band>resolution*3)return;
        var track=trail.track();
        int color=switch(track.species()){
            case ELECTRON -> 0x51dfff;
            case POSITRON -> 0xff77ab;
            case ALPHA -> 0xffca61;
            case COSMIC_MUON -> 0xf1fbff;
            case PROTON -> 0x99f4b8;
        };
        int count=trail.visible(now), alpha=(int)(244*Math.sqrt(trail.opacity(now)));
        if(count<2 || alpha<10)return;
        var points=track.points();
        int stride=Math.max(1,Math.ceilDiv(points.size(),resolution*12));
        // Preserve the simulated x/z coordinates. Height merely separates coincident exposures.
        Point prev=null;
        for(int i=0;remaining>0;i=Math.min(i+stride,count-1)){
            var sample=points.get(i);
            double x=.5+.35*sample.x(),z=.5+.35*sample.z();
            double y=1.06+.024*band+.12*i/points.size();
            var q=new Point(x,y,z);
            if(prev!=null)link(out,p,prev,q,.0065f*(float)track.species().width,color,alpha);
            prev=q;
            if(i==count-1){
                dot(out,p,x,y,z,.011f,color,alpha);
                break;
            }
        }
    }
}
