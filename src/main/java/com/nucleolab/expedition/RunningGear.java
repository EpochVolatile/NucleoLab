package com.nucleolab.expedition;

import com.nucleolab.physics.expedition.Traverse;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;

/** Local +Z points forward, +X is the driver's left. Part IDs are reserved by the parent. */
final class RunningGear {
    private RunningGear() {}
    private static final double HALF=Traverse.WHEELBASE/2, TREAD=Traverse.TRACK/2;
    private static final double R=Traverse.WHEEL/2, W=.153, GUARD=R+.476;
    private static final AABB DECK=new AABB(-.38,.54,-1.51,.38,.67,-.81);
    private static final AABB DIRECT=new AABB(-.38,.54,-1.51,.38,.78,-.81);
    private static final AABB THERMAL=new AABB(-.38,.54,-1.51,.38,1.187,-.81);
    static final AABB[] PARTS={
        new AABB(-.65,.36,.7,.65,.80,1.568), new AABB(-.65,.36,-1.55,.65,.68,-.7),
        new AABB(TREAD-W,0,HALF-R,TREAD+W,GUARD,HALF+R),
        new AABB(-TREAD-W,0,HALF-R,-TREAD+W,GUARD,HALF+R),
        new AABB(TREAD-W,0,-HALF-R,TREAD+W,GUARD,-HALF+R),
        new AABB(-TREAD-W,0,-HALF-R,-TREAD+W,GUARD,-HALF+R),
        new AABB(-.64,.68,Traverse.MAST-.069,-.50,1.51,Traverse.MAST+.069),
        new AABB(-.82,1.42,Traverse.MAST-.166,-.32,1.92,Traverse.MAST+.182), DECK
    };

    static Vec3 offset(double x,double y,double z,float yaw) {
        return new Vec3(x,y,z).yRot(-yaw*Mth.DEG_TO_RAD);
    }
    static AABB transform(AABB shape, Vec3 at, float yaw) {
        return transform(shape,at,yaw,0);
    }
    private static AABB transform(AABB shape,Vec3 at,float yaw,int steering) {
        var c=shape.getCenter();
        // A steered tyre pivots around its own axle centre, not the chassis origin.
        var world=offset(c.x,c.y,c.z,yaw).add(at);
        int axle=shape==PARTS[2]||shape==PARTS[3]?1:shape==PARTS[4]||shape==PARTS[5]?-1:0;
        float angle=(yaw-Traverse.wheelYaw(steering,axle))*Mth.DEG_TO_RAD;
        double s=Math.abs(Mth.sin(angle)), b=Math.abs(Mth.cos(angle));
        return AABB.ofSize(world,shape.getXsize()*b+shape.getZsize()*s,shape.getYsize(),
                shape.getZsize()*b+shape.getXsize()*s);
    }
    /** A turned tyre projects slightly beyond the bumper. When pulling away from
     * contact, let the trailing axle clear it before engaging the steering rack.
     * The normal swept collision checks still decide whether the car can move. */
    static int steering(Rover car,int requested,int drive) {
        if (requested==0 || drive==0 || requested==car.steering() || car.speed()*drive<0) return requested;
        int axle=drive<0?2:4;
        for (int i=axle;i<axle+2;i++) {
            var turned=transform(PARTS[i],car.position(),car.getYRot(),requested).deflate(1e-5);
            if (!car.level().noCollision(car,turned)) return 0;
        }
        return requested;
    }
    static AABB crew(Vec3 at,float yaw,int index) {
        var where=at.add(offset(index==0?.37:-.37,.15,-.08,yaw));
        return AABB.ofSize(where.add(0,.90,0),.60,1.80,.60);
    }
    static AABB body(Vec3 at) {
        return AABB.ofSize(at.add(0,.7565,0),1.4,1.153-Traverse.CLEARANCE,1.4);
    }
    static AABB generator(int type) {
        return type>=4?THERMAL:type>0?DIRECT:DECK;
    }
    static List<AABB> envelope(Rover car,Vec3 at,float yaw,int people) {
        var pieces=new ArrayList<AABB>(PARTS.length+people+1);
        pieces.add(body(at));
        for (var local:PARTS) pieces.add(transform(local==DECK?generator(car.module()):local,at,yaw,car.steering()));
        for (int i=0;i<people;i++) pieces.add(crew(at,yaw,i));
        return pieces;
    }
    static AABB bounds(Vec3 center) {
        return new AABB(center.x-2,center.y,center.z-2,center.x+2,center.y+2.02,center.z+2);
    }
    static boolean loaded(Rover car,Vec3 at) {
        var l=car.level();
        for (double x:new double[]{-2,2}) for (double z:new double[]{-2,2})
            if (!l.isLoaded(BlockPos.containing(at.x+x,at.y,at.z+z))) return false;
        return true;
    }
    static boolean fits(Rover car,List<AABB> boxes) {
        var world=car.level();
        for (var volume:boxes) {
            var b=volume.deflate(1e-5);
            if (!world.getWorldBorder().isWithinBounds(b) || !world.noCollision(car,b)) return false;
        }
        return true;
    }
    static boolean supports(Rover car,Vec3 at,float yaw) {
        for (int i=2;i<6;i++) {
            // The tread touches the ground below its axle. A block under
            // just the leading edge of the tyre is not a parking surface.
            var center=PARTS[i].getCenter();
            var patch=AABB.ofSize(new Vec3(center.x,-.04,center.z),Traverse.WIDTH,.08,.18);
            var box=transform(patch,at,yaw);
            if (!car.level().getBlockCollisions(car,box).iterator().hasNext()) return false;
        }
        return true;
    }

    /** All four wheels, nose, tail, antenna and every seated player's head are considered.
     * A rise can be at most one game block. Check overhead clearance before stepping up. */
    static double clearance(Rover car,Vec3 next,float heading) {
        int riders=car.getPassengers().size();
        var after=envelope(car,next,heading,riders);
        var world=car.level();
        double up=0;
        for (int i=0;i<after.size();i++) {
            var volume=after.get(i).deflate(1e-5);
            if (!world.getWorldBorder().isWithinBounds(volume) || !world.getEntityCollisions(car,volume).isEmpty())
                return -1;
            for (var shape:world.getBlockCollisions(car,volume)) {
                if (i>=7) return -1;
                for (var box:shape.toAabbs()) if (box.intersects(volume)) {
                    double delta=box.maxY-next.y;
                    if (delta>1.00001) return -1;
                    up=Math.max(up,delta);
                }
            }
        }
        if (up<=0) return 0;
        for (var before:envelope(car,car.position(),car.getYRot(),riders))
            if (!world.noCollision(car,before.expandTowards(0,up,0).deflate(1e-5))) return -1;
        return fits(car,envelope(car,next.add(0,up,0),heading,riders)) ? up : -1;
    }

    /** Sweep down rather than teleporting over slabs, narrow ridges or fluids. */
    static double fall(Rover car,double wanted) {
        double dy=wanted;
        var boxes=envelope(car,car.position(),car.getYRot(),car.getPassengers().size());
        for (var box:boxes) {
            if (dy>=-1e-7) return 0;
            dy=Entity.collideBoundingBox(car,new Vec3(0,dy,0),box,car.level(),
                    car.level().getEntityCollisions(car,box.expandTowards(0,dy,0))).y;
        }
        return Math.min(0,dy);
    }

    static final class Part extends PartEntity<Rover> {
        final AABB local;
        Part(Rover parent,AABB local) {
            super(parent);
            this.local=local;
            blocksBuilding=true;
        }
        void follow() {
            var car=getParent();
            var box=transform(local==DECK?generator(car.module()):local,car.position(),car.getYRot(),car.steering());
            setPos(box.getCenter().x,box.minY,box.getCenter().z);
            setBoundingBox(box);
        }
        @Override public boolean isPickable() { return !getParent().isRemoved(); }
        @Override public boolean canBeCollidedWith() { return !getParent().isRemoved(); }
        @Override public boolean is(Entity e) { return e==this || e==getParent(); }
        @Override public Entity getRootVehicle() { return getParent().getRootVehicle(); }
        @Override public ItemStack getPickResult() { return getParent().getPickResult(); }
        @Override public boolean hurt(DamageSource source,float n) { return getParent().hurt(source,n); }
        @Override public InteractionResult interact(Player p,InteractionHand hand) { return getParent().interact(p,hand); }
        @Override public boolean shouldBeSaved() { return false; }
        @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
        @Override protected void addAdditionalSaveData(CompoundTag nbt) {}
        @Override protected void readAdditionalSaveData(CompoundTag nbt) {}
    }
}
