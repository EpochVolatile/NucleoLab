package com.nucleolab.xfel;

import com.nucleolab.facility.SitePlan;
import com.nucleolab.physics.xfel.FreeElectronLaser;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.xfel.Xfel.*;
import static java.lang.Math.*;

/** Walkable cutaway. The SRF strings are representative. Each SCU segment
 * has four metres of magnets, plus separate interconnects. */
public final class PhotonHall extends SitePlan {
    public static final int DESK_X=4, DESK_Z=54, PLATE=120, FIRST_POLE=46;
    private static final Block SHELL=SMOOTH_QUARTZ, METAL=POLISHED_ANDESITE, CYAN=CYAN_CONCRETE,
            SHADOW=POLISHED_DEEPSLATE, BAND=WAXED_CUT_COPPER, GLASS=LIGHT_BLUE_STAINED_GLASS,
            LAMP=SEA_LANTERN, INK=BLUE_TERRACOTTA;
    private static final Map<Direction,PhotonHall> HALLS=new java.util.concurrent.ConcurrentHashMap<>();
    public static PhotonHall of(Direction d){return HALLS.computeIfAbsent(d,PhotonHall::new);}
    public static void draw(Direction d,Map<BlockPos,BlockState> out){of(d).copy(BlockPos.ZERO,out);}
    public BlockPos desk(){return at(DESK_X,1,DESK_Z);}
    public BlockPos stage(){return at(0,2,PLATE);}
    public BlockPos relative(int x,int y,int z){return at(x,y,z).subtract(desk());}
    private PhotonHall(Direction d){
        super(d);
        for(int z=0;z<=108;z++)span(z);
        for(int z:new int[]{14,30,42})coldReturn(-10,z);
        for(int z:new int[]{10,54,94})portal(z);
        dome();
        equipment();
        finish(desk());
    }
    // White flared arches frame the two glazed service aisles. The roof is a
    // stepped barrel vault with a continuous raised clerestory.
    private void span(int z){
        int phase=Math.floorMod(z-5,8);
        boolean rib=phase==0 || z==0, end=z==0;
        for(int x=-7;x<=7;x++){
            int a=abs(x);
            Block floor=switch(a){
                case 0->SHADOW;
                case 1->METAL;
                case 2->z%8==0?LAMP:z<43?CYAN:BAND;
                case 3,4->SMOOTH_STONE;
                case 5->SMOOTH_QUARTZ;
                default->INK;
            };
            put(x,0,z,end&&a<=4?SMOOTH_STONE_SLAB:floor);
            if(a==7){
                for(int y=1;y<=5;y++)put(x,y,z,y==1?SHADOW:y==5?CYAN:rib?SHELL:y==2?METAL:GLASS);
            }
            int top=switch(a){case 7->5;case 6->6;case 5->7;case 4,3->8;default->9;};
            put(x,top,z,rib?SHELL:a==3?CYAN:a<=2?GLASS:phase==1?METAL:SHELL);
            if(a==0)put(x,top+1,z,phase==0?LAMP:DARK_PRISMARINE_SLAB);
            if(rib){
                if(a==7){
                    for(int y=0;y<5;y++)put(x+Integer.signum(x),y,z,y==0?SHADOW:y==4?BAND:SHELL);
                }
                if(a==6)for(int y=1;y<=5;y++)put(x,y,z,y==3?LAMP:y==2?BAND:SHELL);
                if(a<6)put(x,top-1,z,a==4?LAMP:a==2?BAND:SHELL);
                if(a==5)put(x,5,z,SHELL);
                if(a<4)put(x,top+1,z,a==0?BAND:SMOOTH_QUARTZ_SLAB);
            }
            if(end){
                for(int y=1;y<top;y++){
                    if(a<=4 && y<=4 || a<=3 && y<=5 || a<=1 && y==6)continue;
                    put(x,y,0,a==5 || y==6&&a>=2 || y==7&&a<=2?BAND:y>=7?GLASS:SHELL);
                }
            }
        }
        // Open service piping high on the walls leaves two clear walking lanes.
        for(int side:new int[]{-1,1}){
            put(side*5,5,z,phase==0?LAMP:side<0?WAXED_OXIDIZED_CUT_COPPER:WAXED_CUT_COPPER);
            if(z>1 && phase==4)put(side*6,1,z,SMOOTH_STONE_SLAB);
        }
        if(z>0 && z<106 && (z%8==3 || z==104)){
            for(int x=-2;x<=2;x++)put(x,6,z,abs(x)==2?BAND:INK);
            put(0,5,z,LAMP);
            for(int a:new int[]{-2,2})put(a,7,z,IRON_BARS);
        }
    }
    private void coldReturn(int x,int z){
        for(int i=-2;i<=2;i++)for(int k=-2;k<=2;k++){
            int rr=i*i+k*k;
            if(rr>5)continue;
            for(int h=0;h<=10;h++){
                if(h==10 && rr>1 || h==9 && rr>4 || h==1 && rr>2)continue;
                if(h>1 && h<8 && rr<2)continue;
                put(x+i,h,z+k,h==0?SHADOW:h==2||h==8?CYAN:h==7?BAND:
                        h==10?LAMP:i==-2 && k==0?GLASS:SHELL);
            }
        }
        for(int i=x+2;i<=-8;i++)put(i,6,z,BAND);
    }
    private void portal(int z){
        for(int k=-4;k<=4;k++){
            int a=abs(k);
            for(int i=6;i<=11;i++){
                put(i,0,z+k,a==4?CYAN:SMOOTH_STONE);
                for(int h=1;h<=6;h++){
                    if(h<4 && a<=2 || a<=1 && h==4)put(i,h,z+k,AIR);
                    else if(a==3 && h<=3)put(i,h,z+k,i==11&&h==2?LAMP:SHELL);
                    else if(h==(a<=1?5:a<=2?4:3))put(i,h,z+k,i==11?BAND:i%2==0?SHELL:GLASS);
                }
            }
        }
    }
    private static int ring(int x,int z){return (int)round(hypot(x,z));}
    private void dome(){
        for(int x=-16;x<=16;x++)for(int dz=-16;dz<=16;dz++){
            int r=ring(x,dz),z=PLATE+dz;
            if(r>16)continue;
            int a=abs(x),k=abs(dz),edge=min(a,k);
            boolean axis=edge<=1;
            // Twelve continuous meridians meet the brass ring around the skylight.
            boolean rib=edge==0 || abs(max(a,k)-sqrt(3)*edge)<1.38;
            boolean spokeBase=edge>2 && abs(max(a,k)-sqrt(3)*edge)<.92;
            if(r<=15)put(x,0,z,r==14||r==7?CYAN:r==13||r==5?BAND:axis||r<=2?SHADOW:
                    r==10 && rib?LAMP:r<7?METAL:SMOOTH_QUARTZ);
            if(r<=14 && dz<=-10 && a<=8){
                for(int h=1;h<=10;h++)put(x,h,z,AIR);
            }
            if(r==15){
                int gap=dz<0 && k>a?5:3;
                for(int h=1;h<=7;h++){
                    if(edge<=gap && h<=3 || edge<gap && h==4 || edge<=1 && h==5)continue;
                    put(x,h,z,h==1?SHADOW:h==2||h==6?CYAN:h==7?BAND:rib?SHELL:GLASS);
                }
            }
            if(r==16 && spokeBase){
                for(int h=0;h<=7;h++)if(edge>=3)put(x,h,z,h==3?LAMP:h==7?BAND:h==0?SHADOW:SHELL);
            }
            if(r==16 && edge>0 && !spokeBase)put(x,7,z,SMOOTH_QUARTZ_SLAB);
            if(r>=13 && r<=15)put(x,8,z,r==15?SHELL:r==14?CYAN:rib?BAND:GLASS);
            // The observatory has a vented white drum, copper ribs and a glass oculus.
            if(r<15){
                int h=9+(int)floor(8*sqrt(max(0,1-r*r/196.0)));
                int below=9+(int)floor(8*sqrt(max(0,1-(r+1)*(r+1)/196.0)));
                for(int y=below;y<h;y++)put(x,y,z,rib?BAND:r==13?SHELL:GLASS);
                put(x,h,z,r<=2?GLASS:r==3?BAND:rib?BAND:r==6 || r==12?SHELL:GLASS);
                if(r==3)put(x,h+1,z,edge==0?LAMP:SMOOTH_QUARTZ_SLAB);
                if(rib && r>=4)put(x,h+1,z,r==12 && edge==0?LAMP:WAXED_CUT_COPPER_SLAB);
                if(r==10 && spokeBase)for(int y=6;y<h;y++)put(x,y,z,y==6?LAMP:IRON_BARS);
            }
            if(r==12 && spokeBase){
                for(int h=1;h<=11;h++)put(x,h,z,h==3?LAMP:h==2||h==8?BAND:h==1?INK:SHELL);
            }
        }
        // Detached, angled service consoles around the experiment. No rail across a doorway.
        for(int side:new int[]{-1,1})for(int k=-5;k<=5;k++){
            int i=(abs(k)>=4?7:8)*side;
            if(abs(k)<2)continue;
            put(i,1,PLATE+k,k%2==0?CYAN:METAL);
            put(i,2,PLATE+k,k%3==0?LAMP:SMOOTH_QUARTZ_SLAB);
        }
        for(int z=PLATE-2;z<=PLATE+2;z++){
            for(int s:new int[]{-1,1}){
                put(2*s,1,z,SHADOW);
                if(abs(z-PLATE)==2)put(2*s,2,z,POLISHED_ANDESITE_SLAB);
            }
        }
        // Curved backing and split sensor around the direct-beam port.
        for(int x=-3;x<=3;x++)for(int y=1;y<=5;y++){
            int r=ring(x,y-2);
            if(r==3)put(x,y,PLATE+4,abs(x)==3?SHADOW:y==5?CYAN:BAND);
            if(r<=2 && r>0)fit(x,y,PLATE+4,PIXEL.get());
        }
    }
    private void equipment(){
        for(int z=3;z<=PLATE+5;z++){
            var part=PIPE.get();
            Block base=METAL;
            if(z>=5 && z<41 && (z-5)%12<8)part=CAVITY.get();
            if(z>=FIRST_POLE && z<FIRST_POLE+FreeElectronLaser.SEGMENTS*5 && (z-FIRST_POLE)%5<4)part=POLES.get();
            if(z>=FIRST_POLE && z<106)base=(z-FIRST_POLE)%5==4?BAND:SHADOW;
            if(z==43 || z==107 || z==113 || z==117 || z==PLATE+4)part=LENS.get();
            if(z!=PLATE+4)put(0,1,z,base);
            if(z==PLATE)fit(0,2,z,STAGE.get());
            else if(z>PLATE && z<PLATE+4)fit(0,2,z,AIR);
            else if(z==PLATE+5)fit(0,2,z,SHADOW);
            else fit(0,2,z,part);
        }
        for(int z=5;z<41;z+=12)for(int i:new int[]{0,7})fit(0,1,z+i,CYAN);
        for(int i=0;i<FreeElectronLaser.SEGMENTS;i++)fit(0,1,FIRST_POLE+5*i+2,SHADOW);
        for(int side:new int[]{-1,1}){
            fit(side*2,2,PLATE,PUMP.get(),side<0?right:right.getOpposite());
            fit(side,2,PLATE,AIR);
        }
        fit(DESK_X,1,DESK_Z,CONSOLE.get(),forward.getOpposite());
        put(DESK_X+1,1,DESK_Z,SMOOTH_STONE_SLAB);
        put(DESK_X,0,DESK_Z,LAMP);
    }
}
