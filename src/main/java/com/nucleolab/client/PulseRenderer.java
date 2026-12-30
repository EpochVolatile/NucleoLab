package com.nucleolab.client;

import com.nucleolab.LabClientConfig;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.nucleolab.physics.xfel.*;
import com.nucleolab.xfel.Stage;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Visible pump, false-colour X-ray axis and reciprocal-plane highlights.
 * Purely optical. The endpoint has no authority over the acquisition. */
final class PulseRenderer implements BlockEntityRenderer<Stage> {
    // Cache only the last few exposures. No position or world reference is retained.
    private record View(FreeElectronLaser.Sample sample,int k,int fs,int frame){}
    private record Spot(float x,float y,float radius,int colour,int alpha){}
    private final java.util.Map<View,java.util.List<Spot>> recent=new java.util.LinkedHashMap<>();
    private java.util.List<Spot> project(View view){
        var cached=recent.get(view);
        if(cached!=null)return cached;
        double energy=FreeElectronLaser.predict(view.k,view.fs).keV();
        var atoms=Diffraction.atoms(view.sample,view.frame,view.fs);
        var pixels=new java.util.ArrayList<Spot>();
        // Use a subset of the 35 × 35 readout with a central aperture.
        for(int x=-16;x<=16;x+=2)for(int y=-12;y<=16;y+=2){
            if(x*x+y*y<25 || x*x+y*y>340)continue;
            float a=(float)Math.sqrt(Diffraction.pixel(atoms,x,y,energy));
            if(a<.19f)continue;
            pixels.add(new Spot(-x*.115f,y*.115f,.023f+.090f*a,a>.5f?0xffca65:0x83f7ff,(int)(94+158*a)));
        }
        if(recent.size()>=12)recent.remove(recent.keySet().iterator().next());
        recent.put(view,pixels);
        return pixels;
    }
    PulseRenderer(BlockEntityRendererProvider.Context context){}
    @Override public int getViewDistance(){return LabClientConfig.RANGE.get();}
    @Override public AABB getRenderBoundingBox(Stage stage){return new AABB(stage.getBlockPos()).inflate(5,3,5);}
    @Override public void render(Stage stage,float dt,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(!stage.recent())return;
        var v=PlantMeshHelper.buffer(buffers);
        var material=FreeElectronLaser.Sample.values()[Math.floorMod(stage.mode(),3)];
        float t=LabClientConfig.MOTION.getAsBoolean()?((stage.getLevel().getGameTime()%32)+dt)/32:.54f;
        int frame=LabClientConfig.MOTION.getAsBoolean()?Math.clamp(Math.round(stage.phase()*.034f),0,34):6;
        var view=new View(material,Math.clamp(stage.k(),100,235),Math.clamp(stage.fs(),10,80),frame);
        pose.pushPose();pose.translate(.5,.5,.5);
        pose.mulPose(Axis.YP.rotationDegrees(180-stage.getBlockState().getValue(HORIZONTAL_FACING).toYRot()));
        var p=pose.last();
        PlantMeshHelper.box(v,p,-.024f,-.024f,-4,.024f,.024f,4,0x7edadf,185);
        PlantMeshHelper.box(v,p,-1.7f,-.012f,-.012f,1.7f,.012f,.012f,0xff9063,210);
        for(int i=0;i<7;i++){
            float z=-4+8*((t+i*.012f)%1),rad=.076f-.008f*i;
            PlantMeshHelper.box(v,p,-rad,-rad,z-.085f,rad,rad,z+.085f,i==0?0xffffd7:0x67ebff,235-i*28);
        }
        // A luminous detector plane at local +Z, in front of the tiled backing.
        for(var dot:project(view)){
            float x=dot.x,y=dot.y,a=dot.radius;
            PlantMeshHelper.box(v,p,x-a,y-a,3.62f,x+a,y+a,3.66f,dot.colour,dot.alpha);
        }
        pose.popPose();
    }
}
