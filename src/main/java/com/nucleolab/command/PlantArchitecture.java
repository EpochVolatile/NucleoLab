package com.nucleolab.command;

import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.Vault;
import com.nucleolab.machine.Vault.Finish;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static com.nucleolab.machine.Vault.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Classroom structures only. The older vessel, turbine and air volumes remain
 * authoritative. Service exhibits contain no controllers, fuel or output slots. */
final class PlantArchitecture {
    private static final Finish BRICK=new Finish(BRICKS,DEEPSLATE_BRICKS,ORANGE_STAINED_GLASS);
    private static final Finish POOL=new Finish(POLISHED_ANDESITE,WAXED_OXIDIZED_COPPER,CYAN_STAINED_GLASS);
    private static final Finish HOT=new Finish(LIGHT_GRAY_CONCRETE,RED_TERRACOTTA,ORANGE_STAINED_GLASS);
    private static final int[] SIDES={-1,1};
    private final Vault v;
    private final Exhibit type;
    private final int axis,centre,length;
    private PlantArchitecture(Exhibit kind,Direction f,Pen place){
        type=kind;
        axis=switch(kind){
            case BWR,RBMK,SCWR -> 12;
            case SMR -> 8;
            case NAVAL -> 9;
            case PRODUCTION -> -100;
            default -> 17;
        };
        centre=switch(kind){case NAVAL,SMR -> 6;case MAGNOX,PRODUCTION -> 8;default -> 7;};
        length=kind==Exhibit.NAVAL||kind==Exhibit.SMR?11:15;
        v=new Vault(f,(x,y,z,state)->{
            if(y<0||z<1||x< -6)return;
            // Preserve the approach and the ray to the original controller.
            // The salt exhibit has its landing five metres above the entrance.
            int deck=type==Exhibit.MSR?5:0;
            if(z<4&&abs(x)<=1&&y>=deck+1&&y<=deck+2)return;
            // A raised deck here would put the player's eye against the window above the console.
            if(type==Exhibit.NAVAL&&abs(x)<=1&&z<=3&&y==0)return;
            if(type==Exhibit.MSR&&z<=3&&x>=-4&&x<=2&&y>=5&&y<=7)return;
            if(x>=axis&&x<axis+length&&y>=1&&y<=5&&abs(z-centre)<=2)return;
            if(abs(x)<=centre-4&&z>=4&&z<=2*centre-4&&y<=switch(type){
                case NAVAL -> 6;case SMR,MAGNOX -> 12;case MSR -> 15;default -> 10;
            })return;
            place.put(x,y,z,state);
        });
    }

    static void demo(Exhibit kind,Direction f,Pen place){
        var hall=new PlantArchitecture(kind,f,place);
        switch(kind){
            case PWR -> hall.pressurised();
            case BWR -> hall.boiling();
            case SCWR -> hall.onceThrough();
            case PHWR -> hall.horizontal();
            case SFR -> hall.sodium();
            case LFR -> hall.lead();
            case GFR -> hall.gasFast();
            case VHTR -> hall.twin();
            case MSR -> hall.salt();
            case RBMK -> hall.channels();
            case NAVAL -> hall.ship();
            case SMR -> hall.module();
            case MAGNOX -> hall.externalBoilers();
            case PRODUCTION -> hall.museum();
        }
    }

    private void mesh(String id,int x,int y,int z){
        FieldMeshes.draw(id,v.forward(),(p,s)->v.pen().put(x+p.getX(),y+p.getY(),z+p.getZ(),s));
    }
    private void strip(int x,int y,int z,int endX,int endY,int endZ,Block b){
        v.strut(x,y,z,endX,endY,endZ,b);
    }
    private void platform(int x,int z,int w,int d,Block trim){
        for(int i=-w;i<=w;i++)for(int j=-d;j<=d;j++){
            int t=abs(i)+abs(j);
            if(t>w+d-1)continue;
            boolean rim=abs(i)==w||abs(j)==d||t==w+d-1;
            v.set(x+i,0,z+j,rim?(i==0||j==0?SEA_LANTERN:trim):SMOOTH_STONE);
        }
    }
    private void hoop(int offset,int spring,int rise,int half,Finish finish){
        int x=axis+offset;
        v.bow(x,spring,centre,half,rise,true,false);
        for(int side:SIDES)v.column(x,centre+side*half,0,spring,finish);
    }
    private void spine(int x1,int x2,int h,int z,Finish finish){
        for(int x:new int[]{x1,x2})v.column(x,z,0,h,finish);
        strip(x1,h,z,x2,h,z,finish.band());
    }

    static void pavilion(Vault v,int side,int z){
        if(side<0&&z==10){
            // Twin hot gas stacks with a high crossover to the process bay.
            for(int u:new int[]{-2,2}){
                for(int y=7;y<=10;y++)v.ring(u,y,0,1.43,1.43);
                v.lantern(u,10,0,2,2,2,1,6,0,HOT);
                v.strut(u,8,1,u,8,5,RED_TERRACOTTA);
                v.column(u,5,0,8,HOT);
            }
            v.strut(-2,9,4,2,9,4,IRON_BLOCK);
        }else if(side<0&&z==24){
            // The front deck and stair belong to the operating salt exhibit.
            for(int y:new int[]{4,8,11})v.ring(0,y,0,3.1,3.1);
            for(int u:new int[]{-3,3}){
                v.column(u,2,0,11,MAGNET);
                v.strut(u,10,2,u,6,5,WAXED_CUT_COPPER);
            }
            FieldMeshes.draw("airbank",v.forward(),(p,s)->v.pen().put(p.getX(),4+p.getY(),5+p.getZ(),s));
            v.strut(-3,4,5,3,4,5,POLISHED_DEEPSLATE);
        }else if(side<0){
            // Low pool with alternating pump caps and the secondary heat bay.
            for(int y:new int[]{4,6,7})v.ring(0,y,0,3.7,3.2);
            for(int u:new int[]{-2,2})for(int d:new int[]{-1,1}){
                v.set(u,7,d,YELLOW_TERRACOTTA);
                v.set(u,8,d,POLISHED_BASALT);
            }
            v.barrel(0,4,3,3,2,4,2,false,AMBER);
            for(int u:new int[]{-3,3})for(int d:new int[]{3,7})v.column(u,d,0,4,AMBER);
        }else if(z==10){
            for(int y=6;y<=8;y++)v.ring(0,y,0,3.54,3.26);
            for(int u:new int[]{-3,3})for(int d:new int[]{-1,1,3})v.column(u,d,0,8,POOL);
            for(int u:new int[]{-2,2}){
                FieldMeshes.draw("pooldrive",v.forward(),(p,s)->v.pen().put(u+p.getX(),8+p.getY(),p.getZ(),s));
                v.strut(u,7,-1,u,7,2,WAXED_OXIDIZED_COPPER);
            }
        }else if(z==24){
            for(int u:new int[]{-2,2}){
                v.bow(u,6,3,3,5,true,false);
                v.bow(u,6,3,3.49,5.49,true,false);
                v.column(u,6,0,6,MAGNET);
            }
            for(int d:new int[]{4,6})v.strut(-2,5,d,2,5,d,CYAN_TERRACOTTA);
            v.ring(0,7,0,2.85,2.85);
        }else{
            for(int u:new int[]{-2,0,2}){
                v.strut(u,7,0,u,11,0,ORANGE_TERRACOTTA);
                v.strut(u,11,0,u,11,4,WAXED_CUT_COPPER);
                v.strut(u,11,4,u,4,4,POLISHED_BASALT);
                for(int y:new int[]{5,8,10})v.ring(u,y,4,.88,.88);
            }
            v.strut(-3,4,4,3,4,4,ORANGE_TERRACOTTA);
            for(int u:new int[]{-3,3})v.column(u,4,0,4,AMBER);
        }
    }

    private void pressurised(){
        for(int y:new int[]{3,9,10})v.ring(0,y,7,4.08,4.08);
        for(int d:new int[]{5,9})v.column(-4,d,0,10,STEEL);
        v.bow(0,3,3,2.45,3.3,false,false);
        for(int x:new int[]{-2,2})v.column(x,3,0,3,STEEL);
        platform(11,15,5,4,BLUE_TERRACOTTA);
        platform(2,12,4,1,POLISHED_ANDESITE);
        // Separate the two blue secondary headers from the white pressure dome.
        for(int z:new int[]{5,9}){
            strip(2,7,z,6,10,z,WHITE_CONCRETE);
            strip(6,10,z,11,10,z,BLUE_TERRACOTTA);
            strip(11,10,z,11,7,z,BLUE_TERRACOTTA);
        }
        for(int i:new int[]{1,4,8,12})hoop(i,3,i<5?3:4,3,STEEL);
        strip(18,6,7,21,6,7,BLUE_TERRACOTTA);
        strip(21,6,7,25,7,7,BLUE_TERRACOTTA);
        strip(25,7,7,29,7,7,BLUE_TERRACOTTA);
        v.bow(11,9,7,3,5,true,false);
        v.bow(11,8,15,3,3,true,false);
        for(int z:new int[]{12,18})v.column(11,z,0,8,STEEL);
    }

    private void boiling(){
        for(int x:new int[]{-2,2}){
            v.column(x,3,0,17,CLINIC);
            strip(x,17,3,x,17,5,CYAN_CONCRETE);
        }
        // Separate high steam lines, with the cold end under a broad, shallow roof.
        platform(6,15,5,4,CYAN_CONCRETE);
        platform(0,12,4,1,WHITE_CONCRETE);
        v.lantern(0,19,7,4,4,3,1,8,0,CLINIC);
        for(int y:new int[]{13,17})v.ring(0,y,7,4.49,4.49);
        for(int z:new int[]{5,9})strip(7,8,z,14,8,z,CYAN_CONCRETE);
        hoop(1,4,3,3,CLINIC);
        v.barrel(16,5,7,4,3,10,3,true,CLINIC);
        for(int z:new int[]{3,11})spine(16,26,5,z,CLINIC);
        for(int z:new int[]{13,17}){
            strip(8,3,z,13,3,z,LIGHT_BLUE_CONCRETE);
            strip(13,3,z,13,3,10,LIGHT_BLUE_CONCRETE);
            v.bow(10,3,z,1,1,true,true);
        }
        platform(13,14,3,4,LIGHT_BLUE_CONCRETE);
    }

    private void onceThrough(){
        for(int z:new int[]{4,7,10}){
            int top=10+(z-4);
            strip(-4,0,z,-4,top,z,z==7?WAXED_CUT_COPPER:POLISHED_BASALT);
            strip(-4,top,z,0,16,z,ORANGE_TERRACOTTA);
        }
        for(int y:new int[]{4,10})strip(-4,y,4,-4,y,10,WAXED_CUT_COPPER);
        platform(6,15,4,4,ORANGE_TERRACOTTA);
        platform(13,15,4,4,YELLOW_TERRACOTTA);
        mesh("rotor1",13,1,15);
        strip(8,3,15,11,3,15,POLISHED_BLACKSTONE);
        for(int x:new int[]{6,7,8}){
            int z=4+3*(x-6);
            for(int y:new int[]{6,10,14})v.ring(x,y,z,1.04,1.04);
            strip(x,16,z,x+3,12,z,ORANGE_CONCRETE);
            strip(x+3,12,z,13,8,7,WAXED_CUT_COPPER);
        }
        for(int start:new int[]{12,20}){
            v.barrel(start,4,7,3,4,6,3,true,AMBER);
            for(int z:new int[]{4,10})spine(start,start+6,4,z,AMBER);
            strip(start,8,7,start+6,8,7,ORANGE_TERRACOTTA);
        }
        strip(4,12,10,4,7,15,ORANGE_TERRACOTTA);
        strip(4,7,15,6,5,15,ORANGE_TERRACOTTA);
    }

    private void horizontal(){
        platform(11,15,5,4,CYAN_TERRACOTTA);
        platform(0,12,6,2,POLISHED_BASALT);
        // Horizontal channel axis, end frame and twin loading rails.
        for(int x:new int[]{-5,5}){
            v.bow(x,7,7,4.42,4.42,true,true);
            for(int z:new int[]{4,10})v.column(x,z,0,5,CLINIC);
        }
        for(int z:new int[]{5,9})strip(-6,2,z,6,2,z,POLISHED_BASALT);
        for(int x:new int[]{8,14})strip(x,0,12,x,0,18,CYAN_CONCRETE);
        for(int i:new int[]{2,6,10,14})hoop(i,3,3,3,CLINIC);
        for(int z:new int[]{4,10})spine(19,31,4,z,CLINIC);
        v.bow(11,3,16,3.12,3.12,false,true);
    }

    private void sodium(){
        for(int y:new int[]{3,8,9})v.ring(0,y,7,4.55,4.55);
        for(int x:new int[]{-3,3})v.column(x,3,0,11,AMBER);
        for(int z:new int[]{4,6,8,10}){
            v.column(-4,z,0,10,AMBER);
            strip(-4,10,z,-2,11,z,POLISHED_DEEPSLATE);
        }
        platform(0,12,5,2,POLISHED_DEEPSLATE);
        platform(10,15,6,4,YELLOW_TERRACOTTA);
        mesh("bundle2",10,1,15);
        for(int i=0;i<4;i++){
            double t=i*PI/2;
            int x=(int)round(4*cos(t)),z=7+(int)round(4*sin(t));
            mesh("pooldrive",x,12,z);
            strip(x,11,z,0,11,7,POLISHED_DEEPSLATE);
        }
        for(int i=0;i<8;i++){
            double t=(i+.5)*PI/4;
            int x=(int)round(4.75*cos(t)),z=7+(int)round(4.75*sin(t));
            v.ring(x,12,z,1,1);
            v.set(x,12,z,YELLOW_TERRACOTTA);
            strip(x,11,z,0,11,7,POLISHED_ANDESITE);
        }
        v.ring(0,11,7,4.94,4.94);
        for(int z:new int[]{5,9})strip(4,11,z,11,9,z,YELLOW_TERRACOTTA);
        v.barrel(6,6,15,3,2,9,3,true,AMBER);
        for(int z:new int[]{12,18})spine(6,15,6,z,AMBER);
        for(int x=18;x<=31;x+=4)hoop(x-axis,3,3,3,AMBER);
        strip(18,6,7,30,6,7,YELLOW_TERRACOTTA);
    }

    private void lead(){
        // Massive stepped lid and cooling fins above a deep, wide drum.
        platform(11,15,4,4,WAXED_OXIDIZED_COPPER);
        platform(0,13,5,2,GRAY_CONCRETE);
        for(int y:new int[]{3,6,8})v.ring(0,y,7,4.31,4.31);
        for(int i=0;i<12;i++){
            double t=i*PI/6;
            int x=(int)round(5*cos(t)),z=7+(int)round(5*sin(t));
            if(z<4&&abs(x)<2)continue;
            v.column(x,z,1,10,POOL);
            strip(x,10,z,0,10,7,WAXED_OXIDIZED_COPPER);
        }
        for(int x:new int[]{-3,3})for(int z:new int[]{5,9})mesh("pooldrive",x,17,z);
        for(int i=0;i<3;i++){
            int x=18+5*i;
            v.barrel(x,4,7,3,2,4,2,true,POOL);
            for(int z:new int[]{4,10})spine(x,x+4,4,z,POOL);
        }
        v.lantern(11,6,15,3,3,2,1,6,.2,POOL);
        for(int x:new int[]{8,14})v.column(x,15,0,6,POOL);
    }

    private void gasFast(){
        for(int z:new int[]{4,10})v.bow(0,6,z,4,7,false,false);
        for(int x:new int[]{-4,4})for(int z:new int[]{4,10})v.column(x,z,0,6,MAGNET);
        for(int y:new int[]{4,9})v.ring(0,y,7,4.3,4.3);
        platform(11,15,5,4,WAXED_CUT_COPPER);
        platform(0,12,4,1,CYAN_TERRACOTTA);
        for(int z:new int[]{5,9}){
            v.bow(7,12,z,3.59,4.67,false,false);
            strip(10,12,z,11,11,7,WAXED_CUT_COPPER);
        }
        // The recuperator and the turbine hood share a pair of arched headers.
        for(int x:new int[]{10,12}){
            v.bow(x,9,11,4,4,true,false);
            strip(x,9,15,x,3,15,WAXED_CUT_COPPER);
        }
        v.barrel(18,3,7,3,3,5,2,true,MAGNET);
        v.barrel(24,4,7,4,5,7,3,true,MAGNET);
        for(int z:new int[]{4,10})spine(18,23,3,z,MAGNET);
        for(int z:new int[]{3,11})spine(24,31,4,z,MAGNET);
        strip(11,11,7,18,6,7,CYAN_TERRACOTTA);
        strip(23,6,7,24,9,7,WAXED_CUT_COPPER);
    }

    private void twin(){
        platform(0,17,5,5,RED_TERRACOTTA);
        platform(11,16,5,5,WAXED_CUT_COPPER);
        for(int z:new int[]{7,17}){
            for(int y=1;y<=21;y+=4)v.ring(0,y,z,3.84,3.84);
            v.lantern(0,21,z,4,4,3,1,8,.25,HOT);
        }
        // A second non-generating module with the front sector cut away.
        for(int y=1;y<=21;y++){
            for(int x=-3;x<=3;x++)for(int d=-3;d<=3;d++){
                int q=x*x+d*d;
                if(q<7||q>11||d<0&&abs(x)<2)continue;
                v.set(x,y,17+d,y%5==0?RED_TERRACOTTA:LIGHT_GRAY_CONCRETE);
            }
            if(y<=16)mesh("pebbles",0,y,17);
            else if(y<=20)v.set(0,y,17,POLISHED_BASALT);
        }
        for(int x:new int[]{-2,2})strip(x,18,7,x,18,17,RED_TERRACOTTA);
        for(int z:new int[]{7,17}){
            strip(2,18,z,7,18,z,RED_TERRACOTTA);
            strip(7,18,z,11,11,z,IRON_BLOCK);
        }
        mesh("bundle1",11,1,16);
        v.barrel(10,10,12,3,4,7,3,false,HOT);
        for(int x:new int[]{7,13})for(int z:new int[]{12,19})v.column(x,z,0,10,HOT);
        v.barrel(18,5,7,3,5,13,4,true,HOT);
        for(int z:new int[]{4,10})spine(18,31,5,z,HOT);
    }

    private void salt(){
        for(int z:new int[]{5,9})v.column(-4,z,7,15,MAGNET);
        strip(-4,7,5,-4,7,9,WAXED_CUT_COPPER);
        strip(-4,14,5,-4,14,9,WAXED_CUT_COPPER);
        // The service court explains the experimental air radiator. The pre-existing
        // classroom generator remains a separate game power-conversion example.
        platform(0,14,5,3,WAXED_CUT_COPPER);
        platform(10,15,5,4,DARK_PRISMARINE);
        mesh("airbank",10,1,15);
        for(int y:new int[]{6,10,14,16})v.ring(0,y,7,4.06,4.06);
        for(int z:new int[]{5,9}){
            strip(3,11,z,7,11,z,WAXED_CUT_COPPER);
            strip(7,11,z,7,5,14,WAXED_CUT_COPPER);
            strip(7,5,14,10,4,15,WAXED_CUT_COPPER);
        }
        for(int x:new int[]{-3,3})v.column(x,11,1,14,MAGNET);
        v.lantern(0,16,7,4,4,2,1,6,0,MAGNET);
        for(int x=17;x<=29;x+=4){
            hoop(x-axis,3,3,3,MAGNET);
            strip(x,6,7,x+3,6,7,DARK_PRISMARINE);
        }
    }

    private void channels(){
        for(int y:new int[]{3,8,12})strip(-5,y,4,-5,y,10,BRICKS);
        for(int z:new int[]{6,8,10})v.column(-5,z,0,15,BRICK);
        for(int y:new int[]{4,9})strip(-4,y,3,4,y,3,YELLOW_TERRACOTTA);
        platform(6,15,5,4,YELLOW_CONCRETE);
        platform(-2,12,4,1,BRICKS);
        for(int z:new int[]{4,10}){
            spine(-5,5,16,z,BRICK);
            for(int i=-4;i<=4;i+=2){
                strip(i,16,z,i+1,18,z,YELLOW_CONCRETE);
                strip(i+1,18,z,i+2,16,z,YELLOW_CONCRETE);
            }
        }
        strip(-5,18,4,5,18,4,YELLOW_CONCRETE);
        strip(-1,17,4,-1,17,10,POLISHED_BLACKSTONE);
        strip(-1,17,7,-1,13,7,IRON_BARS);
        for(int i=0;i<3;i++){
            int x=12+i*5;
            for(int z=4;z<=10;z++){
                strip(x,5,z,x+4,8,z,z==4||z==10?BRICKS:GRAY_STAINED_GLASS);
                v.set(x+4,7,z,YELLOW_TERRACOTTA);
                v.set(x+4,6,z,GLASS);
            }
        }
    }

    private void ship(){
        platform(6,6,11,4,BLUE_TERRACOTTA);
        platform(15,11,6,3,DARK_PRISMARINE);
        for(int x:new int[]{-3,3,8,13,18}){
            v.bow(x,3,6,4,5,true,false);
            for(int z:new int[]{2,10})v.column(x,z,0,3,STEEL);
        }
        for(int z:new int[]{2,10})strip(-3,3,z,18,3,z,BLUE_TERRACOTTA);
        strip(-3,8,6,18,8,6,POLISHED_ANDESITE);
        mesh("drive",15,1,12);
        strip(12,2,12,8,2,12,WAXED_CUT_COPPER);
        strip(8,0,12,8,2,12,POLISHED_ANDESITE);
        for(int x=5;x<=20;x++)
            v.set(x,0,9,x%4==0?SEA_LANTERN:OAK_PLANKS);
    }

    private void module(){
        platform(0,14,4,4,CYAN_TERRACOTTA);
        platform(0,9,4,2,LIGHT_BLUE_CONCRETE);
        for(int y=1;y<=20;y++){
            mesh(y<17?"helix":"modularskin",0,y,14);
        }
        v.lantern(0,21,14,2,2,2,1,6,0,CLINIC);
        for(int y:new int[]{4,9,13})v.ring(0,y,6,3,3);
        for(int x:new int[]{-3,3})strip(x,11,6,x,11,14,CYAN_TERRACOTTA);
        for(int z:new int[]{3,9})spine(8,18,3,z,CLINIC);
        v.barrel(8,3,6,3,3,10,5,true,CLINIC);
    }

    private void externalBoilers(){
        platform(5,16,11,5,BRICKS);
        for(int x:new int[]{-3,2,8,13}){
            mesh("kettle",x,1,17);
            strip(x,12,17,x,14,17,POLISHED_BLACKSTONE);
            strip(x,14,17,x,14,9,POLISHED_BLACKSTONE);
            strip(x,14,9,1,14,9,POLISHED_BLACKSTONE);
            v.column(x-2,18,0,14,BRICK);
        }
        spine(-5,15,14,18,BRICK);
        v.lantern(0,14,8,5,5,5,2,10,0,BRICK);
        for(int x:new int[]{-5,5})for(int z:new int[]{4,12})v.column(x,z,0,14,BRICK);
        for(int i:new int[]{1,5,9,13})hoop(i,4,5,3,BRICK);
        for(int z:new int[]{5,11})spine(18,30,5,z,BRICK);
        strip(18,9,8,30,9,8,DEEPSLATE_BRICKS);
    }

    private void museum(){
        for(int x:new int[]{-5,5})v.column(x,3,0,12,BRICK);
        for(int y:new int[]{3,10,11})strip(-5,y,3,5,y,3,y==10?YELLOW_TERRACOTTA:BRICKS);
        for(int y=4;y<=9;y++)for(int x=-4;x<=4;x++)
            if(abs(x)>2)v.set(x,y,3,y%3==0?BRICKS:LIGHT_GRAY_STAINED_GLASS);
        platform(0,16,6,3,BRICKS);
        mesh("hoistwheel",0,1,16);
        for(int x:new int[]{-5,5}){
            for(int z:new int[]{4,8,12})v.column(x,z,0,13,BRICK);
            for(int y=3;y<=12;y++)for(int z=5;z<12;z++)
                v.set(x,y,z,y==6||y==7||y==10?GLASS:BRICKS);
        }
        for(int x=-4;x<=4;x++){
            int y=13+(4-abs(x))/2;
            strip(x,y,4,x,y,12,DEEPSLATE_TILES);
            v.set(x,12,4,x%2==0?BRICKS:GLASS);
        }
        for(int x:new int[]{-5,5})v.column(x,16,0,8,BRICK);
        strip(-5,8,16,5,8,16,YELLOW_TERRACOTTA);
        strip(0,8,16,0,5,16,IRON_BARS);
        for(int i=0;i<3;i++)for(int z=14;z<=18;z++)
            for(int y=1;y<=i+1;y++)v.set(6+i,y,z,y==i+1?OAK_SLAB:BRICKS);
    }
}
