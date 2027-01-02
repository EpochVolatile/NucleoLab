package com.nucleolab.expedition;

import com.nucleolab.team.Access;

import com.nucleolab.server.Performance;

import com.nucleolab.physics.expedition.*;
import com.nucleolab.physics.radiation.*;
import com.nucleolab.radiation.RadiationEmitter;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;
import static com.nucleolab.expedition.Expedition.*;
import static com.nucleolab.expedition.RunningGear.*;

/** Server drives the whole chassis. The first rider sends controls, never a vehicle transform. */
public final class Rover extends Entity implements RadiationEmitter {
    public enum Status { READY, MOVING, LOW, OBSTACLE, BORDER, BRAKE, AIR, WATER, GLIDE }
    private static final EntityDataAccessor<Integer> POWER=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FIT=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TRIP=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RATE=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SPEED=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEADING=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> STEER=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.INT);
    private final Part[] parts=Arrays.stream(PARTS).map(b->new Part(this,b)).toArray(Part[]::new);
    private static final EntityDataAccessor<Integer> RIG=SynchedEntityData.defineId(Rover.class,EntityDataSerializers.INT);
    private final Refit refit=new Refit();
    private int burn;
    private final Cells cells=new Cells();
    private Status mode=Status.READY;
    private DriveInput controls;
    private UUID operator;
    private long lastInput;
    private double speed,fall,travel,journey;
    private int steering, hurt;
    private boolean recovered;
    private int remaining;
    private double tx,ty,tz;
    private float targetYaw,roll,previousRoll,pendingTurn,steerVisual,prevSteerVisual;

    Rover(EntityType<? extends Rover> type,Level level) {
        super(type,level);
        blocksBuilding=true;
        setId(ENTITY_COUNTER.getAndAdd(parts.length+1)+1);
        updateParts();
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(POWER,0).define(FIT,0).define(STATE,0).define(TRIP,0)
                .define(RATE,0).define(SPEED,0f).define(HEADING,0f).define(STEER,0).define(RIG,0);
    }
    @Override public void setId(int id) {
        super.setId(id);
        if (parts!=null) for (int i=0;i<parts.length;i++) parts[i].setId(id+1+i);
    }
    @Override public boolean isMultipartEntity() { return true; }
    @Override public PartEntity<?>[] getParts() { return parts; }
    private void updateParts() { if (parts!=null) for (var part:parts) part.follow(); }
    @Override public void setPos(double x,double y,double z) {
        super.setPos(x,y,z);
        updateParts();
    }
    @Override public void setYRot(float yaw) {
        super.setYRot(yaw);
        if (level()!=null && !level().isClientSide && entityData!=null) entityData.set(HEADING,Mth.wrapDegrees(yaw));
        updateParts();
    }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (FIT.equals(key) || STEER.equals(key) || RIG.equals(key)) updateParts();
    }
    @Override protected AABB makeBoundingBox() { return body(position()); }
    @Override public AABB getBoundingBoxForCulling() { return bounds(position()); }
    @Override public boolean isPickable() { return !isRemoved(); }
    @Override public boolean canBeCollidedWith() { return !isRemoved(); }
    @Override public boolean canCollideWith(Entity e) {
        return e!=this && e.getRootVehicle()!=this && !e.isSpectator()
                && (e.canBeCollidedWith() || e instanceof LivingEntity);
    }
    @Override public ItemStack getPickResult() { return KIT.toStack(); }
    @Override public boolean isControlledByLocalInstance() { return !level().isClientSide; }
    public int charge() { return level().isClientSide ? entityData.get(POWER) : cells.charge(); }
    public boolean has(Polar.Gear gear){return (entityData.get(RIG)&gear.bit())!=0;}
    public int attachmentCount(){return Integer.bitCount(entityData.get(RIG)&15);}
    public boolean drilling(){return (entityData.get(RIG)&16)!=0;}
    public net.minecraft.network.chat.Component kitSummary(){
        return Polar.msg("kit",has(Polar.Gear.ARM)?"+":"–",has(Polar.Gear.SHELL)?"+":"–",
                has(Polar.Gear.DISH)?"+":"–",has(Polar.Gear.JET)?"+":"–");
    }
    void terminal(BlockPos at){refit.pair(level(),at);}
    void transmit(ServerPlayer user,Transect.Point point){refit.transmit(user,point);}
    boolean addGear(ItemStack held){
        if(level().isClientSide||!stationary()||isVehicle()||!refit.add(this,held))return false;
        instruments();
        return true;
    }
    ItemStack removeGear(){
        if(level().isClientSide||!stationary()||isVehicle())return ItemStack.EMPTY;
        var item=refit.remove();
        instruments();
        return item;
    }
    public int module() { return level().isClientSide ? entityData.get(FIT)&15 : cells.type(); }
    public boolean equipped() { return level().isClientSide ? entityData.get(FIT)>=16 : cells.hasDrawer(); }
    public Status status() { return level().isClientSide ? Status.values()[entityData.get(STATE)] : mode; }
    public int steering() { return level().isClientSide?entityData.get(STEER):steering; }
    public int millife() { return entityData.get(RATE); }
    public double distance() { return level().isClientSide ? entityData.get(TRIP)/10.0 : travel; }
    public double speed() { return level().isClientSide ? entityData.get(SPEED) : speed; }
    public float wheelRotation(float alpha) { return Mth.lerp(alpha,previousRoll,roll); }
    public float wheelSteering(float alpha,int axle) { return Mth.lerp(alpha,prevSteerVisual,steerVisual)*axle; }
    public boolean stationary() { return !isRemoved() && onGround() && Math.abs(speed)<.00001; }
    @Override public Optional<PointRadiationSource> emission() {
        if (isRemoved() || !cells.hasModule()) return Optional.empty();
        var tail=position().add(offset(0,.74,-1.13,getYRot()));
        return cells.emission(level().getGameTime(),new Vec3d(tail.x,tail.y,tail.z));
    }

    /** Wheel, mast and body hits use the same authority and instrument readings. */
    public static Rover fromHit(net.minecraft.world.entity.Entity entity) {
        return entity instanceof Rover r?r:entity instanceof RunningGear.Part part?part.getParent():null;
    }

    public static Rover place(ServerLevel world,Vec3 pos,float yaw) {
        var car=ROVER.get().create(world);
        if (car==null) return null;
        car.moveTo(pos,yaw,0);
        car.updateParts();
        if (!loaded(car,pos) || !supports(car,pos,yaw)) return null;
        var parts=envelope(car,pos,yaw,0);
        if (!fits(car,parts) || parts.stream().anyMatch(world::containsAnyLiquid)) return null;
        car.setOnGround(true);
        car.cells.advance(world.getGameTime(),false);
        return world.addFreshEntity(car) ? car : null;
    }
    private void instruments() {
        entityData.set(RIG,refit.mask()|(refit.spinning()?16:0));
        entityData.set(POWER,cells.charge());
        entityData.set(FIT,cells.type()|(cells.hasDrawer()?16:0));
        entityData.set(STATE,mode.ordinal());
        entityData.set(TRIP,(int)Math.min(Integer.MAX_VALUE,travel*10));
        entityData.set(RATE,(int)Math.round(cells.output(level().getGameTime())*1000));
        entityData.set(SPEED,(float)speed);
        entityData.set(HEADING,Mth.wrapDegrees(getYRot()));
        entityData.set(STEER,steering);
    }
    /** Paid transfer from the nearby docking cradle. Passengers and inventory stay aboard. */
    public int acceptShorePower(ServerPlayer p,int allowance){
        if(level()!=p.level() || !stationary() || drilling() || !cells.hasDrawer() || allowance<=0
                || p.distanceToSqr(this)>64 || !Access.ride(p,this,false))return 0;
        cells.advance(level().getGameTime(),false);
        int paid=Math.min(allowance,cells.intake());
        cells.topUp(paid);
        instruments();
        return paid;
    }
    public boolean install(ItemStack stack) {
        if (level().isClientSide || isRemoved() || !stationary() || isVehicle()) return false;
        long now=level().getGameTime();
        cells.advance(now,false);
        var lot=com.nucleolab.isotope.SourceLot.read(stack);
        if (lot!=null && (!loaded(this,position()) || !level().noCollision(this,
                transform(generator(lot.isotope().ordinal()+1),position(),getYRot()).deflate(1e-5)))) return false;
        if (!cells.insert(stack,now)) return false;
        instruments();
        return true;
    }
    boolean observe() {
        if (!stationary() || cells.charge()<FieldPower.READING) return false;
        cells.pay(FieldPower.READING);
        instruments();
        return true;
    }

    @Override public InteractionResult interact(Player p,InteractionHand hand) {
        if (isRemoved() || p.isSpectator()) return InteractionResult.PASS;
        var held=p.getItemInHand(hand);
        if(held.is(Access.CARD.get())){
            if(p instanceof ServerPlayer user)Access.key(user,this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if(p instanceof ServerPlayer user && !Access.ride(user,this,true))return InteractionResult.FAIL;
        if (held.is(SLATE.get()) && p.getVehicle()==this) return InteractionResult.PASS;
        if(Polar.Gear.of(held)!=null){
            if(!level().isClientSide)p.displayClientMessage(Polar.msg("fit"),true);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!held.isEmpty() && !Cells.fits(held)) return InteractionResult.PASS;
        if (hand==InteractionHand.MAIN_HAND && held.isEmpty() && Cells.fits(p.getOffhandItem())) return InteractionResult.PASS;
        if (!(p instanceof ServerPlayer user)) return InteractionResult.SUCCESS;
        if (p.isPassenger()) return InteractionResult.PASS;
        if (!held.isEmpty() || p.isShiftKeyDown()) {
            if (!p.mayBuild() || !user.serverLevel().mayInteract(user,blockPosition())) return InteractionResult.FAIL;
            if (!stationary() || isVehicle()) {
                p.displayClientMessage(say("vacate"),true);
            } else if (!held.isEmpty()) {
                p.displayClientMessage(install(held)?say("installed",cells.charge()):say("busy"),true);
            } else if (!cells.empty()) {
                cells.advance(level().getGameTime(),false);
                var stack=cells.eject(!cells.hasDrawer());
                if (!p.addItem(stack)) p.drop(stack,false);
                instruments();
            } else {
                if(attachmentCount()>0){
                    p.displayClientMessage(Polar.msg("unfit"),true);
                    return InteractionResult.CONSUME;
                }
                recovered=true;
                discard();
                var kit=KIT.toStack();
                if (!p.addItem(kit)) p.drop(kit,false);
            }
        } else if (p.startRiding(this)) {
            p.setYRot(getYRot());
            p.setYHeadRot(getYRot());
            p.displayClientMessage(say(getFirstPassenger()==p ? "drive" : "observe"),true);
        } else p.displayClientMessage(say("seat"),true);
        return InteractionResult.CONSUME;
    }
    @Override protected boolean canAddPassenger(Entity e) {
        int count=getPassengers().size();
        return (e instanceof Player && (!(e instanceof ServerPlayer p)||Access.ride(p,this,false)
                && com.nucleolab.engineering.Escort.canDrive(this,p)) || com.nucleolab.engineering.Escort.canSeat(this,e)) && count<2 && stationary() && !isInWater() && !isInLava()
                && !level().getBlockCollisions(this,crew(position(),getYRot(),count,e)).iterator().hasNext();
    }
    @Override protected void removePassenger(Entity rider) {
        if (getFirstPassenger()==rider) {
            operator=null;
            controls=null;
            journey=0;
            speed=0;
            steering=0;
        }
        super.removePassenger(rider);
        if (!level().isClientSide) instruments();
    }
    @Override protected Vec3 getPassengerAttachmentPoint(Entity rider,EntityDimensions size,float scale) {
        return offset(rider==getFirstPassenger()?.37:-.37,rider instanceof net.minecraft.world.entity.npc.Villager?.075:.75,-.08,getYRot());
    }
    @Override protected void positionRider(Entity e,Entity.MoveFunction move) {
        super.positionRider(e,move);
        if (level().isClientSide && e instanceof Player p && p.isLocalPlayer() && pendingTurn!=0f) {
            p.setYRot(p.getYRot()+pendingTurn);
            p.setYHeadRot(p.getYRot());
            pendingTurn=0f;
        }
        e.setYBodyRot(getYRot());
        if(e instanceof net.minecraft.world.entity.npc.Villager v){
            v.setYRot(getYRot());
            v.setYHeadRot(getYRot()+net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(v.getYHeadRot()-getYRot()),-44f,44f));
            v.setXRot(net.minecraft.util.Mth.clamp(v.getXRot(),-28f,22f));
        }
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity rider) {
        int sideFirst=isVehicle() ? 1 : -1;
        var occupied=envelope(this,position(),getYRot(),0);
        for (int dy:new int[]{0,1,-1}) {
            for (int side:new int[]{sideFirst,-sideFirst}) {
                for (double ahead:new double[]{0,.8,-.8,1.8,-1.8}) {
                    var safe=exitAt(rider,occupied,1.72*side,ahead,dy,false);
                    if (safe!=null) return safe;
                }
            }
            // In a three-wide tunnel the usual side blocks are walls. Look
            // past either bumper, including the flanks if one end is closed.
            for (int end:new int[]{sideFirst,-sideFirst}) {
                for (double across:new double[]{.95*sideFirst,0,-.95*sideFirst}) {
                    var safe=exitAt(rider,occupied,across,2.24*end,dy,false);
                    if (safe!=null) return safe;
                }
            }
            // In a short bay a player can stand between the tyres, just
            // outside the chassis. Snapping to a block centre loses that gap.
            for (int side:new int[]{sideFirst,-sideFirst}) {
                var safe=exitAt(rider,occupied,1.125*side,0,dy,true);
                if (safe!=null) return safe;
            }
        }
        return super.getDismountLocationForPassenger(rider);
    }

    private Vec3 exitAt(LivingEntity rider,List<AABB> occupied,double across,double ahead,int dy,boolean precise) {
        var out=position().add(offset(across,0,ahead,getYRot()));
        var next=BlockPos.containing(out).above(dy);
        if (!level().hasChunksAt(blockPosition(),next)) return null;
        var floor=DismountHelper.findSafeDismountLocation(rider.getType(),level(),next,true);
        if (floor==null) return null;
        var feet=precise ? new Vec3(out.x,floor.y,out.z) : floor;
        var space=rider.getDimensions(Pose.STANDING).makeBoundingBox(feet);
        if (!level().getWorldBorder().isWithinBounds(space) || level().containsAnyLiquid(space)
                || !com.nucleolab.engineering.Escort.clearOfPortals(level(),space)
                || !level().noCollision(rider,space) || occupied.stream().anyMatch(space::intersects)
                || !level().getEntitiesOfClass(LivingEntity.class,space,e->e!=rider && !e.isSpectator()).isEmpty())
            return null;
        if (precise && !level().getBlockCollisions(rider,space.move(0,-.01,0)).iterator().hasNext()) return null;
        var path=new ClipContext(position().add(0,1.4,0),feet.add(0,1.4,0),ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,rider);
        return level().clip(path).getType()==HitResult.Type.MISS ? feet : null;
    }
    void drive(ServerPlayer user,DriveInput value) {
        operator=user.getUUID();
        lastInput=level().getGameTime();
        controls=value;
    }
    private void stop(Status reason) {
        mode=reason;
        speed=0;
        steering=0;
    }
    @Override public void tick() {
        super.tick();
        if (isRemoved()) return;
        if (level().isClientSide) {
            interpolate();
            return;
        }
        for(var rider:getPassengers())if(rider instanceof ServerPlayer p && !Access.ride(p,this,false)){
            stop(Status.READY);p.stopRiding();
        }
        var server=(net.minecraft.server.level.ServerLevel)level();
        long perfStart=Performance.begin(server,Performance.Part.ROVER,getId());
        try {
            long now=level().getGameTime();
            if (hurt>0) hurt--;
            if (isVehicle() || tickCount%10==1 || speed!=0 || !onGround()) {
                cells.advance(now,false);
                var before=getBoundingBox();
                travel(now);
                com.nucleolab.engineering.Escort.contactPortal(this,before);
                refit.drill(this,cells);
                if(drilling()!=refit.spinning())instruments();
                if (tickCount%4==1 || entityData.get(STATE)!=mode.ordinal() || entityData.get(STEER)!=steering) instruments();
            }
        } finally { Performance.end(server,Performance.Part.ROVER,perfStart); }
    }
    private void travel(long now) {
        if (!loaded(this,position())) { stop(Status.BORDER); return; }
        if(onGround())burn=0;
        if(assist(now))return;
        fall=Math.max(-1.45,fall-.08);
        double dy=RunningGear.fall(this,fall);
        setOnGround(dy>fall+.000001);
        if (onGround()) fall=0;
        if (dy<0) setPos(position().add(0,dy,0));
        if (!onGround()) { stop(Status.AIR); return; }
        if (isInWater() || isInLava()) { stop(Status.WATER); return; }
        if (!(getFirstPassenger() instanceof ServerPlayer driver)) { stop(Status.READY); return; }
        boolean trusted=controls!=null && driver.getUUID().equals(operator) && driver.isAlive()
                && !driver.isSpectator() && driver.containerMenu==driver.inventoryMenu
                && lastInput<=now && now-lastInput<=Traverse.TIMEOUT;
        int forward=trusted?controls.forward():0;
        steering=trusted?RunningGear.steering(this,controls.left(),forward):0;
        boolean brake=!trusted || controls.brake();
        int cooling=brake||forward==0?0:RadiantBus.coolingLoad(Polar.climate(level()),has(Polar.Gear.SHELL));
        var command=Traverse.command(speed,forward,steering,brake,getPassengers().size(),Math.max(0,cells.charge()-cooling));
        if (command.stalled()) { stop(Status.LOW); return; }
        if (command.speed()==0) { stop(brake?Status.BRAKE:Status.READY); return; }
        float yaw=Mth.wrapDegrees(getYRot()+command.yaw());
        var next=position().add(offset(0,0,command.speed(),yaw));
        if (!loaded(this,next)) { stop(Status.BORDER); return; }
        // Test an intermediate orientation as well as both endpoints on turns.
        if (command.yaw()!=0 && clearance(this,position().lerp(next,.5),getYRot()+command.yaw()*.5f)<0) {
            stop(Status.OBSTACLE);
            return;
        }
        double rise=clearance(this,next,yaw);
        if (rise<0) {
            // Clip a straight approach to the contact point. Repeated throttle
            // against a wall must not cause a fresh lurch or draw each tick.
            if (command.yaw()==0 && mode!=Status.OBSTACLE) {
                double near=0,far=1;
                for (int i=0;i<9;i++) {
                    double t=(near+far)*.5;
                    if (clearance(this,position().lerp(next,t),yaw)==0) near=t;
                    else far=t;
                }
                if (near>0) {
                    cells.pay(command.energy()+cooling);
                    travel+=Math.abs(command.speed())*near;
                    setPos(position().lerp(next,near));
                }
            }
            stop(Status.OBSTACLE);
            return;
        }
        int cost=command.cost(rise)+cooling;
        if (cost>cells.charge()) { stop(Status.LOW); return; }
        cells.pay(cost);
        speed=command.speed();
        mode=Status.MOVING;
        setYRot(yaw);
        setPos(next.add(0,rise,0));
        double distance=Math.abs(speed);
        travel+=distance;
        if (cells.output(now)>0 && distance>0 && journey<Traverse.FIRST_TRIP) {
            journey+=distance;
            if (journey>=Traverse.FIRST_TRIP) award(driver,"drive");
        }
    }

    /** Brake + positive input is reserved for the End assist chord. Jump alone always brakes. */
    private boolean assist(long now){
        if(!has(Polar.Gear.JET)||level().dimension()!=Level.END||isInWater()||isInLava()||controls==null
                ||!controls.brake()||controls.forward()!=1||burn>=RadiantBus.AIR_TICKS
                ||cells.charge()<RadiantBus.BOOST_FE||now<lastInput||now-lastInput>Traverse.TIMEOUT
                ||!(getFirstPassenger() instanceof ServerPlayer driver)||!driver.getUUID().equals(operator)
                ||driver.containerMenu!=driver.inventoryMenu||driver.isSpectator()||!driver.isAlive()
                ||!onGround()&&mode!=Status.GLIDE)return false;
        var f=RadiantBus.glide(burn,controls.left());
        float yaw=Mth.wrapDegrees(getYRot()+f.turn());
        var next=position().add(offset(0,f.lift(),f.forward(),yaw));
        if(!loaded(this,next))return false;
        var first=envelope(this,position(),getYRot(),getPassengers().size());
        var last=envelope(this,next,yaw,getPassengers().size());
        for(int i=0;i<first.size();i++){
            var sweep=first.get(i).minmax(last.get(i)).deflate(1e-5);
            if(!level().getWorldBorder().isWithinBounds(sweep)||!level().noCollision(this,sweep))return false;
        }
        cells.pay(RadiantBus.BOOST_FE);
        burn++;
        setOnGround(false);
        fall=0;speed=f.forward();steering=0;mode=Status.GLIDE;
        setYRot(yaw);setPos(next);travel+=speed;
        return true;
    }

    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps) {
        tx=x; ty=y; tz=z;
        float exact=entityData.get(HEADING);
        targetYaw=Math.abs(Mth.wrapDegrees(exact-yaw))<8f?exact:yaw;
        remaining=1;
    }
    @Override public double lerpTargetX() { return remaining>0?tx:getX(); }
    @Override public double lerpTargetY() { return remaining>0?ty:getY(); }
    @Override public double lerpTargetZ() { return remaining>0?tz:getZ(); }
    @Override public float lerpTargetYRot() { return remaining>0?targetYaw:entityData.get(HEADING); }
    private void interpolate() {
        previousRoll=roll;
        prevSteerVisual=steerVisual;
        steerVisual+=(Traverse.wheelYaw(steering(),1)-steerVisual)*0.45f;
        var before=position();
        float initial=getYRot();
        float exactYaw=entityData.get(HEADING);
        if (remaining>0) {
            targetYaw=Math.abs(Mth.wrapDegrees(exactYaw-targetYaw))<8f?exactYaw:targetYaw;
            lerpPositionAndRotationStep(remaining--,tx,ty,tz,targetYaw,0);
        } else {
            float diff=Mth.wrapDegrees(exactYaw-initial);
            if (Math.abs(diff)>0.01f) setYRot(Mth.wrapDegrees(initial+diff));
        }
        pendingTurn=Mth.wrapDegrees(getYRot()-initial);
        var moved=position().subtract(before);
        if (moved.lengthSqr()<4) {
            roll+=(float)Traverse.wheelDegrees(moved.dot(offset(0,0,1,getYRot())));
            if (Math.abs(roll)>720) {
                float shift=Math.copySign(720,roll);
                roll-=shift;
                previousRoll-=shift;
            }
        }
    }

    @Override public boolean hurt(DamageSource src,float damage) {
        if (isRemoved() || isInvulnerableTo(src) || damage<=0 || src.getEntity()!=null && hasPassenger(src.getEntity()))
            return false;
        if (level().isClientSide) return true;
        if(Access.protectedVehicle(this) && (!(src.getEntity() instanceof ServerPlayer p) || !Access.ride(p,this,true)))return false;
        hurt+=Math.max(1,Math.round(10*damage));
        if (src.getEntity() instanceof Player user && user.isCreative()) dismantle(false);
        else if (hurt>40) dismantle(true);
        return true;
    }
    private void dismantle(boolean kit) {
        if (isRemoved() || recovered) return;
        recovered=true;
        cells.advance(level().getGameTime(),false);
        if (level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            for (var stack:List.of(cells.eject(true),cells.eject(false)))
                if (!stack.isEmpty()) spawnAtLocation(stack);
            for(var part=refit.remove();!part.isEmpty();part=refit.remove())spawnAtLocation(part);
            if (kit) spawnAtLocation(KIT.get());
        }
        super.kill();
    }
    @Override public void kill() {
        if (!level().isClientSide) dismantle(true);
        else super.kill();
    }
    @Override protected void addAdditionalSaveData(CompoundTag tag) {
        cells.save(tag,registryAccess());
        refit.save(tag,registryAccess());
        tag.putDouble("odometer",travel);
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {
        cells.load(tag,registryAccess());
        refit.load(tag,registryAccess());
        double d=tag.getDouble("odometer");
        travel=Double.isFinite(d)?Math.max(0,d):0;
        stop(Status.READY);
        instruments();
        updateParts();
    }
}
