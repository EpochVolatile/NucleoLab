package com.nucleolab.grid;

import com.nucleolab.server.Operations;
import java.lang.ref.WeakReference;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/** Caches only connectivity. Demand, priority, redstone and external capabilities stay live. */
final class GridTopology {
    private static final Map<ServerLevel,Long> CHANGES=new WeakHashMap<>();
    private final Map<ChunkPos,WeakReference<LevelChunk>> touched=new HashMap<>();
    private List<BlockPos> taps=List.of();
    private long version,until;
    private int length;
    static void dirty(Level level){
        if(level instanceof ServerLevel server)CHANGES.merge(server,1L,Long::sum);
    }
    private static LevelChunk chunk(ServerLevel world,ChunkPos pos){
        return world.getChunkSource().getChunkNow(pos.x,pos.z);
    }
    static Inverter feeder(ServerLevel world,BlockPos first) {
        var seen=new HashSet<BlockPos>();
        var queue=new ArrayDeque<BlockPos>();
        queue.add(first);
        while(!queue.isEmpty()){
            var p=queue.removeFirst();
            if(!world.isLoaded(p)||!world.getBlockState(p).is(Grid.BUS.get())||!seen.add(p))continue;
            if(seen.size()>com.nucleolab.physics.climate.Dispatch.TRUNK)return null;
            if(world.getBlockEntity(p.below()) instanceof Inverter hub)return hub;
            for(var d:net.minecraft.core.Direction.values())queue.addLast(p.relative(d));
        }
        return null;
    }
    void begin(){
        touched.clear();
        until=Long.MIN_VALUE;
    }
    boolean loaded(ServerLevel world,BlockPos p){
        var pos=new ChunkPos(p);
        var ref=touched.get(pos);
        if(ref==null) {
            var value=chunk(world,pos);
            // An unloaded neighbour is relevant even if no arm is currently shown.
            ref=new WeakReference<>(value);
            touched.put(pos,ref);
        }
        return ref.get()!=null;
    }
    void keep(ServerLevel level,List<Branch> branches,int count) {
        if(touched.values().stream().anyMatch(r->r.get()==null))return;
        version=CHANGES.getOrDefault(level,0L);
        until=level.getGameTime()+Operations.topologyTicks.getAsInt();
        taps=branches.stream().map(Branch::getBlockPos).toList();
        length=count;
    }
    int restore(ServerLevel level,List<Branch> branches) {
        if(level.getGameTime()>=until || version!=CHANGES.getOrDefault(level,0L))return -1;
        for(var e:touched.entrySet()){
            var value=e.getValue().get();
            if(value==null || chunk(level,e.getKey())!=value)return -1;
        }
        for(var pos:taps) {
            if(!(level.getBlockEntity(pos) instanceof Branch tap) || tap.isRemoved() || tap.loadBank()) {
                branches.clear();
                return -1;
            }
            branches.add(tap);
        }
        return length;
    }
}
