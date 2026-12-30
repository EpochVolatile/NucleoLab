package com.nucleolab.team;

import com.nucleolab.field.ProcessUnit;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.hv.LineEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/** Only live production or an authenticated line delivery renews a receipt. Never infer it from stored FE. */
public final class Utility {
    private Utility(){}
    public static boolean live(BlockEntity source){
        if(source==null||source.isRemoved()||source.getLevel()==null)return false;
        long now=source.getLevel().getGameTime();
        if(source instanceof ProcessUnit u)return u.generator()&&u.utilityUntil>=now;
        if(source instanceof GiantTurbineControllerBlockEntity t)return t.utilityUntil>=now;
        return source instanceof LineEntity tap&&tap.cleanOutput()!=null&&tap.utilityUntil>=now;
    }
    public static boolean required(BlockEntity b){
        return Progression.grid.getAsBoolean()&&b.getPersistentData().getBoolean("nucleolab:requires_utility");
    }
    private static final String LINK="nucleolab:regional_feed";
    public static boolean connect(BlockEntity consumer,net.minecraft.core.BlockPos p){
        if(!(consumer.getLevel() instanceof ServerLevel l)||!l.isLoaded(p)||!p.closerThan(consumer.getBlockPos(),129)
                ||!Access.mayConnect(consumer,p)||com.nucleolab.climate.ClimateUnit.turbine(l.getBlockEntity(p))==null)return false;
        consumer.getPersistentData().putLong(LINK,p.asLong());consumer.setChanged();
        return true;
    }
    public static boolean adjacent(BlockEntity consumer){
        if(!(consumer.getLevel() instanceof ServerLevel l))return false;
        if(consumer.getPersistentData().contains(LINK)){
            var p=net.minecraft.core.BlockPos.of(consumer.getPersistentData().getLong(LINK));
            if(l.isLoaded(p)&&live(l.getBlockEntity(p))&&Access.mayConnect(consumer,p))return true;
        }
        for(var dir:Direction.values()){
            var p=consumer.getBlockPos().relative(dir);
            if(l.isLoaded(p)&&live(l.getBlockEntity(p))&&Access.mayConnect(consumer,p))return true;
        }
        return false;
    }
}
