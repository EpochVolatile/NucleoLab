package com.nucleolab.hv;

import com.nucleolab.command.PlannedPlacement;
import com.nucleolab.physics.hvgrid.Transmission;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * One dimension owns each span exactly once. A cut does not need to load the other
 * end. Only purchased wire is salvageable. No block entity stores a second refund.
 */
public final class LineLedger extends SavedData {
    private final Map<BlockPos,List<Span>> sockets=new HashMap<>();
    public static LineLedger get(ServerLevel l){
        return l.getDataStorage().computeIfAbsent(new Factory<>(LineLedger::new,LineLedger::read,null),"nucleolab_overhead");
    }
    private static LineLedger read(CompoundTag n,HolderLookup.Provider lookup){
        var d=new LineLedger();
        for(var entry:n.getList("spans",Tag.TAG_COMPOUND)){
            var v=(CompoundTag)entry;
            var span=new Span(BlockPos.of(v.getLong("a")),BlockPos.of(v.getLong("b")),
                    Direction.from2DDataValue(v.getInt("first")),Direction.from2DDataValue(v.getInt("second")),v.getBoolean("paid"));
            if(span.inRange()&&span.aligned()&&d.canAdd(span).equals("ok"))d.add(span);
        }
        return d;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        var rows=new ListTag();
        sockets.forEach((p,list)->{for(var edge:list)if(edge.a.equals(p)){
            var row=new CompoundTag();
            row.putLong("a",edge.a.asLong());row.putLong("b",edge.b.asLong());
            row.putInt("first",edge.first.get2DDataValue());row.putInt("second",edge.second.get2DDataValue());
            row.putBoolean("paid",edge.paid);
            rows.add(row);
        }});
        n.put("spans",rows);return n;
    }
    public List<Span> links(BlockPos p){return List.copyOf(sockets.getOrDefault(p,List.of()));}
    private void add(Span span){
        sockets.computeIfAbsent(span.a,k->new ArrayList<>()).add(span);
        sockets.computeIfAbsent(span.b,k->new ArrayList<>()).add(span);
    }
    Set<BlockPos> circuit(BlockPos root){
        var seen=new LinkedHashSet<BlockPos>();
        var todo=new ArrayDeque<BlockPos>();
        todo.add(root);
        while(!todo.isEmpty()){
            var at=todo.removeFirst();
            if(!seen.add(at))continue;
            for(var e:links(at))todo.addLast(e.other(at));
        }
        return seen;
    }
    private String canAdd(Span s){
        if(links(s.a).size()>=2||links(s.b).size()>=2)return "full";
        var prior=circuit(s.a);
        if(prior.contains(s.b))return "loop";
        if(prior.size()+circuit(s.b).size()>Transmission.MAX_TOWERS)return "limit";
        // Two incoming runs on the same side would occupy the very same insulators.
        for(var p:List.of(s.a,s.b))for(var old:links(p)){
            var x=old.other(p).subtract(p);var y=s.other(p).subtract(p);
            if(x.getX()*y.getX()+x.getZ()*y.getZ()>0)return "alignment";
        }
        return "ok";
    }
    public String connect(ServerLevel world,BlockPos from,BlockPos to,ServerPlayer user,boolean paid){
        if(from.equals(to))return "loop";
        for(var p:List.of(from,to)){
            if(!world.isLoaded(p))return "sleep";
            if(!(world.getBlockEntity(p) instanceof LineEntity unit)||unit.kind()!=LineShape.Kind.PYLON
                    ||!unit.intact(world))return "pylon";
            if(user!=null && (user.serverLevel()!=world||!user.mayBuild()||!Access.write(user,p)
                    ||PlannedPlacement.reserved(world,p)))return "denied";
        }
        var a=(LineEntity)world.getBlockEntity(from);
        var b=(LineEntity)world.getBlockEntity(to);
        var s=new Span(from,to,a.front(),b.front(),paid);
        if(!s.inRange())return "range";
        if(!s.aligned())return "alignment";
        String result=canAdd(s);
        if(!result.equals("ok"))return result;
        result=s.inspect(world);
        if(!result.equals("ok"))return result;
        add(s);setDirty();
        a.refresh();b.refresh();
        return "ok";
    }
    void cut(ServerLevel world,BlockPos pos){
        var taken=sockets.remove(pos);
        if(taken==null)return;
        setDirty();
        for(var s:taken){
            var remote=s.other(pos);
            var row=sockets.get(remote);
            row.remove(s);
            if(row.isEmpty())sockets.remove(remote);
            if(world.isLoaded(remote)&&world.getBlockEntity(remote) instanceof LineEntity partner)partner.refresh();
            if(s.paid)Block.popResource(world,pos,HighVoltage.SPOOL.toStack());
        }
    }
}
