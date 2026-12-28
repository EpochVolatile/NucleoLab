package com.nucleolab.plant;

import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import com.nucleolab.machine.Vault.Finish;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.machine.Vault.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The main train runs from positive to negative local X. The generator exits
 * at its historic bus. The gallery faces the condenser boxes on the near side. */
final class MachineHall {
    private final WorkingVessel unit;
    private final Exhibit t;
    private final Vault v;
    private final int in,tail,len,z;
    private final Finish style;
    private static final int[] SIDES={-1,1};
    private static final Finish BRICK=new Finish(BRICKS,DEEPSLATE_TILES,WHITE_STAINED_GLASS);
    private static final Finish SALT=new Finish(LIGHT_GRAY_CONCRETE,WAXED_CUT_COPPER,ORANGE_STAINED_GLASS);
    private static final Finish COOL=new Finish(POLISHED_ANDESITE,WAXED_OXIDIZED_COPPER,CYAN_STAINED_GLASS);

    static void draw(WorkingVessel unit,Map<BlockPos,BlockState> plan){
        new MachineHall(unit,plan).build();
    }

    private MachineHall(WorkingVessel unit,Map<BlockPos,BlockState> plan){
        this.unit=unit;
        t=unit.type;
        z=unit.supplyZ;
        len=unit.shaftLength;
        in=unit.inletX;
        tail=in-len;
        style=switch(t){
            case PHWR,BWR -> CLINIC;
            case MAGNOX,RBMK -> BRICK;
            case SFR -> AMBER;
            case SCWR -> SALT;
            case GFR,LFR -> COOL;
            case VHTR -> new Finish(SMOOTH_QUARTZ,RED_TERRACOTTA,ORANGE_STAINED_GLASS);
            default -> STEEL;
        };
        v=new Vault(Direction.SOUTH,(x,y,d,s)->{
            if(x<unit.turbineX-19||x>t.radius()||y<0||d<=0||d>unit.depth())return;
            plan.putIfAbsent(new BlockPos(x,y,d),s);
        });
    }

    private void mesh(String key,int x,int y,int d){
        FieldMeshes.draw(key,Direction.SOUTH,(p,s)->v.pen().put(x+p.getX(),y+p.getY(),d+p.getZ(),s));
    }
    private void build(){
        // Keep the first two metres in front of the control face unobstructed.
        int split=in-len/3;
        for(int a=tail-2;a<=in+2;a++){
            for(int k=-7;k<=2;k++)v.set(a,0,z+k,k==-7&&a%5==0?SEA_LANTERN:SMOOTH_STONE);
            if(t==Exhibit.SFR)for(int k=9;k<=16;k++)
                v.set(a,0,z+k,k==16?YELLOW_TERRACOTTA:k==10&&a%6==0?SEA_LANTERN:SMOOTH_STONE);
        }
        if(t==Exhibit.PWR||t==Exhibit.BWR||t==Exhibit.PHWR||t==Exhibit.RBMK){
            for(int x:new int[]{split-3,split-10}){
                mesh("separator",x,7,z-2);
                for(int s:SIDES){
                    v.column(x+s*2,z-3,0,7,style);
                    v.strut(x+s,9,z-2,x+s,9,z,style.band());
                    v.strut(x+s,9,z,x+s,6,z,style.band());
                }
            }
        }
        int span=split-tail-4;
        int shells=t==Exhibit.SMR?1:t==Exhibit.LFR||t==Exhibit.GFR||t==Exhibit.VHTR?2:3;
        for(int i=0;i<shells;i++){
            int x=split-(2*i+1)*span/(2*shells);
            mesh("neck",x,1,z-3);
            for(int a:new int[]{x-2,x+2}){
                v.bow(a,3,z,2.44,3.32,true,false);
                v.strut(a,4,z-3,a,4,z-2,style.band());
            }
        }
        for(int i=1;i<=3;i++){
            v.bow(tail-i,3,z,1.72,1.72,true,true);
            v.set(tail-i,3,z,i==3?IRON_BLOCK:WAXED_CUT_COPPER);
        }
        switch(t){
            case PWR -> {
                vaulted(tail,split,11,4,5,z);
                vaulted(split,in,8,3,3,z);
                gantry(tail+4,split-4,z,10);
            }
            case BWR -> {
                // Annular inspection deck and twin steam lines above the wet section.
                v.ring(0,17,t.axis(),4.82,4.82);
                for(int s:SIDES){
                    v.column(s*5,t.axis(),13,17,CLINIC);
                    v.strut(s*3,18,t.axis()+2,s*3,18,z-6,IRON_BLOCK);
                    v.strut(s*3,18,z-6,s*2,9,z-3,CYAN_TERRACOTTA);
                }
                // Distinct ventilation monitors across the long wet end.
                for(int a=tail;a<split;a+=7)monitor(a,min(a+7,split),z,11);
                vaulted(split,in,9,3,4,z);
                int sx=unit.turbineX-11;
                for(int x:new int[]{sx-5,sx+5}){
                    v.column(x,t.axis()+3,0,9,style);
                    v.strut(x,9,t.axis()+3,x,5,z-5,CYAN_TERRACOTTA);
                }
                v.strut(sx-5,9,t.axis()+3,sx+5,9,t.axis()+3,CYAN_CONCRETE);
            }
            case SFR -> {
                int far=z+WorkingVessel.SECOND_LINE;
                for(int a=tail;a<=in;a+=6){
                    // A single tall span covers the four-level gallery. Both
                    // inner edges must stay clear up to the 20 m return walk.
                    boolean gallery=a<unit.turbineX+3;
                    int cross=gallery?25:11;
                    for(int d:new int[]{z,far}){
                        if(!gallery){
                            v.bow(a,11,d,4,4,true,false);
                            v.strut(a,15,d,min(in,a+6),15,d,YELLOW_TERRACOTTA);
                        }
                        v.column(a,d+(d==z?-4:4),0,cross,AMBER);
                    }
                    if(gallery){
                        v.bow(a,cross,z+6,10,6,true,false);
                        v.strut(a,31,z+6,min(unit.turbineX+3,a+6),31,z+6,YELLOW_TERRACOTTA);
                    }
                    v.strut(a,cross,z-4,a,cross,far+4,IRON_BLOCK);
                }
                for(int d:new int[]{z-4,far+4})v.strut(tail,11,d,in,11,d,POLISHED_DEEPSLATE);
                for(int a=tail+3;a<in;a+=7)v.bow(a,3,far,2.85,3.6,true,false);
            }
            case SCWR -> {
                vaulted(tail,split,8,3,4,z);
                for(int d:new int[]{z-2,z+2}){
                    v.strut(in,9,d,split,14,d,ORANGE_CONCRETE);
                    v.column(in,d,0,9,style);
                    v.column(split,d,0,14,style);
                }
                for(int x=split;x<=in;x+=3){
                    int h=14-5*(x-split)/(in-split);
                    v.bow(x,h,z,2,2,true,false);
                }
                gantry(tail+4,split-4,z,7);
            }
            case PHWR -> {
                // Traverse rails sit flush with the end-screen apron.
                for(int s:SIDES){
                    for(int i=-7;i<=7;i++)for(int j:new int[]{7,8})
                        v.set(i,0,t.axis()+s*j,i%3==0?SEA_LANTERN:POLISHED_ANDESITE);
                    for(int i:SIDES)v.column(i*7,t.axis()+s*7,1,9,CLINIC);
                    v.strut(-7,9,t.axis()+s*7,7,9,t.axis()+s*7,CYAN_CONCRETE);
                }
                for(int a=tail;a<=in;a+=5){
                    v.bow(a,7,z-1,4,4,true,false);
                    for(int d:new int[]{z-5,z+2})v.column(a,d,0,7,style);
                }
                for(int d:new int[]{z-5,z+2})v.strut(tail,7,d,in,7,d,CYAN_CONCRETE);
                gantry(tail,split,z,12);
            }
            case RBMK -> {
                for(int a=tail;a<in;a+=6)monitor(a,min(a+6,in),z,12);
                gantry(tail+4,split,z,10);
            }
            case MAGNOX -> {
                vaulted(tail,in,8,6,5,z);
                for(int a=tail;a<=in;a+=6)v.column(a,z-5,0,9,BRICK);
                int x=unit.turbineX+5;
                v.strut(x,10,t.axis()-2,x,10,z-4,DEEPSLATE_TILES);
                for(int d=t.axis()+3;d<=z-4;d+=5)v.column(x,d,0,10,BRICK);
            }
            case VHTR -> {
                vaulted(tail,in,12,5,6,z);
                int junction=split+3;
                for(int s:SIDES){
                    v.strut(s*6,20,t.axis()+4,s*6,20,z-5,RED_TERRACOTTA);
                    v.strut(s*6,20,z-5,junction,13,z-5,RED_TERRACOTTA);
                    v.column(s*6,z-5,0,20,style);
                }
                v.strut(junction,13,z-5,junction,6,z,IRON_BLOCK);
            }
            case LFR -> {
                // Section through the layered lid. Keep the near quadrant open
                // and avoid the pump heads already set by StationBays.
                for(int x=-6;x<=6;x++)for(int d=-6;d<=6;d++){
                    double radius=hypot(x,d);
                    if(radius<2.4||radius>6.35||x>=0&&d<0)continue;
                    v.set(x,12,t.axis()+d,POLISHED_ANDESITE);
                    v.set(x,13,t.axis()+d,radius<5.5?LIGHT_GRAY_CONCRETE:WAXED_CUT_COPPER);
                    if(radius<4.2)v.set(x,14,t.axis()+d,IRON_BLOCK);
                }
                for(int a=tail;a<in;a+=8)v.barrel(a,7,z-1,3,3,min(7,in-a),3,true,COOL);
                for(int a=tail;a<=in;a+=4)for(int d:new int[]{z-4,z+2})v.column(a,d,0,7,COOL);
                v.strut(tail,7,z-4,in,7,z-4,WAXED_OXIDIZED_COPPER);
            }
            case GFR -> {
                vaulted(tail,split,7,4,3,z);
                for(int s:SIDES){
                    int x=split+s*2;
                    v.bow(x,8,z-5,5,6,true,false);
                    v.column(x,z-10,0,8,COOL);
                    v.strut(x,8,z,x,6,z,WAXED_CUT_COPPER);
                }
            }
            case SMR -> {
                vaulted(tail,split,6,2,3,z);
                vaulted(split,in,7,4,3,z);
                for(int a=tail+3;a<in;a+=5)v.bow(a,4,z,2.4,3,true,false);
            }
            default -> throw new IllegalArgumentException(t.name());
        }
    }

    private void vaulted(int start,int end,int h,int rise,int pitch,int d){
        v.barrel(start,h,d-1,3,rise,end-start,pitch,true,style);
        for(int a:new int[]{d-4,d+2}){
            for(int x=start;x<end;x+=pitch)v.column(x,a,0,h,style);
            v.column(end,a,0,h,style);
            v.strut(start,h,a,end,h,a,style.band());
        }
    }

    private void monitor(int start,int end,int d,int h){
        for(int a=d-4;a<=d+2;a++){
            v.strut(start,h,a,end,h+4,a,a==d-4||a==d+2?style.frame():style.glass());
            v.strut(end,h,a,end,h+3,a,a%3==0?style.band():WHITE_STAINED_GLASS);
        }
        for(int a:new int[]{d-4,d+2})v.column(start,a,0,h,style);
    }
    private void gantry(int a,int b,int d,int y){
        for(int x:new int[]{a,b})v.strut(x,y,d-4,x,y,d+2,YELLOW_TERRACOTTA);
        v.strut(a,y,d,b,y,d,POLISHED_BLACKSTONE);
        for(int x:new int[]{a,b})for(int c:new int[]{d-4,d+2})v.column(x,c,0,y,style);
    }
}
