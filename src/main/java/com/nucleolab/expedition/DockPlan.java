package com.nucleolab.expedition;

import com.nucleolab.guide.Survey;
import com.nucleolab.light.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Reuse a single bill of materials for the book, placement and live checks.
 * Coordinates relative to the Stirling foot. Front is the wide door of the bay. */
public final class DockPlan {
    private static final Map<Direction,DockPlan> PLANS=new EnumMap<>(Direction.class);
    public static synchronized DockPlan of(Direction depth){return PLANS.computeIfAbsent(depth,DockPlan::new);}
    public final Direction depth;
    private final Direction right,front;
    private final LinkedHashMap<BlockPos,BlockState> parts=new LinkedHashMap<>();
    private final ArrayList<BlockPos> clearance=new ArrayList<>();
    public record Check(BlockPos problem,BlockState expected,int faces,BlockPos obstructed){
        public boolean complete(){return problem==null;}
    }
    private BlockPos tile(int x,int y,int z){
        return BlockPos.ZERO.relative(right,x).relative(depth,z-4).above(y-1);
    }
    public BlockPos garage(){return tile(0,1,0);}
    public BlockPos hub(){return tile(1,1,4);}
    private void part(int x,int y,int z,Block b){
        var s=b.defaultBlockState();
        if(s.hasProperty(HORIZONTAL_FACING))s=s.setValue(HORIZONTAL_FACING,front);
        parts.put(tile(x,y,z),s);
    }
    private DockPlan(Direction d){
        depth=d;right=d.getClockWise();front=d.getOpposite();
        // A chamfered 13 m ring with two floor rails and a five-wide clear opening.
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
            int a=Math.abs(x),r=x*x+z*z;
            if(r>43)continue;
            part(x,0,z,r>31?POLISHED_DEEPSLATE:a==2?z%3==0?WAXED_CUT_COPPER:CYAN_TERRACOTTA:
                    a==0&&z==0?YELLOW_CONCRETE:a==1&&Math.abs(z)<3?DEEPSLATE_TILES:SMOOTH_STONE);
            for(int y=1;y<=7;y++){
                int h=y-1;
                int q=r+h*h;
                if(q>43||q+2*Math.max(Math.max(a,Math.abs(z)),h)+1<=43)continue;
                if(z<0&&a<=2&&y<=3)continue;
                boolean jamb=z<=-4&&(a==3&&y<=4||a<3&&y==4);
                boolean rib=x==0||z==0||a==Math.abs(z)||h==2;
                part(x,y,z,jamb?WAXED_CUT_COPPER:y==1?DEEPSLATE_TILES:y==2&&rib?CYAN_TERRACOTTA:
                        y==7&&r<4?CYAN_STAINED_GLASS:rib?WHITE_CONCRETE:LIGHT_BLUE_STAINED_GLASS);
            }
        }
        part(0,8,0,Polar.RELAY.get());
        // Project the stepped copper arch one block beyond the glass. The
        // inverted haunches leave over two metres even at the outside edge.
        for(int x=-3;x<=3;x++){
            int a=Math.abs(x);
            if(a<2)parts.remove(tile(x,4,-5));
            if(a==3){
                for(int y=1;y<=3;y++)part(x,y,-5,y==1?POLISHED_DEEPSLATE:y==2?SEA_LANTERN:WAXED_CUT_COPPER);
                parts.put(tile(x,4,-5),WAXED_CUT_COPPER_STAIRS.defaultBlockState()
                        .setValue(HORIZONTAL_FACING,x<0?right:right.getOpposite()));
            }else if(a==0){
                part(0,5,-5,WAXED_OXIDIZED_CUT_COPPER);
            }else{
                int y=5-a;
                part(x,y+1,-5,WAXED_CUT_COPPER);
                parts.put(tile(x,y,-5),WAXED_CUT_COPPER_STAIRS.defaultBlockState()
                        .setValue(StairBlock.HALF,net.minecraft.world.level.block.state.properties.Half.TOP)
                        .setValue(HORIZONTAL_FACING,x<0?right.getOpposite():right));
            }
        }
        // Fan each radiator out around an insulated manifold. Both vertical faces exchange heat.
        for(int side:new int[]{-1,1}){
            for(int x=2;x<=5;x++)part(side*x,1,3,WAXED_CUT_COPPER);
            for(int z=0;z<=2;z++)part(side*5,1,z,CYAN_TERRACOTTA);
            part(side*6,1,0,WAXED_CUT_COPPER);
            for(int x=7;x<=11;x++){
                if(x==7||x==10)part(side*x,0,0,POLISHED_DEEPSLATE);
                part(side*x,1,0,Polar.TRUSS.get());
                int rise=x>=10?1:0;
                if(rise>0)part(side*x,2,0,Polar.TRUSS.get());
                for(int y=2+rise;y<=3+rise;y++){
                    part(side*x,y,0,Polar.FIN.get());
                    for(int dz:new int[]{-1,1})clearance.add(tile(side*x,y,dz));
                }
            }
            // Hoist uprights, striped shoes and an overhead repair beam at 3 m clearance.
            for(int y=1;y<4;y++)part(side*3,y,0,y==1?YELLOW_CONCRETE:POLISHED_DEEPSLATE);
            for(int x=1;x<=3;x++)part(side*x,4,0,x==2?WAXED_CUT_COPPER:CYAN_TERRACOTTA);
            part(side*2,4,1,SMOOTH_STONE_SLAB);
            part(side*3,1,-2,SMOOTH_STONE_SLAB);
            part(side*3,1,2,SMOOTH_STONE_SLAB);
            part(side*2,1,4,CYAN_TERRACOTTA);
            part(side*2,2,4,WAXED_CUT_COPPER);
        }
        part(0,4,0,IRON_BLOCK);
        part(0,1,4,Polar.PLANT.get());
        part(1,1,4,Expedition.HUB.get());
        part(-1,1,4,SMITHING_TABLE);
        part(1,1,5,Lighting.FEED.get());
        for(int y=2;y<=5;y++)part(1,y,5,Lighting.WIRE.get());
        for(int z=1;z<=4;z++)part(1,5,z,Lighting.WIRE.get());
        for(int x=-2;x<=2;x++)part(x,5,0,Lighting.WIRE.get());
        for(int x:new int[]{-2,2}){
            part(x,5,1,Lighting.WIRE.get());
            part(x,4,1,Lighting.STRIP.get());
        }
        part(1,4,3,Lighting.BAY.get());
        for(int z=-1;z>=-4;z--)part(0,5,z,Lighting.WIRE.get());
        part(0,4,-4,Lighting.BAY.get());
        for(int x:new int[]{-1,1}){
            part(x,5,-4,Lighting.WIRE.get());
            part(x,4,-4,Lighting.STRIP.get());
        }
        parts.replaceAll((pos,s)->s.getBlock() instanceof Wire?Wire.align(s,pos,parts):s);
    }
    public void draw(BlockPos at,Map<BlockPos,BlockState> out){
        parts.forEach((p,s)->out.put(at.offset(p),s));
    }
    public static void blueprint(Direction depth,Map<BlockPos,BlockState> out){of(depth).draw(BlockPos.ZERO,out);}
    /** Look up each chunk once, strictly without activating it. A partial footprint suspends dispatch. */
    public Check inspect(ServerLevel world,BlockPos at){
        Map<Long,LevelChunk> chunks=new HashMap<>();
        for(var entry:parts.entrySet()){
            var p=at.offset(entry.getKey());
            var state=read(world,chunks,p);
            if(state==null)return new Check(p,null,0,null);
            if(!Survey.matches(entry.getValue(),state))return new Check(p,entry.getValue(),0,null);
        }
        BlockPos problem=null;
        int faces=0;
        for(var relative:clearance){
            var p=at.offset(relative);
            var state=read(world,chunks,p);
            if(state==null)return new Check(p,null,0,null);
            if(state.isAir())faces++;
            else if(problem==null)problem=p;
        }
        return new Check(null,null,faces,problem);
    }
    private static BlockState read(ServerLevel world,Map<Long,LevelChunk> chunks,BlockPos p){
        int x=p.getX()>>4,z=p.getZ()>>4;
        long key=net.minecraft.world.level.ChunkPos.asLong(x,z);
        var chunk=chunks.get(key);
        if(chunk==null){
            chunk=world.getChunkSource().getChunkNow(x,z);
            if(chunk==null)return null;
            chunks.put(key,chunk);
        }
        return chunk.getBlockState(p);
    }
}
