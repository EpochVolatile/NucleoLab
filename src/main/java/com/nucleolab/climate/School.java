package com.nucleolab.climate;
import com.nucleolab.team.*;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import static com.nucleolab.climate.ClimateContent.*;

public final class School {
    public static Component text(String id,Object... args){return Component.translatable("climate.nucleolab."+id,args);}
    public static void say(ServerPlayer p,String id,Object... args){p.sendSystemMessage(text(id,args));}
    public static void award(ServerPlayer p,String id){
        var adv=p.server.getAdvancements().get(NucleoLab.id("climate/"+id));
        if(adv!=null)p.getAdvancements().award(adv,"done");
    }
    static boolean hire(ServerLevel l,BlockPos pos){
        if(!l.getEntitiesOfClass(Villager.class,new AABB(pos).inflate(7),School::mentor).isEmpty())return true;
        for(var dir:Direction.Plane.HORIZONTAL){
            var q=pos.relative(dir);
            if(!l.isLoaded(q)||!l.isEmptyBlock(q)||!l.isEmptyBlock(q.above())||!l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP))continue;
            var teacher=new Villager(EntityType.VILLAGER,l,VillagerType.byBiome(l.getBiome(q)));
            teacher.moveTo(q.getX()+.5,q.getY(),q.getZ()+.5,0,0);
            teacher.setVillagerData(teacher.getVillagerData().setProfession(MENTOR.get()));
            teacher.getBrain().setMemory(MemoryModuleType.JOB_SITE,GlobalPos.of(l.dimension(),pos));
            teacher.refreshBrain(l);
            teacher.setPersistenceRequired();
            return l.addFreshEntity(teacher);
        }
        return false;
    }
    public static boolean mentor(Villager v){return v.getVillagerData().getProfession()==MENTOR.get();}
    public static boolean learn(ServerPlayer p,int bit){
        var data=ClimateData.get(p.serverLevel());
        int before=data.study(p.getUUID());
        if((before&bit)!=0){status(p);return false;}
        data.study(p.getUUID(),bit);status(p);com.nucleolab.guide.GuideProgress.sync(p,false);
        if((data.study(p.getUUID())&15)==15)award(p,"scholar");
        return true;
    }
    private static void status(ServerPlayer p){
        int n=Integer.bitCount(com.nucleolab.team.Collective.refresh(p).lessons());
        say(p,"credits",text("rank"+(n<2?0:n<4?1:2)),n);
    }
    private static boolean once(ServerPlayer p,int bit){
        var d=ClimateData.get(p.serverLevel());
        if((d.study(p.getUUID())&bit)!=0)return false;
        d.study(p.getUUID(),bit);return true;
    }
    public static void consult(ServerPlayer p){
        var d=ClimateData.get(p.serverLevel());
        int study=d.study(p.getUUID()),n=Integer.bitCount(com.nucleolab.team.Collective.refresh(p).lessons());
        status(p);
        if(once(p,16)){
            ItemHandlerHelper.giveItemToPlayer(p,SCANNER.toStack());
            ItemHandlerHelper.giveItemToPlayer(p,GuideContent.NOTEBOOK.toStack());
        }
        if(n>=2 && once(p,32)){
            ItemHandlerHelper.giveItemToPlayer(p,COMPASS.toStack());
            ItemHandlerHelper.giveItemToPlayer(p,RadiationContent.LEAD.toStack(3));
        }
        if(n==4 && once(p,64)){
            ItemHandlerHelper.giveItemToPlayer(p,PLAN.toStack());
            ItemHandlerHelper.giveItemToPlayer(p,Kind.FURNACE.block.toStack());
        }
        if(n==4 && (study&128)!=0 && once(p,256)){
            ItemHandlerHelper.giveItemToPlayer(p,Progression.trade.getAsBoolean()&&!p.isCreative()?GRAPHITE.toStack(8):Kind.DAC.block.toStack());
            ItemHandlerHelper.giveItemToPlayer(p,new ItemStack(Items.EMERALD,12));
            say(p,"gift");
        }
        say(p,"welcome");
    }
    public static void rewardGrid(ServerPlayer p,BlockPos boiler){
        once(p,128);award(p,"district");
    }
    static void lesson(ServerPlayer p,ClimateUnit m){
        var pos=m.getBlockPos();
        var d=ClimateData.get(p.serverLevel());
        var l=p.serverLevel();
        boolean second=p.isShiftKeyDown();
        switch(m.kind){
            case PODIUM -> {status(p);com.nucleolab.team.Collective.info(p);say(p,"welcome");say(p,"track_q");say(p,"quiz_q");}
            case TRACK -> {
                for(int i=0;i<11;i++)l.sendParticles(ParticleTypes.CLOUD,pos.getX()+.1+i*.08,pos.getY()+.8,pos.getZ()+.5,2,.01,.01,.01,0);
                if((d.study(p.getUUID())&512)==0){once(p,512);say(p,"track_q");}
                else if(!second){say(p,"track_ok");learn(p,1);}else say(p,"track_q");
            }
            case METER -> {
                if(!second){
                    once(p,1024);say(p,"unshielded");
                    if(once(p,2048))ItemHandlerHelper.giveItemToPlayer(p,RadiationContent.GEIGER.toStack());
                }else if((d.study(p.getUUID())&1024)!=0){
                    say(p,"shielded",com.nucleolab.physics.climate.Atmosphere.shieldReading());
                    learn(p,2);
                }else say(p,"meter_q");
            }
            case BOARD -> {
                com.nucleolab.oncology.Screening.board(p,pos);
                if((d.study(p.getUUID())&4096)==0){once(p,4096);say(p,"quiz_q");}
                else if(second){say(p,"quiz_ok");learn(p,4);}else say(p,"quiz_q");
            }
            default -> {}
        }
    }
}
