package com.nucleolab.megascience;

import com.nucleolab.machine.FieldMeshes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** The monitored, walkable part of each exhibit. Never acquire a ticket for a distant wing. */
public enum BeamHardware {
    FLASH, HFRS, ARRAY;

    public record Part(String id,int right,int ahead) {
        public BlockPos origin(BlockPos desk,Direction f){
            return desk.relative(f.getClockWise(),right).relative(f,ahead);
        }
    }

    private final List<Part> parts;
    BeamHardware(){
        var list=new ArrayList<Part>();
        switch(name()){
            case "FLASH" -> {
                for(int i=0;i<27;i++)list.add(new Part("fel"+(i%9),3,i-13));
            }
            case "HFRS" -> {
                for(int i=-14;i<=14;i++)list.add(new Part("transport"+separator(i),3+offset(i),i));
            }
            default -> {
                list.add(new Part("ed",-5,3));
                list.add(new Part("md",6,4));
                list.add(new Part("wcda",-3,12));
            }
        }
        parts=List.copyOf(list);
    }

    public List<Part> parts(){return parts;}

    // Projected two-stage dogleg. 11 dipoles in three-metre mounting bays.
    private static final class Path {
        static final int[] BENDS={-78,-61,-45,-29,-11,11,27,42,56,70,84};
    }
    public static int separator(int i){
        for(int b:Path.BENDS)if(Math.abs(i-b)<=1)return 5;
        if(i==-90||i==89||i==0)return 6;
        if(Math.abs(i)==50||Math.abs(i)==19)return 7;
        int j=Math.floorMod(i,15);
        if(j==5||j==7||j==9)return 4;
        return j%4==0?1:0;
    }
    public static int offset(int i){
        return (int)Math.round(2*(1-Math.cos(Math.PI*i/32)));
    }

    public BlockPos missing(Level level,BlockPos desk,Direction f){
        for(var part:parts){
            var pos=FieldMeshes.missing(level,part.origin(desk,f),f,part.id);
            if(pos!=null)return pos;
        }
        return null;
    }
    public static void report(ServerPlayer player,BlockPos p){
        if(player!=null&&p!=null)player.displayClientMessage(Component.translatable(
                player.serverLevel().isLoaded(p)?"beam.nucleolab.missing":"beam.nucleolab.unloaded",
                p.getX(),p.getY(),p.getZ()),false);
    }
}
