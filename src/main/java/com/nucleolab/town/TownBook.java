package com.nucleolab.town;
import com.nucleolab.team.*;

import com.nucleolab.climate.*;
import com.nucleolab.light.LightPoint;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.climate.*;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import static com.nucleolab.climate.ClimateContent.Kind.*;
import static com.nucleolab.physics.climate.TownEvolution.*;
import static com.nucleolab.town.Town.*;

public final class TownBook extends SavedData {
    public record Reading(State state,Services services,Need need,long time,long reviewUntil) {
        public Grade active(){return state.active(need);}
        public Component first(){return text("status",grade(state.grade()),state.percent());}
        public Component second(){
            if(reviewUntil>time)return text("recheck");
            if(need!=Need.READY)return text("need."+need.ordinal());
            return text("ready",services.adults(),String.format(Locale.ROOT,"%.1f",services.pm()));
        }
    }
    private static final Services EMPTY=new Services(0,false,0,false,false,false);
    private final Map<BlockPos,State> saved=new HashMap<>();
    // Live evidence is transient. Neighbours must be measured again after loading a world.
    private final Map<Long,Map<BlockPos,Reading>> live=new HashMap<>();
    public static TownBook get(ServerLevel world){
        return world.getDataStorage().computeIfAbsent(new Factory<>(TownBook::new,TownBook::load,null),"nucleolab_towns");
    }
    private static boolean complete(ServerLevel l,BlockPos p){
        for(int x=(p.getX()-RADIUS)>>4;x<=(p.getX()+RADIUS)>>4;x++)
            for(int z=(p.getZ()-RADIUS)>>4;z<=(p.getZ()+RADIUS)>>4;z++)
                if(l.getChunkSource().getChunkNow(x,z)==null)return false;
        return true;
    }
    private static boolean in(BlockPos center,BlockPos q){return center.distSqr(q)<=RADIUS*RADIUS;}
    public static boolean eligible(ServerLevel l,BlockPos p){
        return l.dimension()==Level.OVERWORLD&&l.isLoaded(p)&&l.getBlockState(p).is(PODIUM.get());
    }
    public State progress(BlockPos p){return saved.getOrDefault(p,START);}
    private Reading sleeping(BlockPos p,long now){return new Reading(progress(p),EMPTY,Need.SLEEP,now,0);}
    public Reading reading(ServerLevel l,BlockPos p){
        var group=live.get(ChunkPos.asLong(p));
        var observation=group==null?null:group.get(p);
        long now=l.getGameTime();
        return observation!=null&&observation.time<=now&&observation.time+INTERVAL>=now&&eligible(l,p)
                &&(observation.need==Need.SLEEP||complete(l,p))?observation:sleeping(p,now);
    }
    public void remove(BlockPos p,boolean demolished){
        var group=live.get(ChunkPos.asLong(p));
        if(group!=null){
            group.remove(p);
            if(group.isEmpty())live.remove(ChunkPos.asLong(p));
        }
        if(demolished&&saved.remove(p)!=null)setDirty();
    }
    /** Resolve overlaps once. Prefer an operating school, then the nearest, then coordinates. */
    public BlockPos center(ServerLevel l,BlockPos pos){
        if(l.dimension()!=Level.OVERWORLD||live.isEmpty())return null;
        BlockPos best=null;int bestGrade=-1;double distance=Double.MAX_VALUE;
        for(int x=(pos.getX()-RADIUS)>>4;x<=(pos.getX()+RADIUS)>>4;x++)
            for(int z=(pos.getZ()-RADIUS)>>4;z<=(pos.getZ()+RADIUS)>>4;z++){
                var group=live.get(ChunkPos.asLong(x,z));
                if(group==null)continue;
                for(var p:group.keySet()){
                    if(!in(p,pos)||!eligible(l,p))continue;
                    var grade=reading(l,p).active().ordinal();
                    double d=pos.distSqr(p);
                    if(grade>bestGrade||grade==bestGrade&&(d<distance||d==distance&&p.compareTo(best)<0)){
                        best=p;bestGrade=grade;distance=d;
                    }
                }
            }
        return best;
    }
    public Grade gradeAt(ServerLevel l,BlockPos pos){
        var p=center(l,pos);
        return p==null?Grade.VILLAGE:reading(l,p).active();
    }
    public double farmBonus(ServerLevel l,BlockPos pos){
        var p=center(l,pos);
        if(p==null)return 0;
        return cropChance(reading(l,p).active(),l.getBlockEntity(p) instanceof ClimateUnit school&&school.irrigation()>0);
    }
    /** A confirmed municipal run refreshes a day's irrigation without accumulating extra days. */
    public static void irrigate(ServerPlayer user,com.nucleolab.civ22.NuclearCogenerationBlockEntity plant){
        var l=user.serverLevel();
        if(l.dimension()!=Level.OVERWORLD||plant.getLevel()!=l||!plant.monumentalScale()
                ||!plant.evaluate().safeZeroBqDelivery()||!Access.write(user,plant))return;
        int served=0;
        for(var be:ClimateEvents.nearby(l,plant.getBlockPos(),WATER_RADIUS)){
            if(be instanceof ClimateUnit school&&school.kind==PODIUM&&school.getBlockPos().distSqr(plant.getBlockPos())<=WATER_RADIUS*WATER_RADIUS
                    &&Access.mayConnect(school,plant.getBlockPos())&&Access.mayConnect(plant,school.getBlockPos())
                    &&Access.write(user,school)){
                school.receiveWater();
                served++;
            }
        }
        if(served>0)user.sendSystemMessage(text("dispatch",served));
    }

    /** Inspect only loaded services. A paused village grants no bonus and loses no progress. */
    public Reading inspect(ServerLevel l,ClimateUnit school){
        var p=school.getBlockPos();long now=l.getGameTime();
        if(school.kind!=PODIUM||!eligible(l,p)||l.getBlockEntity(p)!=school)return sleeping(p,now);
        var group=live.computeIfAbsent(ChunkPos.asLong(p),k->new HashMap<>());
        var last=group.get(p);
        if(last!=null&&now>=last.time&&now-last.time<INTERVAL)return last;
        if(!complete(l,p)){
            var sleep=sleeping(p,now);group.put(p,sleep);return sleep;
        }
        var people=l.getEntitiesOfClass(Villager.class,new AABB(p).inflate(RADIUS),
                v->v.isAlive()&&!v.isBaby()&&in(p,v.blockPosition()));
        var climate=ClimateData.get(l);
        int boilers=0,district=0;
        boolean care=false,lights=false,coal=false;
        double pm=climate.pm(l,p);
        for(var v:people)pm=Math.max(pm,climate.pm(l,v.blockPosition()));
        for(var be:ClimateEvents.nearby(l,p,RADIUS)){
            var q=be.getBlockPos();
            if(!in(p,q))continue;
            if(be instanceof ClimateUnit c){
                if(c.kind==BOILER){
                    boilers++;
                    pm=Math.max(pm,climate.pm(l,q));
                    if(c.formal()&&Access.mayConnect(school,q))district++;
                }else if(c.kind==GENERATOR&&c.burning())coal=true;
            }else if(be instanceof Station.Unit u&&Access.mayConnect(school,q)){
                if(u.getBlockState().is(Clinic.FAN.get()))care|=u.powered();
                if(u.getBlockState().is(Clinic.DESK.get())&&people.stream().anyMatch(v->
                        Screening.doctor(v)&&v.blockPosition().closerThan(q,12)))
                    care|=people.stream().anyMatch(v->v.getData(Clinic.HEALTH).screened());
            }else if(be instanceof LightPoint lamp&&lamp.certified(now)&&Access.mayConnect(school,q))lights=true;
        }
        boolean clear=!ClimateData.enabled()||climate.stage()==Atmosphere.Stage.CLEAR;
        var facts=new Services(people.size(),boilers>0&&boilers==district&&!coal&&!Community.protest(l,p)&&!Community.setback(l,p),
                ClimateData.enabled()?pm:0,clear,care&&!Community.overdue(l,p),lights);
        var prior=progress(p);
        // A prepaid lamp can have 50 ticks left when the server restarts. Wait for
        // a new receipt before charging the town for failure. No bonus during review.
        long reviewUntil=0;
        if(prior.points()>0&&facts.need()!=Need.READY){
            boolean resuming=last==null||now-last.time>INTERVAL||last.need==Need.SLEEP&&last.reviewUntil==0;
            long until=resuming?now+2L*INTERVAL:last.reviewUntil;
            if(now<until)reviewUntil=until;
        }
        var need=reviewUntil>now?Need.SLEEP:facts.need();
        var next=prior.next(need);
        var result=new Reading(next,facts,need,now,reviewUntil);
        group.put(p.immutable(),result);
        if(!prior.equals(next)){
            if(next.points()==0)saved.remove(p);
            else saved.put(p.immutable(),next);
            setDirty();
        }
        boolean promoted=next.grade().ordinal()>prior.grade().ordinal();
        if(promoted){
            for(var v:people)l.broadcastEntityEvent(v,(byte)14);
            l.sendParticles(ParticleTypes.HAPPY_VILLAGER,p.getX()+.5,p.getY()+1.5,p.getZ()+.5,24,1,.5,1,0);
        }
        if(result.active()!=Grade.VILLAGE&&(promoted||last==null||last.active()!=result.active()
                ||Math.floorMod(now+p.asLong(),200)==0)){
            for(var user:l.players())if(in(p,user.blockPosition())&&Access.view(user,school)){
                recognize(user,result.active());
                if(promoted)user.sendSystemMessage(text("promote",grade(next.grade())));
            }
        }
        return result;
    }
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){
        ListTag sites=new ListTag();
        saved.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry->{
            var value=entry.getValue();var row=new CompoundTag();
            row.putLong("center",entry.getKey().asLong());row.putInt("points",value.points());
            row.putString("grade",value.grade().name());sites.add(row);
        });
        n.put("schools",sites);return n;
    }
    public static TownBook load(CompoundTag n,HolderLookup.Provider lookup){
        var book=new TownBook();
        for(var tag:n.getList("schools",Tag.TAG_COMPOUND)){
            var row=(CompoundTag)tag;
            if(!row.contains("center")||row.getInt("points")<=0)continue;
            var g=Arrays.stream(Grade.values()).filter(v->v.name().equals(row.getString("grade")))
                    .findFirst().orElse(Grade.VILLAGE);
            book.saved.put(BlockPos.of(row.getLong("center")),new State(row.getInt("points"),g));
        }
        return book;
    }
}
