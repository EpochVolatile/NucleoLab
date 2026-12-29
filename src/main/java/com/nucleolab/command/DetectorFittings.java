package com.nucleolab.command;

import com.nucleolab.machine.FieldMeshes;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.*;

/** Process-side fit-out within each site's checked footprint. Never overwrite functional blocks. */
final class DetectorFittings {
    private final Map<BlockPos,BlockState> cells;
    private final BlockPos base;
    private final Direction f;
    DetectorFittings(Map<BlockPos,BlockState> cells,BlockPos base,Direction f){
        this.cells=cells;
        this.base=base;
        this.f=f;
    }
    private BlockPos at(int x,int h,int z){
        return base.relative(f,z).relative(f.getClockWise(),x).above(h);
    }
    private void add(int x,int y,int z,Block block){
        cells.putIfAbsent(at(x,y,z),block.defaultBlockState());
    }
    private void mesh(String name,int x,int y,int z){
        FieldMeshes.draw(name,f,(p,s)->cells.putIfAbsent(at(x+p.getX(),y+p.getY(),z+p.getZ()),s));
    }

    private void growth(int x,int z,boolean puller,boolean tall){
        mesh("porthole",x,2,z-2);
        mesh(puller?"pullhead":"zones",x,6,z);
        if(!tall)return;
        for(int h=2;h<=7;h++){
            add(x-2,h,z,puller?POLISHED_DEEPSLATE:WAXED_CUT_COPPER);
            add(x+2,h,z,puller?POLISHED_DEEPSLATE:WAXED_CUT_COPPER);
        }
        for(int side:new int[]{-2,2})add(x+side,1,z,IRON_BLOCK);
        for(int i=-2;i<=2;i++)add(x+i,8,z,puller?YELLOW_TERRACOTTA:POLISHED_ANDESITE);
        add(x,7,z,puller?CHAIN:LIGHT_BLUE_STAINED_GLASS);
        for(int s:new int[]{-1,1})add(x+s,7,z,puller?IRON_BARS:ORANGE_STAINED_GLASS);
    }

    private void microwave(int x,int z){
        mesh("waveguide",x,4,z);
        mesh("loadlock",x-2,2,z);
        mesh("passtray",x-2,1,z);
        for(int i=-1;i<=1;i++){
            add(x+i,3,z-2,i==0?SEA_LANTERN:BLUE_CONCRETE);
            add(x+i,4,z+1,i==0?WAXED_CUT_COPPER:POLISHED_ANDESITE);
        }
        for(int h=1;h<=3;h++)add(x+2,h,z,h==2?CYAN_STAINED_GLASS:BLUE_CONCRETE);
    }

    void foundry(boolean full){
        int z=full?31:18;
        growth(full?-5:-8,z,false,full);
        growth(full?5:-4,z,true,full);
        microwave(full?17:9,z);
        if(full){
            // Light baffles sit behind the two sample ports. The cross-aisle is left clear.
            for(int x=-4;x<=4;x++){
                for(int h=1;h<=4;h++)if(Math.abs(x)>1)
                    add(x,h,25,h==2?TINTED_GLASS:BLACK_CONCRETE);
                add(x,5,25,BLUE_TERRACOTTA);
                add(x,5,24,BLACK_CONCRETE);
                add(x,5,23,x%3==0?RED_TERRACOTTA:POLISHED_DEEPSLATE);
            }
            for(int s:new int[]{-1,1}){
                mesh("passtray",s*2,1,23);
                mesh("vialrack",s*8,1,30);
                for(int x=2;x<=8;x++)add(s*x,6,26,x%4==0?SEA_LANTERN:WAXED_CUT_COPPER);
                for(int d=26;d<=31;d++)add(8*s,6,d,IRON_BLOCK);
                for(int y=1;y<=5;y++)add(8*s,y,29,y==3?YELLOW_TERRACOTTA:POLISHED_ANDESITE);
            }
            mesh("passtray",21,1,32);
        }else{
            mesh("passtray",1,1,18);
            mesh("passtray",5,1,18);
            for(int x=0;x<=6;x++){
                add(x,1,19,POLISHED_DEEPSLATE);
                add(x,2,19,x<5?TINTED_GLASS:LIGHT_BLUE_STAINED_GLASS);
                add(x,3,19,x==5?SEA_LANTERN:CYAN_TERRACOTTA);
            }
        }
    }

    void course(){
        growth(-6,8,false,false);
        growth(-2,8,true,false);
        mesh("passtray",0,1,8);
        mesh("vialrack",4,1,9);
        for(int x=-7;x<=7;x++){
            add(x,1,10,POLISHED_DEEPSLATE);
            add(x,2,10,x<0?ORANGE_TERRACOTTA:x<4?CYAN_CONCRETE:BLUE_CONCRETE);
            if(x%2==0)add(x,3,10,x<0?WAXED_CUT_COPPER:x<4?TINTED_GLASS:SEA_LANTERN);
        }
        for(int x:new int[]{-6,-2,2,6})add(x,2,9,IRON_BARS);
    }

    void teachingRing(){
        // Exploded cross section on its own cradle, leaving the middle of the ring empty.
        add(2,0,4,POLISHED_ANDESITE);
        add(2,1,4,IRON_BLOCK);
        mesh("barrelslice",2,2,4);
        mesh("loadlock",-2,1,4);
        add(-2,0,4,POLISHED_DEEPSLATE);
    }

    void cleanroom(){
        for(int z=5;z<=16;z++){
            add(-10,1,z,POLISHED_ANDESITE);
            add(-10,2,z,z<8?WAXED_CUT_COPPER:z<11?LIGHT_BLUE_STAINED_GLASS:
                    z<14?CYAN_STAINED_GLASS:WHITE_STAINED_GLASS);
            add(-10,3,z,z%3==0?SEA_LANTERN:SMOOTH_QUARTZ);
        }
        for(int z=6;z<=15;z+=3){
            mesh(z==6?"loadlock":z==9?"vialrack":"passtray",-9,1,z);
            add(-9,3,z,CYAN_CONCRETE);
        }
        mesh("vialrack",-3,1,9);
        mesh("passtray",3,1,9);
        for(int x=-3;x<=3;x++)add(x,3,10,x%2==0?TINTED_GLASS:BLUE_CONCRETE);
    }

    void intake(){
        // Preserve open cross traffic and the original courtyard, sample barrel and readouts.
        for(int s:new int[]{-1,1}){
            for(int z=30;z<=34;z++)for(int h=1;h<=4;h++){
                add(s*6,h,z,h==1?POLISHED_DEEPSLATE:h==4?SMOOTH_QUARTZ:TINTED_GLASS);
                if(z>=33)add(s*3,h,z,h==2?LIGHT_BLUE_STAINED_GLASS:IRON_BLOCK);
            }
            for(int x=3;x<=6;x++)for(int z=30;z<=34;z++)
                add(s*x,5,z,x==4?SEA_LANTERN:PURPLE_TERRACOTTA);
            mesh("vialrack",s*5,1,32);
            mesh("passtray",s*4,1,31);
        }
        // Single-file sample stages and service ends of the two remote instruments.
        mesh("vialrack",-14,1,43);
        mesh("loadlock",-13,2,43);
        add(-13,1,43,IRON_BLOCK);
        for(int z=42;z<=46;z++)add(-13,3,z,WAXED_CUT_COPPER);
        for(int y=1;y<=5;y++)add(13,y,44,y==3?SEA_LANTERN:CYAN_CONCRETE);
        mesh("passtray",12,1,44);
        mesh("vialrack",14,1,44);
        for(int z=44;z<=47;z++)add(13,6,z,IRON_BLOCK);
    }

    void museum(String name) {
        switch(name){
            case "bubble_chamber" -> {
                for(int s:new int[]{-1,1}){
                    for(int d=3;d<=14;d++)for(int h=1;h<=7;h++){
                        if(d==8&&h<=3)continue;
                        add(8*s,h,d,h==7?BLUE_TERRACOTTA:h==2?TINTED_GLASS:BLACK_CONCRETE);
                    }
                    for(int d:new int[]{4,10,13})for(int x=1;x<=8;x++)
                        add(x*s,8+(8-x)/3,d,x==6?RED_STAINED_GLASS:POLISHED_DEEPSLATE);
                }
                for(int d=4;d<=13;d++)add(0,10,d,BLUE_TERRACOTTA);
            }
            case "pound_rebka_tower" -> {
                for(int s:new int[]{-1,1})for(int y=1;y<=24;y++){
                    add(s*4,y,11,y%5==0?WAXED_CUT_COPPER:POLISHED_ANDESITE);
                    if(y<5||y>=21)for(int d=7;d<=10;d++)
                        add(s*4,y,d,y==1||y==21?POLISHED_DEEPSLATE:y==4||y==24?
                                (y==4?BLUE_CONCRETE:RED_CONCRETE):LIGHT_BLUE_STAINED_GLASS);
                }
                for(int y:new int[]{4,24})for(int x=-4;x<=4;x++)
                    add(x,y,7,x==0?SEA_LANTERN:y==4?BLUE_CONCRETE:RED_CONCRETE);
            }
            default -> {}
        }
    }
}
