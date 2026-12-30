package com.nucleolab.team;

import java.util.*;
import java.util.regex.Pattern;

/** Stable player identities. Names are labels, never bearer credentials. */
public final class Roster {
    public static final class Team {
        private final String name;
        final com.nucleolab.physics.progression.Honours history=new com.nucleolab.physics.progression.Honours();
        final net.minecraft.nbt.CompoundTag exhibits=new net.minecraft.nbt.CompoundTag();
        private UUID lead;
        private final Map<UUID,String> members=new LinkedHashMap<>();
        private final Set<UUID> invited=new HashSet<>();
        public Team(String name,UUID lead) { this.name=name;this.lead=lead; }
        public String name() { return name; }
        public UUID lead() { return lead; }
        public Map<UUID,String> members() { return Collections.unmodifiableMap(members); }
        Set<UUID> invited() { return Collections.unmodifiableSet(invited); }
        public UUID named(String value) {
            for(var member:members.entrySet())if(member.getValue().equalsIgnoreCase(value))return member.getKey();
            return null;
        }
    }
    public enum Result { OK, INVALID, TAKEN, MEMBER, LEADER, UNKNOWN, INVITATION, TRANSFER, SELF, NO_TEAM, LIMIT }
    private final Map<String,Team> teams=new LinkedHashMap<>();
    private final Map<UUID,Team> membership=new HashMap<>();
    private static final Pattern NAME=Pattern.compile("[\\p{L}\\p{N}_-]{1,24}");
    private static String key(String name){return name.toLowerCase(Locale.ROOT);}
    Collection<Team> all(){return Collections.unmodifiableCollection(teams.values());}
    public Team team(UUID id){return membership.get(id);}
    public boolean together(UUID a,UUID b){return team(a)!=null && team(a)==team(b);}
    public boolean rename(UUID id,String newName) {
        var t=team(id);
        return t!=null && !newName.equals(t.members.put(id,newName));
    }
    void restore(String label,UUID lead,Map<UUID,String> people,Collection<UUID> invitations) {
        if(!people.containsKey(lead)||teams.containsKey(key(label)))return;
        var t=new Team(label,lead);
        teams.put(key(label),t);
        t.members.putAll(people);
        t.invited.addAll(invitations);
        people.keySet().forEach(id->membership.put(id,t));
    }
    public Result create(UUID id,String player,String label) {
        if(!NAME.matcher(label).matches())return Result.INVALID;
        if(team(id)!=null)return Result.MEMBER;
        if(teams.containsKey(key(label)))return Result.TAKEN;
        restore(label,id,Map.of(id,player),List.of());
        forgetInvites(id);
        return Result.OK;
    }
    public Result invite(UUID leader,UUID other) {
        var t=team(leader);
        if(t==null||!t.lead.equals(leader))return Result.LEADER;
        if(team(other)!=null)return Result.MEMBER;
        if(t.invited.size()>=128 && !t.invited.contains(other))return Result.LIMIT;
        t.invited.add(other);
        return Result.OK;
    }
    private void forgetInvites(UUID id){for(var t:teams.values())t.invited.remove(id);}
    public Result accept(UUID id,String player,String label) {
        if(team(id)!=null)return Result.MEMBER;
        var t=teams.get(key(label));
        if(t==null||!t.invited.contains(id))return Result.INVITATION;
        forgetInvites(id);
        t.members.put(id,player);membership.put(id,t);
        return Result.OK;
    }
    public Result manage(UUID caller,UUID target,boolean transfer){
        var t=team(caller);
        if(t==null||!t.lead.equals(caller))return Result.LEADER;
        if(caller.equals(target))return Result.SELF;
        if(target==null||team(target)!=t)return Result.UNKNOWN;
        if(transfer){t.lead=target;t.invited.clear();}
        else { t.members.remove(target);membership.remove(target); }
        return Result.OK;
    }
    public Result leave(UUID id){
        var t=team(id);
        if(t==null)return Result.NO_TEAM;
        if(t.lead.equals(id)){
            if(t.members.size()>1)return Result.TRANSFER;
            teams.remove(key(t.name));
        }
        membership.remove(id);t.members.remove(id);
        return Result.OK;
    }
}
