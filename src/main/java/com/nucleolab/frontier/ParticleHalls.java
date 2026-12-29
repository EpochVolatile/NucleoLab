package com.nucleolab.frontier;

import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.grand20.Grand20Content;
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

/** Dry, open sections. Coordinates are metres from the entrance, with +Z into the hall. */
final class ParticleHalls extends FacilityLayout {
    private static final Block STEEL=POLISHED_ANDESITE, INK=POLISHED_DEEPSLATE, COPPER=WAXED_CUT_COPPER,
            LAMP=SEA_LANTERN, TEAL=CYAN_CONCRETE, GOLD=YELLOW_TERRACOTTA, RAIL=LIGHT_BLUE_STAINED_GLASS;

    static boolean revised(MonumentalKind k) {
        return switch(k) {
            case JUNO_SPHERE_1TO1, SUPER_K_TANK_1TO1, SOLAR_CORE_1TO1, ONION_COLLIDER_1TO1, LEGEND_GE76_1TO1 -> true;
            default -> false;
        };
    }

    static HumanScaleLayout.Plan draw(MonumentalKind k) {
        var d=new ParticleHalls();
        switch(k) {
            case JUNO_SPHERE_1TO1 -> { d.juno(); d.pool(); }
            case SUPER_K_TANK_1TO1 -> { d.kamioka(); d.veto(); }
            case SOLAR_CORE_1TO1 -> { d.borexino(); d.solarShield(); }
            case ONION_COLLIDER_1TO1 -> { d.collider(); d.barrelServices(); }
            case LEGEND_GE76_1TO1 -> { d.legend(); d.lock(); }
            default -> throw new IllegalArgumentException(k.id);
        }
        HumanScaleLayout.prior(k).hardware().forEach((p,b)->{
            if(b instanceof InstrumentBlock)d.console(p,b,WHITE_GLAZED_TERRACOTTA);
        });
        return d.plan();
    }

    private void optionalMesh(String name,int x,int y,int z){
        FieldMeshes.draw(name,Direction.SOUTH,(p,state)->blocks.putIfAbsent(p.offset(x,y,z),state));
    }

    // Optional dry cutaways use only unused coordinates. Earlier equipment lists still apply.
    private void pool(){
        for(int x=-22;x<=22;x++)for(int d=-22;d<=22;d++){
            double r=hypot(x,d);
            if(r<21.08||r>=22.08||d<0&&abs(x)<13)continue;
            double a=atan2(x,d)*12/PI;
            boolean seam=abs(a-rint(a))*r<2.1;
            for(int h=6;h<=44;h++){
                if(h==44||h==43||h%11==0||seam)
                    trim(x,h,28+d,h==44&&seam?LAMP:h==43?GOLD:seam?STEEL:TEAL);
                else if(d>=0)trim(x,h,28+d,LIGHT_BLUE_STAINED_GLASS);
            }
        }
        // Two service headers and suspension paths on the exposed side of the support sphere.
        for(int s:SIDES){
            for(int x=13;x<=21;x++)trim(s*x,45,22,x==13?GOLD:INK);
            for(int d=22;d<=34;d++)trim(13*s,45,d,d%6==4?GOLD:STEEL);
            for(int d:new int[]{22,28,34})for(int h=44;h>35;h--){
                if(blocks.containsKey(new BlockPos(13*s,h,d)))break;
                trim(s*13,h,d,h%4==0?COPPER:CHAIN);
            }
            // A contrasting stair-step section through steel, coupling and acrylic.
            for(int h:new int[]{15,24,33})for(int x=12;x<=19;x++){
                double r=hypot(hypot(x,11),h-24);
                if(r>17&&r<20.75)trim(s*x,h,17,r<18?RAIL:r>19.5?STEEL:COPPER);
            }
        }
    }

    private void veto(){
        for(int x=-19;x<=19;x++)for(int d=-19;d<0;d++){
            double r=hypot(x,d);
            if(r<16.6||r>19.45||abs(x)<6)continue;
            trim(x,41,27+d,r<17?GOLD:r>18.35?STEEL:TEAL);
            if((x+d)%5==0)trim(x,42,27+d,LAMP);
        }
        for(int s:SIDES){
            // At the cut edge the outer veto tubes look away from the ID.
            for(int h=2;h<=40;h++){
                trim(s*12,h,15,h%4==0?GOLD:STEEL);
                trim(s*12,h,14,h%5==0?WHITE_CONCRETE:COPPER);
                if(h%3==1)optionalMesh(s<0?"vetoleft":"vetoright",12*s,h,13);
                if(h%5==0)trim(11*s,h,14,h%10==0?LAMP:LIGHT_BLUE_STAINED_GLASS);
            }
            for(int d=14;d<=26;d++){
                trim(s*12,42,d,d%4==0?LAMP:INK);
                trim(s*12,43,d,IRON_BARS);
                if(d%4==2)for(int h=44;h<=47;h++)trim(s*12,h,d,CHAIN);
            }
            for(int d=14;d<=34;d++)trim(s*12,48,d,d%4==2?GOLD:STEEL);
            for(int h=1;h<=40;h++)trim(s*14,h,11,h==40?LAMP:h%10==0?GOLD:BLUE_TERRACOTTA);
        }
    }

    private void solarShield(){
        for(int x=-9;x<=9;x++)for(int d=-9;d<=9;d++){
            double r=hypot(x,d);
            if(r<8.03||r>9.04||d<0&&abs(x)<7)continue;
            for(int y=1;y<=16;y++){
                if(y==16||y==1||y%5==0||x%4==0)trim(x,y,15+d,y==16?COPPER:STEEL);
                else if(d>=0)trim(x,y,15+d,BLUE_STAINED_GLASS);
            }
            for(int h=1;h<=3;h++){
                int u=(int)round(x*(1-.23*h)),v=(int)round(d*(1-.23*h));
                trim(u,16+h,15+v,h==3?GOLD:STEEL);
            }
        }
        // Ring of tie-downs at the two ends of the fill axis and sparse external veto tubes.
        for(int s:SIDES)for(int t:SIDES){
            for(int y=1;y<=6;y++)trim(s*3,y,15+t*3,y==1?INK:CHAIN);
            for(int y=16;y<20;y++)trim(s*3,y,15+t*3,CHAIN);
            for(int y:new int[]{5,10,15})blocks.putIfAbsent(new BlockPos(s*6,y,15+t*5),
                    FieldMeshes.eye(2,s*6,y-11,t*5));
            for(int x=0;x<=3;x++)trim(s*x,19,15+t*3,COPPER);
        }
    }

    private void barrelServices(){
        // Colour-separated cable trays feed the rear electronics risers. Rail stops at the open end.
        for(int s:SIDES){
            for(int z=3;z<=27;z++){
                trim(8*s,1,z,INK);
                if(z<10)trim(8*s,2,z,z==3?GOLD:STEEL);
                for(int h=4;h<=8;h+=2)trim(9*s,h,z,h==4?COPPER:h==6?TEAL:GOLD);
                if(z%4==3){
                    for(int h=1;h<=9;h++)trim(9*s,h,z,STEEL);
                    for(int h=5;h<=9;h+=2)for(int x=6;x<9;x++)trim(s*x,h,z,h==7?LAMP:INK);
                }
            }
            for(int z=6;z<=22;z+=4)for(int x=5;x<=9;x++)trim(x*s,3,z,STEEL);
            for(int y=1;y<=12;y++)trim(s*9,y,28,y%2==0?TEAL:INK);
        }
        // Exposed yoke sample on the pulled-out sled, outside the beam axis.
        optionalMesh("muongaps",5,3,5);
        for(int x=4;x<=6;x++)for(int y=1;y<=2;y++)trim(x,y,5,y==1?INK:GOLD);
    }

    private void lock(){
        optionalMesh("gegauge",5,2,7);
        trim(5,1,7,INK);
        for(int y=1;y<=7;y++)trim(6,y,7,y==6?GOLD:STEEL);
        for(int x=4;x<=6;x++)trim(x,7,7,TEAL);
        for(int y=4;y<7;y++)trim(5,y,7,y==4?COPPER:CHAIN);
        for(int s:SIDES){
            for(int z=10;z<=14;z++)trim(3*s,9,z,STEEL);
            for(int y=5;y<=8;y++)trim(3*s,y,12,CHAIN);
            for(int x=0;x<=3;x++)trim(s*x,9,12,COPPER);
        }
    }

    private void section(BlockPos p,BlockState state) {
        blocks.put(p,state);
        parts.put(p,state.getBlock());
    }
    private void trim(int x,int y,int z,Block b) {
        blocks.putIfAbsent(new BlockPos(x,y,z),b.defaultBlockState());
    }
    private void mesh(String id,int x,int y,int z) {
        FieldMeshes.draw(id,Direction.SOUTH,(p,state)->section(p.offset(x,y,z),state));
    }
    private void stairs(int from,int rise,int end,Block band) {
        for(int z=from;z<=end;z++){
            int h=min(z-from+1,rise);
            for(int x=-1;x<=1;x++){
                if(z<from+rise)section(new BlockPos(x,h,z),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING,Direction.SOUTH));
                else put(x,h,z,x==0 && z%4==0?LAMP:SMOOTH_STONE);
            }
            for(int side:SIDES){
                put(side*2,h,z,z%4==0?LAMP:band);
                trim(side*2,h+1,z,RAIL);
                if(z%6==0 || z==end)box(side*2,1,z,1,h-1,1,STEEL);
                if(h>1)trim(side,h-1,z,INK);
            }
        }
        for(int x=-1;x<=1;x++)trim(x,rise+1,end,RAIL);
    }

    // The stepped sphere sometimes advances a full block between rows.
    // Fill the space immediately under each rear shoe, including at the cut edge.
    private void socket(int style,int x,int y,int z,int cy,int cz) {
        int h=cy+y,t=cz+z;
        section(new BlockPos(x,h,t),FieldMeshes.eye(style,x,y,z));
        double limit=FieldMeshes.eyeThreshold(x,y,z);
        int dx=abs(x)>limit?Integer.signum(x):0;
        int dy=dx==0 && abs(y)>limit?Integer.signum(y):0;
        int dz=dx==0 && dy==0?Integer.signum(z):0;
        trim(x+dx,h+dy,t+dz,style==0?LIGHT_BLUE_STAINED_GLASS:CYAN_STAINED_GLASS);
    }

    private void juno() {
        apron(-25,25,54,TEAL);
        // Concentric acrylic and steel shells. Leave the viewing sector open
        // through both layers, with a second window across the acrylic equator.
        for(int y=-20;y<=20;y++)for(int x=-20;x<=20;x++)for(int z=-20;z<=20;z++){
            double r=sqrt(x*x+y*y+z*z);
            int h=24+y,t=28+z;
            if(z<0 && abs(x)<12 && y<14 && y>-16)continue;
            if(r>=17.06 && r<18.10){
                double phi=atan2(x,z)*8/PI;
                boolean meridian=abs(phi-rint(phi))*hypot(x,z)<1.2;
                if(abs(y)>12 || meridian || abs(y)==9 || abs(y)==1)
                    put(x,h,t,meridian && (abs(y)==9||abs(y)==1)?ACRYLIC_VESSEL_SHELL.get():LIGHT_BLUE_STAINED_GLASS);
            }
            if(r<19.54 || r>20.58)continue;
            double a=atan2(x,z)*10/PI;
            boolean rib=abs(a-rint(a))*hypot(x,z)<1.42;
            if(rib || y%6==0)put(x,h,t,rib&&y%6==0?LAMP:rib?STEEL:TEAL);
            else socket(0,x,y,z,24,28);
        }
        // Support feet, low water-veto rim and three overhead tracking planes.
        for(int x=-22;x<=22;x++)for(int z=-22;z<=22;z++){
            double r=hypot(x,z);
            if(r>=21 && r<22.08 && !(z<0&&abs(x)<5))for(int y=1;y<=5;y++)
                put(x,y,28+z,y==5?TEAL:y==4&&x%5==0?LAMP:WATER_SHIELD_VETO_WALL.get());
        }
        for(int s:SIDES){
            for(int t:SIDES){
                box(10*s-1,1,28+t*10-1,3,1,3,INK);
                for(int h=2;h<=10;h++)put(10*s,h,28+t*10,h%4==0?GOLD:STEEL);
            }
            box(22*s,1,28,1,45,1,STEEL);
            box(22*s,45,22,1,1,13,GOLD);
        }
        for(int z=22;z<=34;z+=6){
            box(-22,46,z,45,1,1,INK);
            for(int x=-19;x<=19;x+=2)box(x,47,z-1,1,1,3,PMT_ARRAY_WALL.get());
        }
        stairs(5,20,34,TEAL);
        put(2,2,6,WAXED_COPPER_BULB);
        ExhibitionShell.draw(MonumentalKind.JUNO_SPHERE_1TO1,blocks,25,54);
        // The transverse truss used by the previous outer shell crosses this
        // stair. Clip only the optional fairing, leaving the steel nodes intact.
        for(int z=5;z<34;z++)for(int x=-1;x<=1;x++)for(int gap=1;gap<=3;gap++){
            var pos=new BlockPos(x,min(20,z-4)+gap,z);
            if(!parts.containsKey(pos))blocks.remove(pos);
        }
    }

    private void kamioka() {
        apron(-23,23,50,BLUE_CONCRETE);
        // ID is distinct from the outer water veto. Open a wedge facing the
        // entrance and leave a slit in the lid to see the downward-facing caps.
        for(int x=-19;x<=19;x++)for(int z=-19;z<=19;z++){
            double r=hypot(x,z);
            if(r>19.5)continue;
            int t=27+z;
            put(x,1,t,BLUE_TERRACOTTA);
            if(z>=0)put(x,41,t,STEEL);
            if(r<=16.6){
                put(x,2,t,INK);
                if(z>=0)put(x,40,t,INK);
                if(x%7==0 || z%7==0){
                    put(x,3,t,x%7==0&&z%7==0?LAMP:STEEL);
                    if(z>=0)put(x,39,t,x%7==0&&z%7==0?LAMP:TEAL);
                }else {
                    section(new BlockPos(x,3,t),FieldMeshes.eye(1,0,-1,0));
                    if(z>=0)section(new BlockPos(x,39,t),FieldMeshes.eye(1,0,1,0));
                }
            }
            if(z<0 && abs(x)<13 || r<16.85)continue;
            for(int y=2;y<=40;y++){
                if(r>18.35)put(x,y,t,y%6==0?STEEL:WATER_SHIELD_VETO_WALL.get());
                else if(r>=17.88)put(x,y,t,y%6==0?PMT_ARRAY_WALL.get():INK);
                else if(y<=3 || y>=39 || y%9==3)put(x,y,t,(x+z)%5==0?LAMP:INK);
                else section(new BlockPos(x,y,t),FieldMeshes.eye(1,x,0,z));
            }
        }
        for(int s:SIDES){
            box(s*13,1,12,1,41,1,TEAL);
            for(int h=3;h<41;h+=4)put(s*13,h,12,LAMP);
            box(s*7,29,27,1,12,1,STEEL);
            put(s*7,28,27,LAMP);
        }
        box(-19,41,26,39,1,3,TEAL);
        for(int z:new int[]{26,28})box(-18,42,z,37,1,1,IRON_BARS);
        stairs(6,5,41,COPPER);
        put(2,2,7,WAXED_COPPER_BULB);
        ExhibitionShell.draw(MonumentalKind.SUPER_K_TANK_1TO1,blocks,23,50);
    }

    private void borexino(){
        apron(-12,12,27,BLUE_TERRACOTTA);
        mesh("balloon",0,5,15);
        // The nylon vessels share a vertical filling axis. Expose different
        // longitudes on each so the two necks are visible from the aisle.
        for(int y=1;y<=20;y++)if(y<=6||y>=15)
            put(0,y,15,y==6||y==15?CosmosContent.BOREXINO_SCINTILLATOR_DOME.get():y%3==0?COPPER:STEEL);
        for(int y=-7;y<=7;y++)for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++){
            double r=sqrt(x*x+y*y+z*z);
            if(r<6.43||r>7.34 || z<0&&abs(x)<6&&abs(y)<=5 || x==0 && z==0)continue;
            int h=11+y,t=15+z;
            if(y==0 || abs(y)==6 || x==0 || z==0)put(x,h,t,x==0&&y%3==0?LAMP:STEEL_LINER_WALL.get());
            else if((x+y+z)%3!=0)socket(2,x,y,z,11,15);
            else trim(x,h,t,BLUE_STAINED_GLASS);
        }
        for(int side:SIDES){
            for(int z:new int[]{12,18}){
                box(side*5,1,z,1,7,1,STEEL);
                box(side*5-1,1,z-1,3,1,3,INK);
                box(side*5,15,z,1,5,1,CHAIN);
                box(side*9,1,z,1,19,1,TEAL);
                box(side<0?-9:1,20,z,9,1,1,COPPER);
                put(side*9,10,z,LAMP);
            }
            for(int z=12;z<=18;z++)put(side*9,19,z,STEEL);
        }
        box(0,20,12,1,1,7,STEEL);
        put(0,21,15,LAMP);
        // A narrow suspended observation platform well clear of the lower pole.
        stairs(5,4,10,TEAL);
        put(2,2,6,WAXED_COPPER_BULB);
    }

    private void collider(){
        apron(-12,12,30,RED_TERRACOTTA);
        // Separate five wheel packs and expose successively deeper sectors.
        // Keep the surveyed far beam window at z=27.
        for(int z=7;z<=27;z++){
            int cut=z<=10?2:z<=15?4:z<=19?6:9;
            int wheel=z;
            FieldMeshes.draw((z-7)%4==3 && z<26?"barrel1":"barrel0",Direction.SOUTH,(p,state)->{
                int x=p.getX(),y=p.getY()-7;
                if(x>=1 && y>=1 && hypot(x,y)>cut)return;
                section(p.offset(0,3,wheel),state);
            });
            put(0,10,z,LIGHT_BLUE_STAINED_GLASS);
            for(int s:SIDES){
                put(s*6,1,z,INK);
                if(z%4==3 || z==27) {
                    box(5*s,2,z,1,3,1,STEEL);
                    box(7*s,1,z,1,6,1,RED_CONCRETE);
                    put(7*s,6,z,LAMP);
                }
                put(8*s,2,z,z%5==0?GOLD:COPPER);
                if(z%4==3)put(s*8,1,z,INK);
            }
        }
        // Extracted front disk on independent bogies. Beam-side modules
        // on the rear face preserve the six controller subsystems.
        mesh("barrel2",-2,3,5);
        for(int s:SIDES){
            box(-2+s*4,1,4,1,1,5,STEEL);
            box(-2+s*4,2,5,1,4,1,RED_CONCRETE);
            box(-2+s*4,2,4,1,1,2,INK);
        }
        Block[] stack={VERTEX_SILICON_BARREL.get(),GEM_TRACKER_SHELL.get(),CRYSTAL_ECAL_RING.get(),
                HADRON_HCAL_IRON.get(),SOLENOID_CRYOSTAT_RING.get(),MUON_CHAMBER_PLATE.get()};
        for(int n=0;n<6;n++)for(int s:SIDES)put(s*(n+1),10,27,stack[n]);
        put(-6,3,5,WAXED_COPPER_BULB);
        ExhibitionShell.draw(MonumentalKind.ONION_COLLIDER_1TO1,blocks,12,30);
    }

    private void legend(){
        apron(-9,9,21,TEAL);
        // Water tank and liquid argon vessel, opened on the service side.
        for(int x=-5;x<5;x++)for(int z=-5;z<5;z++){
            double r=hypot(x+.5,z+.5);
            if(r>5)continue;
            int t=14+z;
            put(x,1,t,INK);
            if(z>=0 || abs(x+.5)>3.5)put(x,9,t,STEEL);
            if(z<0 && abs(x+.5)<3.8)continue;
            if(r>4.04)for(int y=2;y<=8;y++)
                put(x,y,t,y%4==0?STEEL_LINER_WALL.get():y==7&&x%3==0?LAMP:BLUE_STAINED_GLASS);
        }
        for(int y=2;y<=8;y++)for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            double r=hypot(x,z);
            if(r>2.45 || r<1.55 && y!=2 && y!=8 || z<0 && abs(x)<2 && y!=2 && y!=8)continue;
            put(x,y,13+z,y==2||y==8?COPPER:y==6?LAMP:Grand20Content.ENRICHED_GE76_CRYOSTAT.get());
        }
        mesh("strings",0,3,13);
        box(-1,7,12,3,1,3,STEEL);
        box(0,9,13,1,2,1,COPPER);
        for(int s:SIDES){
            box(s*4,1,10,1,8,1,TEAL);
            put(s*4,3,8,Grand20Content.ENRICHED_GE76_CRYOSTAT.get());
            box(s*4,3,9,1,1,1,LAMP);
        }
        box(-4,8,10,9,1,1,Grand20Content.ENRICHED_GE76_CRYOSTAT.get());
        box(0,8,11,1,1,2,STEEL);
        // Four removable readout groups and indicators keep the original channel mapping.
        for(int x:new int[]{-3,-1,1,3}){
            put(x,1,10,INK);
            blocks.put(new BlockPos(x,2,10),WAXED_COPPER_GRATE.defaultBlockState());
            put(x,8,9,WAXED_EXPOSED_COPPER_BULB);
            if(abs(x)==3)box(x,3,10,1,5,1,CHAIN);
        }
        box(-2,1,9,5,1,1,STEEL);
        box(-2,1,11,5,1,1,BLUE_ICE);
        box(-1,1,10,3,1,1,INK);
        for(int x=-1;x<=1;x++)section(new BlockPos(x,1,8),SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING,Direction.SOUTH));
        gallery(0,13,8,8,POLISHED_DEEPSLATE,LIGHT_BLUE_STAINED_GLASS);
    }
}
