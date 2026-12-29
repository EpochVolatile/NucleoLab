package com.nucleolab.ocean;

import com.nucleolab.physics.ocean.OceanModel;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;

/** +Z is the bow. Water surface is just below local Y=1. */
final class Hull {
    private Hull(){}
    private static AABB band(double beam,double low,double high,double aft,double fore){
        return new AABB(-beam/2,low,aft,beam/2,high,fore);
    }
    static final AABB[] SHELL={
            band(1.62,.16,1.54,-3.26,-2.40),band(2.24,.10,1.61,-2.40,-1.36),
            band(2.46,.08,1.48,-1.36,-.1),band(2.46,.08,1.49,-.10,1.18),
            band(2.22,.18,1.61,1.18,2.03),band(1.78,.33,1.73,2.03,2.65),
            band(1.22,.51,1.87,2.65,3.13),band(.67,.70,1.94,3.13,3.49),
            band(1.68,1.61,2.48,-2.39,-1.35),band(.42,2.48,3.86,-1.92,-1.48),
            band(1.76,1.48,2.32,.93,1.18),band(1.68,1.48,1.92,-.97,-.53),
            new AABB(-1.18,1.46,-1.32,-.99,2.02,1.13),
            new AABB(.99,1.46,-1.32,1.18,2.02,1.13)
    };
    static Vec3 offset(double x,double y,double z,float yaw){return new Vec3(x,y,z).yRot(-yaw*Mth.DEG_TO_RAD);}
    static AABB place(AABB local,Vec3 at,float yaw){
        float a=yaw*Mth.DEG_TO_RAD;
        double s=Math.abs(Mth.sin(a)),c=Math.abs(Mth.cos(a));
        return AABB.ofSize(at.add(local.getCenter().yRot(-a)),c*local.getXsize()+s*local.getZsize(),local.getYsize(),
                s*local.getXsize()+c*local.getZsize());
    }
    static boolean loaded(ServerLevel l,Vec3 at){
        for(int x:new int[]{-5,5})for(int z:new int[]{-5,5}){
            var p=BlockPos.containing(at.x+x,at.y,at.z+z);
            if(Seafloor.loaded(l,p)==null)return false;
        }
        return true;
    }
    static boolean afloat(ServerLevel l,Vec3 at,float yaw){
        return afloat(l,at,yaw,Set.of());
    }
    private static boolean afloat(ServerLevel l,Vec3 at,float yaw,Set<BlockPos> opening){
        for(int i=-2;i<=2;i+=2){
            var p=BlockPos.containing(at.add(offset(0,.4,i,yaw)));
            if((!Seafloor.wet(l.getBlockState(p))&&!opening.contains(p))||!Seafloor.wet(l.getBlockState(p.below()))
                    ||Seafloor.wet(l.getBlockState(p.above())))return false;
        }
        return true;
    }
    static AABB seat(int i){
        return band(.64,1.50,3.27,-.43,.30).move(i==0?.46:-.46,0,0);
    }
    static final class Section extends PartEntity<Icebreaker> {
        final AABB local;
        Section(Icebreaker ship,AABB local){
            super(ship);this.local=local;blocksBuilding=true;
        }
        void follow(){
            var b=place(local,getParent().position(),getParent().getYRot());
            setPos(b.getCenter().x,b.minY,b.getCenter().z);setBoundingBox(b);
        }
        @Override public boolean isPickable(){return !getParent().isRemoved();}
        @Override public boolean canBeCollidedWith(){return !getParent().isRemoved();}
        @Override public boolean is(Entity e){return e==this||e==getParent();}
        @Override public Entity getRootVehicle(){return getParent().getRootVehicle();}
        @Override public ItemStack getPickResult(){return getParent().getPickResult();}
        @Override public boolean hurt(DamageSource s,float n){return getParent().hurt(s,n);}
        @Override public InteractionResult interact(Player p,InteractionHand h){return getParent().interact(p,h);}
        @Override public boolean shouldBeSaved(){return false;}
        @Override protected void defineSynchedData(SynchedEntityData.Builder b){}
        @Override protected void addAdditionalSaveData(CompoundTag t){}
        @Override protected void readAdditionalSaveData(CompoundTag t){}
    }

    /** Test the swept hull and both people's headroom before touching a single ice block. */
    static Icebreaker.State passage(Icebreaker ship,Vec3 next,float yaw,ServerPlayer driver,boolean cutting){
        var l=(ServerLevel)ship.level();
        if(!loaded(l,next)||!loaded(l,ship.position()))return Icebreaker.State.BORDER;
        var ice=new LinkedHashSet<BlockPos>();
        for(int i=0;i<SHELL.length+2;i++){
            var local=i<SHELL.length?SHELL[i]:seat(i-SHELL.length);
            var sweep=place(local,ship.position(),ship.getYRot()).minmax(place(local,next,yaw)).deflate(1e-5);
            if(!l.getWorldBorder().isWithinBounds(sweep))return Icebreaker.State.BORDER;
            // Only the reinforced, forward end can open a path through single-layer ice.
            if(i>=4&&i<=7 && cutting && driver!=null){
                for(var p:BlockPos.betweenClosed(BlockPos.containing(sweep.minX,sweep.minY,sweep.minZ),
                        BlockPos.containing(sweep.maxX,sweep.maxY,sweep.maxZ))){
                    var s=l.getBlockState(p);
                    if(p.getY()==ship.blockPosition().getY() && Seafloor.ice(s))ice.add(p.immutable());
                    else if(!s.getCollisionShape(l,p).isEmpty() || s.getFluidState().is(net.minecraft.tags.FluidTags.LAVA))
                        return Icebreaker.State.STOP;
                }
                if(!l.getEntityCollisions(ship,sweep).isEmpty())return Icebreaker.State.STOP;
            }else if(!l.noCollision(ship,sweep))return Icebreaker.State.STOP;
        }
        if(!afloat(l,next,yaw,ice))return Icebreaker.State.DRY;
        if(!ice.isEmpty()){
            if(ice.size()>4 || ship.charge()<ice.size()*OceanModel.ICE+14)return Icebreaker.State.LOW;
            for(var p:ice)if(!Seafloor.floe(driver,p) || !Seafloor.consent(driver,p))return Icebreaker.State.STOP;
            for(var p:ice)if(!Seafloor.floe(driver,p))return Icebreaker.State.STOP;
            for(var p:ice){
                if(!l.setBlock(p,Blocks.WATER.defaultBlockState(),3))return Icebreaker.State.STOP;
                ship.cut();
                l.levelEvent(2001,p,net.minecraft.world.level.block.Block.getId(Blocks.ICE.defaultBlockState()));
            }
            SeaLab.award(driver,"floe");
        }
        return Icebreaker.State.SAIL;
    }
}
