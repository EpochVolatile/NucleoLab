package com.nucleolab.plant;

import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Open service bays in the existing reserved plots. The actual equipment, saved
 * controllers and their repair offsets stay in WorkingVessel.layout(). */
final class StationBays {
    private final Map<BlockPos,BlockState> plan;
    private final WorkingVessel unit;
    private final Exhibit t;
    private final int x,z,tx,sink;
    private final Block trim;
    private static final int[] SIDES={-1,1};
    private static final Block STEEL=POLISHED_ANDESITE, COPPER=WAXED_CUT_COPPER,
            DARK=POLISHED_DEEPSLATE, GRATE=WAXED_EXPOSED_COPPER_GRATE;

    StationBays(WorkingVessel unit,Map<BlockPos,BlockState> plan) {
        this.unit=unit;
        this.plan=plan;
        t=unit.type;
        tx=unit.turbineX;
        x=tx+5;
        sink=tx-11;
        z=t.axis();
        trim=switch(t){
            case PWR,SMR,NAVAL -> BLUE_CONCRETE;
            case BWR,PHWR -> CYAN_CONCRETE;
            case MAGNOX,MSR -> COPPER;
            case SFR,RBMK -> YELLOW_CONCRETE;
            case SCWR -> ORANGE_CONCRETE;
            case VHTR -> RED_CONCRETE;
            case LFR,GFR -> WAXED_OXIDIZED_COPPER;
            case PRODUCTION -> BRICKS;
        };
    }

    private void add(int a,int y,int c,Block b){
        plan.putIfAbsent(new BlockPos(a,y,c),b.defaultBlockState());
    }
    private void post(int a,int c,int lo,int hi,Block b){
        for(int y=lo;y<=hi;y++)add(a,y,c,b);
    }
    private void beam(int lo,int hi,int y,int c,Block b){
        for(int a=lo;a<=hi;a++)add(a,y,c,b);
    }
    private void mesh(String id,int a,int y,int c){
        FieldMeshes.draw(id,Direction.SOUTH,(p,state)->{
            var cell=p.offset(a,y,c);
            if(plan.putIfAbsent(cell,state)!=null)
                throw new IllegalStateException(t+" obstructed display "+id+" "+cell);
        });
    }

    void draw(Vault v,Vault.Finish finish){
        // Accessible side bench, 2 m clear apron, in front of the existing heat bridge.
        int nose=z-4;
        for(int a=tx-4;a<=-t.radius();a++)for(int c=2;c<=z+9;c++){
            if(a>tx+1&&c>z+1)continue;
            add(a,0,c,c==2||a==tx-4?DARK:c==z-7&&a%4==0?SEA_LANTERN:
                    a==tx+1||c==z-7?trim:SMOOTH_STONE);
        }
        for(int a=sink;a<tx-4;a++)for(int c=2;c<=3;c++)add(a,0,c,c==2?DARK:STEEL);
        switch(t){
            case PWR -> {
                mesh("bundle0",x,1,nose);
                v.ring(x,6,nose,2.33,2.33);
                for(int s:SIDES){
                    post(x+3*s,nose,1,6,STEEL);
                    beam(x+min(0,3*s),x+max(0,3*s),10,nose+1,trim);
                    post(x+3*s,nose+1,1,10,STEEL);
                }
                add(x,9,nose,COPPER);add(x,10,nose,COPPER);
                for(int i=1;i<=4;i++)add(x,10,nose+i,trim);
                post(x,z,4,9,COPPER);
            }
            case BWR -> {
                mesh("waterbox",x,1,nose);
                for(int s:SIDES){
                    post(x+3*s,nose,1,3,trim);
                    post(x+3*s,nose+1,2,3,COPPER);
                }
                beam(x-3,x+3,6,nose+1,GRATE);
                for(int s:SIDES)post(x+3*s,nose+1,1,6,STEEL);
                post(x,nose,5,6,STEEL);
            }
            case SFR -> {
                mesh("bundle1",x,1,nose);
                for(int i=0;i<4;i++)add(x,8,nose+i,COPPER);
                // Alternate eight exchanger caps and four larger motor towers.
                for(int i=0;i<12;i++){
                    double angle=i*PI/6;
                    int a=(int)round(9*cos(angle)),c=z+(int)round(9*sin(angle));
                    post(a,c,21,24,STEEL);
                    if(i%3==0)mesh("motor",a,25,c);
                    else {
                        v.ring(a,25,c,1.3,1.3);
                        post(a,c,25,26,COPPER);
                        add(a,27,c,trim);
                    }
                }
            }
            case PHWR -> {
                mesh("endplate",x,1,nose);
                // Both ends can be viewed from the transverse service rails.
                for(int s:SIDES){
                    int c=z+6*s;
                    v.bow(0,5,c,4.46,4.46,false,true);
                    for(int i:SIDES)post(i*5,c,1,6,STEEL);
                    beam(-5,5,1,c,GRATE);
                    for(int a=-6;a<=6;a++)add(a,0,c+s,SMOOTH_STONE);
                }
            }
            case VHTR -> {
                mesh("bundle2",x-2,1,nose);
                mesh("bundle2",x+3,1,nose);
                post(x-2,nose,7,11,COPPER);
                post(x+3,nose,7,11,COPPER);
                beam(x-2,x+3,12,nose,trim);
                for(int i=1;i<=4;i++)add(x,12,nose+i,STEEL);
                for(int s:SIDES){
                    v.lantern(6*s,25,z,4,4,4,1,8,0,finish);
                    v.ring(6*s,25,z,4.5,4.5);
                }
            }
            case RBMK -> {
                mesh("hoistwheel",x,1,nose);
                for(int s:SIDES){
                    int a=9*s;
                    for(int k:SIDES){
                        post(a,z+6*k,1,19,STEEL);
                        add(s*10,19,z+6*k,trim);
                        add(s*10,18,z+6*k,DARK);
                    }
                    for(int c=z-6;c<=z+6;c++)add(a,17,c,DARK);
                }
                for(int c=z-4;c<=z-2;c++)beam(-9,9,18,c,c==z-3?GRATE:trim);
                mesh("hoistwheel",2,19,z-3);
                for(int a=1;a<=3;a+=2)post(a,z-3,11,17,IRON_BARS);
                beam(1,3,10,z-3,DARK);
                v.barrel(0,19,z-7,10,5,14,4,false,finish);
            }
            case LFR -> {
                mesh("motor",x,1,nose);
                for(int s:SIDES){
                    for(int a:SIDES){
                        post(4*s,z+4*a,15,17,STEEL);
                        mesh("motor",4*s,18,z+4*a);
                    }
                    v.ring(0,13+s,z,6.7,6.7);
                }
                v.ring(0,15,z,4.45,4.45);
            }
            case GFR -> {
                mesh("recovery",x,1,nose);
                for(int s:SIDES){
                    post(x+2*s,nose,6,7,trim);
                    for(int c=nose+1;c<=z;c++)add(x+2*s,7,c,COPPER);
                    post(x+2*s,z,3,7,STEEL);
                }
            }
            case SCWR -> {
                mesh("rotor1",x,1,nose);
                for(int s:SIDES)post(x+3*s,nose,1,6,DARK);
                beam(x-3,x+3,7,nose,trim);
                for(int a=x-3;a<=x+3;a++)for(int c=nose;c<=z;c++)add(a,8,c,GRATE);
                for(int s:SIDES)post(x+3*s,z,1,8,STEEL);
                beam(x-3,x+3,9,nose,IRON_BARS);
            }
            case NAVAL -> {
                mesh("ovaldoor",4,1,3);
                for(int a=1;a<=5;a++){
                    beam(3,5,0,a,GRATE);
                    add(6,1,a,IRON_BARS);
                }
                for(int s:SIDES)post(4+s,3,4,4,trim);
                add(4,4,3,SEA_LANTERN);
                mesh("drive",x,1,nose);
                for(int a:new int[]{-4,-1,2,4}){
                    v.bow(0,5,z+a,6.3,4.6,false,true);
                    for(int s:SIDES)post(6*s,z+a,1,5,trim);
                }
                for(int s:SIDES)for(int a=-4;a<=4;a++)add(6*s,6,z+a,STEEL);
                for(int s:SIDES)post(x+s*3,nose,1,2,STEEL);
            }
            case MAGNOX -> {
                mesh("bundle3",x,1,nose);
                for(int s:SIDES)post(s*5,z,17,22,STEEL);
                for(int s:SIDES){
                    int a=s*8;
                    for(int y=4;y<=16;y+=4)v.ring(a,y,z,2.15,2.15);
                    for(int c=z;c<=z+6;c++)add(a,16,c,COPPER);
                    for(int y=1;y<=15;y++){
                        v.ring(a,y,z+6,1.8,1.8);
                        if(y%4==0)beam(a-1,a+1,y,z+6,STEEL);
                    }
                    beam(a-2,a+2,16,z+6,DARK);
                }
            }
            case SMR -> {
                // Full-height companion shell. No second controller or power source.
                mesh("bundle2",x,1,nose);
                for(int y=1;y<=23;y++){
                    int end=min(y-1,23-y);
                    double radius=end==0?1.1:end==1?1.93:2.37;
                    for(int a=-2;a<=2;a++)for(int b=-2;b<=2;b++){
                        if(hypot(a,b)>radius||end>0&&hypot(a,b)<radius-.88)continue;
                        if(b<0&&y<20)continue;
                        add(x+a,y,nose+b,y%5==2?trim:SMOOTH_QUARTZ);
                    }
                    if(y>6&&y<23)post(x,nose,y,y,y%3==0?COPPER:STEEL);
                }
                for(int a=-1;a<=1;a++)add(x+a,21,nose-1,STEEL);
                for(int s:SIDES)post(x+3*s,nose+1,1,25,STEEL);
                beam(x-3,x+3,25,nose+1,trim);
                post(x,nose+1,23,24,DARK);
            }
            case MSR -> {
                // Detached fan section of the air cooler; there is no generator.
                beam(x-2,x+2,1,nose,GRATE);
                mesh("axialfan",x,2,nose);
                return;
            }
            case PRODUCTION -> {
                // Travelling museum inspection platform on the brick facade.
                for(int a:SIDES)post(a*5,z-6,1,12,STEEL);
                beam(-5,5,12,z-6,trim);
                beam(-5,5,3,z-6,GRATE);
                mesh("hoistwheel",x,1,nose);
                return;
            }
        }
        if(t!=Exhibit.NAVAL){
            String rotor=switch(t){
                case GFR -> "rotor3";
                case SFR,PHWR -> "rotor1";
                case SCWR,VHTR,LFR -> "rotor2";
                default -> "rotor0";
            };
            mesh(rotor,tx-1,1,z+6);
        }else mesh("drive",tx-1,1,z+6);
        switch(unit.cycle.sink){
            case FANS -> {
                int count=t==Exhibit.SMR?1:t==Exhibit.LFR?2:3;
                for(int i=0;i<count;i++)mesh("axialfan",sink+5*i-(count-1)*5/2,7,z);
            }
            case DRY -> {
                int y=t==Exhibit.SCWR?8:6;
                // Rib seats connect both sloped rows to the fan rail.
                for(int a=-6;a<=6;a+=6){
                    post(sink+a,z,1,y-1,STEEL);
                    for(int s:SIDES){
                        add(sink+a,y-2,z+s*2,DARK);
                        add(sink+a,y-1,z+s,DARK);
                    }
                }
                for(int a=-5;a<=5;a+=5){
                    beam(sink+a-1,sink+a+1,y,z,STEEL);
                    mesh("axialfan",sink+a,y+1,z);
                }
            }
            case SHORE, MARINE, POND -> {
                if(t==Exhibit.NAVAL){
                    for(int a=-4;a<=4;a+=4)for(int s:SIDES){
                        add(sink+a,1,z+4*s,STEEL);
                        add(sink+a,2,z+4*s,trim);
                    }
                }
                for(int s:SIDES){
                    int a=sink+s*2;
                    post(a,z+1,4,6,STEEL);
                    mesh("motor",a,7,z+1);
                }
            }
            default -> {}
        }
    }
}
