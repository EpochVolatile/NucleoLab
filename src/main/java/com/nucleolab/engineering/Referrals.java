package com.nucleolab.engineering;

import com.nucleolab.oncology.Clinic;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.saveddata.SavedData;

/** A posting at a remote job site must still reach the home school. Positions
 * are last reports, not real-time trackers. Never look up an unloaded patient. */
public final class Referrals extends SavedData {
    private final CompoundTag cases=new CompoundTag();
    private static Referrals book(ServerLevel l) {
        return l.getServer().overworld().getDataStorage().computeIfAbsent(new Factory<>(Referrals::new,
                (t,r)->{var result=new Referrals(); result.cases.merge(t); return result;},null),"nucleolab_work_clinic");
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider r){return t.merge(cases);}
    public static void health(Villager v) {
        if(!(v.level() instanceof ServerLevel l)||!Crew.engineer(v))return;
        var h=v.getData(Clinic.HEALTH);
        int stage=Engineering.clinical()?h.stage():0;
        var data=v.getData(Engineering.SERVICE);
        int code=Crew.service(v).grade()+4*stage;
        if(v.getData(Engineering.BADGE)!=code)v.setData(Engineering.BADGE,code);
        if(stage==0){remove(v);return;}
        if(!h.screened())v.setData(Clinic.HEALTH,h.screen());
        if(!data.hasUUID("Supervisor"))return;
        var registry=book(l);
        var old=registry.cases.getCompound(v.getStringUUID());
        if(old.getInt("Stage")==stage && old.getLong("Episode")==h.episode()
                && l.dimension().location().toString().equals(old.getString("Level"))
                && v.blockPosition().closerThan(BlockPos.of(old.getLong("At")),16))return;
        var next=new CompoundTag();
        next.putInt("Stage",stage);
        next.putLong("Episode",h.episode());
        next.putUUID("Supervisor",data.getUUID("Supervisor"));
        if(v.hasCustomName())next.putString("Name",v.getName().getString());
        next.putString("Badge",v.getStringUUID().substring(0,6));
        next.putString("Test",h.lesion().imaging());
        next.putString("Level",l.dimension().location().toString());
        next.putLong("At",v.blockPosition().asLong());
        data.putBoolean("Referred",true);
        registry.cases.put(v.getStringUUID(),next);registry.setDirty();
        var leader=l.getServer().getPlayerList().getPlayer(data.getUUID("Supervisor"));
        if(leader!=null)alert(leader,next);
    }
    public static void remove(Villager v) {
        if(!(v.level() instanceof ServerLevel l) || !v.hasData(Engineering.SERVICE)
                || !v.getData(Engineering.SERVICE).getBoolean("Referred"))return;
        v.getData(Engineering.SERVICE).remove("Referred");
        var registry=book(l);
        registry.cases.remove(v.getStringUUID());registry.setDirty();
    }
    private static void alert(ServerPlayer p,CompoundTag entry){
        var name=entry.contains("Name")?net.minecraft.network.chat.Component.literal(entry.getString("Name")):
                net.minecraft.network.chat.Component.translatable("entity.minecraft.villager.nucleolab.construction_engineer");
        Engineering.say(p,"referral",name.append(" · "+entry.getString("Badge")),entry.getInt("Stage"),
                Clinic.msg(entry.getString("Test")),entry.getString("Level"),
                BlockPos.of(entry.getLong("At")).toShortString());
    }
    public static void board(ServerPlayer p) {
        if(!Engineering.clinical())return;
        var registry=book(p.serverLevel());
        for(String id:registry.cases.getAllKeys()){
            var entry=registry.cases.getCompound(id);
            if(entry.hasUUID("Supervisor")&&Crew.allowed(p,entry.getUUID("Supervisor")))alert(p,entry);
        }
    }
}
