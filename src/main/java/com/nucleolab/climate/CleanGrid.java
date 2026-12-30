package com.nucleolab.climate;

import com.nucleolab.NucleoLab;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.attachment.AttachmentType;

/** Level-local live endpoints. Rebuilt from saved consumer positions, never chunk tickets.
 * Distribute new production before a neighboring buffer consumes the entire pulse. */
public final class CleanGrid {
    public static final java.util.function.Supplier<AttachmentType<CleanGrid>> INDEX=
        NucleoLab.ATTACHMENTS.register("thermal_links",()->AttachmentType.builder(CleanGrid::new).build());
    static void init() {}
    private final Map<BlockPos,LinkedHashSet<ClimateUnit>> lines=new HashMap<>();

    void add(BlockPos source,ClimateUnit unit){
        lines.computeIfAbsent(source,p->new LinkedHashSet<>()).add(unit);
    }
    void remove(BlockPos source,ClimateUnit unit){
        var set=lines.get(source);
        if(set!=null && set.remove(unit) && set.isEmpty())lines.remove(source);
    }
    public static int dispatch(ServerLevel l,BlockPos source,int available){
        if(available<=0 || !l.hasData(INDEX))return available;
        var set=l.getData(INDEX).lines.get(source);
        if(set==null || set.isEmpty())return available;
        int n=0;
        for(var u:set)if(u.demand()>0)n++;
        if(n==0)return available;
        var first=set.iterator().next();
        int left=available;
        for(var u:set){
            if(u.demand()<=0)continue;
            int share=Math.ceilDiv(left,n--);
            int accepted=u.accept(share);u.receipt(source,accepted);left-=accepted;
            if(left==0)break;
        }
        set.remove(first);set.add(first);
        return left;
    }
}
