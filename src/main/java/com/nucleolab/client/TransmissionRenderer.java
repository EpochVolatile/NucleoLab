package com.nucleolab.client;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.nucleolab.NucleoLab;
import com.nucleolab.hv.*;
import com.nucleolab.light.LightMesh;
import java.util.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.phys.*;

/** Geometry is weakly keyed by the immutable, client-owned span. No level or entity is cached. */
final class TransmissionRenderer implements BlockEntityRenderer<LineEntity> {
    private static final RenderType ALUMINIUM=RenderType.entityCutoutNoCull(NucleoLab.id("textures/block/grid_cable.png"));
    private final Map<Span,List<Face>> meshes=new WeakHashMap<>();
    private record Face(Vec3 a,Vec3 b,Vec3 c,Vec3 d,Vec3 normal){}
    TransmissionRenderer(BlockEntityRendererProvider.Context context){}
    @Override public int getViewDistance(){return 192;}
    // Both ends can be tracked while only the far end owns the draw call.
    @Override public boolean shouldRender(LineEntity unit, Vec3 camera) {
        return unit.kind()==LineShape.Kind.PYLON
                ? RenderReach.visible(getRenderBoundingBox(unit),camera,getViewDistance())
                : BlockEntityRenderer.super.shouldRender(unit,camera);
    }
    @Override public boolean shouldRenderOffScreen(LineEntity unit){return unit.kind()==LineShape.Kind.PYLON;}
    @Override public AABB getRenderBoundingBox(LineEntity unit){
        var box=new AABB(unit.getBlockPos()).inflate(5,0,5).expandTowards(0,17,0);
        for(var edge:unit.visible())box=box.minmax(new AABB(edge.b).inflate(5,0,5).expandTowards(0,17,0));
        return box;
    }
    @Override public void render(LineEntity unit,float partial,PoseStack poses,MultiBufferSource source,int light,int overlay){
        var world=unit.getLevel();
        if(world==null)return;
        boolean live=unit.getBlockState().getOptionalValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT).orElse(false);
        if(live&&(unit.kind()==LineShape.Kind.BOOST||unit.kind()==LineShape.Kind.DROP)){
            // The local terminal at the back is the only block with a ticking state.
            // Cover the split screen at the front without synchronizing all of its sections.
            var out=PlantMeshHelper.buffer(source);
            poses.pushPose();
            poses.translate(.5,0,.5);
            poses.mulPose(Axis.YP.rotationDegrees(-90*LightMesh.orientation(unit.front())));
            poses.scale(.0625f,.0625f,.0625f);
            for(int i=0;i<9;i++){
                float h=15+1.75f*(float)Math.sin(i*Math.PI/4);
                PlantMeshHelper.box(out,poses.last(),i-6.97f,h-.49f,-40.14f,i-6.04f,h+.49f,-40.01f,0x68ffef,245);
            }
            PlantMeshHelper.box(out,poses.last(),4.4f,14.43f,-40.18f,6.6f,16.6f,-40.01f,0x91ffde,232);
            poses.popPose();
        }
        if(unit.kind()==LineShape.Kind.PYLON&&live){
            PlantMeshHelper.box(PlantMeshHelper.buffer(source),poses.last(),.37f,16.34f,.37f,.63f,16.59f,.63f,0xff7052,243);
        }
        if(unit.kind()==LineShape.Kind.STORE){
            var out=PlantMeshHelper.buffer(source);
            poses.pushPose();
            poses.translate(.5,0,.5);
            poses.mulPose(Axis.YP.rotationDegrees(-90*LightMesh.orientation(unit.front())));
            poses.scale(.0625f,.0625f,.0625f);
            level(out,poses.last(),-30,unit.gauge(),0xff972e);
            level(out,poses.last(),30,46-unit.gauge(),0x4acaff);
            poses.popPose();
        }
        for(var span:unit.visible()){
            // A lone visible endpoint draws the whole span, even across a client tracking boundary.
            if(span.a.compareTo(span.b)>0 && world.hasChunkAt(span.b)
                    &&world.getBlockEntity(span.b) instanceof LineEntity other
                    &&other.visible().stream().anyMatch(e->e.b.equals(span.a)))continue;
            var out=source.getBuffer(ALUMINIUM);
            var pose=poses.last();
            for(var f:meshes.computeIfAbsent(span,TransmissionRenderer::sweep)){
                vertex(out,pose,f.a,f.normal,0,0,light,overlay);
                vertex(out,pose,f.b,f.normal,1,0,light,overlay);
                vertex(out,pose,f.c,f.normal,1,1,light,overlay);
                vertex(out,pose,f.d,f.normal,0,1,light,overlay);
            }
        }
    }
    private static void level(VertexConsumer out,PoseStack.Pose pose,int x,int height,int color){
        if(height>0)PlantMeshHelper.box(out,pose,x-1.7f,8,7.74f,x+1.7f,8+height,8.1f,color,240);
        PlantMeshHelper.box(out,pose,x-2,7.5f+height,7.6f,x+2,8.2f+height,8.18f,0xfdf8dc,255);
    }
    /** Adjacent segments share a cross-section so distant thin lines do not break at joints. */
    private static List<Face> sweep(Span span){
        var result=new ArrayList<Face>();
        var origin=Vec3.atLowerCornerOf(span.a);
        var up=new Vec3(0,1,0);
        for(var pin:LineShape.PINS){
            int count=32;
            var u=span.point(pin,0).subtract(origin);
            var across=span.point(pin,1).subtract(origin).subtract(u).cross(up).normalize();
            double r=pin.x()==0?.043:.065;
            var section=new Vec3[]{across.add(up).scale(r),up.subtract(across).scale(r),
                    across.add(up).scale(-r),across.subtract(up).scale(r)};
            for(int i=1;i<=count;i++){
                var v=span.point(pin,i/(double)count).subtract(origin);
                for(int k=0;k<4;k++){
                    var a=section[k];var b=section[(k+1)&3];
                    var normal=v.subtract(u).cross(b.subtract(a)).normalize();
                    result.add(new Face(u.add(b),u.add(a),v.add(a),v.add(b),normal));
                }
                u=v;
            }
        }
        return List.copyOf(result);
    }
    private static void vertex(VertexConsumer out,PoseStack.Pose pose,Vec3 v,Vec3 n,float s,float t,int light,int overlay){
        out.addVertex(pose,(float)v.x,(float)v.y,(float)v.z).setColor(255,255,255,255).setUv(s,t)
                .setOverlay(overlay).setLight(light).setNormal(pose,(float)n.x,(float)n.y,(float)n.z);
    }
}
