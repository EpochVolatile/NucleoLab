package com.nucleolab.ocean;

import com.nucleolab.expedition.DriveInput;
import com.nucleolab.grid.*;
import com.nucleolab.physics.climate.Dispatch;
import com.nucleolab.physics.ocean.OceanModel;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;
import static com.nucleolab.ocean.Hull.offset;
import static com.nucleolab.ocean.SeaLab.*;
import static com.nucleolab.physics.ocean.OceanModel.*;

/** Surface research launch, two seats and one server-authoritative helm. */
public final class Icebreaker extends Entity {
    public enum State { READY, SAIL, CUT, BRAKE, STOP, DRY, BORDER, LOW }
    private static final EntityDataAccessor<Integer> ENERGY=integer(),RESERVE=integer(),STATUS=integer(),
            BEAM=integer(),ECHO=integer(),HOT=integer(),AHEAD=integer(),BROKEN=integer();
    private static EntityDataAccessor<Integer> integer(){
        return SynchedEntityData.defineId(Icebreaker.class,EntityDataSerializers.INT);
    }
    private static final EntityDataAccessor<Float> SPEED=SynchedEntityData.defineId(Icebreaker.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEADING=SynchedEntityData.defineId(Icebreaker.class,EntityDataSerializers.FLOAT);
    private final Hull.Section[] sections=Arrays.stream(Hull.SHELL).map(b->new Hull.Section(this,b)).toArray(Hull.Section[]::new);
    private int fuel,total,hit,steps,generated;
    private double tx,ty,tz,speed;
    private float angle,pendingTurn;
    private long inputAt,winched=-1;
    private DriveInput order;
    private UUID pilot;
    private boolean salvaged;
    private ItemStack drawer=ItemStack.EMPTY;
    Icebreaker(EntityType<? extends Icebreaker> type,Level l){
        super(type,l);blocksBuilding=true;
        setId(ENTITY_COUNTER.getAndAdd(sections.length+1)+1);follow();
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b){
        b.define(ENERGY,-1).define(RESERVE,0).define(STATUS,0).define(BEAM,0).define(ECHO,0).define(HOT,0)
                .define(AHEAD,0).define(BROKEN,0).define(SPEED,0f).define(HEADING,0f);
    }
    private void follow(){if(sections!=null)for(var part:sections)part.follow();}
    @Override public void setPos(double x,double y,double z){super.setPos(x,y,z);follow();}
    @Override public void setYRot(float angle){
        super.setYRot(angle);
        if(level()!=null&&!level().isClientSide&&entityData!=null)entityData.set(HEADING,Mth.wrapDegrees(angle));
        follow();
    }
    @Override public void setId(int id){
        super.setId(id);
        if(sections!=null)for(int i=0;i<sections.length;i++)sections[i].setId(id+1+i);
    }
    @Override public boolean isMultipartEntity(){return true;}
    @Override public PartEntity<?>[] getParts(){return sections;}
    @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(3,4,3);}
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean canBeCollidedWith(){return !isRemoved();}
    @Override public boolean canCollideWith(Entity e){
        return e!=this && e.getRootVehicle()!=this && !e.isSpectator() && (e.canBeCollidedWith()||e instanceof LivingEntity);
    }
    @Override public boolean isControlledByLocalInstance(){return !level().isClientSide;}
    @Override public ItemStack getPickResult(){return HULL.toStack();}
    public static Icebreaker fromHit(Entity e){return e instanceof Icebreaker s?s:e instanceof Hull.Section p?p.getParent():null;}
    public State state(){return State.values()[entityData.get(STATUS)];}
    public int charge(){return level().isClientSide?Math.max(0,entityData.get(ENERGY)):Pack.charge(drawer);}
    public boolean equipped(){return level().isClientSide?entityData.get(ENERGY)>=0:!drawer.isEmpty();}
    public int reserve(){return level().isClientSide?entityData.get(RESERVE):fuel;}
    public int output(){return entityData.get(HOT);}
    public int opened(){return entityData.get(BROKEN);}
    public boolean lamp(){return entityData.get(BEAM)!=0;}
    public float speed(){return entityData.get(SPEED);}
    public int depth(){return entityData.get(ECHO)&255;}
    public Seafloor.Bed bed(){return Seafloor.Bed.values()[entityData.get(ECHO)>>>8];}
    public int ahead(){return entityData.get(AHEAD);}
    public Component powerLine(){return !equipped()?msg("drawer"):msg("meters",charge(),reserve(),output());}
    public Component seabed(){return msg("bottom",depth(),msg("bed."+bed().ordinal()),echoMillis(depth()));}
    private void sync(){
        entityData.set(ENERGY,equipped()?charge():-1);
        entityData.set(RESERVE,fuel);entityData.set(HOT,generated);
        entityData.set(SPEED,(float)speed);entityData.set(BROKEN,total);
    }
    private void mode(State state){entityData.set(STATUS,state.ordinal());}
    private void stop(State state){speed=0;mode(state);}
    public static Icebreaker launch(ServerPlayer p,BlockPos surface,float yaw,ItemStack kit){
        var l=p.serverLevel();var at=surface.getBottomCenter();
        if(!active(p)||p.isPassenger()||!kit.is(HULL.get())||!com.nucleolab.engineering.Precision.hull(p,kit)||!Float.isFinite(yaw)
                || !p.canInteractWithBlock(surface,1)||!Hull.loaded(l,at)||!Seafloor.raw(l.getBlockState(surface)))return null;
        var ship=SHIP.get().create(l);
        if(ship==null)return null;
        ship.moveTo(at,yaw,0);
        for(var part:ship.sections){
            var b=part.getBoundingBox();
            for(var pos:BlockPos.betweenClosed(BlockPos.containing(b.minX,b.minY,b.minZ),BlockPos.containing(b.maxX,b.maxY,b.maxZ)))
                if(!Seafloor.mayWork(p,pos))return null;
        }
        if(Hull.passage(ship,at,yaw,null,false)!=State.SAIL)return null;
        ship.fuel=Math.clamp(kit.getOrDefault(HEAT.get(),0),0,BURN);
        Access.placed(ship,p);ship.sync();
        if(!l.addFreshEntity(ship))return null;
        kit.consume(1,p);
        return ship;
    }
    @Override public InteractionResult interact(Player player,InteractionHand hand){
        if(isRemoved()||player.isSpectator())return InteractionResult.PASS;
        var held=player.getItemInHand(hand);
        if(held.is(Access.CARD.get())){
            if(player instanceof ServerPlayer user)Access.key(user,this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if(player.getVehicle()==this && (held.is(PING.get()) || held.is(LINE.get())))return InteractionResult.PASS;
        if(player.isPassenger())return InteractionResult.PASS;
        boolean core=held.is(PlantContent.FUEL_NAVAL_COMPACT.asItem()),pack=held.is(Grid.PACK.get());
        if(!held.isEmpty()&&!core&&!pack)return InteractionResult.PASS;
        if(hand==InteractionHand.MAIN_HAND&&held.isEmpty()&&(player.getOffhandItem().is(Grid.PACK.get())
                ||player.getOffhandItem().is(PlantContent.FUEL_NAVAL_COMPACT.asItem())))return InteractionResult.PASS;
        if(!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(!active(p)||!Access.ride(p,this,true))return InteractionResult.FAIL;
        if(!held.isEmpty()||player.isShiftKeyDown()){
            if(isVehicle()||speed!=0)p.displayClientMessage(msg("vacate"),true);
            else if(pack&&!equipped()){
                drawer=held.split(1);sync();p.displayClientMessage(powerLine(),true);
            }else if(core&&fuel==0){
                held.shrink(1);fuel=BURN;sync();p.displayClientMessage(powerLine(),true);
            }else if(!held.isEmpty())p.displayClientMessage(msg("occupied"),true);
            else if(equipped()){
                var item=drawer;drawer=ItemStack.EMPTY;generated=0;sync();give(p,item);
            }else{
                var kit=packed();salvaged=true;discard();give(p,kit);
            }
        }else if(p.startRiding(this)){
            p.setYRot(getYRot());p.setYHeadRot(getYRot());
            p.displayClientMessage(msg(p==getFirstPassenger()?"controls":"probe"),true);
        }else p.displayClientMessage(msg("seat"),true);
        return InteractionResult.CONSUME;
    }
    @Override protected boolean canAddPassenger(Entity e){
        int seat=getPassengers().size();
        return (e instanceof Player p && p.isAlive()&&!p.isSpectator()
                && (!(e instanceof ServerPlayer user)||Access.ride(user,this,false) && com.nucleolab.engineering.Escort.canDrive(this,user))
                || com.nucleolab.engineering.Escort.canSeat(this,e)) && seat<2 && speed==0
                && !level().getBlockCollisions(this,Hull.place(Hull.seat(seat),position(),getYRot())).iterator().hasNext();
    }
    @Override protected void removePassenger(Entity e){
        if(getFirstPassenger()==e){
            pilot=null;order=null;stop(State.READY);
        }
        super.removePassenger(e);
        if(!level().isClientSide)sync();
    }
    @Override protected Vec3 getPassengerAttachmentPoint(Entity e,EntityDimensions size,float scale){
        return offset(e==getFirstPassenger()?.46:-.46,e instanceof net.minecraft.world.entity.npc.Villager?.915:1.59,-.13,getYRot());
    }
    @Override protected void positionRider(Entity e,Entity.MoveFunction move){
        super.positionRider(e,move);
        if(level().isClientSide && e instanceof Player p && p.isLocalPlayer() && pendingTurn!=0f){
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
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity rider){
        // A quay on the opposite side takes priority over dropping into the sea.
        // A clear volume by itself is insufficient: it could hang over lava or air.
        Vec3 water=null;
        for(int h:new int[]{1,2})for(double z:new double[]{0,1,-1,2,-2})for(int side:new int[]{1,-1}){
            var feet=position().add(offset(2*side,h,z,getYRot()));
            var at=BlockPos.containing(feet);
            var space=rider.getDimensions(Pose.STANDING).makeBoundingBox(feet);
            if(!level().hasChunksAt(blockPosition(),at)||!level().getWorldBorder().isWithinBounds(space)
                    || !com.nucleolab.engineering.Escort.clearOfPortals(level(),space)
                    || !level().noCollision(rider,space)||level().containsAnyLiquid(space))continue;
            // noCollision ignores pushable players. A driver who just stepped
            // ashore may occupy the preferred plank. Try the rest of the quay
            // before telling the engineer that there is nowhere safe to stand.
            if(!level().getEntitiesOfClass(LivingEntity.class,space,e->e!=rider&&!e.isSpectator()).isEmpty())continue;
            var floor=level().getBlockState(at.below());
            if(rider.getType().isBlockDangerous(floor) || rider.getType().isBlockDangerous(level().getBlockState(at))
                    || rider.getType().isBlockDangerous(level().getBlockState(at.above())))continue;
            if(level().clip(new ClipContext(position().add(0,2.3,0),feet.add(0,.8,0),
                    ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,rider)).getType()!=HitResult.Type.MISS)continue;
            if(floor.isFaceSturdy(level(),at.below(),net.minecraft.core.Direction.UP))return feet;
            if(h==1 && water==null && Seafloor.wet(floor))water=feet;
        }
        return water!=null?water:position().add(0,1.55,0);
    }
    public boolean command(ServerPlayer p,DriveInput d){
        if(!active(p)||p.getVehicle()!=this||getFirstPassenger()!=p||!isAlive()||d.vehicle()!=getId()
                ||d.forward()< -1||d.forward()>1||d.left()< -1||d.left()>1||!Access.ride(p,this,false))return false;
        order=d;pilot=p.getUUID();inputAt=level().getGameTime();return true;
    }
    private void pay(int n){Pack.set(drawer,charge()-n);}
    void cut(){pay(ICE);total=Math.min(Integer.MAX_VALUE-1,total)+1;}
    private void sail(ServerPlayer p,long now){
        var l=p.serverLevel();
        if(order==null||!p.getUUID().equals(pilot)||now<inputAt||now-inputAt>8||!active(p)){
            stop(State.READY);return;
        }
        boolean ice=order.brake()&&order.forward()==1;
        if(!ice&&order.brake()){stop(State.BRAKE);return;}
        var helm=step(speed,order.forward(),order.left(),false);
        if(helm.cost()>charge()){stop(State.LOW);return;}
        if(helm.speed()==0 && helm.yawChange()==0){stop(State.READY);return;}
        float yaw=Mth.wrapDegrees(getYRot()+helm.yawChange());
        double v=ice?Math.min(.092,helm.speed()):helm.speed();
        var next=position().add(offset(0,0,v,yaw));
        int old=total;
        var clear=Hull.passage(this,next,yaw,p,ice&&v>0);
        if(clear!=State.SAIL){stop(clear);return;}
        if(helm.cost()>0)pay(helm.cost());
        setYRot(yaw);setPos(next);
        speed=v;mode(total==old&&!ice?State.SAIL:State.CUT);
    }
    private void clearEcho(){
        entityData.set(BEAM,0);entityData.set(ECHO,0);entityData.set(AHEAD,0);
    }
    private void ping(ServerPlayer p){
        var l=p.serverLevel();
        var here=blockPosition();
        if(charge()<2){
            clearEcho();return;
        }
        pay(2);
        var echo=Seafloor.sound(l,here);
        var next=Seafloor.sound(l,BlockPos.containing(position().add(offset(0,0,6,getYRot()))));
        entityData.set(ECHO,echo.depth()|(echo.kind().ordinal()<<8));
        entityData.set(AHEAD,next.kind()==Seafloor.Bed.ICE?-1:next.depth());
        boolean light=false;
        if(charge()>=LAMP && echo.depth()>4){
            for(var rider:getPassengers()){
                if(!(rider instanceof ServerPlayer operator) || !active(operator) || !operator.isHolding(PING.get()))continue;
                var at=here.below(Math.min(5,echo.depth()-2));
                light=l.getBlockState(at).is(LIGHT.get());
                if(!light && DiveLight.flash(operator,at)){pay(LAMP);light=true;}
                if(light)break;
            }
        }
        entityData.set(BEAM,light?1:0);
    }
    public void winch(ServerPlayer p,boolean rig){
        var l=p.serverLevel();
        var tool=p.getMainHandItem();
        if(p.getVehicle()!=this || !active(p)||!tool.is(rig?LINE.get():PING.get())||!isAlive()
                || l!=level()||!Access.ride(p,this,false)||!Hull.loaded(l,position()))return;
        if(!Hull.afloat(l,position(),getYRot())){p.displayClientMessage(msg("helm."+State.DRY.ordinal()),true);return;}
        if(speed!=0 || isTurning()){p.displayClientMessage(msg("park"),true);return;}
        if(winched>=0 && l.getGameTime()-winched<8){p.displayClientMessage(msg("busy"),true);return;}
        winched=l.getGameTime();
        var echo=Seafloor.sound(l,blockPosition());
        var hand=p.getOffhandItem();
        if(echo.kind()==Seafloor.Bed.LINE && l.getBlockEntity(echo.bed()) instanceof OpticalLine sensor){
            if(Access.view(p,sensor)){
                if(rig||hand.isEmpty())p.displayClientMessage(sensor.report(),true);
                else if(hand.is(Access.CARD.get()))Access.key(p,echo.bed());
                else sensor.service(p,hand);
            }
            return;
        }
        boolean bottle=hand.is(Items.GLASS_BOTTLE);
        int n=rig?WINCH:bottle?BOTTLE:CORER;
        if(charge()<n){p.displayClientMessage(msg("need",n),true);return;}
        if(echo.depth()<DEEP || (!echo.marine()&&!(rig&&echo.kind()==Seafloor.Bed.INLAND))
                || !Seafloor.mayWork(p,echo.bed())){
            p.displayClientMessage(msg("sea",DEEP),true);return;
        }
        if(rig){
            if(!Mooring.install(p,echo.target(),tool,hand)){p.displayClientMessage(msg("rig"),true);return;}
            award(p,"line");p.displayClientMessage(msg("linked"),true);
        }else if(bottle){
            hand.shrink(1);give(p,BRINE.toStack());p.displayClientMessage(msg("filled"),true);
        }else if(hand.isEmpty()&&Seafloor.collect(l,echo)){
            give(p,NODULE.toStack(com.nucleolab.team.Collective.benefit(p,16)?2:1));award(p,"sample");p.displayClientMessage(msg("grab"),true);
        }else{
            p.displayClientMessage(hand.isEmpty()?seabed():msg("probe"),true);return;
        }
        pay(n);sync();
    }
    private boolean isTurning(){
        return order!=null&&order.left()!=0 && level().getGameTime()-inputAt<=8;
    }
    @Override public void tick(){
        super.tick();
        if(isRemoved())return;
        if(level().isClientSide){
            float from=getYRot();
            float exact=entityData.get(HEADING);
            if(steps>0){
                angle=Math.abs(Mth.wrapDegrees(exact-angle))<8f?exact:angle;
                lerpPositionAndRotationStep(steps--,tx,ty,tz,angle,0);
            }else{
                float diff=Mth.wrapDegrees(exact-from);
                if(Math.abs(diff)>0.01f)setYRot(Mth.wrapDegrees(from+diff));
            }
            pendingTurn=Mth.wrapDegrees(getYRot()-from);
            return;
        }
        var l=(ServerLevel)level();
        for(var e:getPassengers())if(e instanceof ServerPlayer p && !Access.ride(p,this,false))p.stopRiding();
        generated=0;
        if(!Hull.loaded(l,position())){stop(State.BORDER);clearEcho();sync();return;}
        if(!Hull.afloat(l,position(),getYRot())){stop(State.DRY);clearEcho();sync();return;}
        if(equipped() && fuel>0){
            var flow=dispatch(fuel,charge(),Dispatch.STORAGE,true);
            fuel=flow.reserve();generated=flow.generated();
            if(generated>0)Pack.set(drawer,flow.stored());
        }
        if(getFirstPassenger() instanceof ServerPlayer p){
            var before=getBoundingBox();
            sail(p,l.getGameTime());
            com.nucleolab.engineering.Escort.contactPortal(this,before);
            if(tickCount%10==0)ping(p);
        }else{
            stop(State.READY);clearEcho();
        }
        sync();
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int ticks){
        tx=x;ty=y;tz=z;
        float exact=entityData.get(HEADING);
        angle=Math.abs(Mth.wrapDegrees(exact-yaw))<8f?exact:yaw;
        steps=1;
    }
    @Override public double lerpTargetX(){return steps>0?tx:getX();}
    @Override public double lerpTargetY(){return steps>0?ty:getY();}
    @Override public double lerpTargetZ(){return steps>0?tz:getZ();}
    @Override public float lerpTargetYRot(){return steps>0?angle:getYRot();}
    private ItemStack packed(){
        var item=HULL.toStack();
        if(fuel>0)item.set(HEAT.get(),fuel);
        return item;
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(isRemoved()||!Float.isFinite(amount)||amount<=0||isInvulnerableTo(source)
                ||source.getEntity()!=null&&hasPassenger(source.getEntity()))return false;
        if(level().isClientSide)return true;
        if(Access.protectedVehicle(this)&&(!(source.getEntity() instanceof ServerPlayer p)||!Access.ride(p,this,true)))return false;
        hit+=Math.clamp(Math.round(amount*10),1,50);
        if(hit>40 || source.getEntity() instanceof Player p && p.isCreative())kill();
        return true;
    }
    @Override public void kill(){
        if(isRemoved()||salvaged)return;
        salvaged=true;
        if(!level().isClientSide && level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)){
            if(equipped())spawnAtLocation(drawer);
            spawnAtLocation(packed());
        }
        super.kill();
    }
    @Override protected void addAdditionalSaveData(CompoundTag t){
        if(equipped())t.put("drawer",drawer.save(registryAccess()));
        t.putInt("reserve",fuel);t.putInt("floes",total);
    }
    @Override protected void readAdditionalSaveData(CompoundTag t){
        var d=ItemStack.parseOptional(registryAccess(),t.getCompound("drawer"));
        drawer=d.is(Grid.PACK.get()) ? d.copyWithCount(1) : ItemStack.EMPTY;
        fuel=Math.clamp(t.getInt("reserve"),0,BURN);total=Math.max(0,t.getInt("floes"));
        order=null;pilot=null;stop(State.READY);sync();follow();
    }
}
