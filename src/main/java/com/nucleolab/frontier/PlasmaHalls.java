package com.nucleolab.frontier;

import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;

import static com.nucleolab.frontier.FrontierContent.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Local +Z is down the hall. One block is one metre, Y=1 is the walking surface. */
final class PlasmaHalls extends FacilityLayout {
    private PlasmaHalls() {}

    static boolean revised(MonumentalKind k) {
        return switch(k) {
            case SPI_MITIGATOR_1TO1, DIVERTOR_TESTBED_1TO1, ANEUTRONIC_FRC_1TO1 -> true;
            default -> false;
        };
    }

    static HumanScaleLayout.Plan draw(MonumentalKind k) {
        var d=new PlasmaHalls();
        switch(k) {
            case SPI_MITIGATOR_1TO1 -> d.mitigation();
            case DIVERTOR_TESTBED_1TO1 -> d.targets();
            case ANEUTRONIC_FRC_1TO1 -> d.confinement();
            default -> throw new IllegalArgumentException(k.id);
        }
        return d.plan();
    }

    private void desk(Block controller) {
        console(new BlockPos(0,1,3),controller,WHITE_GLAZED_TERRACOTTA);
    }

    private void mesh(String name,int x,int y,int z) {
        FieldMeshes.draw(name,Direction.SOUTH,(offset,state)->{
            var pos=offset.offset(x,y,z);
            blocks.put(pos,state);
            parts.put(pos,state.getBlock());
        });
    }

    private void trim(int x,int y,int z,Block b) {
        blocks.putIfAbsent(new BlockPos(x,y,z),b.defaultBlockState());
    }

    // Secondary structure stays outside the pre-existing inspection list.
    private void support(String id,int x,int y,int z) {
        FieldMeshes.draw(id,Direction.SOUTH,(p,s)->blocks.putIfAbsent(p.offset(x,y,z),s));
    }

    private void mitigation() {
        apron(-19,19,40,BLUE_TERRACOTTA);
        desk(Grand20Content.DISRUPTION_SPI_CONSOLE.get());
        // Use the actual ITER cutaway, viewed from its equatorial port. Show
        // one bank of eight rather than repeating the whole DMS around the torus.
        mesh("iter",0,1,24);
        mesh("spi",1,14,11);
        for(int x=0;x<=2;x++) {
            box(x,13,6,1,1,4,Grand20Content.SHATTERED_PELLET_GUN_WALL.get());
            box(x,13,10,1,1,5,STEEL_LINER_WALL.get());
        }
        for(int z:new int[]{6,9}) {
            for(int x:new int[]{0,2}) {
                box(x,1,z,1,12,1,POLISHED_DEEPSLATE);
                for(int y:new int[]{1,5,9,12})put(x,y,z,WAXED_CUT_COPPER);
            }
        }
        put(1,13,6,WAXED_COPPER_BULB);
        for(int z:new int[]{6,9}){
            for(int x:new int[]{0,2})support("saddle",x,10,z+1);
            for(int y=1;y<13;y++){
                int offset=(int)Math.round(2*(1-Math.abs(y%6-3)/3.0));
                trim(2+offset,y,z,offset==2?YELLOW_CONCRETE:BLUE_CONCRETE);
                trim(5,y,z,y%4==0?WAXED_CUT_COPPER:IRON_BLOCK);
            }
            for(int x=2;x<=5;x++)trim(x,13,z,WAXED_CUT_COPPER);
            for(int x=3;x<=5;x++)trim(x,1,z,POLISHED_DEEPSLATE);
        }
        for(int z=6;z<=10;z++)trim(5,12,z,SEA_LANTERN);
        // The staircase rises away from the console, leaving the middle aisle clear.
        for(int i=0;i<14;i++)for(int z=3;z<=4;z++) {
            int x=-17+i;
            blocks.put(new BlockPos(x,1+i,z),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                    .setValue(StairBlock.FACING,Direction.EAST));
            if(i>0)trim(x,i,z,BLUE_CONCRETE);
            if(i%4==3)for(int y=1;y<i;y++)trim(x,y,z,IRON_BLOCK);
            trim(x,i+2,2,LIGHT_BLUE_STAINED_GLASS);
            trim(x,i+1,2,i%4==3?SEA_LANTERN:BLUE_CONCRETE);
        }
        for(int x=-3;x<=-1;x++)for(int z=3;z<=12;z++) {
            trim(x,14,z,z%3==0?SEA_LANTERN:SMOOTH_QUARTZ);
            if(z==3||z==12||x==-3&&z>=5||x==-1)trim(x,15,z,LIGHT_BLUE_STAINED_GLASS);
        }
        for(int z:new int[]{5,11})for(int y=1;y<=13;y++)trim(-3,y,z,POLISHED_ANDESITE);
        // Open truss frame around the port cell. Keep the overhead hoist clear of the coils.
        for(int s:SIDES)for(int z:new int[]{10,24,37}) {
            for(int y=1;y<=31;y++)trim(s*17,y,z,y%6==0?YELLOW_CONCRETE:IRON_BLOCK);
            for(int x=0;x<=17;x++)trim(s*x,32,z,x%4==0?SEA_LANTERN:WAXED_CUT_COPPER);
            if(z==10)for(int j=10;j<=37;j++)trim(s*17,31,j,BLUE_CONCRETE);
        }
    }

    private void targets() {
        apron(-8,8,16,ORANGE_TERRACOTTA);
        desk(EngFrontierContent.DIVERTOR_PLASMA_CONSOLE.get());
        // Leave 1.5 m between the 3.5 m cassettes for a player and tools.
        for(int x:new int[]{-5,0,5}) {
            for(int j=-1;j<=1;j++){
                put(x+j,1,9,STEEL_LINER_WALL.get());
                put(x+j,1,10,EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE.get());
            }
            mesh("cassette",x,2,9);
            support("returnplate",x,2,10);
            for(int side:SIDES){
                trim(x+side,1,11,IRON_BLOCK);
                trim(x+side,2,11,WAXED_OXIDIZED_COPPER);
                trim(x+side,2,12,WAXED_CUT_COPPER);
            }
            put(x,1,8,POLISHED_DEEPSLATE);
            put(x,2,8,WAXED_EXPOSED_COPPER_BULB);
            box(x,1,11,1,1,2,WAXED_OXIDIZED_COPPER);
        }
        box(-5,1,13,11,1,1,WAXED_CUT_COPPER);
        put(0,1,13,WAXED_COPPER_BULB);
        // A shallow barrel roof with a suspended amber service rail.
        for(int x=-7;x<=7;x++) {
            int height=4+(int)Math.round(3*Math.sqrt(1-x*x/49.0));
            for(int z=6;z<=14;z++) {
                boolean rib=z==6||z==10||z==14;
                if(Math.abs(x)==7 && rib)
                    for(int y=1;y<height;y++)trim(x,y,z,QUARTZ_PILLAR);
                trim(x,height,z,rib?POLISHED_DEEPSLATE:LIGHT_BLUE_STAINED_GLASS);
                if(rib&&Math.abs(x)==6)trim(x,height-1,z,SEA_LANTERN);
            }
            trim(x,5,13,x%3==0?SEA_LANTERN:ORANGE_CONCRETE);
        }
        for(int x:new int[]{-6,6})for(int y=1;y<=4;y++)trim(x,y,13,IRON_BLOCK);
    }

    private void confinement() {
        apron(-15,15,16,CYAN_TERRACOTTA);
        desk(Civ22Content.ANEUTRONIC_FRC_CONSOLE.get());
        mesh("norman",0,1,10);
        // End readouts are teaching accessories, outside the symmetric Norman vessels.
        for(int side:SIDES) {
            for(int z=8;z<=12;z++){
                put(13*side,1,z,STEEL_LINER_WALL.get());
                put(13*side,2,z,Civ22Content.FRC_DIRECT_CONVERTER_RING.get());
            }
            for(int y=3;y<=5;y++)put(13*side,y,10,Civ22Content.FRC_DIRECT_CONVERTER_RING.get());
            for(int x=1;x<=14;x++) {
                trim(side*x,0,5,x%3==0?SEA_LANTERN:CYAN_CONCRETE);
                trim(side*x,0,15,POLISHED_DEEPSLATE);
            }
        }
        put(-13,3,10,WAXED_COPPER_BULB);
        for(int s:SIDES){
            support("mirrorcap",14*s,3,10);
            for(int z:new int[]{9,11})for(int y=1;y<=2;y++)trim(14*s,y,z,IRON_BLOCK);
            for(int x:new int[]{5,8}){
                support("saddle",x*s,1,10);
                for(int z=8;z<=12;z++)trim(x*s,1,z,POLISHED_DEEPSLATE);
                for(int z:new int[]{9,11})trim(x*s,2,z,WAXED_CUT_COPPER);
            }
        }
        // Separate cable trays from the walk-in cut on the near side.
        for(int x=-14;x<=14;x++) {
            for(int y=1;y<=4;y++)
                trim(x,y,15,x%7==0?QUARTZ_PILLAR:y==1?BLUE_TERRACOTTA:CYAN_STAINED_GLASS);
            trim(x,5,15,x%4==0?SEA_LANTERN:POLISHED_DEEPSLATE);
            if(x%7==0) {
                for(int y=6;y<=8;y++)trim(x,y,15,IRON_BLOCK);
                for(int z=6;z<=15;z++)trim(x,9,z,z==6?SEA_LANTERN:CYAN_CONCRETE);
            }
            trim(x,9,6,WAXED_CUT_COPPER);
        }
    }
}
