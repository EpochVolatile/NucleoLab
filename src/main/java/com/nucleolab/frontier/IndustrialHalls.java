package com.nucleolab.frontier;

import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.machine.BeamSections;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.frontier.FrontierContent.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Open museum sections. Coordinates use the original console and visitor floor as datum. */
final class IndustrialHalls extends FacilityLayout {
    private static final Block INK=POLISHED_DEEPSLATE,STEEL=POLISHED_ANDESITE,ICE=CYAN_CONCRETE,
            RAIL=IRON_BARS,LIGHT=SEA_LANTERN,BRASS=WAXED_CUT_COPPER;

    static boolean revised(MonumentalKind kind){
        return switch(kind){
            case FUEL_CASCADE_1TO1, HEAVY_WATER_TOWER_1TO1, NUCLEAR_DESALINATION_1TO1,
                    TRITIUM_TOWER_1TO1, NTR_ROCKET_STAND_1TO1, NEP_THRUSTER_BAY_1TO1 -> true;
            default -> false;
        };
    }

    static HumanScaleLayout.Plan draw(MonumentalKind kind){
        var old=FacilityLayout.upgrade(kind,HumanScaleLayout.prior(kind));
        var d=new IndustrialHalls();
        d.blocks.putAll(old.blocks());
        d.parts.putAll(old.hardware());
        switch(kind){
            case FUEL_CASCADE_1TO1 -> d.canyon();
            case HEAVY_WATER_TOWER_1TO1 -> d.pair();
            case NUCLEAR_DESALINATION_1TO1 -> d.seawater();
            case TRITIUM_TOWER_1TO1 -> d.cryostat();
            case NTR_ROCKET_STAND_1TO1 -> d.stand();
            case NEP_THRUSTER_BAY_1TO1 -> d.thrust();
            default -> throw new IllegalArgumentException(kind.id);
        }
        old.hardware().forEach((p,b)->{
            if(b instanceof InstrumentBlock)d.console(p,b,WHITE_GLAZED_TERRACOTTA);
        });
        return d.plan();
    }

    private void clear(int x0,int x1,int z0,int z1,int high){
        for(int z=z0;z<=z1;z++)for(int y=1;y<=high;y++)for(int x=x0;x<=x1;x++){
            var p=new BlockPos(x,y,z);
            blocks.remove(p);
            parts.remove(p);
        }
    }

    private void section(BlockPos pos,BlockState state){
        blocks.put(pos,state);
        parts.put(pos,state.getBlock());
    }
    private void mesh(String id,int x,int y,int z){
        FieldMeshes.draw(id,Direction.SOUTH,(p,s)->section(p.offset(x,y,z),s));
    }

    // Reserve the upper half of each step and two clear blocks above the landing.
    private void stair(int x,int front,int rise,int width){
        for(int i=1;i<=rise;i++)for(int a=x;a<x+width;a++){
            if(i>1)box(a,1,front+i,1,i-1,1,INK);
            section(new BlockPos(a,i,front+i),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,Direction.SOUTH));
        }
    }

    private void canyon(){
        // Keep the live crane at the entrance, three overhead carriages, datum and end walls.
        // An 860 ft display run within the 1,000 ft building. Eleven bays, abstract contents.
        clear(-151,151,11,24,19);
        for(int i=-5;i<=5;i++){
            int x=24*i;
            Block band=i< -1?YELLOW_CONCRETE:i>1?ICE:ORANGE_CONCRETE;
            box(x-11,11,11,23,1,1,band);
            for(int s:SIDES){
                box(x+11*s,1,12,1,11,1,STEEL);
                box(x+10*s,1,12,1,11,1,INK);
                put(x+10*s,9,12,LIGHT);
            }
            // Display bay number, in eleven different four-light patterns.
            for(int b=0;b<4;b++)put(x-2+b,10,11,((i+6)&(1<<b))!=0?LIGHT:INK);
            if(i< -1){
                for(int side:SIDES){
                    int stop=x+side*4;
                    box(stop-2,1,15,5,1,7,INK);
                    box(stop,2,16,1,1,5,CENTRIFUGE_ROTOR_COLUMN.get());
                    mesh("hoist",stop,3,18);
                    box(stop,7,18,1,5,1,CHAIN);
                    box(stop-1,12,18,3,1,1,band);
                }
                box(x-6,13,18,13,1,1,STEEL);
                for(int s:SIDES)box(x+6*s,1,18,1,12,1,STEEL);
            }else if(i<=1){
                box(x-8,1,12,17,1,1,INK);
                for(int j=-8;j<=8;j++){
                    if(abs(j)<2)continue;
                    box(x+j,2,12,1,5,1,abs(j)%4==0?STEEL:LIGHT_BLUE_STAINED_GLASS);
                    put(x+j,7,12,band);
                }
                for(int s:SIDES){
                    box(x+5*s,1,19,1,10,1,PUREX_PULSE_COLUMN.get());
                    mesh("jacket",x+5*s,2,17);
                    box(x+5*s,11,17,1,1,3,BRASS);
                }
                // The centre opening is level with the gallery floor.
                clear(x-1,x+1,12,12,1);
            }else{
                for(int s:SIDES){
                    mesh("condenser",x+5*s,1,17);
                    box(x+5*s,1,21,1,7,1,PUREX_PULSE_COLUMN.get());
                    box(x+5*s,8,17,1,1,5,BRASS);
                }
                box(x-7,9,17,15,1,1,STEEL);
                for(int s:SIDES)box(x+7*s,1,17,1,8,1,INK);
            }
            for(int j=-11;j<=11;j++)put(x+j,0,14,j%6==0?LIGHT:band);
        }
        // Overhead cranes run inside the roof rails, not on the visitor path.
        for(int x:new int[]{-90,6,80})for(int y=22;y<28;y++){
            put(x+2,y,17,CHAIN);
            put(x,y,16,CHAIN);
        }
    }

    private void pair(){
        clear(-9,9,7,16,37);
        for(int s:SIDES){
            int x=s*4;
            mesh(s<0?"slim":"wide",x,1,11);
            box(x+3*s,1,11,1,34,1,STEEL_LINER_WALL.get());
            for(int y:s<0?new int[]{5,16,28,34}:new int[]{5,12,23,34}){
                for(int u=-3;u<=3;u++)for(int v=-3;v<=3;v++){
                    double radius=hypot(u,v);
                    if(radius<2.5||radius>3.4)continue;
                    put(x+u,y,11+v,s<0?ICE:BRASS);
                    if(radius>=3 && v!=0 && (u!=0||v>0))put(x+u,y+1,11+v,RAIL);
                }
            }
            // A narrow access spine with alternate landing levels.
            box(x+3*s,1,12,1,34,1,Civ22Content.GIRDLER_SULFIDE_COLUMN.get());
            for(int y=2;y<=32;y+=6)put(x+3*s,y,10,LIGHT);
        }
        for(int y:new int[]{5,34}){
            box(-2,y,10,5,1,3,STEEL);
            // The inner arcs of the tower railings meet the bridge. Open both stair
            // lanes and the ladder landing, including rails drawn by those arcs.
            for(int x=-1;x<=1;x++)for(int z=10;z<=12;z++){
                var p=new BlockPos(x,y+1,z);
                blocks.remove(p);
                parts.remove(p);
            }
            for(int i=-2;i<=2;i++)if(i!=-1)put(i,y+1,12,RAIL);
            for(int side:SIDES)put(2*side,y+1,10,LIGHT);
        }
        stair(0,4,5,2);
        box(-1,5,9,1,1,2,INK);
        for(int y=1;y<=34;y++){
            put(-1,y,14,INK);
            section(new BlockPos(-1,y,13),LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING,Direction.NORTH));
        }
        box(7,1,7,1,2,1,STEEL);
        put(7,3,7,WAXED_COPPER_BULB);
    }

    private void seawater(){
        clear(-16,16,5,35,39);
        // A single 2 x 2 exhibition unit. A five-metre pump storey below the four shells.
        for(int x=-15;x<=15;x++)for(int z=9;z<=34;z++){
            if(abs(x)<3&&z>15&&z<26)continue;
            put(x,5,z,abs(x)==15||z==9?ICE:STEEL);
            if(abs(x)%7==0 && z%6==0)box(x,1,z,1,4,1,STEEL_LINER_WALL.get());
        }
        for(int s:SIDES)for(int t:SIDES){
            int x=7*s,z=22+7*t;
            mesh(s==t?"med11":"med9",x,6,z);
            box(x+6*s,6,z,1,36,1,Civ22Content.MED_DESALINATION_EVAPORATOR.get());
            for(int h=8+(t<0?0:3);h<41;h+=10){
                box(x+6*s,h,z-3,1,1,7,s<0?ICE:BLUE_CONCRETE);
                put(x+6*s,h+1,z-3,LIGHT);
            }
            for(int a:SIDES)box(x+3*a,1,z,1,4,1,INK);
            mesh("condenser",x,1,z-4);
        }
        for(int x:new int[]{-3,3}){
            box(x,6,16,1,1,10,STEEL);
            box(x,7,16,1,1,10,RAIL);
        }
        for(int z:new int[]{15,26})box(-2,6,z,5,1,1,RAIL);
        for(int side:SIDES)for(int x=3;x<=15;x++)put(side*x,6,9,x%5==0?LIGHT:RAIL);
        stair(-1,3,5,3);
        box(2,1,5,1,2,1,ICE);
        put(2,3,5,WAXED_COPPER_BULB);
        for(int x:new int[]{-5,5})box(x,0,2,1,1,32,CYAN_TERRACOTTA);
    }

    private void cryostat(){
        clear(-4,4,7,11,8);
        clear(-3,3,12,12,9);
        mesh("jacket",0,1,10);
        box(-2,1,11,1,7,1,CentennialContent.CRYO_DISTILLATION_COLUMN.get());
        box(2,1,11,1,7,1,STEEL_LINER_WALL.get());
        box(-3,8,12,7,1,2,STEEL);
        box(-3,9,13,7,1,1,RAIL);
        for(int side:SIDES){
            box(2*side,8,10,1,1,2,BRASS);
            put(side*2,9,13,LIGHT);
        }
        for(int y=1;y<=8;y++){
            put(-3,y,12,INK);
            section(new BlockPos(-3,y,11),LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING,Direction.NORTH));
        }
        box(3,1,7,1,2,1,STEEL);
        put(3,3,7,WAXED_COPPER_BULB);
        mesh("sample1",-3,1,7);
    }

    private void stand(){
        clear(-3,3,6,13,9);
        mesh("engine",0,3,10);
        mesh("deflector",0,1,10);
        for(int s:SIDES){
            box(2*s,1,8,1,1,7,INK);
            box(2*s,2,8,1,1,7,NTR_GRAPHITE_NOZZLE.get());
            box(4*s,1,8,1,11,1,STEEL_LINER_WALL.get());
            box(4*s,1,12,1,11,1,STEEL_LINER_WALL.get());
            for(int y:new int[]{3,8,11})box(4*s,y,8,1,1,5,RED_CONCRETE);
            box(5*s,5,9,1,1,5,STEEL);
            box(6*s,5,9,1,1,5,BRASS);
            box(6*s,6,9,1,1,5,RAIL);
            box(s<0?-5:2,5,13,4,1,1,STEEL);
            box(4*s,6,10,1,1,2,RAIL);
            stair(5*s,3,5,1);
            put(5*s,6,13,LIGHT);
        }
        box(-1,5,13,3,1,1,STEEL);
        box(-5,5,14,11,1,1,STEEL);
        box(-5,6,14,11,1,1,RAIL);
        box(3,1,6,1,5,1,INK);
        put(3,6,6,WAXED_COPPER_BULB);
        PowerExhibits.standFull(blocks);
    }

    private void thrust(){
        section(new BlockPos(0,4,10),BeamSections.cell("xe_nested",Direction.SOUTH));
        mesh("balance",0,3,10);
        // Reference carriage beside the flexure. Leave the open axis and chamber wall intact.
        mesh("sample3",5,3,15);
        for(int z=8;z<=12;z++)put(3,1,z,INK);
        put(3,2,10,ICE);
        PowerExhibits.thrust(blocks);
    }
}
