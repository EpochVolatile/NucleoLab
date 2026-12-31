package com.nucleolab.engineering;

import com.nucleolab.oncology.Clinic;
import com.nucleolab.physics.engineering.SiteWork;
import com.nucleolab.physics.engineering.SiteWork.Service;
import com.nucleolab.physics.engineering.SiteWork.Shift;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.team.Access;
import com.nucleolab.team.ResearchData;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import static com.nucleolab.engineering.Engineering.*;

@EventBusSubscriber(modid="nucleolab")
public final class Crew {
    private Crew() {}
    public static boolean engineer(Villager v){return v.getVillagerData().getProfession()==ENGINEER.get();}
    public static boolean assigned(Villager v){return v.hasData(SERVICE)&&v.getData(SERVICE).hasUUID("Supervisor");}
    public static boolean allowed(ServerPlayer p,UUID id) {
        return p.getUUID().equals(id) || Access.operator(p)
                || ResearchData.get(p.serverLevel()).roster.together(p.getUUID(),id);
    }
    public static boolean allowed(ServerPlayer p,Villager v) {
        return !assigned(v)||allowed(p,v.getData(SERVICE).getUUID("Supervisor"));
    }
    public static Service service(Villager v) {
        if(!v.hasData(SERVICE))return Service.FIRST;
        var n=v.getData(SERVICE);
        return new Service(n.getInt("Projects"),n.getInt("Points"),n.getInt("Skilled"),n.getInt("Run"),n.getInt("Drills"));
    }
    private static void save(Villager v,Service s) {
        var n=v.getData(SERVICE);
        n.putInt("Projects",s.projects()); n.putInt("Points",s.points()); n.putInt("Skilled",s.skilled());
        n.putInt("Run",s.safeRun()); n.putInt("Drills",s.drills());
        var data=v.getVillagerData();
        if(data.getLevel()!=s.grade())v.setVillagerData(data.setLevel(s.grade()));
        Referrals.health(v);
    }
    public static Component name(Villager v) {
        return v.getName().copy().append(" · "+v.getStringUUID().substring(0,6));
    }
    public static Component workHint(Villager v) {
        var data=v.getData(SERVICE);
        var health=v.getData(Clinic.HEALTH);
        if(clinical()&&health.stage()>=2)return msg("state.leave");
        if(data.getBoolean("Hazard"))return msg("state.danger");
        if(clinical()&&health.stage()==1)return msg("shift.LIGHT");
        if(clinical()&&health.protection()>0)return msg("shift.RECOVERED");
        return data.contains("Site")?msg(data.getBoolean("Stationed")?"state.working":"state.called")
                :msg("training"+service(v).grade());
    }
    public static Component title(Villager v) {
        var s=service(v);
        return msg("record",msg("grade"+s.grade()),s.projects(),s.points(),s.safeRun());
    }

    /** Work on the nearest unemployed adult only. Do not manufacture villagers,
     * steal a profession or claim another table's POI. */
    public static void hire(ServerPlayer p,Works desk){
        var l=p.serverLevel();
        var pos=desk.getBlockPos();
        if(!Access.write(p,desk)||!p.canInteractWithBlock(pos,1)||!l.mayInteract(p,pos)
                ||!p.getMainHandItem().is(BOARD.get())||!p.mayBuild()||p.isSpectator())return;
        var nearby=l.getEntitiesOfClass(Villager.class,new AABB(pos).inflate(8),v->v.isAlive() && !v.isBaby()
                && !v.isTrading() && !v.isPassenger() && allowed(p,v));
        nearby.sort(Comparator.comparingDouble(v->v.distanceToSqr(pos.getCenter())));
        var job=GlobalPos.of(l.dimension(),pos);
        for(var v:nearby)if(engineer(v) && v.getBrain().getMemory(MemoryModuleType.JOB_SITE).filter(job::equals).isPresent()){
            bind(p,v);return;
        }
        for(var v:nearby){
            if(v.getVillagerData().getProfession()!=VillagerProfession.NONE || v.getVillagerXp()>0
                    || v.getBrain().hasMemoryValue(MemoryModuleType.JOB_SITE))continue;
            var place=l.getPoiManager().take(key->key.is(DESK.getKey()),(key,pt)->pt.equals(pos),pos,1);
            if(place.isEmpty())break;
            v.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
            v.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
            v.setVillagerData(v.getVillagerData().setProfession(ENGINEER.get()));
            v.getBrain().setMemory(MemoryModuleType.JOB_SITE,job);
            v.refreshBrain(l);
            bind(p,v);
            return;
        }
        say(p,"resident");
    }

    public static boolean bind(ServerPlayer p,Villager v) {
        var board=p.getMainHandItem();
        if(!board.is(BOARD.get()) || !engineer(v) || !v.isAlive() || v.isBaby()
                || !p.isAlive() || p.isSpectator() || !p.mayBuild() || p.level()!=v.level()
                || !p.serverLevel().mayInteract(p,v.blockPosition()) || !allowed(p,v)){
            say(p,"team");return false;
        }
        if(!assigned(v)){
            var site=v.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null);
            if(site!=null && (site.dimension()!=p.level().dimension() || !p.level().isLoaded(site.pos())
                    || !p.serverLevel().mayInteract(p,site.pos()) || !Access.write(p,site.pos())))return false;
        }
        var n=v.getData(SERVICE);
        if(p.isShiftKeyDown() && assigned(v) && v.getUUID().equals(board.get(EMPLOYEE.get()))){
            if(!p.getUUID().equals(n.getUUID("Supervisor")) && !Access.operator(p) || v.isPassenger() || n.contains("Site")){
                say(p,"release_first");return false;
            }
            Referrals.remove(v);
            n.remove("Supervisor"); n.remove("Escort");
            board.remove(EMPLOYEE.get());say(p,"release");return true;
        }
        if(!assigned(v))n.putUUID("Supervisor",p.getUUID());
        n.putUUID("Escort",p.getUUID());
        n.putLong("EscortUntil",p.level().getGameTime()+1200);
        v.setPersistenceRequired();
        // One vanilla XP prevents loss of the trained profession during field work.
        v.setVillagerXp(Math.max(1,v.getVillagerXp()));
        board.set(EMPLOYEE.get(),v.getUUID());
        save(v,service(v));
        say(p,"selected",Crew.name(v),title(v));award(p,"apprentice");
        return true;
    }

    public static boolean at(Villager v,Works gun){
        if(!v.hasData(SERVICE))return false;
        var tag=v.getData(SERVICE);
        return tag.contains("Site") && tag.getLong("Site")==gun.getBlockPos().asLong()
                && gun.getLevel().dimension().location().toString().equals(tag.getString("SiteLevel"));
    }
    static boolean post(ServerPlayer p,Villager v,Works gun){
        if(!assigned(v)||!allowed(p,v)||!engineer(v)||v.isPassenger()||v.isTrading()||!v.isAlive()
                ||v.level()!=p.level()||!v.blockPosition().closerThan(gun.getBlockPos(),32))return false;
        var tag=v.getData(SERVICE);
        if(tag.contains("Site") && !at(v,gun))return false;
        tag.putLong("Site",gun.getBlockPos().asLong());
        tag.putString("SiteLevel",p.level().dimension().location().toString());
        tag.remove("Escort");
        tag.remove("Surveyed");
        tag.remove("ShiftInjury");
        tag.remove("MedicalStop");
        return true;
    }
    private static void free(Villager v){
        var n=v.getData(SERVICE);
        if(n.getBoolean("Stationed")){v.setNoAi(false);n.remove("Stationed");}
    }
    static void dismiss(Villager v){
        var n=v.getData(SERVICE);
        free(v);
        n.remove("Site");n.remove("SiteLevel");n.remove("MedicalStop");n.remove("Hazard");n.remove("Alerted");
    }
    static void retire(Works gun){
        if(gun.project()==null || gun.project().engineer==null)return;
        if(gun.getLevel() instanceof ServerLevel l && l.getEntity(gun.project().engineer) instanceof Villager v && at(v,gun))
            dismiss(v);
    }
    static void standDown(Villager v){free(v);}
    static void complete(Villager v,Project job,ServerPlayer p){
        var n=v.getData(SERVICE);
        var designs=n.getCompound("Journeys");
        // Rebuilding the same panel is a repair, not an infinite promotion loop.
        var record=service(v);
        if(job.qualifies()&&!designs.contains(job.drawing)){
            designs.putBoolean(job.drawing,true);n.put("Journeys",designs);
            record=record.accept(job.tier());
            if(com.nucleolab.team.Collective.benefit(p,2))
                record=new com.nucleolab.physics.engineering.SiteWork.Service(record.projects(),record.points()+1,record.skilled(),record.safeRun(),record.drills());
        }else if(n.getBoolean("Retrain")){
            record=record.safeRepair();
        }
        if(n.getBoolean("ShiftInjury"))record=record.incident();
        if(record.safeRun()>=3)n.remove("Retrain");
        save(v,record);
        v.level().broadcastEntityEvent(v,(byte)14);
        ((ServerLevel)v.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER,v.getX(),v.getY()+2,v.getZ(),12,.4,.16,.4,.02);
    }
    public static void commend(Villager v){save(v,service(v).safeDrill());}

    private static void walk(Villager v,BlockPos target){
        CrewPath.walk(v,target,1.05f,0);
    }
    private static void retreat(ServerLevel l,Villager v,BlockPos post) {
        if(v.isPassenger()||!v.blockPosition().closerThan(post,24))return;
        BlockPos best=null;
        double value=Double.MAX_VALUE;
        var home=v.getBrain().getMemory(MemoryModuleType.JOB_SITE).orElse(null);
        if(home!=null && home.dimension()==l.dimension() && l.isLoaded(home.pos())
                && home.pos().closerThan(v.blockPosition(),32)){
            for(var d:Direction.Plane.HORIZONTAL){
                var q=home.pos().relative(d);
                if(l.isLoaded(q)&&l.isEmptyBlock(q)&&l.isEmptyBlock(q.above())
                        &&l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP)
                        &&!v.getType().isBlockDangerous(l.getBlockState(q.below()))){
                    // Prefer the approach aisle. The back of a desk can be a
                    // dead end between machines and the dome wall.
                    double dose=RadiationField.at(l,RadiationField.center(q.above())).total();
                    double score=q.distSqr(post)+(l.canSeeSky(q.above())?1200:0)+dose;
                    if(dose<25 && score<value){best=q;value=score;}
                }
            }
            if(best!=null){walk(v,best);return;}
        }
        // A field site may be in another dimension. Prefer solid cover over open ground.
        for(int r=3;r<=9;r+=3)for(var d:Direction.Plane.HORIZONTAL){
            var q=post.relative(d,r);
            if(!l.isLoaded(q)||!l.isEmptyBlock(q)||!l.isEmptyBlock(q.above())
                    ||!l.getBlockState(q.below()).isFaceSturdy(l,q.below(),Direction.UP))continue;
            if(v.getType().isBlockDangerous(l.getBlockState(q.below())))continue;
            double score=RadiationField.at(l,RadiationField.center(q.above())).total()+
                    (l.canSeeSky(q.above())?10:0)-.1*r;
            if(score<value){value=score;best=q;}
        }
        if(best!=null)walk(v,best);
    }
    private static boolean threatens(ServerLevel l,BlockPos post,net.minecraft.world.entity.Mob mob){
        if(!(mob instanceof Enemy)||!mob.isAlive())return false;
        // A shelter that breaks line of sight to the worker does not make
        // the unattended operating position safe to re-enter.
        if(!l.hasChunksAt(mob.blockPosition(),post))return true;
        return l.clip(new net.minecraft.world.level.ClipContext(mob.getEyePosition(),
                post.getBottomCenter().add(0,1.55,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,mob)).getType()==HitResult.Type.MISS;
    }
    static Shift shift(ServerLevel l,Works gun,Villager v,ServerPlayer p) {
        var post=gun.seat();
        var n=v.getData(SERVICE);
        var h=v.getData(Clinic.HEALTH);
        long now=l.getGameTime();
        if(!n.contains("Surveyed")||now-n.getLong("Surveyed")>=10 || now<n.getLong("Surveyed")){
            boolean threat=shelter() && (RadiationField.at(l,RadiationField.center(post.above())).total()>=25
                || !l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new AABB(post).inflate(8),
                   e->threatens(l,post,e)).isEmpty());
            n.putBoolean("Hazard",threat);n.putLong("Surveyed",now);
            Referrals.health(v);
        }
        boolean leave=clinical();
        var shift=SiteWork.shift(leave?h.stage():0,leave&&h.protection()>0,shelter()&&n.getBoolean("Hazard"));
        if(shift==Shift.SHELTER){
            free(v);retreat(l,v,post);
            if(!n.getBoolean("Alerted")){
                say(p,"distress",Crew.name(v),post.toShortString());
                n.putBoolean("Alerted",true);
            }
        }else{
            n.remove("Alerted");
            if(shift==Shift.MEDICAL){
                // The supervisor already carries this person's board. On the
                // first medical stop let them lead the worker straight to care.
                if(!n.getBoolean("MedicalStop")){
                    Escort.recall(v,p);
                    n.putBoolean("MedicalStop",true);
                }
                free(v);
            }else n.remove("MedicalStop");
        }
        return shift;
    }
    static boolean stationed(Villager v,Works gun){
        if(v.isPassenger()||v.isTrading())return false;
        var spot=gun.seat();
        var at=spot.getBottomCenter();
        if(v.distanceToSqr(at)>.72){
            free(v);
            if(v.blockPosition().closerThan(spot,32))walk(v,spot);
            return false;
        }
        // Step onto the mark only over the last fraction of a block. Keep
        // a colleague, a low ceiling or a rail from becoming a teleport target.
        var bounds=v.getBoundingBox().move(at.subtract(v.position()));
        if(!v.level().noCollision(v,bounds)||v.level().containsAnyLiquid(bounds)
                || !v.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,bounds,
                   other->other!=v && other.isAlive() && !other.isSpectator()).isEmpty()){
            free(v);return false;
        }
        if(!v.isNoAi()){
            v.getNavigation().stop();
            v.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            v.getData(SERVICE).putBoolean("Stationed",true);
            v.setNoAi(true);
        }
        if(v.distanceToSqr(at)>.004)v.setPos(at);
        var front=gun.getBlockPos().getCenter().subtract(v.position());
        float angle=(float)Math.toDegrees(Math.atan2(-front.x,front.z));
        v.setYRot(angle);v.setYHeadRot(angle);v.setYBodyRot(angle);
        v.setDeltaMovement(0,v.getDeltaMovement().y,0);
        return true;
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post e) {
        if(!(e.getEntity() instanceof Villager v)||!(v.level() instanceof ServerLevel l)||!engineer(v))return;
        if((v.tickCount+v.getId())%10!=0){
            if(assigned(v))Escort.waitAtStop(v,l);
            return;
        }
        if(v.tickCount<=10 || v.tickCount%100<10)Referrals.health(v);
        if(!assigned(v))return;
        var tag=v.getData(SERVICE);
        if(tag.contains("Site")){
            var pos=BlockPos.of(tag.getLong("Site"));
            if(!l.dimension().location().toString().equals(tag.getString("SiteLevel")))dismiss(v);
            else if(!l.isLoaded(pos))free(v);
            else if(!(l.getBlockEntity(pos) instanceof Works gun)||gun.project()==null
                    ||!v.getUUID().equals(gun.project().engineer))dismiss(v);
        }
        Escort.follow(v,l);
    }
    @SubscribeEvent public static void injured(LivingDamageEvent.Post e){
        if(!(e.getEntity() instanceof Villager v)||!(v.level() instanceof ServerLevel l)
                ||!engineer(v)||!assigned(v)||e.getNewDamage()<=0)return;
        var n=v.getData(SERVICE);
        if(!n.contains("Site")||!l.dimension().location().toString().equals(n.getString("SiteLevel")))return;
        var pos=BlockPos.of(n.getLong("Site"));
        if(!l.isLoaded(pos)||!(l.getBlockEntity(pos) instanceof Works gun)||gun.project()==null
                ||!v.getUUID().equals(gun.project().engineer))return;
        free(v);
        n.putBoolean("ShiftInjury",true);
        n.putBoolean("Retrain",true);
        n.remove("Surveyed");
        save(v,service(v).incident());
    }
    /** Infection and curing replace the entity. Work orders still refer to the old UUID. */
    @SubscribeEvent public static void converted(LivingConversionEvent.Post e){
        var old=e.getEntity();
        var next=e.getOutcome();
        if(old.level().isClientSide || !old.hasData(SERVICE))return;
        if(!(old instanceof Villager && next instanceof ZombieVillager
                || old instanceof ZombieVillager && next instanceof Villager))return;
        var record=old.getData(SERVICE).copy();
        if(old instanceof Villager v)Referrals.remove(v);
        if(record.getBoolean("Stationed") && next instanceof net.minecraft.world.entity.Mob mob)
            mob.setNoAi(false);
        for(String key:List.of("Site","SiteLevel","Stationed","MedicalStop","Hazard","Surveyed",
                "Alerted","Escort","EscortUntil","Referred"))record.remove(key);
        next.setData(SERVICE,record);
        if(next instanceof Villager v && engineer(v))Referrals.health(v);
    }

    @SubscribeEvent public static void lost(LivingDeathEvent e){
        if(e.getEntity() instanceof Villager v && !v.level().isClientSide && engineer(v))Referrals.remove(v);
    }
}
