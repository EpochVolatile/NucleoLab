package com.nucleolab.plant;

import com.nucleolab.command.VesselGallery.Exhibit;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.plant.PlantContent.*;

/** Above-floor cutaways. Kept separate from the original museum drawings for exact retrofits. */
final class PlantSilhouette {
    private final Map<BlockPos,BlockState> blocks;
    private final int z;
    private final int[] sides = {-1,1};
    private static final Block STEEL=POLISHED_ANDESITE, WHITE=SMOOTH_QUARTZ, DARK=POLISHED_DEEPSLATE,
            COPPER=WAXED_CUT_COPPER, GRATE=WAXED_EXPOSED_COPPER_GRATE, LIGHT=SEA_LANTERN;

    PlantSilhouette(Map<BlockPos,BlockState> blocks, Exhibit t) {
        this.blocks=blocks;
        z=t.axis();
        if (t==Exhibit.PWR || t==Exhibit.SCWR) blocks.keySet().removeIf(p -> p.getY()>0);
        switch (t) {
            case PWR -> waterLoops();
            case SCWR -> onceThrough();
            case BWR -> {
                // Dryers, annular downcomer and steam line arches on the roof.
                for (int s:sides) {
                    post(4*s,-2,6,20,WHITE);
                    beam(0,s*4,20,-2,CYAN_TERRACOTTA);
                    post(6*s,2,1,9,STEEL);
                    beam(3*s,6*s,9,2,COPPER);
                }
                ring(0,0,18,4,LIGHT_BLUE_STAINED_GLASS);
                ring(0,0,19,4,CYAN_CONCRETE);
            }
            case MSR -> {
                // Research loop, graphite section, twin drain vessels and shielded service cell.
                for (int s:sides) {
                    for (int y=1;y<5;y++) ring(4*s,3,y,1,y==4?COPPER:DARK);
                    post(4*s,3,4,6,COPPER);
                    for (int a=-3;a<=3;a++) at(6*s,1,a,GRATE);
                }
                beam(-4,4,6,3,ORANGE_TERRACOTTA);
                for (int a=0;a<4;a++) at(0,5,a,COPPER);
                post(0,0,4,5,WHITE);
            }
            case SFR -> {
                // Pool deck, offset transfer bridge and satellite sodium pump housings.
                for (int s:sides) {
                    for (int y=1;y<=14;y++) ring(12*s,3,y,2,y%5==1?DARK:YELLOW_TERRACOTTA);
                    beam(8*s,12*s,14,3,COPPER);
                    post(13*s,-5,1,26,STEEL);
                    post(13*s,-4,1,26,STEEL);
                }
                beam(-13,13,26,-5,YELLOW_CONCRETE);
                beam(-13,13,26,-4,GRATE);
                post(5,-5,23,26,DARK);
            }
            case PHWR -> {
                // Horizontal calandria. The end machines ride on independent service rails.
                for(int s:sides) {
                    for(int x=-6;x<=6;x++) at(x,1,s*5,DARK);
                    for(int y=2;y<=6;y++) beam(3,5,y,s*5,y==4?LIGHT:CYAN_CONCRETE);
                    for(int a=3;a<=5;a++) at(3,5,s*a,STEEL);
                    for(int a=-3;a<=3;a++) at(s*5,9,a,COPPER);
                    post(s*5,3,4,9,STEEL);
                }
            }
            case VHTR -> {
                for(int s:sides) {
                    for(int y=1;y<=19;y++) ring(s*12,4,y,2,y%5==0?RED_TERRACOTTA:WHITE);
                    beam(6*s,12*s,6,4,DARK);
                    beam(6*s,12*s,18,4,COPPER);
                    for(int a=0;a<=4;a++) at(s*6,26,a,DARK);
                    post(s*6,4,19,26,RED_CONCRETE);
                }
            }
            case RBMK -> {
                // Separator drums flanking the channel deck.
                for(int s:sides) for(int a=-4;a<=4;a++) {
                    at(s*7,9,a,STEEL); at(s*8,9,a,WHITE);
                    at(s*7,10,a,a%3==0?RED_CONCRETE:WHITE);
                    if(a%2==0) {post(s*7,a,3,8,DARK);beam(4*s,7*s,8,a,COPPER);}
                }
                beam(-8,8,12,3,YELLOW_CONCRETE);
                for(int s:sides) post(s*8,3,10,11,DARK);
            }
            case LFR -> {
                // Compact integral pool, thick guard vessel, heater bands and top-mounted modules.
                for(int y=2;y<=11;y++) ring(0,0,y,6,y%3==0?PURPLE_TERRACOTTA:STEEL);
                for(int s:sides) for(int q:sides) {
                    post(4*s,4*q,10,15,WHITE);
                    post(5*s,4*q,12,16,COPPER);
                    beam(4*s,5*s,16,4*q,STEEL);
                }
                for(int y=3;y<=9;y++) beam(-2,2,y,-6,VESSEL_WINDOW.get());
            }
            case GFR -> {
                // Coaxial gas ducts terminate at high-mounted intermediate exchangers.
                for(int s:sides) {
                    for(int y=3;y<=12;y++)ring(s*4,2,y,2,y%4==0?BLUE_TERRACOTTA:STEEL);
                    beam(s,s*4,11,0,COPPER);
                    beam(s,s*4,4,0,BLUE_CONCRETE);
                    for(int a=0;a<=2;a++)at(s*4,11,a,COPPER);
                    post(s*4,-2,1,6,GRAY_CONCRETE);
                }
            }
            case NAVAL -> {
                // Compact marine machinery compartment with ribs and an integral steam path.
                for (int a=-4;a<=4;a++) for(int s:sides) {
                    at(5*s,2,a,BLUE_CONCRETE);
                    at(4*s,1,a,DARK);
                    if(a%2==0)post(5*s,a,3,6,STEEL);
                    at(5*s,7,a,WHITE);
                }
                for(int s:sides)post(s,1,3,7,COPPER);
                for(int a=-3;a<=4;a++)at(0,1,a,DARK);
            }
            case MAGNOX -> {
                for(int s:sides) {
                    for(int y=2;y<=16;y+=4)ring(s*8,0,y,2,DARK);
                    for(int a=-3;a<=3;a++)at(s*8,3,a,COPPER);
                    post(s*8,-3,1,5,STEEL);
                    beam(s*5,s*8,4,-3,DARK);
                }
                ring(0,0,22,5,GRATE);
            }
            case SMR -> {
                // Pool cross-section and an overhead service gantry.
                for(int y=1;y<=8;y++) for(int x=-4;x<=4;x++) {
                    at(x,y,4,y==8?CYAN_CONCRETE:LIGHT_BLUE_STAINED_GLASS);
                    if (Math.abs(x)>1) at(x,y,-4,y==8?CYAN_CONCRETE:LIGHT_BLUE_STAINED_GLASS);
                }
                for(int s:sides) {
                    post(5*s,0,1,25,STEEL);
                    for(int a=-3;a<=3;a++)at(s*5,25,a,CYAN_CONCRETE);
                }
                beam(-5,5,25,0,YELLOW_CONCRETE);
            }
            case PRODUCTION -> {
                // Museum facade and water headers. No electrical output.
                for(int s:sides) {
                    post(7*s,-4,1,13,BRICKS);
                    post(6*s,-4,1,12,STEEL);
                    for(int y=2;y<12;y+=2)beam(3*s,6*s,y,-4,CYAN_TERRACOTTA);
                }
                beam(-7,7,13,-4,BRICKS);
            }
        }
    }

    private void waterLoops() {
        for(int y=1;y<=12;y++)ring(0,0,y,y==1||y==12?2:3,y%4==0?BLUE_CONCRETE:STEEL);
        for(int s:sides) {
            for(int y=1;y<=15;y++)ring(6*s,1,y,y<6||y==15?1:2,y%5==0?BLUE_CONCRETE:WHITE);
            for(int y:new int[]{4,7})beam(2*s,6*s,y,0,y==4?BLUE_TERRACOTTA:COPPER);
            for(int a=1;a<=4;a++)at(6*s,14,a,WHITE);
            post(6*s,4,9,14,STEEL);
            post(7*s,-3,1,8,DARK);
            beam(5*s,7*s,8,-3,BLUE_CONCRETE);
            for(int a=-3;a<=0;a++)at(5*s,8,a,STEEL);
        }
        for(int y=2;y<=10;y++)ring(3,4,y,1,y==10?LIGHT:BLUE_CONCRETE);
        beam(-6,6,14,4,WHITE);
        ring(0,0,12,3,GRATE);
    }

    private void onceThrough() {
        // Tall fluted pressure boundary, upward outlet manifold and feedwater train.
        for(int y=1;y<=13;y++) {
            int radius=y<=2||y>=12?2:3;
            ring(0,0,y,radius,y==9||y==3?YELLOW_CONCRETE:POLISHED_BLACKSTONE);
            for(int s:sides)at(2*s,y,2,COPPER);
        }
        for(int s:sides) {
            post(s*4,-1,1,14,STEEL);
            beam(s*4,0,14,-1,ORANGE_CONCRETE);
            post(s*4,3,1,14,DARK);
            for(int a=-1;a<=3;a++) at(s*4,14,a,GRATE);
        }
        for(int x=-8;x<=-4;x++) {
            at(x,12,-1,COPPER);
            at(x,13,-1,ORANGE_CONCRETE);
        }
        post(-8,-1,3,12,COPPER);
        for(int y=3;y<=9;y+=2) {
            for(int a=-3;a<=3;a++)at(6,y,a,WHITE);
            post(6,y%4==3?3:-3,y,y+1,ORANGE_TERRACOTTA);
        }
        beam(3,6,3,0,BLUE_CONCRETE);
        for(int a=-3;a<=3;a+=3)post(7,a,1,10,STEEL);
    }
    private void at(int x,int y,int a,Block b) { blocks.put(new BlockPos(x,y,z+a),b.defaultBlockState()); }
    private void post(int x,int a,int from,int to,Block b) { for(int y=from;y<=to;y++)at(x,y,a,b); }
    private void beam(int x,int end,int y,int a,Block b) {
        for(int i=Math.min(x,end);i<=Math.max(x,end);i++)at(i,y,a,b);
    }
    private void ring(int x,int a,int y,int radius,Block b) {
        for(int i=0;i<96;i++) {
            double angle=i*Math.PI/48;
            at(x+(int)Math.round(radius*Math.cos(angle)),y,a+(int)Math.round(radius*Math.sin(angle)),b);
        }
    }
}
