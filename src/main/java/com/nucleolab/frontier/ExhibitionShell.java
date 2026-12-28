package com.nucleolab.frontier;

import com.nucleolab.machine.Vault;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Map;
import static com.nucleolab.machine.Vault.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Add to the rendered drawing only. Every key in the old hardware drawing,
 * including air paths used by movable equipment, retains its original role. */
final class ExhibitionShell {
    private ExhibitionShell() {}
    static void draw(MonumentalKind kind,Map<BlockPos,BlockState> cells,int half,int end) {
        Vault v=new Vault(Direction.SOUTH,(x,y,z,s)->{
            if(y>0&&abs(x)<=half&&z>0&&z<=end)cells.putIfAbsent(new BlockPos(x,y,z),s);
        });
        int lanes=switch(kind){
            case BUBBLE_CHAMBER_1TO1 -> 1;
            case ONION_COLLIDER_1TO1, LINAC_RING_1TO1, FUEL_CASCADE_1TO1,
                    CSNS_SPALLATION_1TO1, SSRF_UNDULATOR_1TO1 -> 2;
            case JUNO_SPHERE_1TO1, SUPER_K_TANK_1TO1, CONTAINMENT_DOME_1TO1 -> 4;
            default -> 0;
        };
        if(lanes>0){
            int x=half+1;
            int start=1;
            int run=Math.min(end,kind==MonumentalKind.SSRF_UNDULATOR_1TO1?96:38);
            if(kind==MonumentalKind.CSNS_SPALLATION_1TO1){x=half-8;start=16;run=32;}
            com.nucleolab.machine.ServiceGallery.build(cells,new BlockPos(x,0,start),
                    Direction.SOUTH,Direction.EAST,run,lanes,
                    lanes==4?POLISHED_ANDESITE:lanes==1?WAXED_OXIDIZED_COPPER:DEEPSLATE_TILES);
        }
        switch(kind) {
            case METROLOGY_HALL_1TO1 -> {
                v.barrel(0,19,5,10,7,24,5,false,STEEL);
                v.lantern(0,26,17,5,6,3,2,8,0,IVORY);
                for(int a:new int[]{6,11,17,23,28}){
                    for(int s:new int[]{-1,1})v.column(s*10,a,1,19,STEEL);
                    v.bow(0,19,a,10.8,8,false,false);
                }
                // Rounded glazed viewing balcony entirely outside the clear flight volume.
                for(int x=-10;x<=10;x++){
                    int z=6+(int)round(sqrt(1.-x*x/100.)*-4);
                    for(int h=9;h<=12;h++)v.set(x,h,z,h==9?POLISHED_ANDESITE:h==12?BLUE_TERRACOTTA:LIGHT_BLUE_STAINED_GLASS);
                    if(abs(x)%3==1)v.strut(x,13,z,x,19,5,IRON_BLOCK);
                }
                v.bow(0,12,4,10,8,false,false);
            }
            case SSRF_UNDULATOR_1TO1 -> {
                tunnel(v,90,432/(2*PI),7,36,AMBER);
                tunnel(v,90,180/(2*PI),6,18,STEEL);
            }
            case MUON_G2_RING_1TO1 -> tunnel(v,20,7.62,6,12,IVORY);
            case LINAC_RING_1TO1 -> tunnel(v,29,48/(2*PI),7,10,AMBER);
            case JUNO_SPHERE_1TO1 -> {
                for(int y:new int[]{12,24,36,42}) {
                    double r=sqrt(22*22-(y-24)*(y-24));
                    v.ring(0,y,28,r,r);
                }
                for(int side:new int[]{-1,1}){
                    v.bow(11*side,24,28,19,19,true,true);
                    v.column(side*11,10,13,36,AMBER);
                }
                v.bow(0,24,28,22,22,false,true);
                v.bow(0,24,28,22,22,true,true);
                v.lantern(0,42,28,13,13,5,4,12,0,AMBER);
            }
            case SUPER_K_TANK_1TO1 -> {
                for(int y:new int[]{6,22,38,42})v.ring(0,y,27,20,20);
                v.lantern(0,42,27,20,20,8,9,16,PI/16,STEEL);
                v.bow(0,42,27,20,10,false,false);
                for(int s:new int[]{-1,1})v.column(s*13,12,1,42,STEEL);
            }
            case CONTAINMENT_DOME_1TO1 -> {
                for(int h:new int[]{22,39,47,53})v.ring(0,h,28,h==53?20:21,h==53?20:21);
                for(int i:new int[]{-14,-7,0,7,14}){
                    double r=sqrt(21.5*21.5-i*i);
                    v.bow(i,46,28,r,r,true,false);
                }
                v.bow(0,46,28,21.5,21.5,false,false);
                v.bow(0,50,9,10,4,false,false);
                v.ring(0,67,28,6,6);
            }
            case OKLO_REACTOR_1TO1 -> {
                var sandstone=new Finish(CUT_SANDSTONE,TERRACOTTA,ORANGE_STAINED_GLASS);
                v.barrel(0,7,4,9,5,22,6,false,sandstone);
                for(int z:new int[]{5,10,16,22,25})for(int s:new int[]{-1,1})v.column(9*s,z,1,7,sandstone);
            }
            case CP1_PILE_1TO1 -> {
                var brick=new Finish(BRICKS,STRIPPED_DARK_OAK_LOG,WHITE_STAINED_GLASS);
                v.barrel(-7,7,9,6,4,14,4,true,brick);
                for(int s:new int[]{-1,1})for(int t:new int[]{-1,1})v.column(s*6,9+t*6,1,7,brick);
                v.bow(0,6,2,6,3,false,false);
            }
            case AMS_FACILITY_1TO1 -> {
                v.barrel(-16,6,10,6,4,32,6,true,AMBER);
                for(int x:new int[]{-15,-9,-3,3,9,15}) {
                    v.column(x,16,1,6,AMBER);
                    if(abs(x)>=9)v.column(x,4,1,6,AMBER);
                }
            }
            case BUBBLE_CHAMBER_1TO1 -> {
                com.nucleolab.machine.ArcSection.dome(cells,9,9);
                v.ring(0,9,9,7,7);
                for(int s:new int[]{-1,1})for(int t:new int[]{-1,1})
                    v.column(s*6,9+t*4,1,9,CLINIC);
            }
            case GAMMA_BUNKER_1TO1 -> {
                v.lantern(0,7,9,8,7,4,3,10,0,AMBER);
                v.ring(0,7,9,8,7);
                for(int s:new int[]{-1,1})v.column(s*7,6,1,7,AMBER);
            }
            default -> { }
        }
    }

    private static void tunnel(Vault v,int z,double radius,int top,int bays,Finish finish) {
        // Leave open sectors for observing the bending magnets and crossing bridges.
        for(int r:new int[]{-2,2})v.ring(0,top,z,radius+r,radius+r);
        int extent=(int)ceil(radius+3);
        for(int x=-extent;x<=extent;x++)for(int a=-extent;a<=extent;a++){
            double dr=hypot(x,a)-radius;
            if(abs(dr)>2.85)continue;
            double phase=atan2(a,x)*bays/(2*PI);
            double offset=abs(IEEEremainder(phase,1))*radius*2*PI/bays;
            boolean arch=offset<.56;
            int h=top+(int)round(2*sqrt(max(0,1-dr*dr/7.6)));
            if(abs(dr)<2.4&&(arch||abs(IEEEremainder(phase,3))<.8))
                v.set(x,h,z+a,arch?finish.frame():finish.glass());
            if(abs(abs(dr)-2.5)<.55&&arch&&abs(x)>3){
                v.column(x,z+a,1,top,finish);
                v.set(x,top+1,z+a,finish.band());
            }
        }
    }
}
