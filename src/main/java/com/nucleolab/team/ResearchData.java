package com.nucleolab.team;

import java.util.*;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Shared membership, with exact, dimension-qualified interlock positions.
 * Closed facilities stay protected even if the chunk containing their console unloads. */
public final class ResearchData extends SavedData {
    public final Roster roster=new Roster();
    final Map<UUID,com.nucleolab.physics.progression.Honours> personal=new HashMap<>();
    public final CompoundTag services=new CompoundTag();
    private static ListTag writeSet(com.nucleolab.physics.progression.Honours h){
        var list=new ListTag();
        h.entries().stream().sorted().forEach(s->list.add(StringTag.valueOf(s)));
        return list;
    }
    public record Lock(String world,long host,UUID owner,String label,AccessPolicy policy,long[] members) {}
    private final Map<String,Long2ObjectOpenHashMap<Lock>> index=new HashMap<>();
    private final Set<Lock> locks=new LinkedHashSet<>();
    public static ResearchData get(ServerLevel l){
        return l.getServer().overworld().getDataStorage().computeIfAbsent(
                new Factory<>(ResearchData::new,ResearchData::load,null),"nucleolab_research");
    }
    static String dimension(ServerLevel l){return l.dimension().location().toString();}
    Lock at(ServerLevel l,BlockPos pos){
        var map=index.get(dimension(l));
        return map==null?null:map.get(pos.asLong());
    }
    private void add(Lock lock){
        locks.add(lock);
        var map=index.computeIfAbsent(lock.world,k->new Long2ObjectOpenHashMap<>());
        map.put(lock.host,lock);
        for(long pos:lock.members)map.put(pos,lock);
    }
    void remove(Lock lock) {
        if(lock==null || !locks.remove(lock))return;
        var map=index.get(lock.world);
        map.remove(lock.host,lock);
        for(long p:lock.members)map.remove(p,lock);
        setDirty();
    }
    boolean update(Lock old,Lock next) {
        if(next.policy!=AccessPolicy.PUBLIC) {
            var map=index.get(next.world);
            if(map!=null)for(long p:next.members){
                var occupied=map.get(p);
                if(occupied!=null && occupied!=old)return false;
            }
        }
        remove(old);
        if(next.policy!=AccessPolicy.PUBLIC)add(next);
        setDirty();
        return true;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registry){
        tag.put("services",services.copy());
        var credits=new CompoundTag();
        personal.forEach((id,h)->credits.put(id.toString(),writeSet(h)));
        tag.put("personal",credits);
        var groups=new ListTag();
        for(var team:roster.all()){
            var t=new CompoundTag();
            t.putString("name",team.name());
            t.put("honours",writeSet(team.history));
            t.put("exhibits",team.exhibits.copy());
            t.putUUID("lead",team.lead());
            var members=new CompoundTag();
            team.members().forEach((id,label)->members.putString(id.toString(),label));
            t.put("members",members);
            var invited=new ListTag();
            for(var id:team.invited())invited.add(NbtUtils.createUUID(id));
            t.put("invited",invited);
            groups.add(t);
        }
        tag.put("teams",groups);
        var entries=new ListTag();
        for(var lock:locks){
            var row=new CompoundTag();
            row.putString("world",lock.world);
            row.putLong("host",lock.host);
            row.putUUID("owner",lock.owner);
            row.putString("label",lock.label);
            row.putString("policy",lock.policy.name());
            row.putLongArray("members",lock.members);
            entries.add(row);
        }
        tag.put("facilities",entries);
        return tag;
    }
    public static ResearchData load(CompoundTag tag,HolderLookup.Provider registry){
        var d=new ResearchData();
        d.services.merge(tag.getCompound("services"));
        var credits=tag.getCompound("personal");
        for(String id:credits.getAllKeys()){
            var h=new com.nucleolab.physics.progression.Honours();
            for(var s:credits.getList(id,Tag.TAG_STRING))h.add(s.getAsString());
            try{d.personal.put(UUID.fromString(id),h);}
            catch(IllegalArgumentException malformed){ /* Keep the other players' entries. */ }
        }
        for(var row:tag.getList("teams",Tag.TAG_COMPOUND)){
            var t=(CompoundTag)row;
            if(!t.hasUUID("lead")||t.getString("name").isBlank())continue;
            Map<UUID,String> names=new LinkedHashMap<>();
            var members=t.getCompound("members");
            for(String k:members.getAllKeys()){
                try{names.put(UUID.fromString(k),members.getString(k));}
                catch(IllegalArgumentException malformed){ /* Ignore only the unidentifiable member. */ }
            }
            var invites=new ArrayList<UUID>();
            for(var entry:t.getList("invited",Tag.TAG_INT_ARRAY))
                if(((IntArrayTag)entry).size()==4)invites.add(NbtUtils.loadUUID(entry));
            if(d.roster.team(t.getUUID("lead"))!=null)continue;
            d.roster.restore(t.getString("name"),t.getUUID("lead"),names,invites);
            var team=d.roster.team(t.getUUID("lead"));
            if(team!=null){
                for(var s:t.getList("honours",Tag.TAG_STRING))team.history.add(s.getAsString());
                team.exhibits.merge(t.getCompound("exhibits"));
            }
        }
        for(var value:tag.getList("facilities",Tag.TAG_COMPOUND)){
            var t=(CompoundTag)value;
            if(!t.contains("host",Tag.TAG_LONG)||t.getString("world").isBlank())continue;
            AccessPolicy policy;
            try{policy=AccessPolicy.valueOf(t.getString("policy"));}
            catch(IllegalArgumentException unknown){policy=AccessPolicy.PRIVATE;}
            // Retain a private lock for operator recovery when the owner is unreadable.
            boolean known=t.hasUUID("owner");
            d.add(new Lock(t.getString("world"),t.getLong("host"),known?t.getUUID("owner"):new UUID(0,0),
                    t.getString("label"),known?policy:AccessPolicy.PRIVATE,t.getLongArray("members")));
        }
        return d;
    }
}
