package com.nucleolab.oncology;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.*;
import com.nucleolab.physics.oncology.Exposure.*;
import com.nucleolab.radiation.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import static com.nucleolab.oncology.Clinic.*;

@EventBusSubscriber(modid="nucleolab")
public final class Screening {
    public static ItemStack held(ServerPlayer p,Item type){
        for(var hand:p.getHandSlots())if(hand.is(type))return hand;
        return ItemStack.EMPTY;
    }
    private static void modifier(AttributeInstance a,String id,double delta,AttributeModifier.Operation op){
        if(a==null)return;
        var key=NucleoLab.id(id);
        var old=a.getModifier(key);
        if(old!=null && old.amount()==delta)return;
        if(old!=null)a.removeModifier(key);
        if(delta!=0)a.addTransientModifier(new AttributeModifier(key,delta,op));
    }
    public static void symptoms(LivingEntity e,int stage){
        var max=e.getAttribute(Attributes.MAX_HEALTH);
        double penalty=Math.min(stage*2,Math.max(0,max.getBaseValue()-2));
        modifier(max,"clinical_fatigue",-penalty,AttributeModifier.Operation.ADD_VALUE);
        if(e instanceof ServerPlayer)
            modifier(e.getAttribute(Attributes.BLOCK_BREAK_SPEED),"clinical_pace",-.04*stage,
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if(stage>0 && e.getHealth()>e.getMaxHealth())e.setHealth(e.getMaxHealth());
    }
    public static Air measure(LivingEntity e,boolean send){
        ServerLevel level=(ServerLevel)e.level();
        var pos=e.blockPosition();
        var room=RoomAir.read(level,pos);
        double pm=ClimateData.enabled()?ClimateData.get(level).pm(level,pos):0;
        double rate=e instanceof ServerPlayer p?p.getData(RadiationContent.RADIATION).rate().total():
                RadiationField.at(level,RadiationField.center(pos.above())).total();
        if(e instanceof ServerPlayer p){
            var h=p.getData(HEALTH);
            if(room.mitigated())award(p,"air");
            if(send)PacketDistributor.sendToPlayer(p,new Vitals(room.concentration(),pm,rate,h.score(),h.stage(),room.exhaust()));
        }
        return new Air(room.concentration(),pm,rate);
    }
    public static void advance(LivingEntity e,Air air,double seconds,double draw,int variant){
        var before=e.getData(HEALTH);
        var rules=rules();
        var next=before.advance(air,rules,seconds,draw,variant);
        if(!before.equals(next))e.setData(HEALTH,next);
        symptoms(e,rules.enabled()?next.stage():0);
        if(e instanceof Villager patient)com.nucleolab.team.Community.patient(patient,rules.enabled()&&next.screened()&&next.stage()>0);
        if(e instanceof Villager v && com.nucleolab.engineering.Crew.engineer(v))
            com.nucleolab.engineering.Referrals.health(v);
        if(e instanceof ServerPlayer p){
            if(next.stage()!=before.stage())say(p,"alert",next.stage());
            else if(next.score()>=50 && before.score()<50 || next.score()>=90 && before.score()<90)
                say(p,"warning",Math.round(next.score()));
        }
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof LivingEntity e) || !(e.level() instanceof ServerLevel level)
                || !(e instanceof ServerPlayer || e instanceof Villager) || !e.isAlive())return;
        int time=e.tickCount+e.getId();
        boolean monitor=false;
        if(e instanceof ServerPlayer p){
            var tool=held(p,MONITOR.get());
            monitor=!tool.isEmpty();
            if(monitor && time%20==0 && tool.has(PATIENT.get())
                    && level.getEntity(tool.get(PATIENT.get())) instanceof Villager v
                    && v.distanceTo(p)<32 && v.distanceTo(p)>3 && !v.isTrading() && !v.isPassenger()
                    && com.nucleolab.engineering.Crew.allowed(p,v))
                v.getNavigation().moveTo(p,1.05);
        }
        if(time%100!=0){
            if(monitor && time%20==0)measure(e,true);
            return;
        }
        if(!rules().enabled() || e.isSpectator()){
            symptoms(e,0);
            if(monitor)measure(e,true);
            return;
        }
        var air=measure(e,monitor);
        advance(e,air,5,level.random.nextDouble(),level.random.nextInt(4));
    }
    public static boolean doctor(Villager v){return v.getVillagerData().getProfession()==PHYSICIAN.get();}
    public static boolean invite(ServerLevel level,BlockPos pos){
        if(!level.getEntitiesOfClass(Villager.class,new AABB(pos).inflate(8),Screening::doctor).isEmpty())return true;
        for(var d:Direction.Plane.HORIZONTAL){
            var q=pos.relative(d);
            if(!level.isLoaded(q)||!level.isEmptyBlock(q)||!level.isEmptyBlock(q.above())
                    ||!level.getBlockState(q.below()).isFaceSturdy(level,q.below(),Direction.UP))continue;
            var v=new Villager(EntityType.VILLAGER,level,VillagerType.byBiome(level.getBiome(q)));
            v.moveTo(q.getX()+.5,q.getY(),q.getZ()+.5,0,0);
            v.setVillagerData(v.getVillagerData().setProfession(PHYSICIAN.get()));
            v.getBrain().setMemory(MemoryModuleType.JOB_SITE,GlobalPos.of(level.dimension(),pos));
            v.refreshBrain(level);
            v.setPersistenceRequired();
            return level.addFreshEntity(v);
        }
        return false;
    }
    public static String name(LivingEntity e){
        return e.getName().getString()+" · "+e.getStringUUID().substring(0,6);
    }
    public static void screen(LivingEntity e,ServerPlayer reader){
        var h=e.getData(HEALTH);
        if(!h.screened())e.setData(HEALTH,h.screen());
        if(e instanceof Villager patient)com.nucleolab.team.Community.patient(patient,h.stage()>0);
        if(reader!=null){
            if(h.stage()==0)say(reader,"clear",name(e),Math.round(h.score()));
            else say(reader,"refer",name(e),msg(h.lesion().imaging()));
        }
    }
    public static void rounds(ServerLevel level,BlockPos desk){
        if(level.getEntitiesOfClass(Villager.class,new AABB(desk).inflate(12),Screening::doctor).isEmpty())return;
        for(var v:level.getEntitiesOfClass(Villager.class,new AABB(desk).inflate(48)))screen(v,null);
        for(var p:level.players())if(p.blockPosition().closerThan(desk,12)&&!p.getData(HEALTH).screened())screen(p,p);
    }
    public static void consult(ServerPlayer p,BlockPos pos){
        rounds(p.serverLevel(),pos);
        screen(p,p);
        board(p,pos);
    }
    public static void board(ServerPlayer p,BlockPos pos){
        com.nucleolab.engineering.Referrals.board(p);
        com.nucleolab.team.Community.status(p,pos);
        for(var v:p.serverLevel().getEntitiesOfClass(Villager.class,new AABB(pos).inflate(48))){
            var h=v.getData(HEALTH);
            if(!com.nucleolab.engineering.Crew.assigned(v)&&h.screened() && h.stage()>0)say(p,"request",name(v),v.blockPosition().toShortString(),msg(h.lesion().imaging()));
        }
    }
    @SubscribeEvent public static void interact(PlayerInteractEvent.EntityInteract event){
        if(event.getHand()!=InteractionHand.MAIN_HAND || !(event.getTarget() instanceof Villager v))return;
        ItemStack stack=event.getItemStack();
        if(stack.is(MONITOR.get())){
            if(event.getEntity() instanceof ServerPlayer user && !com.nucleolab.engineering.Crew.allowed(user,v)){
                event.setCancellationResult(InteractionResult.FAIL);event.setCanceled(true);return;
            }
            if(event.getEntity() instanceof ServerPlayer p){
                if(v.getUUID().equals(stack.get(PATIENT.get()))){stack.remove(PATIENT.get());say(p,"self");}
                else {stack.set(PATIENT.get(),v.getUUID());say(p,"escort",name(v));}
                screen(v,p);
            }
        }else if(doctor(v) && stack.isEmpty()){
            if(event.getEntity() instanceof ServerPlayer p){
                consult(p,v.blockPosition());
            }
        }else return;
        event.setCancellationResult(InteractionResult.sidedSuccess(v.level().isClientSide));
        event.setCanceled(true);
    }
}
