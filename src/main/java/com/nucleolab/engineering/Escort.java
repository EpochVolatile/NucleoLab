package com.nucleolab.engineering;

import com.nucleolab.expedition.Rover;
import com.nucleolab.ocean.Icebreaker;
import com.nucleolab.team.Access;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import static com.nucleolab.engineering.Engineering.*;

@EventBusSubscriber(modid="nucleolab")
public final class Escort {
    private Escort() {}

    /** The rover and ship integrate their own hulls via setPos. Only a piloted
     * vehicle checks portals, never a parked one or a disconnected passenger.
     * Vanilla owns cooldown, destination, travel events and passenger transfer. */
    public static void contactPortal(Entity vehicle,net.minecraft.world.phys.AABB before) {
        if(!(vehicle.getFirstPassenger() instanceof ServerPlayer p) || !p.isAlive()
                || !permitted(p,vehicle) || !canDrive(vehicle,p))return;
        var l=p.serverLevel();
        // Only the leading edge may enter. A parked crew can dismount and
        // reboard in an arrival gate even after the player's cooldown expires.
        if(before.equals(vehicle.getBoundingBox()))return;
        var box=vehicle.getBoundingBox().deflate(1.0e-7);
        var lo=BlockPos.containing(box.minX,box.minY,box.minZ);
        var hi=BlockPos.containing(box.maxX,box.maxY,box.maxZ);
        if(!l.hasChunksAt(lo,hi))return;
        for(var q:BlockPos.betweenClosed(lo,hi)){
            var state=l.getBlockState(q);
            if(state.is(net.minecraft.world.level.block.Blocks.NETHER_PORTAL)
                    || state.is(net.minecraft.world.level.block.Blocks.END_PORTAL)){
                if(clearOfPortals(l,before))state.entityInside(l,q.immutable(),vehicle);
                return;
            }
        }
    }
    public static boolean canSeat(Entity vehicle,Entity passenger) {
        if(!(passenger instanceof Villager v) || !Crew.engineer(v) || !v.isAlive()
                || vehicle.getPassengers().size()!=1 || !(vehicle.getFirstPassenger() instanceof ServerPlayer driver))return false;
        return Crew.assigned(v) && Crew.allowed(driver,v) && v.getUUID().equals(driver.getMainHandItem().get(EMPLOYEE.get()))
                && driver.getMainHandItem().is(BOARD.get()) && v.distanceTo(vehicle)<7 && !v.isTrading()
                && permitted(driver,vehicle);
    }
    public static boolean canDrive(Entity vehicle,ServerPlayer p) {
        for(var passenger:vehicle.getPassengers())
            if(passenger instanceof Villager v && !Crew.allowed(p,v))return false;
        return true;
    }
    private static boolean permitted(ServerPlayer p,Entity e) {
        return e instanceof Rover rover?Access.ride(p,rover,false):e instanceof Icebreaker ship && Access.ride(p,ship,false);
    }
    public static boolean board(ServerPlayer p,Entity vehicle) {
        ItemStack stack=p.getMainHandItem();
        var id=stack.get(EMPLOYEE.get());
        if(!p.isAlive()||!p.mayBuild()||p.isSpectator()||!stack.is(BOARD.get())||id==null
                ||vehicle.level()!=p.level()||p.distanceTo(vehicle)>8||!permitted(p,vehicle)
                ||!(p.serverLevel().getEntity(id) instanceof Villager v)||!v.isAlive()
                ||!Crew.engineer(v)||!Crew.assigned(v)||!Crew.allowed(p,v)||v.distanceTo(vehicle)>=7
                ||!p.serverLevel().mayInteract(p,v.blockPosition()))return false;
        if(v.getVehicle()==vehicle){
            if(vehicle.getFirstPassenger()==v && !p.isPassenger())return p.startRiding(vehicle);
            return vehicle.getFirstPassenger()==p;
        }
        if(v.isPassenger() || v.isTrading() || vehicle.getPassengers().size()>1
                ||vehicle.isVehicle()&&vehicle.getFirstPassenger()!=p || p.isPassenger() && p.getVehicle()!=vehicle)return false;
        boolean drive=p.getVehicle()==vehicle;
        // ServerPlayer.startRiding immediately sends the driver's seat position.
        // The passenger may still be on cooldown or another mod can veto entry.
        // Undo only our own mount and explicitly correct the client as well.
        var before=p.position();
        float yaw=p.getYRot(),pitch=p.getXRot();
        if(!drive && !p.startRiding(vehicle))return false;
        if(!v.startRiding(vehicle)){
            if(!drive && p.getVehicle()==vehicle){
                p.stopRiding();
                if(!p.isPassenger() && p.isAlive() && p.level()==vehicle.level())
                    p.connection.teleport(before.x,before.y,before.z,yaw,pitch);
            }
            return false;
        }
        Crew.standDown(v);
        var tag=v.getData(SERVICE);
        tag.putUUID("Escort",p.getUUID());
        tag.putLong("EscortUntil",p.level().getGameTime()+1200);
        say(p,"ride",Crew.name(v));
        award(p,"escort");
        return true;
    }
    @SubscribeEvent public static void use(PlayerInteractEvent.EntityInteract event){
        if(event.getHand()!=InteractionHand.MAIN_HAND || !event.getItemStack().is(BOARD.get()))return;
        var target=event.getTarget();
        var car=Rover.fromHit(target);
        var ship=Icebreaker.fromHit(target);
        if(!(target instanceof Villager)&&car==null&&ship==null)return;
        if(event.getEntity() instanceof ServerPlayer p && p.canInteractWithEntity(target,1)){
            if(target instanceof Villager v)Crew.bind(p,v);
            else if(!board(p,car!=null?car:ship))say(p,"ride_fail");
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }
    @SubscribeEvent public static void mount(EntityMountEvent event) {
        if(!event.isMounting()||event.getLevel().isClientSide||!(event.getEntityMounting() instanceof Villager v)
                ||!Crew.assigned(v))return;
        var e=event.getEntityBeingMounted();
        if(!(e instanceof Rover||e instanceof Icebreaker) || !(e.getFirstPassenger() instanceof ServerPlayer p)
                ||!Crew.allowed(p,v)||!permitted(p,e))event.setCanceled(true);
    }
    @SubscribeEvent public static void damage(LivingIncomingDamageEvent e) {
        if(e.getEntity() instanceof Villager v && Crew.assigned(v)
                && e.getSource().getEntity() instanceof ServerPlayer p && !Crew.allowed(p,v))e.setCanceled(true);
    }
    /** Never choose a portal tile as a dry dismount. Passengers receive no
     * individual portal cooldown from their carrier during a dimension change. */
    public static boolean clearOfPortals(net.minecraft.world.level.Level l, net.minecraft.world.phys.AABB box) {
        var bounds=box.deflate(1.0e-7);
        var lo=BlockPos.containing(bounds.minX,bounds.minY,bounds.minZ);
        var hi=BlockPos.containing(bounds.maxX,bounds.maxY,bounds.maxZ);
        if(!l.hasChunksAt(lo,hi))return false;
        for(var q:BlockPos.betweenClosed(lo,hi))
            if(l.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.Portal)return false;
        return true;
    }
    static boolean land(Villager v,Entity vehicle) {
        if(vehicle instanceof Rover r && !r.stationary() || vehicle instanceof Icebreaker s && Math.abs(s.speed())>.001)return false;
        var l=v.level();
        Vec3 exit=vehicle.getDismountLocationForPassenger(v);
        var feet=BlockPos.containing(exit);
        if(!l.hasChunksAt(feet.offset(-1,-1,-1),feet.offset(1,2,1)) || !l.getWorldBorder().isWithinBounds(feet)
                || !l.getBlockState(feet.below()).isFaceSturdy(l,feet.below(),Direction.UP)
                || v.getType().isBlockDangerous(l.getBlockState(feet.below())))return false;
        var box=v.getDimensions(Pose.STANDING).makeBoundingBox(exit);
        if(!clearOfPortals(l,box)||!l.noCollision(v,box)||l.containsAnyLiquid(box)||
                !l.getEntitiesOfClass(LivingEntity.class,box,e->e!=v&&!e.isSpectator()).isEmpty())return false;
        v.stopRiding();
        if(v.isPassenger())return false;
        v.moveTo(exit);
        v.getNavigation().stop();
        v.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET);
        v.setDeltaMovement(Vec3.ZERO);
        if(vehicle.isOnPortalCooldown()||!clearOfPortals(l,vehicle.getBoundingBox().inflate(.6)))v.setPortalCooldown();
        return true;
    }
    static void recall(Villager v,ServerPlayer driver) {
        var board=driver.getMainHandItem();
        if(board.is(BOARD.get())&&v.getUUID().equals(board.get(EMPLOYEE.get()))
                &&v.distanceTo(driver)<32&&Crew.allowed(driver,v)){
            var n=v.getData(SERVICE);
            n.putUUID("Escort",driver.getUUID());
            n.putLong("EscortUntil",driver.level().getGameTime()+1200);
        }
    }
    // The next ten-tick steering sample may be several blocks away. While
    // waiting at a stop keep vanilla POI walks from driving a just-dismounted
    // villager back between the wheels. Releasing the board restores normal AI.
    static void waitAtStop(Villager v,ServerLevel l) {
        var n=v.getData(SERVICE);
        if(!n.hasUUID("Escort")||v.isPassenger()||v.isNoAi()||v.isTrading()||n.getBoolean("Hazard")
                ||l.getGameTime()>n.getLong("EscortUntil")
                ||!(l.getEntity(n.getUUID("Escort")) instanceof ServerPlayer p)
                ||!p.isAlive()||p.isSpectator()||v.distanceToSqr(p)>=2.45*2.45
                ||!p.getMainHandItem().is(BOARD.get())||!v.getUUID().equals(p.getMainHandItem().get(EMPLOYEE.get()))
                ||!Crew.allowed(p,v))return;
        v.getBrain().eraseMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET);
        if(v.getNavigation().isInProgress())v.getNavigation().stop();
    }
    static void follow(Villager v,ServerLevel l) {
        var n=v.getData(SERVICE);
        if(!n.hasUUID("Escort"))return;
        var carrier=v.getVehicle();
        if(carrier instanceof Rover || carrier instanceof Icebreaker) {
            n.putLong("EscortUntil",l.getGameTime()+1200);
            if(carrier.getFirstPassenger() instanceof ServerPlayer p && Crew.allowed(p,v))return;
            // Stay in the boat in open water. The authorised driver may board again.
            if(!land(v,carrier))return;
            if(l.getEntity(n.getUUID("Escort")) instanceof ServerPlayer p)say(p,"arrived",Crew.name(v));
        }
        if(n.contains("Site") && n.getString("SiteLevel").equals(l.dimension().location().toString())){
            var q=BlockPos.of(n.getLong("Site"));
            if(v.blockPosition().closerThan(q,8) && l.isLoaded(q) && l.getBlockEntity(q) instanceof Works gun
                    && gun.project()!=null && v.getUUID().equals(gun.project().engineer)
                    && (!clinical()||v.getData(com.nucleolab.oncology.Clinic.HEALTH).stage()<2)){
                n.remove("Escort");return;
            }
        }
        if(l.getGameTime()>n.getLong("EscortUntil")){n.remove("Escort");return;}
        if(v.isPassenger()||v.isTrading()||!(l.getEntity(n.getUUID("Escort")) instanceof ServerPlayer driver)
                ||!driver.isAlive()||driver.isSpectator()||!Crew.allowed(driver,v)||v.distanceTo(driver)>32||driver.isPassenger())return;
        if(!driver.getMainHandItem().is(BOARD.get())||!v.getUUID().equals(driver.getMainHandItem().get(EMPLOYEE.get()))
                || n.getBoolean("Hazard"))return;
        // The original minute is a grace period for an interruption. A long
        // supervised walk must not silently turn into an unsupervised one.
        n.putLong("EscortUntil",l.getGameTime()+1200);
        // Hold the bound board for the trip back. Do not let a work/rest
        // schedule immediately carry a newly discharged specialist away.
        if(v.distanceTo(driver)<2.45)waitAtStop(v,l);
        else CrewPath.walk(v,driver.blockPosition(),1.08f,1);
    }
}
