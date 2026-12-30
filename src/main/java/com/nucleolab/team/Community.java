package com.nucleolab.team;

import com.nucleolab.climate.*;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import java.util.*;
import static com.nucleolab.climate.ClimateContent.Kind.*;

@EventBusSubscriber(modid="nucleolab")
public final class Community {
    private Community(){}
    private static CompoundTag rows(ServerLevel l,String kind){
        var root=ResearchData.get(l).services;
        String id=kind+"/"+ResearchData.dimension(l);
        if(!root.contains(id))root.put(id,new CompoundTag());
        return root.getCompound(id);
    }
    private static void add(ServerLevel l,String group,String key,BlockPos p,long delay){
        var records=rows(l,group);
        if(records.contains(key))return;
        var row=new CompoundTag();
        row.putLong("pos",p.asLong());row.putLong("due",l.getGameTime()+delay);
        records.put(key,row);ResearchData.get(l).setDirty();
    }
    public static void patient(Villager v,boolean sick){
        if(!(v.level() instanceof ServerLevel l))return;
        String id=v.getStringUUID();
        if(sick){
            add(l,"patient",id,v.blockPosition(),1200);
            var row=rows(l,"patient").getCompound(id);
            if(!BlockPos.of(row.getLong("pos")).closerThan(v.blockPosition(),16)){
                row.putLong("pos",v.blockPosition().asLong());ResearchData.get(l).setDirty();
            }
        }
        else if(rows(l,"patient").contains(id)){
            rows(l,"patient").remove(id);ResearchData.get(l).setDirty();
        }
    }
    public static boolean overdue(ServerLevel l,BlockPos p){
        if(!Progression.care.getAsBoolean())return false;
        var cases=rows(l,"patient");
        for(var k:cases.getAllKeys()){
            var row=cases.getCompound(k);
            if(l.getGameTime()>=row.getLong("due")&&BlockPos.of(row.getLong("pos")).closerThan(p,49))return true;
        }
        return false;
    }
    public static boolean setback(ServerLevel l,BlockPos p){
        if(!Progression.distance.getAsBoolean())return false;
        for(var be:ClimateEvents.nearby(l,p,24))
            if(be instanceof PlantReactorControllerBlockEntity&&be.getBlockPos().distSqr(p)<=576)return true;
        return false;
    }
    private static String debt(ServerLevel l,BlockPos p){
        var records=rows(l,"boiler");
        for(var k:records.getAllKeys()){
            var row=records.getCompound(k);
            if(row.getLong("pos")==p.asLong()||row.contains("site")&&row.getLong("site")==p.asLong())return k;
        }
        return null;
    }
    public static boolean protest(ServerLevel l,BlockPos p){
        if(!Progression.heating.getAsBoolean())return false;
        var records=rows(l,"boiler");
        for(var k:records.getAllKeys())if(BlockPos.of(records.getCompound(k).getLong("pos")).closerThan(p,33))return true;
        return false;
    }
    public static boolean residential(ServerLevel l,BlockPos p){
        return l.isVillage(p)||!l.getEntitiesOfClass(Villager.class,new AABB(p).inflate(24)).isEmpty()
            ||ClimateEvents.nearby(l,p,24).stream().anyMatch(b->b instanceof ClimateUnit u&&u.kind==PODIUM);
    }
    public static void broken(ServerLevel l,BlockPos p,ClimateUnit b){
        if(!Progression.heating.getAsBoolean()||b.formal()||debt(l,p)!=null||!residential(l,p))return;
        add(l,"boiler",Long.toString(p.asLong()),p,200);
        for(var user:l.players())if(user.blockPosition().closerThan(p,48))user.sendSystemMessage(Collective.text("cold"));
    }
    @SubscribeEvent public static void drops(BlockDropsEvent e){
        if(e.getLevel() instanceof ServerLevel l&&e.getState().is(BOILER.get())&&Progression.heating.getAsBoolean()
                &&(debt(l,e.getPos())!=null||e.getBlockEntity() instanceof ClimateUnit b&&!b.formal()&&residential(l,e.getPos())))
            e.getDrops().removeIf(it->it.getItem().is(BOILER.get().asItem()));
    }
    public static void takeover(ServerLevel l,BlockPos p){
        String id=debt(l,p);
        if(id!=null){rows(l,"boiler").remove(id);ResearchData.get(l).setDirty();}
    }
    @SubscribeEvent public static void departed(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e){
        if(e.getEntity() instanceof Villager v&&v.getRemovalReason()!=null&&v.getRemovalReason().shouldDestroy())patient(v,false);
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(e.getServer().getTickCount()%40==0&&Progression.heating.getAsBoolean())
            for(var l:e.getServer().getAllLevels())restore(l);
    }
    public static void restore(ServerLevel l){
        var records=rows(l,"boiler");
        for(var id:List.copyOf(records.getAllKeys())){
            var row=records.getCompound(id);var p=BlockPos.of(row.getLong("pos"));
            if(!l.isLoaded(p)||l.getGameTime()<row.getLong("due"))continue;
            if(row.contains("site")){
                var site=BlockPos.of(row.getLong("site"));
                if(!l.isLoaded(site)||l.getBlockState(site).is(BOILER.get()))continue;
            }
            if(l.getBlockState(p).is(BOILER.get()))continue;
            for(var q:BlockPos.withinManhattan(p,2,0,2)){
                if(!l.isLoaded(q)||!l.isEmptyBlock(q)||!l.noCollision(new AABB(q))||
                   !q.equals(p)&&(!l.getBlockState(q.below()).isSolid()||debt(l,q)!=null))continue;
                if(l.setBlockAndUpdate(q,BOILER.get().defaultBlockState())){
                    row.putLong("site",q.asLong());ResearchData.get(l).setDirty();break;
                }
            }
        }
    }
    public static void status(ServerPlayer user,BlockPos p){
        var l=user.serverLevel();
        if(protest(l,p))user.sendSystemMessage(Collective.text("cold"));
        if(setback(l,p))user.sendSystemMessage(Collective.text("distance"));
        if(overdue(l,p))user.sendSystemMessage(Collective.text("case"));
    }
}
