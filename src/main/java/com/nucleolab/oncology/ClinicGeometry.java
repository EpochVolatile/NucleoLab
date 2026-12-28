package com.nucleolab.oncology;

import java.util.*;

/** Pixel dimensions. Finish indices select enamel, graphite, teal, light, copper, glass, cloth. */
public final class ClinicGeometry {
    private final List<int[]> pieces=new ArrayList<>();
    private void add(int x,int y,int z,int X,int Y,int Z,int finish){
        pieces.add(new int[]{x,y,z,X,Y,Z,finish});
    }
    public static List<int[]> ring(int part){
        var g=new ClinicGeometry();
        if(part==18){
            g.add(3,0,1,13,2,15,1);g.add(5,2,4,11,8,13,2);
            g.add(2,8,0,14,10,16,0);g.add(3,10,0,13,11,16,2);
            g.add(4,11,1,12,13,5,0);
            for(int x:new int[]{2,13})g.add(x,8,1,x+1,9,15,3);
            return g.pieces;
        }
        int dx=(part%3)*16,dy=(part%9/3)*16;
        boolean front=part<9;
        for(int i=0;i<16;i+=2){
            double x=dx+i-23;
            int r=(int)Math.round(Math.sqrt(24*24-x*x));
            int aperture=(int)Math.round(Math.sqrt(Math.max(0,14*14-x*x)));
            for(int side:new int[]{-1,1}){
                int lo=Math.max(0,24-dy+(side>0?aperture:-r)),hi=Math.min(16,24-dy+(side>0?r:-aperture));
                if(hi<=lo)continue;
                g.add(i,lo,front?4:0,i+2,hi,front?16:12,0);
                g.add(i,lo,front?3:12,i+2,hi,front?4:13,2);
                if(front){
                    int a=side==1?lo:hi-1;
                    int b=side==1?hi-1:lo;
                    g.add(i,a,2,i+2,a+1,3,aperture==0?2:3);
                    g.add(i,b,2,i+2,b+1,3,0);
                    if(aperture>0 && hi-lo>5)g.add(i,lo+2,2,i+2,hi-2,3,0);
                }
            }
        }
        if(dy==0){
            g.add(0,0,front?1:0,16,3,front?16:15,1);
            g.add(1,3,front?2:0,15,5,front?16:14,2);
            if(dx==16){
                g.add(2,8,0,14,10,16,0);g.add(3,10,0,13,11,16,2);
                for(int x:new int[]{1,14})g.add(x,7,0,x+1,9,16,1);
            }
        }
        if(part==7 || part==16){
            g.add(1,4,4,15,9,15,1);g.add(3,2,5,13,6,14,4);
            g.add(4,1,6,12,3,13,2);g.add(5,0,7,11,1,12,3);
            if(front){
                g.add(1,6,1,15,12,4,1);
                for(int i=3;i<14;i+=2)g.add(i,7,0,i+1,11,1,3);
            }
        }
        if(part==4 || part==13){
            g.add(5,14,7,11,16,12,1);
            g.add(6,13,8,10,14,11,3);
        }
        if(part==5){
            g.add(8,1,1,15,13,4,1);g.add(9,5,0,14,11,1,5);
            g.add(9,3,0,11,4,1,3);g.add(12,3,0,14,4,1,4);
        }
        return g.pieces;
    }
    public static List<int[]> parts(String id){
        var g=new ClinicGeometry();
        switch(id){
            case "healer_pennant" -> {
                g.add(0,14,14,16,16,16,4);
                g.add(2,2,14,14,14,15,6);
                for(int i=2;i<14;i+=2)g.add(i,0,14,i+1,2,15,4);
            }
            case "radon_monitor" -> {
                g.add(3,1,6,13,14,10,1);g.add(4,2,5,12,13,6,2);
                g.add(5,7,4,11,12,5,5);g.add(5,4,4,7,6,5,3);g.add(9,4,4,11,6,5,4);
                for(int x=4;x<13;x+=2)g.add(x,14,7,x+1,16,9,0);
            }
            case "radon_exhaust" -> {
                g.add(0,0,14,16,16,16,1);
                for(int i=0;i<16;i++){
                    int r=(int)Math.round(Math.sqrt(64-Math.pow(i-7.5,2)));
                    g.add(i,8-r,11,i+1,8+r,14,2);
                    g.add(i,8-r,9,i+1,9-r,11,0);g.add(i,7+r,9,i+1,8+r,11,0);
                }
                for(int d=1;d<6;d++){
                    g.add(8+d,7+d/2,10,9+d,9+d/2,11,3);
                    g.add(7-d,7-d/2,10,8-d,9-d/2,11,3);
                    g.add(7-d/2,8+d,10,9-d/2,9+d,11,3);
                    g.add(7+d/2,7-d,10,9+d/2,8-d,11,3);
                }
                g.add(6,6,9,10,10,11,4);
                for(int i=2;i<16;i+=3)g.add(1,i,9,15,i+1,10,1);
            }
            default -> {
                g.add(1,0,1,15,2,15,1);g.add(2,2,2,14,7,14,2);
                g.add(0,7,0,16,8,16,0);g.add(3,3,1,13,6,2,1);
                for(int x=4;x<=11;x+=3)g.add(x,4,0,x+2,5,1,3);
                if(id.equals("consultation_desk")){
                    g.add(3,8,10,13,9,14,1);g.add(7,9,11,9,13,13,2);
                    g.add(2,10,9,14,16,11,0);g.add(3,11,8,13,15,9,5);
                    g.add(2,8,2,9,9,7,4);g.add(3,9,2,8,10,6,0);
                    g.add(11,8,3,14,12,6,2);g.add(12,12,4,13,14,5,3);
                }else{
                    for(int i=0;i<16;i++){
                        int y=8+(int)Math.floor(Math.sqrt(64-Math.pow(i-7.5,2)));
                        g.add(i,y,1,i+1,y+1,15,0);
                        g.add(i,y-1,1,i+1,y,2,3);
                        g.add(i,8,13,i+1,y,14,1);
                        if(i==0||i==15)g.add(i,8,2,i+1,y,13,2);
                    }
                    for(int i=3;i<=11;i+=4){
                        g.add(i,8,5,i+2,9,9,1);g.add(i,9,6,i+2,12,8,i==7?4:3);
                        g.add(i,12,6,i+2,13,8,0);
                    }
                    g.add(6,13,8,10,15,12,2);g.add(7,11,9,9,13,10,4);
                }
            }
        }
        return g.pieces;
    }
}
