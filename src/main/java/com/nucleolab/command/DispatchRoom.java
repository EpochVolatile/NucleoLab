package com.nucleolab.command;

import com.nucleolab.machine.Vault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

import static com.nucleolab.machine.Vault.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The plant courts are drawn in the same frame as their six dispatch desks
 * or the paired reactor protection panels. No console is moved or cloned. */
final class DispatchRoom {
    private DispatchRoom(){}
    static void draw(boolean gif,Map<BlockPos,BlockState> blocks,BlockPos base,Direction f){
        var v=new Vault(f,(x,y,z,state)->{
            if(abs(x)>(gif?18:11)||z<(gif?2:1)||z>(gif?43:14)||y>(gif?17:12))return;
            var p=base.relative(f,z).relative(f.getClockWise(),x).above(y);
            blocks.putIfAbsent(p,state);
        });
        if(gif)dispatch(v);
        else {
            for(int i=0;i<3;i++){
                int x=2*i-2;
                CampusStations.mesh(blocks,base.relative(f,8).relative(f.getClockWise(),x).above(),f,"panel"+i);
                v.strut(x,4,8,x,4,11,i==0?CYAN_CONCRETE:i==1?ORANGE_TERRACOTTA:LIGHT_BLUE_CONCRETE);
                v.set(x,4,7,SEA_LANTERN);
            }
            control(v);
        }
    }
    private static void dispatch(Vault v){
        var f=new Finish(IRON_BLOCK,BLUE_TERRACOTTA,LIGHT_BLUE_STAINED_GLASS);
        for(int x=-18;x<=18;x++)for(int z=2;z<=43;z++){
            double d=hypot(x,z-24),a=atan2(z-24,x);
            double ray=abs(IEEEremainder(a,PI/3));
            if(d<13||d<18&&d*sin(ray)<2.3||hypot(x,z<24?z-10:z-38)<8.5){
                v.set(x,0,z,abs(d-12)<.67||d*sin(ray)<.6?BLUE_TERRACOTTA:
                        abs(d-10)<.4?SEA_LANTERN:SMOOTH_STONE);
            }
            if(abs(d-12)<.58&&d*sin(ray)>2.1&&abs(x)>7){
                for(int y=1;y<=6;y++)
                    v.set(x,y,z,y==1||y==6?IRON_BLOCK:z%4==0?BLUE_TERRACOTTA:LIGHT_BLUE_STAINED_GLASS);
            }
        }
        v.lantern(0,7,24,12,12,8,4,12,0,f);
        v.ring(0,7,24,12.55,12.55);
        v.ring(0,6,24,11.75,11.75);
        for(int i=0;i<6;i++){
            double a=i*PI/3;
            for(int s:new int[]{-1,1}) {
                double x=cos(a),z=sin(a),dx=2*s*z,dz=-2*s*x;
                v.strut(dx+8*x,8,24+dz+8*z,dx+16*x,5,24+dz+16*z,BLUE_TERRACOTTA);
                v.column((int)round(dx+16*x),(int)round(24+dz+16*z),1,5,f);
                v.column((int)round(dx+12*x),(int)round(24+dz+12*z),1,7,f);
            }
        }
        v.barrel(0,5,2,5,4,10,4,false,STEEL);
        v.barrel(0,5,36,5,4,7,4,false,STEEL);
        for(int z:new int[]{3,11,37,42})for(int x:new int[]{-5,5})v.column(x,z,1,5,f);
    }
    private static void control(Vault v){
        for(int x=-11;x<=11;x++)for(int z=1;z<=14;z++){
            double d=hypot(x/11.,(z-7.)/7);
            if(abs(d-1)>.072||abs(x)<5||z>=6&&z<=9)continue;
            for(int y=1;y<=6;y++)
                v.set(x,y,z,y==1||y==6?POLISHED_ANDESITE:abs(x)%4==0?
                        BLUE_TERRACOTTA:LIGHT_BLUE_STAINED_GLASS);
        }
        for(int x=-5;x<=5;x++){
            int z=8+(int)round(sqrt(36-x*x));
            for(int y=3;y<=5;y++)v.set(x,y,z,y==5?BLUE_TERRACOTTA:
                    x%3==0?SEA_LANTERN:CYAN_STAINED_GLASS);
        }
        v.lantern(0,6,8,11,6,5,3,10,0,STEEL);
        v.ring(0,6,8,11,6);
        v.bow(0,4,2,7,4,false,false);
        v.bow(0,4,3,7,4,false,false);
        for(int s:new int[]{-1,1}){
            v.column(7*s,2,1,5,STEEL);
            v.column(10*s,11,1,6,STEEL);
        }
    }
}
