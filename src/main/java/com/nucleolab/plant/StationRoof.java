package com.nucleolab.plant;

import com.nucleolab.machine.Vault;
import com.nucleolab.command.VesselGallery.Exhibit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.Map;
import static com.nucleolab.machine.Vault.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Visual construction drawing. WorkingVessel.inspect deliberately reads the
 * equipment map, never this superset. Original plants need no retrofit. */
final class StationRoof {
    private StationRoof() {}
    static Map<BlockPos,BlockState> build(WorkingVessel unit){
        var drawing=new LinkedHashMap<>(unit.layout());
        var t=unit.type;
        int x=unit.turbineX,z=t.axis(),sx=x-11;
        var v=new Vault(Direction.SOUTH,(a,b,c,state)->{
            if(a<x-19||a>t.radius()||b<1||c<1||c>max(z*2-2,unit.supplyZ+2))return;
            drawing.putIfAbsent(new BlockPos(a,b,c),state);
        });
        int r=min(t.radius()-1,max(4,(t.diameter+1)/2+1));
        int h=max(6,unit.vesselHeight);
        var copper=new Finish(WAXED_CUT_COPPER,GRAY_CONCRETE,ORANGE_STAINED_GLASS);
        var finish=switch(t){
            case PWR,SMR,BWR -> new Finish(WHITE_CONCRETE,BLUE_CONCRETE,LIGHT_BLUE_STAINED_GLASS);
            case MSR,SCWR,GFR -> copper;
            case SFR,RBMK,LFR -> AMBER;
            default -> STEEL;
        };
        new StationBays(unit,drawing).draw(v,finish);
        switch(t){
            case PWR -> {
                v.lantern(0,13,z,5,5,5,2,8,0,finish);
                v.ring(0,13,z,5.45,5.45);
                for(int s:new int[]{-1,1}){
                    v.ring(s*6,16,z+1,2,2);
                    v.ring(s*6,6,z+1,2.5,2.5);
                    v.bow(s*5,9,z+1,3,3,true,false);
                    v.column(s*4,z-3,2,13,finish);
                }
                v.bow(0,13,z,5,5.5,false,false);
            }
            case SCWR -> {
                // Open riser cage and annular outlet instead of PWR steam drums.
                for(int y:new int[]{7,13,16})v.ring(0,y,z,4.6,4.6);
                for(int a=-3;a<=3;a+=3)v.bow(a,13,z,4.8,5.8,true,false);
                for(int s:new int[]{-1,1})v.column(s*4,z+2,1,16,finish);
                v.ring(0,18,z,2.45,2.45);
                v.bow(0,11,z-4,4,3,false,false);
            }
            case PHWR,PRODUCTION -> {
                v.barrel(-r,h-2,z,r-1,r-1,2*r,4,true,finish);
                for(int s:new int[]{-1,1})v.bow(s*r,h/2,z,r*.7,h*.48,true,true);
            }
            case SFR, LFR -> {
                // Open deck above the pool. Leave the exchanger and pump housings visible.
                v.ring(0,h+2,z,r+.4,r+.4);
                for(int side:new int[]{-1,1}){
                    v.column(side*r,z,1,h+2,finish);
                    if(t==Exhibit.SFR)v.ring(side*12,15,z+3,2.4,2.4);
                }
            }
            case NAVAL, VHTR, RBMK -> { /* Open cross sections supplied by StationBays. */ }
            default -> {
                int rise=min(8,r);
                int spring=t==Exhibit.MSR?7:h;
                v.lantern(0,spring,z,r,r,rise,2,t==Exhibit.SFR?12:8,0,finish);
                v.ring(0,spring,z,r+.4,r+.4);
                v.bow(0,spring,z,r,rise+.5,false,false);
                for(int s:new int[]{-1,1}){
                    v.column(s*r,z,1,spring,finish);
                    switch(t){
                        case GFR -> v.ring(s*4,13,z+2,2.5,2.5);
                        case MAGNOX -> v.ring(s*8,17,z,2.65,2.65);
                        case MSR -> v.ring(s*4,5,z+3,1.75,1.75);
                        default -> {}
                    }
                }
            }
        }
        if(unit.extended){
            MachineHall.draw(unit,drawing);
        }else if(unit.cycle.generates()){
            int length=unit.cycle.shaft;
            // Two heights expose the horizontal shaft from the front apron.
            // Keep the old generator, outlet and maintenance stairs unobstructed.
            int spring=switch(t){
                case VHTR -> 13;
                case MAGNOX,RBMK -> 11;
                case BWR,SCWR,SFR -> 10;
                case NAVAL -> 6;
                default -> 8;
            };
            int axis=unit.supplyZ;
            var steel=switch(t){
                case MAGNOX -> new Finish(BRICKS,DEEPSLATE_TILES,WHITE_STAINED_GLASS);
                case GFR,SCWR -> copper;
                case BWR,PHWR -> CLINIC;
                case NAVAL -> IRIS;
                default -> finish;
            };
            int split=length/3;
            v.barrel(x-length,spring,axis-1,4,t==Exhibit.NAVAL?2:4,length-split,4,true,steel);
            v.barrel(x-split,spring-1,axis,3,2,split+1,3,true,steel);
            for(int a:new int[]{0,split,length-4,length}){
                int high=a==0?spring-1:spring;
                v.column(x-a,axis+2,1,high,steel);
                v.column(x-a,axis-(a==0?3:5),1,high,steel);
                v.bow(x-a,3,axis,a==0?1.7:2.6,a==0?2:2.85,true,false);
            }
            for(int a=0;a<=length;a++){
                drawing.putIfAbsent(new BlockPos(x-a,spring-1,axis+2),steel.band().defaultBlockState());
                if(a>=split)drawing.putIfAbsent(new BlockPos(x-a,spring,axis-5),steel.band().defaultBlockState());
            }
            if(spring>=10){
                for(int c=axis-5;c<=axis+2;c++)drawing.putIfAbsent(
                        new BlockPos(x-length/2,spring+1,c),YELLOW_CONCRETE.defaultBlockState());
                for(int y=7;y<=spring;y++)drawing.putIfAbsent(
                        new BlockPos(x-length/2,y,axis-1),IRON_BARS.defaultBlockState());
            }
        }
        switch(unit.cycle.sink){
            case NATURAL -> {
                int rim=t==Exhibit.MAGNOX?15:t==Exhibit.PWR?19:22;
                v.ring(sx,rim+1,z,4,4);
                v.ring(sx,rim,z,4.8,4.8);
                v.ring(sx,(int)round(.68*rim),z,4.3,4.3);
                v.ring(sx,2,z,6.15,6.15);
                v.ring(sx,1,z,6.8,6.8);
            }
            case DRY -> {
                for(int a=-5;a<=5;a+=5)v.bow(sx+a,4,z,6,4,true,false);
                for(int s:new int[]{-1,1})v.strut(sx-5,4,z+s*6,sx+5,4,z+s*6,WAXED_CUT_COPPER);
            }
            case FANS -> { // The fan count and centres now follow IslandWorks.cells().
            }
            case RADIATOR -> v.bow(sx,4,z,7,4,false,false);
            default -> {
                for(int a:new int[]{-4,0,4})v.bow(sx+a,2,z,4,2.6,true,false);
            }
        }
        // The reactor and cold-end interlocks continue to use their installed dimensions.
        // A second skin extends the natural draught silhouette above the exhaust rim.
        if(unit.cycle.sink==com.nucleolab.physics.plant.PlantCycle.Sink.NATURAL){
            int top=switch(t){case PWR->42;case MAGNOX->34;default->46;};
            for(int y=3;y<=top;y++) {
                // A hyperboloid of revolution with a narrow throat and flared outlet.
                double u=(y-.68*top)/top;
                double radius=hypot(3.65,11.4*u);
                for(int a=-8;a<=8;a++)for(int c=-8;c<=8;c++){
                    if(abs(hypot(a,c)-radius)>.64)continue;
                    var k=new BlockPos(sx+a,y,z+c);
                    BlockState shell=(y==top||y==top-3?WAXED_EXPOSED_COPPER:
                            y==top-1&&a*c==0?SEA_LANTERN:PlantContent.COOLING_TOWER_SHELL.get()).defaultBlockState();
                    drawing.putIfAbsent(k,shell);
                }
            }
            v.ring(sx,top+1,z,5.4,5.4);
        }
        int levels=1+min(4,max(1,t.height/6));
        int end=max(z*2-2,unit.supplyZ+2);
        int length=min(19,unit.cycle.shaft+4);
        // Once-through units are inspected from the outlet headers, conventional
        // steam plants from the generator end. The two flights face different bays.
        int start=t==Exhibit.SCWR?5:unit.cycle.generates()?x+3:4;
        var trim=switch(t){
            case PWR,PHWR,SMR->POLISHED_ANDESITE;
            case SCWR,MSR,NAVAL->WAXED_CUT_COPPER;
            case BWR,RBMK,PRODUCTION->DEEPSLATE_TILES;
            case SFR,VHTR,LFR->WAXED_WEATHERED_COPPER;
            default->POLISHED_TUFF;
        };
        com.nucleolab.machine.ServiceGallery.build(drawing,new BlockPos(start,0,end+1),
                Direction.WEST,Direction.SOUTH,max(12,length),levels,trim);
        // Approach from the service road. Keep the cooling-water return and the
        // generator outlet accessible. Section seams mark successive rotor stages.
        for(int a=2;a<=end+5;a++)for(int lane=4;lane<=5;lane++)
            drawing.putIfAbsent(new BlockPos(start+lane-3,0,a),
                    (a%7==0?SEA_LANTERN:SMOOTH_STONE).defaultBlockState());
        if(unit.cycle.generates()&&!unit.extended) {
            for(int i=0;i<unit.cycle.shaft;i++){
                int radius=i<4?2:i<8?3:i<unit.cycle.shaft-3?4:3;
                if(i==1||i==4||i==8||i==unit.cycle.shaft-3)
                    v.bow(x-i,3,unit.supplyZ,2.4,radius,true,false);
            }
            // Exciter, bearings and generator end cover continue past the last
            // working stage. Do not extend the saved rotor or the power calculation.
            int cover=min(19,unit.cycle.shaft+3);
            for(int i=unit.cycle.shaft;i<cover;i++){
                for(int dy=-2;dy<=2;dy++)for(int dz=-2;dz<=2;dz++){
                    int d=dy*dy+dz*dz;
                    if(d>5)continue;
                    var part=d<=1?IRON_BLOCK:i==cover-1?trim:WAXED_CUT_COPPER;
                    drawing.putIfAbsent(new BlockPos(x-i,3+dy,unit.supplyZ+dz),part.defaultBlockState());
                }
            }
            for(int lane=0;lane<3;lane++)for(int i=0;i<cover;i++){
                var k=new BlockPos(x-i,0,unit.supplyZ+3+lane);
                drawing.putIfAbsent(k,SMOOTH_STONE.defaultBlockState());
            }
        }
        if(t==Exhibit.MSR){
            // Keep the working air cooler and its existing pipe connections clear.
            // The two external fans are a cutaway of the historic air-rejection system.
            for(int s:new int[]{-1,1}){
                mesh(drawing,"msreblower",sx+2*s,2,z-2);
                for(int i=1;i<=7;i++)
                    trim(drawing,sx+5*s,i,z-2,i==6?SEA_LANTERN:POLISHED_DEEPSLATE);
                for(int i=-2;i<=2;i++)trim(drawing,sx+2*s,7,z-2,WAXED_CUT_COPPER);
                for(int a=1;a<=3;a++)trim(drawing,sx+5*s,1,z-a,SMOOTH_STONE);
            }
            for(int a=6;a<=18;a+=4){
                for(int s:new int[]{-1,1}){
                    int dx=sx+a;
                    mesh(drawing,"pipesaddle",dx,1,z+s);
                    trim(drawing,dx,2,z+s,WAXED_CUT_COPPER);
                }
                trim(drawing,sx+a,3,z,WAXED_COPPER_GRATE);
            }
            mesh(drawing,"archivecase",sx+5,1,z-5);
        }
        if(t==Exhibit.PRODUCTION){
            // Stepped 105-B brick frontage. Leave the central operating face exposed.
            for(int side:new int[]{-1,1}){
                for(int a=5;a<=9;a++){
                    int dx=side*a,front=z-(a<=6?7:8);
                    int parapet=a<=6?13:9;
                    for(int y=1;y<=parapet;y++){
                        if(a==8&&(y==4||y==5||y==7||y==8))continue;
                        trim(drawing,dx,y,front,y==3||y==6||y==parapet?SMOOTH_STONE:BRICKS);
                    }
                    if(a==8){
                        mesh(drawing,"hanwindow",dx,4,front);
                        mesh(drawing,"hanwindow",dx,7,front);
                        for(int height:new int[]{4,7})trim(drawing,dx,height,front+1,SEA_LANTERN);
                    }
                    for(int i=front;i<=z-5;i++)trim(drawing,dx,parapet+1,i,POLISHED_DEEPSLATE);
                }
                for(int i=z-7;i<=z-3;i++)for(int y=1;y<=9;y++)
                    trim(drawing,side*9,y,i,y%3==0?SMOOTH_STONE:BRICKS);
                for(int i=1;i<=3;i++)trim(drawing,side*4,i,z-7,i==3?SEA_LANTERN:BRICKS);
                for(int y:new int[]{9,10,11})trim(drawing,side*4,y,z-7,BRICKS);
            }
            for(int a=-4;a<=4;a++){
                trim(drawing,a,12,z-7,BRICKS);
                trim(drawing,a,13,z-7,SMOOTH_STONE);
                trim(drawing,a,14,z-7,POLISHED_DEEPSLATE);
            }
            mesh(drawing,"archivecase",3,1,4);
            mesh(drawing,"crank",-3,1,4);
        }
        return java.util.Collections.unmodifiableMap(drawing);
    }

    private static void mesh(Map<BlockPos,BlockState> out,String name,int x,int y,int z){
        com.nucleolab.machine.FieldMeshes.draw(name,Direction.SOUTH,(p,s)->out.putIfAbsent(p.offset(x,y,z),s));
    }
    private static void trim(Map<BlockPos,BlockState> out,int x,int y,int z,net.minecraft.world.level.block.Block block){
        out.putIfAbsent(new BlockPos(x,y,z),block.defaultBlockState());
    }
}
