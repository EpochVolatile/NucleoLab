package com.nucleolab.field;

import com.nucleolab.physics.field.FieldPhysics.*;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.*;
import net.minecraft.world.level.block.state.BlockState;
import static com.nucleolab.field.Field.*;

public final class Survey {
    public static Layer layer(BlockState s){
        if(s.is(RadiationContent.URANINITE.get()))return Layer.URANIUM;
        if(s.is(MONAZITE.get()))return Layer.MONAZITE;
        if(s.is(OKLO.get()))return Layer.OKLO;
        if(s.is(ZIRCON.get()))return Layer.ZIRCON;
        if(s.is(FLUOR.get()))return Layer.FLUORITE;
        if(s.is(BRINE.get()))return Layer.LITHIUM;
        if(s.is(RadiationContent.BORAX.get()))return Layer.BORAX;
        if(s.is(RadiationContent.GALENA.get()))return Layer.GALENA;
        if(s.is(BlockTags.COAL_ORES))return Layer.COAL;
        if(s.getFluidState().is(FluidTags.WATER))return Layer.WATER;
        return Layer.ROCK;
    }
    public static Spectrum scan(ServerLevel l,BlockPos p){
        var result=Spectrum.BACKGROUND;
        for(var q:BlockPos.betweenClosed(p.offset(-8,-8,-8),p.offset(8,8,8))){
            if(!l.isInWorldBounds(q)||!l.isLoaded(q))continue;
            var layer=layer(l.getBlockState(q));
            if(layer.bi+layer.tl>0)result=result.add(layer,q.getX()-p.getX(),q.getY()-p.getY(),q.getZ()-p.getZ());
        }
        return result;
    }
    public static BlockPos ore(ServerLevel l,BlockPos p){
        if(!l.isInWorldBounds(p)||!l.isLoaded(p))return null;
        for(int y=p.getY()-1;y>=l.getMinBuildHeight();y--){
            var q=p.atY(y);
            if(layer(l.getBlockState(q))==Layer.URANIUM)return q;
        }
        return null;
    }
}
