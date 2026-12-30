package com.nucleolab.team;

import com.nucleolab.guide.*;
import com.nucleolab.climate.ClimateData;
import com.nucleolab.museum.*;
import com.nucleolab.physics.progression.Honours;
import com.nucleolab.physics.safety.Defence;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.*;

/** Derived shared permissions. Never copy a teammate's records back into vanilla advancements or inventory. */
public final class Collective {
    private Collective(){}
    public static Component text(String k,Object... args){return Component.translatable("progression.nucleolab."+k,args);}
    static Honours own(ResearchData d,UUID id){return d.personal.computeIfAbsent(id,k->new Honours());}
    public static Honours ledger(ServerLevel l, UUID id){
        var d=ResearchData.get(l);
        var team=d.roster.team(id);
        return team!=null&&Progression.share.getAsBoolean()?team.history:own(d,id);
    }
    public static boolean benefit(BlockEntity be,int wing){
        if(!Progression.exhibits.getAsBoolean()||!(be.getLevel() instanceof ServerLevel l))return false;
        var id=Access.holder(be);
        return id!=null&&(ledger(l,id).wings()&wing)!=0;
    }
    public static boolean benefit(ServerPlayer p,int wing){
        return p!=null&&Progression.exhibits.getAsBoolean()&&(ledger(p.serverLevel(),p.getUUID()).wings()&wing)!=0;
    }
    public static net.minecraft.nbt.Tag exhibit(ServerPlayer p,Piece kind){
        var t=ResearchData.get(p.serverLevel()).roster.team(p.getUUID());
        return t==null||!Progression.share.getAsBoolean()?null:t.exhibits.get(kind.id());
    }
    public static int best(ServerPlayer p,Defence.Case c){
        var h=ledger(p.serverLevel(),p.getUUID());
        for(int grade=3;grade>0;grade--)if(h.has("drill/"+c.id()+"/"+grade))return grade;
        return Archive.best(p,c);
    }
    private static boolean capture(ServerPlayer p,Honours h){
        var data=p.getData(GuideContent.DISCOVERY);
        int old=h.entries().size();
        data.discoveredNuclides().forEach(id->h.add("nuclide/"+id));
        data.completedExperiments().forEach(id->h.add("exp/"+id));
        data.unlockedArticles().forEach(id->h.add("article/"+id));
        if(p.hasData(GuideContent.QUIZ))p.getData(GuideContent.QUIZ).solved().forEach(id->h.add("quiz/"+id));
        int lessons=ClimateData.get(p.serverLevel()).study(p.getUUID());
        for(int bit=1;bit<=8;bit*=2)if((lessons&bit)!=0)h.add("lesson/"+bit);
        var file=p.getData(Museum.ARCHIVE);
        for(String id:file.getCompound("measurements").getAllKeys())h.add("collection/"+id);
        for(var c:Defence.Case.values())for(int i=1;i<=Archive.best(p,c);i++)h.add("drill/"+c.id()+"/"+i);
        return h.entries().size()!=old;
    }
    public static void criteria(ServerPlayer p,Set<String> criteria){
        var d=ResearchData.get(p.serverLevel());
        var mine=own(d,p.getUUID());
        boolean added=false;
        for(String key:criteria)added|=mine.add(key);
        if(added)d.setDirty();
    }
    private static boolean combine(Honours h){
        boolean changed=false;
        for(var e:Experiment.values()){
            if(h.has("exp/"+e.id))continue;
            boolean complete=true;
            for(String key:e.criteria){
                if(e==Experiment.MONUMENTAL_AND_QUIZ_MASTERY&&key.equals("physics_quiz_pass")&&h.count("quiz")>=3)continue;
                if(!h.has("criterion/"+e.id+"/"+key)){complete=false;break;}
            }
            if(complete){
                changed|=h.add("exp/"+e.id);
                h.add("article/"+e.article);
            }
        }
        return changed;
    }
    public static Honours refresh(ServerPlayer p){return record(p,null);}
    public static Honours record(ServerPlayer p,String event){
        var l=p.serverLevel();
        var d=ResearchData.get(l);
        var id=p.getUUID();
        var mine=own(d,id);
        var team=d.roster.team(id);
        boolean changed=capture(p,mine);
        if(event!=null)changed|=mine.add(event);
        boolean merged=team!=null&&Progression.share.getAsBoolean()&&team.history.merge(mine);
        if(team!=null&&Progression.share.getAsBoolean()){
            var display=p.getData(Museum.ARCHIVE).getCompound("measurements");
            for(var key:display.getAllKeys())if(!team.exhibits.contains(key)){
                team.exhibits.put(key,display.get(key).copy());merged=true;
            }
            if(merged)combine(team.history);
        }
        if(changed||merged)d.setDirty();
        var book=ledger(l,id);
        if((changed||merged)&&event!=null)GuideProgress.sync(p,false);
        if(merged){
            for(var member:team.members().keySet()){
                var other=l.getServer().getPlayerList().getPlayer(member);
                if(other==null)continue;
                other.displayClientMessage(text("gain",p.getGameProfile().getName(),book.points(),book.rank()),true);
                if(other!=p)GuideProgress.sync(other,false);
            }
        }
        return book;
    }
    public static PlayerDiscoveryData view(ServerPlayer p,PlayerDiscoveryData local){
        var h=refresh(p);
        if(!Progression.share.getAsBoolean()||ResearchData.get(p.serverLevel()).roster.team(p.getUUID())==null)return local;
        var sharedExperiments=h.ids("exp");
        return new PlayerDiscoveryData(h.ids("nuclide"),sharedExperiments,h.ids("article"),local.discoveredParticles(),
            local.deflections(),local.standardModel(),local.reactorArchetypes(),local.fusionArchetypes(),local.detectorArchetypes());
    }
    public static String summary(ServerPlayer p){
        var l=p.serverLevel();var d=ResearchData.get(l);
        var book=ledger(l,p.getUUID());
        var team=d.roster.team(p.getUUID());
        StringBuilder result=new StringBuilder();
        result.append(Integer.bitCount(book.lessons())).append(" ").append(book.points()).append(" ").append(book.rank())
            .append(" ").append(book.count("quiz")).append(" ").append(book.count("collection")).append(" ").append(Progression.exhibits.getAsBoolean()?book.wings():0)
            .append(" ").append(book.count("care")).append(" ").append(book.count("works")).append(" ").append(book.count("drill"));
        var members=team==null||!Progression.share.getAsBoolean()?Map.of(p.getUUID(),p.getGameProfile().getName()):team.members();
        for(var e:members.entrySet()){
            if(result.length()>7200)break;
            var h=own(d,e.getKey());
            result.append("\n").append(e.getValue()).append(" ").append(h.points()).append(" ").append(h.count("exp"))
                .append(" ").append(h.count("care")).append(" ").append(h.count("works")).append(" ").append(h.count("quiz"));
        }
        return result.toString();
    }
    public static List<Component> lines(String encoded){
        var rows=new ArrayList<Component>();
        if(encoded.isEmpty())return rows;
        String[] lines=encoded.split("\n"),a=lines[0].split(" ");
        rows.add(text("rank",a[0],a[1],a[2]));
        int tier=Integer.parseInt(a[2]);
        rows.add(text("tier",tier,tier*2,tier>=2?"◆":"◇"));
        rows.add(text("tally",a[3],a[4],a[6],a[7],a[8]));
        int wings=Integer.parseInt(a[5]);
        for(int bit=1;bit<=16;bit*=2)rows.add(text("wing"+bit,(wings&bit)>0?"◆":"◇"));
        for(int i=1;i<lines.length;i++)rows.add(text("member",(Object[])lines[i].split(" ")));
        return rows;
    }
    public static void info(ServerPlayer p){
        var book=refresh(p);
        p.sendSystemMessage(text("research",book.count("exp"),book.count("nuclide")));
        lines(summary(p)).forEach(p::sendSystemMessage);
    }
    public static void rosterChanged(ServerPlayer p,Roster.Team previous,UUID selected){
        var l=p.serverLevel();var d=ResearchData.get(l);
        var ids=new LinkedHashSet<UUID>();ids.add(p.getUUID());if(selected!=null)ids.add(selected);
        var next=d.roster.team(p.getUUID());
        if(next!=null){
            ids.addAll(next.members().keySet());
            if(Progression.share.getAsBoolean()){
                for(var id:ids)if(next.members().containsKey(id))next.history.merge(own(d,id));
                combine(next.history);
                d.setDirty();
            }
        }
        if(previous!=null)ids.addAll(previous.members().keySet());
        refresh(p);
        for(var id:ids){
            var user=id.equals(p.getUUID())?p:l.getServer().getPlayerList().getPlayer(id);
            if(user!=null)GuideProgress.sync(user,false);
        }
    }
}
