package com.nucleolab.client;

import com.mojang.blaze3d.vertex.*;
import com.nucleolab.LabClientConfig;
import com.nucleolab.guide.Survey;
import com.nucleolab.guide.Survey.Mark;
import com.nucleolab.oncology.StationTop;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Renders the baked pixel models, without a synthetic level or a ticking block entity.
 * Cull in 8 m tiles and draw the closest tiles first when the drawing is very large. */
final class GhostBlocks {
    private static final class Tile {
        final AABB bounds;
        final List<Integer> cells=new ArrayList<>();
        double distance;
        Tile(BlockPos corner){bounds=new AABB(corner).expandTowards(7,7,7);}
    }
    private final List<Tile> tiles;
    private final byte[] exterior;
    private static final Direction[] SIDES=Direction.values();
    private final Map<BlockState,List<BakedQuad>> baked=new IdentityHashMap<>();
    private BakedModel generation;
    private final BlockPos origin;
    private final RandomSource seed=RandomSource.create(0L);
    private final List<Tile> visible=new ArrayList<>();
    private final List<Integer> outline=new ArrayList<>();

    GhostBlocks(Survey plan,BlockPos base){
        origin=base;
        exterior=new byte[plan.cells.size()];
        var map=new LinkedHashMap<BlockPos,Tile>();
        for(int i=0;i<plan.cells.size();i++){
            var point=plan.cells.get(i).pos();
            for(var side:SIDES){
                var adjacent=plan.at(point.relative(side));
                if(adjacent==null||adjacent.clear())exterior[i]|=(byte)(1<<side.ordinal());
            }
            var p=base.offset(point);
            var corner=new BlockPos(p.getX()&~7,p.getY()&~7,p.getZ()&~7);
            map.computeIfAbsent(corner,Tile::new).cells.add(i);
        }
        tiles=List.copyOf(map.values());
    }

    private List<BakedQuad> model(BlockState state){
        BakedModel model=Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        var out=new ArrayList<BakedQuad>();
        seed.setSeed(42L);
        out.addAll(model.getQuads(state,null,seed,ModelData.EMPTY,null));
        for(Direction d:Direction.values()){
            seed.setSeed(42L);
            out.addAll(model.getQuads(state,d,seed,ModelData.EMPTY,null));
        }
        return out;
    }
    void render(RenderLevelStageEvent event,Projection.Active a){
        var mc=Minecraft.getInstance();
        var manager=mc.getModelManager();
        if(manager.getMissingModel()!=generation){
            baked.clear();
            generation=manager.getMissingModel();
        }
        Vec3 eye=event.getCamera().getPosition();
        var pose=event.getPoseStack();
        var frustum=event.getFrustum();
        var buffers=mc.renderBuffers().bufferSource();
        var style=RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS,false);
        int distance=LabClientConfig.PROJECTION_RANGE.get(),detail=LabClientConfig.DETAIL.get();
        int budget=detail*14000;
        float alpha=LabClientConfig.OPACITY.get().floatValue();
        visible.clear();outline.clear();
        int cut=origin.getY()+a.layer;
        for(Tile tile:tiles){
            if(a.layer>=0&&(tile.bounds.maxY<=cut||tile.bounds.minY>cut))continue;
            tile.distance=tile.bounds.distanceToSqr(eye);
            if(tile.distance<=distance*distance&&frustum.isVisible(tile.bounds))visible.add(tile);
        }
        if(visible.isEmpty())return;
        visible.sort(Comparator.comparingDouble(t->t.distance));
        pose.pushPose();
        pose.translate(origin.getX()-eye.x,origin.getY()-eye.y,origin.getZ()-eye.z);
        VertexConsumer ink=buffers.getBuffer(style);
        var eyeLocal=eye.subtract(origin.getX(),origin.getY(),origin.getZ());
        for(Tile tile:visible){
            boolean low=tile.distance>625&&a.plan.total>1800;
            for(int i:tile.cells){
                if(!a.visible(i))continue;
                var status=a.progress.mark(i);
                boolean wrong=status==Mark.WRONG;
                if(!wrong&&status!=Mark.MISSING)continue;
                var cell=a.plan.cells.get(i);
                var target=cell.state();
                if(!wrong&&target.getBlock() instanceof StationTop)continue;
                boolean socket=cell.socket();
                if(wrong||socket||a.focus==i)outline.add(i);
                boolean water=target.is(Blocks.WATER);
                boolean focus=i==a.focus;
                var p=cell.pos();
                // Always finish the silhouette. The detail budget reduces distant models
                // to their visible faces, never truncates a drawing halfway through a roof.
                boolean coarse=!socket&&!focus&&!wrong&&(low||budget<=0);
                if(coarse&&a.layer<0&&exterior[i]==0)continue;
                BlockState shape=wrong?Blocks.WHITE_CONCRETE.defaultBlockState():
                        water?Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState():target;
                var quads=baked.computeIfAbsent(shape,this::model);
                if(quads.isEmpty()||coarse&&quads.size()>12)
                    quads=baked.computeIfAbsent(Blocks.WHITE_CONCRETE.defaultBlockState(),this::model);
                if(!coarse)budget-=quads.size();
                float size=wrong?1.022f:water?.97f:.982f;
                float pad=(1-size)*.5f;
                pose.pushPose();
                pose.translate(p.getX()+pad,p.getY()+pad,p.getZ()+pad);
                pose.scale(size,size,size);
                boolean highlight=socket||focus&&cell.quantity()>0;
                float r=wrong||highlight?1f:water?.25f:.55f,g=wrong?.085f:highlight?.86f:.95f,b=wrong?.045f:highlight?.35f:1f;
                float opacity=Math.min(1f,alpha*(wrong?1.45f:focus?1.4f:1f));
                for(var quad:quads){
                    if(coarse||wrong){
                        var face=quad.getDirection();
                        if(coarse&&(exterior[i]&(1<<face.ordinal()))==0
                                &&!(a.layer>=0&&face.getAxis()==Direction.Axis.Y))continue;
                        if((eyeLocal.x-p.getX()-.5)*face.getStepX()+(eyeLocal.y-p.getY()-.5)*face.getStepY()
                                +(eyeLocal.z-p.getZ()-.5)*face.getStepZ()<=0)continue;
                    }
                    float light=switch(quad.getDirection()){
                        case UP->1;case DOWN->.58f;case EAST,WEST->.77f;default->.9f;
                    };
                    ink.putBulkData(pose.last(),quad,r*light,g*light,b*light,opacity,
                            LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
                }
                pose.popPose();
            }
        }
        buffers.endBatch(style);
        if(!outline.isEmpty()){
            var edges=buffers.getBuffer(RenderType.lines());
            for(int i:outline){
                if(a.plan.cells.get(i).quantity()==0&&a.progress.mark(i)!=Mark.WRONG)continue;
                boolean wrong=a.progress.mark(i)==Mark.WRONG;
                LevelRenderer.renderLineBox(pose,edges,new AABB(a.plan.cells.get(i).pos()).inflate(.017),
                        1,wrong?.085f:.79f,wrong?.05f:.2f,Math.min(1,alpha*2));
            }
            buffers.endBatch(RenderType.lines());
        }
        pose.popPose();
    }
}
