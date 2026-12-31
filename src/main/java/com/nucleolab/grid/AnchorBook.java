package com.nucleolab.grid;

import com.nucleolab.NucleoLab;
import com.nucleolab.server.Operations;
import com.nucleolab.team.ResearchData;
import com.nucleolab.team.Roster;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.*;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.chunk.*;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static com.nucleolab.grid.AnchorPolicy.State;
import static net.minecraft.commands.Commands.*;

/** Block tickets are disposable leases. After restart, recover from registrations, never from stale tickets. */
public final class AnchorBook extends SavedData {
    public static final TicketController TICKETS=new TicketController(NucleoLab.id("grid_anchor"),(level,helper)->{
        for(var owner:List.copyOf(helper.getBlockTickets().keySet()))helper.removeAllTickets(owner);
    });
    static void register(IEventBus bus){
        bus.addListener(AnchorBook::registerTickets);
        NeoForge.EVENT_BUS.addListener(AnchorBook::tick);
        NeoForge.EVENT_BUS.addListener(AnchorBook::stop);
    }
    private static void registerTickets(RegisterTicketControllersEvent event){event.register(TICKETS);}
    private static void tick(ServerTickEvent.Pre event) {
        var server=event.getServer();
        var data=get(server);
        if(!data.entries.isEmpty())data.update(server,id->server.getPlayerList().getPlayer(id)!=null,System.currentTimeMillis());
    }
    private static void stop(ServerStoppingEvent event){
        var server=event.getServer();
        for(var e:get(server).entries.values())e.lease(server.getLevel(e.key.world),-1);
    }
    record Site(ResourceKey<Level> world,BlockPos pos) {
        Site(ServerLevel l,BlockPos p){this(l.dimension(),p.immutable());}
    }
    static final class Entry {
        final Site key;
        final UUID owner;
        String label;
        long last;
        State permission=State.OFFLINE;
        boolean wake;
        int live=-1;
        Entry(Site key,UUID owner,String label,long last) {
            this.key=key;this.owner=owner;this.label=label;this.last=last;
        }
        void lease(ServerLevel l,int radius) {
            if(l==null||radius==live)return;
            var center=new ChunkPos(key.pos);
            int max=Math.max(live,radius);
            for(int x=-max;x<=max;x++)for(int z=-max;z<=max;z++) {
                int ring=Math.max(Math.abs(x),Math.abs(z));
                if((ring<=live)!=(ring<=radius))
                    TICKETS.forceChunk(l,key.pos,center.x+x,center.z+z,ring<=radius,true);
            }
            live=radius;
        }
        State state(){return permission==State.ACTIVE && live<0 ? State.NO_POWER : permission;}
    }
    private final Map<Site,Entry> entries=new LinkedHashMap<>();
    public static AnchorBook get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new Factory<>(AnchorBook::new,AnchorBook::load,null),"nucleolab_anchors");
    }
    Entry registration(ServerLevel l,BlockPos pos){return entries.get(new Site(l,pos));}
    public int tickets(ServerLevel level,BlockPos pos){
        var e=registration(level,pos);
        return e==null?0:AnchorPolicy.count(e.live);
    }
    static Component msg(String key,Object... values){return Component.translatable("ops.nucleolab.anchor."+key,values);}
    static Component status(State state){return msg(state.name().toLowerCase(Locale.ROOT));}
    public boolean space(ServerLevel l,UUID owner) {
        int personal=0,group=0;
        var r=ResearchData.get(l).roster;
        for(var e:entries.values()){
            if(e.owner.equals(owner))personal++;
            if(r.together(owner,e.owner))group++;
        }
        return personal<Operations.personal.getAsInt() && (r.team(owner)==null || group<Operations.group.getAsInt());
    }
    public boolean arm(ServerLevel l,BlockPos p,ServerPlayer owner) {
        if(!(l.getBlockEntity(p) instanceof AnchorEntity unit)
                || !owner.getUUID().equals(com.nucleolab.team.Access.holder(unit)))return false;
        var key=new Site(l,p);
        if(entries.containsKey(key))return false;
        if(!space(l,owner.getUUID())){
            owner.displayClientMessage(status(State.LIMIT),true);return false;
        }
        var e=new Entry(key,owner.getUUID(),owner.getGameProfile().getName(),System.currentTimeMillis());
        if(Operations.anchors.getAsBoolean())e.permission=State.ACTIVE;
        entries.put(key,e);
        setDirty();
        return true;
    }
    void remove(ServerLevel l,BlockPos p){
        var e=entries.remove(new Site(l,p));
        if(e!=null){e.lease(l,-1);setDirty();}
    }
    /** Called prior to block ticks, allowing both quota changes and fresh team logins to take effect. */
    void update(MinecraftServer server,Predicate<UUID> online,long now){
        var people=ResearchData.get(server.overworld()).roster;
        var perOwner=new HashMap<UUID,Integer>();
        var perTeam=new IdentityHashMap<Roster.Team,Integer>();
        var present=new IdentityHashMap<Roster.Team,Boolean>();
        Entry pending=null;
        for(var it=entries.values().iterator();it.hasNext();){
            var e=it.next();
            var l=server.getLevel(e.key.world);
            if(l==null)continue;
            var t=people.team(e.owner);
            boolean seen=t==null?online.test(e.owner):present.computeIfAbsent(t,k->k.members().keySet().stream().anyMatch(online));
            var who=server.getPlayerList().getPlayer(e.owner);
            if(who!=null && !e.label.equals(who.getGameProfile().getName())){
                e.label=who.getGameProfile().getName();setDirty();
            }
            if(seen){
                if(now/30000!=e.last/30000)setDirty();
                e.last=now;
            }
            int mine=perOwner.merge(e.owner,1,Integer::sum)-1;
            int group=t==null?-1:perTeam.merge(t,1,Integer::sum)-1;
            var before=e.permission;
            e.permission=AnchorPolicy.evaluate(Operations.anchors.getAsBoolean(),Operations.personal.getAsInt(),
                    Operations.group.getAsInt(),mine,group,seen,e.last,now,Operations.minutes.getAsInt());
            if(e.permission!=State.ACTIVE) {
                e.lease(l,-1);e.wake=false;
            } else if(before!=State.ACTIVE)e.wake=true;
            if(l.isLoaded(e.key.pos)){
                var block=l.getBlockEntity(e.key.pos);
                if(!(block instanceof AnchorEntity) || !e.owner.equals(com.nucleolab.team.Access.holder(block))){
                    e.lease(l,-1);it.remove();setDirty();continue;
                }
                if(l.getChunkSource().isPositionTicking(ChunkPos.asLong(e.key.pos)))e.wake=false;
            }
            if(e.wake && pending==null)pending=e;
        }
        if(pending!=null){
            // Only a known registration becoming eligible can wake its own chunk.
            // One attempt per transition, never poll or repeatedly load a dead power source.
            var level=server.getLevel(pending.key.world);
            var pos=pending.key.pos;
            pending.wake=false;
            if(level==null || !level.getWorldBorder().isWithinBounds(pos) || !level.isInWorldBounds(pos))return;
            level.getChunkAt(pos);
            if(level.getBlockEntity(pos) instanceof AnchorEntity unit &&
                    pending.owner.equals(com.nucleolab.team.Access.holder(unit)))unit.resume(level);
            else remove(level,pos);
        }
    }
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> commands(){
        return literal("anchors").requires(s->s.hasPermission(Operations.operator.getAsInt()))
                .then(literal("list").executes(c->get(c.getSource().getServer()).list(c.getSource())))
                .then(literal("clear").then(argument("owner",StringArgumentType.word())
                        .executes(c->get(c.getSource().getServer()).clear(c.getSource(),StringArgumentType.getString(c,"owner")))));
    }
    private int list(CommandSourceStack source){
        source.sendSuccess(()->msg("summary",entries.size(),entries.values().stream().mapToInt(e->AnchorPolicy.count(e.live)).sum()),false);
        for(var e:entries.values()) {
            var p=e.key.pos;
            source.sendSuccess(()->msg("row",e.label,e.key.world.location().toString(),p.getX(),p.getY(),p.getZ(),
                    status(e.state()),AnchorPolicy.count(e.live)),false);
        }
        return 1;
    }
    private int clear(CommandSourceStack source,String owner){
        int count=0;
        for(var it=entries.values().iterator();it.hasNext();){
            var e=it.next();
            if(!owner.equalsIgnoreCase("all") && !owner.equalsIgnoreCase(e.label)
                    && !e.owner.toString().equalsIgnoreCase(owner))continue;
            var l=source.getServer().getLevel(e.key.world);
            e.lease(l,-1);
            it.remove();count++;
            if(l!=null&&l.isLoaded(e.key.pos)&&l.getBlockEntity(e.key.pos) instanceof AnchorEntity a)a.signal(l,State.CLEARED);
        }
        int total=count;
        if(total>0)setDirty();
        source.sendSuccess(()->msg("removed",total),true);
        return total;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider provider){
        var list=new ListTag();
        for(var e:entries.values()){
            var row=new CompoundTag();
            row.putString("world",e.key.world.location().toString());
            row.putLong("pos",e.key.pos.asLong());
            row.putUUID("owner",e.owner);
            row.putString("label",e.label);
            row.putLong("last",e.last);
            list.add(row);
        }
        tag.put("entries",list);return tag;
    }
    public static AnchorBook load(CompoundTag tag,HolderLookup.Provider provider) {
        var d=new AnchorBook();
        for(var value:tag.getList("entries",Tag.TAG_COMPOUND)){
            var row=(CompoundTag)value;
            var world=ResourceLocation.tryParse(row.getString("world"));
            if(world==null||world.getPath().isBlank()||!row.hasUUID("owner")||!row.contains("pos",Tag.TAG_LONG))continue;
            var key=new Site(ResourceKey.create(Registries.DIMENSION,world),BlockPos.of(row.getLong("pos")));
            d.entries.put(key,new Entry(key,row.getUUID("owner"),row.getString("label"),row.getLong("last")));
        }
        return d;
    }
}
