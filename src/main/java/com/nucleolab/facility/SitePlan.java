package com.nucleolab.facility;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** All three consumers (construction, scale preview and the working instrument)
 * share integer coordinates. Decorative panels can be repainted independently.
 * The operational check touches only critical components and reserved apertures. */
public abstract class SitePlan {
    public final Direction forward,right;
    private final Map<BlockPos,BlockState> drawing=new LinkedHashMap<>();
    private final Map<BlockPos,BlockState> hardware=new LinkedHashMap<>();
    private List<Map.Entry<BlockPos,BlockState>> inspection;
    private final Map<Integer,List<BlockPos>> areas=new java.util.concurrent.ConcurrentHashMap<>();
    protected SitePlan(Direction forward){
        this.forward=forward;this.right=forward.getClockWise();
    }
    public final BlockPos at(int x,int y,int z){return BlockPos.ZERO.relative(forward,z).relative(right,x).above(y);}
    public final void copy(BlockPos origin,Map<BlockPos,BlockState> out){
        drawing.forEach((p,s)->out.put(origin.offset(p),s));
    }
    public final int size(){return drawing.size();}
    protected final void put(int x,int y,int z,Block block){put(x,y,z,block.defaultBlockState());}
    protected final void put(int x,int y,int z,BlockState state){drawing.put(at(x,y,z),state);}
    protected final void fit(int x,int y,int z,Block block){fit(x,y,z,block,forward.getOpposite());}
    protected final void fit(int x,int y,int z,Block block,Direction front){
        var state=block.defaultBlockState();
        if(state.hasProperty(HORIZONTAL_FACING))state=state.setValue(HORIZONTAL_FACING,front);
        var p=at(x,y,z);
        hardware.put(p,state);
        drawing.put(p,state);
    }
    protected final void finish(BlockPos controller){
        inspection=new ArrayList<>(hardware.size());
        for(var cell:hardware.entrySet()){
            if(cell.getValue()!=drawing.get(cell.getKey()))throw new IllegalStateException("Equipment overwritten at "+cell);
            BlockPos offset=cell.getKey().subtract(controller);
            inspection.add(Map.entry(offset,cell.getValue()));
        }
    }
    // Only the low four bits of each anchor coordinate affect the partition.
    // Keep one probe per equipment chunk. No level or chunk references escape.
    private List<BlockPos> probes(int align){
        var chunks=new LinkedHashMap<Long,BlockPos>();
        for(var cell:inspection){
            var p=cell.getKey();
            int x=(p.getX()+(align&15))>>4;
            int z=(p.getZ()+(align>>4))>>4;
            chunks.putIfAbsent(net.minecraft.world.level.ChunkPos.asLong(x,z),p);
        }
        return List.copyOf(chunks.values());
    }
    /** Lease the exact operating envelope, including clear optical paths.
     * A bare console cannot claim somebody else's neighbouring machine. */
    public final boolean protect(ServerLevel level,BlockPos root,java.util.function.Consumer<BlockPos> mark){
        if(inspect(level,root)!=null)return false;
        for(var cell:inspection)mark.accept(root.offset(cell.getKey()));
        return true;
    }
    /** For a repair instruction, use the drawing, including the required orientation. */
    protected final BlockState specification(BlockPos local){return hardware.get(local);}
    public final int components(){return inspection.size();}
    public final BlockPos outside(ServerLevel level,BlockPos root){
        var p=new BlockPos.MutableBlockPos();
        int align=(root.getX()&15)|((root.getZ()&15)<<4);
        for(var offset:areas.computeIfAbsent(align,this::probes)){
            p.setWithOffset(root,offset);
            if(!level.isLoaded(p))return p.immutable();
        }
        return null;
    }
    public record Fault(BlockPos pos,Block block,boolean asleep){}
    public final Fault inspect(ServerLevel level,BlockPos root){
        var p=new BlockPos.MutableBlockPos();
        for(var entry:inspection){
            p.setWithOffset(root,entry.getKey());
            var expected=entry.getValue();
            if(!level.isLoaded(p))return new Fault(p.immutable(),expected.getBlock(),true);
            var actual=level.getBlockState(p);
            if(!actual.is(expected.getBlock()) || expected.hasProperty(HORIZONTAL_FACING)
                    && actual.getValue(HORIZONTAL_FACING)!=expected.getValue(HORIZONTAL_FACING))
                return new Fault(p.immutable(),expected.getBlock(),false);
        }
        return null;
    }
}
