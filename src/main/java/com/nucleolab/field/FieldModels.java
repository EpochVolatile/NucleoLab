package com.nucleolab.field;

import java.util.*;

/** Pixel coordinates, front towards north. Shares the enamel, gunmetal and copper finishes of the clinic. */
public final class FieldModels {
    private final List<int[]> parts=new ArrayList<>();
    private final Set<List<Integer>> emitted=new HashSet<>();
    private void box(int x,int y,int z,int w,int h,int d,int color){
        // Symmetric octants meet on axes and diagonals. Emit each cuboid once.
        if (emitted.add(List.of(x,y,z,w,h,d,color)))
            parts.add(new int[]{x,y,z,x+w,y+h,z+d,color});
    }
    private void tank(int x,int z,int y,int h,int c){
        for(int i=0;i<h;i++){
            int paint=i==1||i==h-2?4:c;
            box(x-3,y+i,z-2,6,1,4,paint);
            box(x-2,y+i,z-3,4,1,1,paint);
            box(x-2,y+i,z+2,4,1,1,paint);
        }
        box(x-2,y+h,z-2,4,1,4,1);box(x-1,y+h+1,z-1,2,1,2,3);
    }
    private void dial(int x,int y,int z){
        box(x,y,z,6,5,2,1);box(x+1,y+2,z-1,4,2,1,5);
        box(x+1,y+1,z-1,1,1,1,4);box(x+3,y+1,z-1,2,1,1,3);
    }
    private void ring(int x,int y,int z,int r,int depth,boolean horizontal,int c){
        for(int i=-r;i<=r;i++){
            int h=(int)Math.round(Math.sqrt(r*r-i*i));
            for(int s:new int[]{-1,1}){
                if(horizontal){
                    box(x+i,y,z+s*h,1,depth,1,c);box(x+s*h,y,z+i,1,depth,1,c);
                }else{
                    box(x+i,y+s*h,z,1,1,depth,c);box(x+s*h,y+i,z,1,1,depth,c);
                }
            }
        }
    }
    private void draw(String key){
        if(key.equals("gamma_prospector")){
            box(4,0,6,4,9,4,1);box(2,6,4,10,9,7,2);dial(4,8,3);
            box(3,15,5,8,1,5,0);box(12,10,6,2,5,3,4);return;
        }
        if(key.equals("neutron_logging_rig")){
            for(int[] v:new int[][]{{-1,-1},{1,-1},{0,1}})for(int i=0;i<6;i++){
                int x=7+v[0]*(6-i),z=7+v[1]*(6-i);
                box(x,i*4,z,2,5,2,i==0?1:i%2==1?4:0);
            }
            box(5,24,5,6,2,6,1);box(6,26,6,4,2,4,3);
            box(7,0,7,2,24,2,1);tank(8,8,2,11,2);
            box(3,15,3,10,2,3,4);dial(5,14,2);return;
        }
        box(0,0,0,16,1,16,1);box(1,1,1,14,1,14,2);
        switch(key){
            case "heps_dipole" -> {
                for(int i:new int[]{2,10}){
                    box(1,i,1,14,3,14,2);
                    for(int t=0;t<3;t++)box(2,i+t,0,12,1,16,t==1?1:4);
                }
                box(1,4,2,3,7,12,0);box(12,4,2,3,7,12,0);
                box(6,6,0,4,3,16,1);box(7,7,0,2,1,16,3);
                box(2,13,1,12,2,14,0);
            }
            case "separation_tower","iodine_plant" -> {
                boolean hot=key.startsWith("iodine");
                tank(5,10,2,24,hot?4:0);tank(12,9,2,17,hot?0:2);
                box(5,20,9,8,2,2,4);
                for(int h=5;h<24;h+=3)box(4,h,6,2,2,1,h%2==0?3:2);
                box(2,2,2,12,5,3,1);dial(7,4,2);
                box(1,2,9,1,22,1,4);box(14,2,5,1,15,1,3);
                if(hot)for(int i=0;i<4;i++)box(2,3+i,1,4,1,1,i%2==0?4:0);
            }
            case "injection_well","isl_wellhead","monitoring_well" -> {
                boolean a=key.startsWith("isl");
                tank(8,8,2,10,a?4:2);box(0,8,7,16,2,2,0);
                box(2,3,7,2,7,2,4);box(13,3,7,2,7,2,4);
                box(7,13,7,2,6,2,1);ring(8,18,8,4,1,true,a?4:3);
                box(4,18,8,9,1,1,1);dial(5,6,3);
                if(key.startsWith("monitor"))box(12,1,12,1,22,1,3);
            }
            case "pgna_sorter" -> {
                for(int i=0;i<8;i++)box(3,3,2*i,10,2,2,i%2==0?4:1);
                for(int i:new int[]{1,12})box(i,2,4,3,12,9,0);
                box(1,12,4,14,3,9,2);box(4,10,5,8,2,7,3);dial(9,10,3);
                for(int i=0;i<4;i++)box(3+2*i,15,6,1,1,5,4);
            }
            case "demo_grid" -> {
                tank(8,8,2,13,1);
                for(int h=3;h<12;h++)ring(8,h,8,h==3||h==11?6:7,1,true,h==7?3:h%2==0?2:4);
                for(int i:new int[]{3,7,11})box(i,3,2,2,10,2,0);
                dial(5,3,1);
            }
            case "deep_repository" -> {
                tank(5,9,2,13,4);tank(12,9,2,13,4);box(1,4,3,14,2,2,0);dial(5,3,2);
            }
            case "isotope_monitor" -> {
                box(4,2,4,8,10,8,2);dial(5,6,3);box(7,12,7,2,7,2,0);box(6,18,6,4,3,4,3);
            }
            default -> {
                int trim=key.equals("breeding_chamber")?4:key.equals("heps_diffraction")?1:3;
                box(2,2,6,12,3,8,1);
                for(int r=4;r<=7;r++)ring(8,10,6,r,7,false,r==7?0:r==4?trim:2);
                for(int i=0;i<3;i++)box(7,3+i,0,3,1,12,i==1?0:1);
                box(7,6,3,3,2,3,trim);dial(0,4,3);
                if(key.equals("neutron_chamber"))box(3,3,13,11,13,2,1);
                else box(6,15,4,5,2,4,trim);
            }
        }
    }
    public static List<int[]> parts(String key){var m=new FieldModels();m.draw(key);return m.parts;}
}
