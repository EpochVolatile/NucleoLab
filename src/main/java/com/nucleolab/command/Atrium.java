package com.nucleolab.command;

import com.nucleolab.machine.Vault;
import com.nucleolab.machine.Vault.Finish;
import net.minecraft.core.Direction;
import static com.nucleolab.machine.Vault.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The centre line and the two lateral passages are kept open for the relay
 * desks. Unlike an instrument drawing this layer is never scanned for faults. */
record Atrium(Form form, Finish finish, int bays, int rise) {
    enum Form { LENS, FAN, ROTUNDA, NAVE, ORBIT, CLOVER, SADDLE, TRANSEPT, TERRACE }

    static Atrium forSite(String id) {
        return switch(id) {
            case "quantum_nuclear_lab" -> new Atrium(Form.CLOVER,IRIS,6,5);
            case "precision_frontier_wing" -> new Atrium(Form.LENS,STEEL,8,4);
            case "quantum_bio_wing" -> new Atrium(Form.FAN,new Finish(QUARTZ_PILLAR,DARK_PRISMARINE,LIME_STAINED_GLASS),5,5);
            case "nuclear_history_museum" -> new Atrium(Form.NAVE,new Finish(SMOOTH_SANDSTONE,BRICKS,ORANGE_STAINED_GLASS),4,5);
            case "nobel_hall" -> new Atrium(Form.ROTUNDA,new Finish(SMOOTH_QUARTZ,GOLD_BLOCK,WHITE_STAINED_GLASS),12,7);
            case "engineering_frontier_hall" -> new Atrium(Form.TRANSEPT,new Finish(POLISHED_DEEPSLATE,ORANGE_CONCRETE,GRAY_STAINED_GLASS),4,4);
            case "advanced_lab" -> new Atrium(Form.TERRACE,CLINIC,8,4);
            case "detector_park" -> new Atrium(Form.SADDLE,new Finish(IRON_BLOCK,BLUE_CONCRETE,CYAN_STAINED_GLASS),4,4);
            case "nuclear_medicine_center" -> new Atrium(Form.NAVE,CLINIC,3,4);
            case "accelerator_isotope_center" -> new Atrium(Form.FAN,AMBER,7,6);
            case "megascience_park" -> new Atrium(Form.ORBIT,AMBER,8,5);
            case "nuclear_city" -> new Atrium(Form.SADDLE,STEEL,6,6);
            case "frontier_spaceport" -> new Atrium(Form.TRANSEPT,new Finish(IRON_BLOCK,RED_TERRACOTTA,WHITE_STAINED_GLASS),3,6);
            case "applied_nuclear_park" -> new Atrium(Form.TERRACE,new Finish(POLISHED_BLACKSTONE,YELLOW_CONCRETE,YELLOW_STAINED_GLASS),6,4);
            case "centennial_pavilion" -> new Atrium(Form.CLOVER,new Finish(END_STONE_BRICKS,RED_NETHER_BRICKS,PINK_STAINED_GLASS),4,4);
            case "cosmos_antimatter_dome" -> new Atrium(Form.ORBIT,new Finish(POLISHED_BLACKSTONE,PURPLE_CONCRETE,MAGENTA_STAINED_GLASS),6,7);
            case "grand_20_sanctuary" -> new Atrium(Form.ROTUNDA,new Finish(DEEPSLATE_TILES,GOLD_BLOCK,BLUE_STAINED_GLASS),8,5);
            case "civilization_pavilion" -> new Atrium(Form.LENS,new Finish(CUT_SANDSTONE,WAXED_OXIDIZED_COPPER,CYAN_STAINED_GLASS),6,6);
            default -> throw new IllegalArgumentException(id);
        };
    }

    void draw(Direction f,Pen writer) {
        var v=new Vault(f,writer);
        var band=finish.band();
        boolean clover=form==Form.CLOVER, tube=form==Form.NAVE;
        int spring=tube?7:5;
        for(int x=-12;x<=12;x++)for(int z=1;z<=18;z++){
            // Pier lines follow the perimeter. Side gates face the adjacent halls.
            double u=x/12.,w=(z-9.5)/9.,a=atan2(w,u);
            double d=switch(form){
                case CLOVER -> hypot(u,w)/(1-.13*sin(3*a));
                case FAN -> hypot(u*(1-w*.16),w);
                case NAVE,TRANSEPT,SADDLE -> hypot(max(0,abs(x)-4)/8.,w);
                default -> hypot(u,w);
            };
            boolean lane=abs(x)<=4||abs(x)<=10&&(z==6||z==5||z==15);
            if(d>1.047&&!lane)continue;
            var floor=d>.922||abs(d-.61)<.043?band:
                    d<.38?finish.frame():abs(IEEEremainder(a,2*PI/bays))*d<.034?POLISHED_ANDESITE:
                    abs(x)%4==0&&z%4==0?SEA_LANTERN:SMOOTH_STONE;
            v.set(x,0,z,floor);
            if(d<.927||abs(x)<=5||z>=6&&z<=12||lane&&abs(x)<=10)continue;
            boolean mullion=abs(x)==11||z%4==0;
            for(int y=1;y<=spring;y++)
                v.set(x,y,z,y==1||y==spring?band:mullion?(y==spring-1?SEA_LANTERN:finish.frame()):finish.glass());
        }
        switch(form){
            case NAVE -> {
                int r=finish==CLINIC?8:10;
                v.barrel(0,spring,2,r,rise,15,bays,false,finish);
                for(int z:new int[]{2,5,14,17})for(int s:new int[]{-1,1})v.column(s*r,z,1,spring,finish);
                for(int z:new int[]{1,18})v.bow(0,spring,z,r-.9,rise-.85,false,false);
            }
            case CLOVER -> {
                for(int i=0;i<3;i++){
                    double a=PI/2+2*i*PI/3;
                    int x=(int)round(6*cos(a)),z=9+(int)round(5*sin(a));
                    v.lantern(x,5,z,6,4,i==0?rise+1:rise,2,bays,a,finish);
                    if(i==0) {v.column(6,14,1,5,finish);v.column(-6,14,1,5,finish);}else v.column(x*2,z,1,5,finish);
                }
                v.bow(0,4,3,10,4,false,false);
            }
            case LENS, ROTUNDA, ORBIT -> {
                boolean orb=form==Form.ORBIT;
                int r=form==Form.ROTUNDA?9:11;
                v.lantern(0,5,10,r,8,rise,orb?4:form==Form.LENS?3:2,bays,0,finish);
                v.ring(0,5,10,r+.65,8.4);
                for(int s:new int[]{-1,1}){
                    for(int t:new int[]{-1,1}){
                        v.column(s*(r-2),10+t*5,1,5,finish);
                        if(form==Form.ROTUNDA)v.column(s*r,10+t*3,1,5,finish);
                    }
                    if(orb)v.bow(0,5,10+s,12,rise+3,false,false);
                }
                if(form==Form.ROTUNDA)v.lantern(0,rise+5,10,3,3,2,1,4,0,finish);
            }
            case FAN, SADDLE -> {
                for(int i=0;i<=14;i++){
                    double phase=(i-7)/7.;
                    double width=form==Form.FAN?8+i*.235:8+3*phase*phase;
                    double h=rise*(form==Form.FAN?.73+i*.025:.6+phase*phase*.67);
                    if(i%2==0)v.bow(0,6,i+3,width,h,false,false);
                    else for(int x=-(int)width;x<=width;x++){
                        int y=6+(int)round(h*sqrt(1-x*x/(width*width)));
                        v.set(x,y,i+3,x==0||abs(x)==(int)width?band:finish.glass());
                    }
                    for(int s:new int[]{-1,1}){
                        int u=s*(int)round(width);
                        v.set(u,6,i+3,band);
                        if(i==0||i==10||i==14)v.column(u,i+3,1,6,finish);
                    }
                }
            }
            case TRANSEPT -> {
                for(int z:new int[]{5,14}){
                    v.barrel(-9,5,z,4,rise,18,bays,true,finish);
                    for(int s:new int[]{-1,1})v.column(9*s,z==5?2:17,1,5,finish);
                }
                v.barrel(0,6,1,4,rise+1,17,4,false,finish);
            }
            case TERRACE -> {
                for(int n=0;n<3;n++) {
                    int r=11-3*n,y=5+n*2;
                    v.lantern(0,y,10,r,r-3+(n>0?1:0),2,max(1,r-6),bays,n*.3,finish);
                    v.ring(0,y,10,r+.45,r-2.7);
                }
                for(int s:new int[]{-1,1})for(int z:new int[]{5,15})v.column(s*10,z,1,5,finish);
            }
        }
    }
}
