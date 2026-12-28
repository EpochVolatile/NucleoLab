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
    // Faceted vertical shells, sized in pixels. Each band owns a separate layer.
    private void collar(int x,int z,int y,int r,int h,int c){
        box(x-r,y,z-r+1,2*r,h,2*r-2,c);
        for(int k:new int[]{z-r,z+r-1})box(x-r+1,y,k,2*r-2,h,1,c);
    }

    private void nanoProbe(){
        // Granite optical bench, vibration feet, split bridge and a sample stage.
        for(int x:new int[]{2,11})for(int z:new int[]{3,11})box(x,2,z,3,6,3,0);
        box(1,8,2,14,2,13,1);
        for(int z:new int[]{6,10})box(1,10,z,14,1,1,0);
        for(int x:new int[]{2,11}){
            box(x,11,6,3,8,5,2);
            box(x,13,5,3,3,1,4);
        }
        box(2,19,6,12,2,5,0);box(5,18,7,6,1,3,1);
        box(7,16,7,2,2,3,4);
        box(5,11,6,6,1,5,0);box(6,12,7,4,1,3,4);
        box(7,13,8,2,1,1,3);
        box(1,10,3,5,2,2,2);box(6,10,3,3,1,2,4);
        dial(9,10,2);
    }

    private void diffractometer(){
        // Rotary stage, open arc and an off-axis area detector.
        collar(8,9,2,5,5,2);collar(8,9,7,6,1,4);collar(8,9,8,5,2,0);
        box(1,9,8,2,1,3,4);box(13,9,8,2,1,3,4);
        box(6,10,7,4,2,4,1);box(7,12,8,2,2,2,4);
        for(int i=0;i<4;i++){
            int inset=Math.max(0,i-1);
            for(int x:new int[]{1+inset,13-inset})box(x,10+2*i,8,2,2,3,i==2?4:1);
        }
        box(3,18,8,10,2,3,2);box(5,20,8,6,1,3,4);
        box(0,12,6,4,2,2,0);box(4,12,6,2,2,2,3);
        box(12,8,4,2,6,1,2);box(10,13,3,6,5,1,1);
        box(11,14,2,4,3,1,3);
        box(2,2,2,3,8,1,1);dial(0,10,2);
    }

    private void seedCell(){
        // Irradiator with a shielded cylindrical body and a front seed drawer.
        collar(8,9,2,6,2,1);collar(8,9,4,5,8,0);
        collar(8,9,12,6,2,4);collar(8,9,14,6,4,2);
        collar(8,9,18,5,1,1);collar(8,9,19,4,2,0);
        box(5,21,8,1,1,2,4);box(10,21,8,1,1,2,4);
        box(5,22,8,6,1,2,4);
        box(4,5,3,8,6,1,1);box(5,6,1,6,2,2,4);
        for(int x:new int[]{6,8})box(x,8,1,1,1,1,3);
        box(13,4,2,1,6,2,1);dial(10,10,1);
    }

    private void extractionHead(){
        // Horizontal delivery elbow, motor ribs, and an offset flow meter.
        collar(6,9,2,4,2,1);collar(6,9,4,3,4,2);collar(6,9,8,4,1,4);
        collar(6,9,9,3,7,2);collar(6,9,16,4,1,1);collar(6,9,17,3,2,0);
        for(int x:new int[]{4,6,7})box(x,10,5,1,5,1,0);
        box(9,5,8,6,2,2,4);box(13,7,8,2,6,2,4);
        box(12,13,7,4,1,4,0);box(13,14,4,2,2,6,2);
        box(10,2,3,2,8,2,1);dial(9,10,2);
    }

    private void injectionTree(){
        // Flanged vertical tree, two side valves and an open hand wheel.
        collar(8,9,2,4,2,2);collar(8,9,4,2,8,0);
        collar(8,9,12,3,2,4);box(7,14,8,2,4,2,1);
        for(int x:new int[]{0,10}){
            box(x,7,8,6,2,2,2);box(x+2,6,7,2,1,4,4);
            box(x+2,9,7,2,1,4,4);box(x+2,10,8,2,2,2,1);
            box(x+1,12,7,4,1,4,3);
        }
        box(7,7,3,2,2,4,1);box(7,9,5,2,1,2,1);box(6,10,4,4,3,2,0);
        box(7,10,3,2,2,1,5);
        for(int z:new int[]{4,14})box(6,18,z,5,1,1,4);
        for(int x:new int[]{3,13})box(x,18,7,1,1,5,4);
        for(int x:new int[]{4,11})for(int z:new int[]{5,11})box(x,18,z,2,1,3,4);
        box(4,18,9,9,1,1,4);box(8,18,5,1,1,4,4);box(8,18,10,1,1,4,4);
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
            case "injection_well" -> injectionTree();
            case "isl_wellhead" -> extractionHead();
            case "heps_nano" -> nanoProbe();
            case "heps_diffraction" -> diffractometer();
            case "breeding_chamber" -> seedCell();
            case "monitoring_well" -> {
                tank(8,8,2,10,2);box(0,8,7,16,2,2,0);
                box(2,3,7,2,7,2,4);box(13,3,7,2,7,2,4);
                box(7,13,7,2,6,2,1);ring(8,18,8,4,1,true,3);
                box(4,18,8,9,1,1,1);dial(5,6,3);
                box(12,1,12,1,22,1,3);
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
                int trim=3;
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
