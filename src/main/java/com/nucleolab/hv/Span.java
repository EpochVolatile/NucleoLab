package com.nucleolab.hv;

import com.nucleolab.physics.hvgrid.Transmission;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Endpoints and the seven suspension pins are shared by obstacle checks and the client mesh. */
public final class Span {
    public final BlockPos a,b;
    public final Direction first,second;
    public final boolean paid;
    public final double length;
    private List<BlockPos> corridor;
    public Span(BlockPos a,BlockPos b,Direction first,Direction second,boolean paid){
        this.a=a.immutable();this.b=b.immutable();
        this.first=first;this.second=second;this.paid=paid;
        length=Transmission.length(distance(a,b),b.getY()-a.getY());
    }
    public BlockPos other(BlockPos pos){return a.equals(pos)?b:a;}
    public static double distance(BlockPos a,BlockPos b){
        return Math.hypot(a.getX()-b.getX(),a.getZ()-b.getZ());
    }
    private static int dot(BlockPos a,BlockPos b,Direction normal){
        return (b.getX()-a.getX())*normal.getStepX()+(b.getZ()-a.getZ())*normal.getStepZ();
    }
    public boolean aligned(){
        double d=distance(a,b);
        return Math.abs(dot(a,b,first))>=d*.70 && Math.abs(dot(a,b,second))>=d*.70;
    }
    public boolean inRange(){
        double d=distance(a,b);
        return d>=Transmission.MIN_SPAN&&d<=Transmission.MAX_SPAN&&Math.abs(a.getY()-b.getY())<=Transmission.MAX_RISE;
    }
    public static Vec3 pin(BlockPos pos,Direction axis,LineShape.Pin pin){
        var across=axis.getClockWise();
        return new Vec3(pos.getX()+.5+pin.x()*across.getStepX()/16.,pos.getY()+pin.y()/16.,
                pos.getZ()+.5+pin.x()*across.getStepZ()/16.);
    }
    public Vec3 point(LineShape.Pin p,double t){
        var u=pin(a,first,p);
        var v=pin(b,Math.signum(dot(a,b,first))==Math.signum(dot(a,b,second))?second:second.getOpposite(),p);
        return new Vec3(u.x+(v.x-u.x)*t,Transmission.height(u.y,v.y,distance(a,b),t),u.z+(v.z-u.z)*t);
    }
    /** Cache only geometry. Each service pass checks the live chunks, including the middle of the span. */
    public List<BlockPos> cells(){
        if(corridor==null){
            var set=new LinkedHashSet<BlockPos>();
            for(var p:LineShape.PINS)for(int i=0;i<=192;i++)set.add(BlockPos.containing(point(p,i/192.)));
            corridor=List.copyOf(set);
        }
        return corridor;
    }
    public String inspect(ServerLevel world){
        for(var p:cells()){
            if(!world.isLoaded(p))return "sleep";
            var s=world.getBlockState(p);
            if(s.isAir())continue;
            if(s.getBlock() instanceof LineSection){
                var host=LineSection.root(s,p);
                if(host.equals(a)||host.equals(b))continue;
            }
            return "crossing";
        }
        return "ok";
    }
}
