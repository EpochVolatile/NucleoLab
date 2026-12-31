package com.nucleolab.oncology;

import com.nucleolab.server.Performance;

import com.nucleolab.physics.oncology.Exposure;
import com.nucleolab.radiation.RadiationContent;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;

/** A connected air sample, bounded for large caverns. Never load a chunk to measure it. */
public final class RoomAir extends SavedData {
    public record Reading(double concentration, boolean exhaust, boolean mitigated) {}
    private record Cell(long time,double value) {}
    private final Map<Long,Cell> pockets=new LinkedHashMap<>();
    public static Reading read(ServerLevel level,BlockPos p) {
        long perfStart=Performance.begin(level,Performance.Part.CLIMATE,p.asLong());
        try {
            return level.getDataStorage().computeIfAbsent(new Factory<>(RoomAir::new,RoomAir::load),
                    "nucleolab_radon").sample(level,p,level.getGameTime());
        } finally {Performance.end(level,Performance.Part.CLIMATE,perfStart);}

    }

    private static boolean outdoor(ServerLevel level,BlockPos p){
        return level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                p.getX(),p.getZ())<=p.getY();
    }

    public Reading sample(ServerLevel level,BlockPos p,long now) {
        if(!level.isLoaded(p) || outdoor(level,p))return new Reading(Exposure.OUTDOOR,false,false);
        Set<BlockPos> seen=new HashSet<>();
        var air=new ArrayDeque<BlockPos>();
        air.add(p);seen.add(p);
        int ore=0,rock=0;
        boolean open=false,fan=false;
        BlockPos base=p;
        for(int n=0;n<512 && !air.isEmpty();n++){
            var at=air.remove();
            if(at.compareTo(base)<0)base=at;
            if(outdoor(level,at)){open=true;continue;}
            for(Direction d:Direction.values()){
                var q=at.relative(d);
                if(!seen.add(q) || !level.isLoaded(q))continue;
                var s=level.getBlockState(q);
                if(s.isAir() || s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH)
                        || s.is(com.nucleolab.light.Lighting.TORCH.get()) || s.is(Blocks.REDSTONE_WIRE)
                        || s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock
                        &&s.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN))air.add(q);
                else if(s.is(RadiationContent.URANINITE.get()))ore++;
                else if(s.is(Blocks.GRANITE)||s.is(Blocks.DEEPSLATE))rock++;
                else if(s.is(Clinic.FAN.get()) && level.getBlockEntity(q) instanceof Station.Unit unit)
                    fan|=unit.powered();
            }
        }
        // Wide cave samples share a local sector, small rooms share a stable floor corner.
        long key=air.isEmpty()?base.asLong():BlockPos.asLong(p.getX()>>3,p.getY()>>3,p.getZ()>>3) ^ Long.MIN_VALUE;
        var previous=pockets.getOrDefault(key,new Cell(now,Exposure.OUTDOOR));
        double value=Exposure.room(previous.value,base.getY()<level.getSeaLevel()-20,rock,ore,open,fan,
                Math.max(0,now-previous.time)/20.);
        boolean high=value>=Exposure.REFERENCE;
        if(previous.time!=now || !pockets.containsKey(key)){
            pockets.remove(key);
            pockets.put(key,new Cell(now,value));
            if(pockets.size()>4096)pockets.remove(pockets.keySet().iterator().next());
            setDirty();
        }
        return new Reading(value,fan,fan && previous.value>=Exposure.REFERENCE && !high);
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider r){
        pockets.forEach((k,v)->tag.putLongArray(k.toString(),new long[]{v.time,Double.doubleToLongBits(v.value)}));
        return tag;
    }
    static RoomAir load(CompoundTag tag,HolderLookup.Provider r){
        var state=new RoomAir();
        for(String key:tag.getAllKeys()){
            var a=tag.getLongArray(key);
            if(a.length!=2)continue;
            double value=Double.longBitsToDouble(a[1]);
            if(!Double.isFinite(value)||value<0)continue;
            try{state.pockets.put(Long.parseLong(key),new Cell(Math.max(0,a[0]),value));}
            catch(NumberFormatException malformed){continue;}
            if(state.pockets.size()==4096)break;
        }
        return state;
    }
}
