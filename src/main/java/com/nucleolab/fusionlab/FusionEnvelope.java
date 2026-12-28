package com.nucleolab.fusionlab;

import java.util.LinkedHashMap;
import java.util.Map;
import static com.nucleolab.fusionlab.FusionDesign.Part.*;
import com.nucleolab.fusionlab.FusionDesign.Part;
import com.nucleolab.fusionlab.FusionDesign.Point;
import static java.lang.Math.*;

/** The first two dimensions describe the machine, not its service platforms.
 * Keep these drawings separate from the teaching controllers' physics parameters. */
public record FusionEnvelope(int width,int height,int depth,String label) {
    public static FusionEnvelope of(FusionDesign d) {
        return switch(d) {
            case ITER -> new FusionEnvelope(29,29,29,"Ø28.6×29.3 m");
            case EAST -> new FusionEnvelope(8,11,8,"Ø8×11 m");
            case SPARC -> new FusionEnvelope(8,8,8,"~Ø8 m");
            case JTEXT -> new FusionEnvelope(6,6,6,"~Ø6 m");
            case W7X -> new FusionEnvelope(16,5,16,"Ø16×5 m");
            case ST -> new FusionEnvelope(10,10,10,"~Ø10 m");
            case RFP -> new FusionEnvelope(9,5,9,"~Ø9 m");
            case MIRROR -> new FusionEnvelope(7,7,23,"~L23 m");
            case NIF -> new FusionEnvelope(10,10,10,"Ø10 m");
            case Z -> new FusionEnvelope(33,6,33,"Ø32.9 m");
            case CRAFT -> new FusionEnvelope(23,18,19,"~23×18×19 m");
        };
    }
    public int center(){return depth/2+8;}
    public int mid(FusionDesign d){return d==FusionDesign.NIF?11:d==FusionDesign.W7X?4:height/2;}
    public int radius(){return max(6,max(width,depth)/2);}
    public int half(){return radius()+7;}
    public int end(){return center()+radius()+9;}
    public int top(){return max(12,height+4);}

    Map<Point,Part> draw(FusionDesign d) {
        var shop=new Shop();
        switch(d) {
            case Z -> shop.disc();
            case NIF -> shop.sphere();
            case MIRROR -> shop.mirror();
            case CRAFT -> shop.bays();
            case W7X -> shop.helix();
            default -> shop.torus(d);
        }
        shop.put(0,0,-center(),BASE);
        shop.put(0,0,1-center(),KEY);
        return shop.cells;
    }

    private final class Shop {
        final Map<Point,Part> cells=new LinkedHashMap<>();
        void put(int x,int y,int z,Part part){cells.put(new Point(x,y,z+center()),part);}
        int q(double a){return (int)round(a);}
        void ring(double r,int y,int n,Part p) {
            for(int i=0;i<n;i++){
                double a=2*PI*i/n;
                put(q(r*cos(a)),y,q(r*sin(a)),p);
            }
        }
        void head(int x,int z,Part p) {
            put(x,0,z,STRUT);put(x,1,z,p);
        }
        void torus(FusionDesign d){
            boolean iter=d==FusionDesign.ITER;
            int n=switch(d){case ITER,SPARC->18;case EAST->16;case ST->8;default->12;};
            Part coil=switch(d){case JTEXT,RFP,ST->CU;case SPARC->HTS;default->LTS;};
            int mid=height/2;
            double offset=width%2==0?.5:0;
            for(int y=0;y<height;y++){
                double t=2.*y/(height-1)-1;
                double r=(width-1)*.5*(d==FusionDesign.ST?.28+.72*sqrt(max(0,1-t*t)):
                        iter?1-.27*pow(t,6):1-.32*pow(t,4));
                for(int i=0;i<240;i++){
                    double a=i*PI/120;
                    int x=q((r-1)*cos(a)-offset),z=q((r-1)*sin(a)-offset);
                    if(!iter||z>=0||abs(x)>6||abs(y-mid)>11)
                        put(x,y,z,y==mid||iter&&abs(y-mid)==6?GLASS:
                                y==1||y==height-2?W:d==FusionDesign.EAST?WHITE:d==FusionDesign.JTEXT?BRASS:SHELL);
                }
                if(d!=FusionDesign.RFP)put(0,y,0,CS);
                if(iter){
                    if(y>3&&y<25)ring(4,y,70,BLANKET);
                    if(y==3||y==24)ring(8,y,120,W);
                    if(y==0||y==height-1)for(int j=2;j<=13;j++)ring(j,y,120,SHELL);
                }
                for(int i=0;i<n;i++){
                    double a=(i+.5)*PI*2/n;
                    int bottom=y==0||y==height-1?1:q(r);
                    for(int j=bottom;j<=ceil(r);j++){
                        double s=min(j,r);
                        put(q(s*cos(a)-offset),y,q(s*sin(a)-offset),coil);
                    }
                }
            }
            if(iter) {
                for(int i=0;i<18;i++){
                    double a=i*PI/9;
                    int x=q(14*cos(a)),z=q(14*sin(a));
                    for(int y:new int[]{4,14,23})put(x,y,z,y==4?W:SCREEN);
                }
                ring(12,30,200,BRASS);ring(13,30,200,GRID);
                ring(12,29,18,STRUT);
                for(int x=-12;x<=12;x++)for(int z:new int[]{-1,1})put(x,31,z,BRASS);
                for(int y=26;y<=31;y++)put(4,y,0,y==26?LIGHT:DARK);
                head(-5,-14,TBM);head(6,-14,NEUTRON);
            }
            if(d==FusionDesign.JTEXT)for(int z=-2;z<=2;z++)put(-4,0,z,BANK);
            if(d==FusionDesign.RFP)ring(5,2,16,BRASS);
            if(d==FusionDesign.ST)ring(4,0,40,W);
            for(int side:new int[]{-1,1}){
                int x=side*(width/2+1);
                for(int y=0;y<mid;y++)put(x,y,0,STRUT);
                put(x,mid,0,side==1?BEAM:RF);
                put(x,mid+1,0,side==1?BRASS:GRID);
            }
            int a=width/2;
            head(-a,-3,coil==CU?PROBE:HELIUM);
            head(a,-3,OPTICS);
        }
        void helix(){
            for(int i=0;i<400;i++){
                double a=i*PI/200,r=5.5+.48*cos(5*a);
                int x=q(r*cos(a)-.5),z=q(r*sin(a)-.5);
                int h=q(4+.7*sin(5*a));
                for(int j=-1;j<=1;j++)put(x,h+j,z,j==0?GLASS:SHELL);
            }
            // Five periods. Each visible rib represents a group of winding packs.
            for(int i=0;i<20;i++){
                double a=i*PI/10;
                for(int k=0;k<72;k++){
                    double b=k*PI/36,r=5.5+1.9*cos(b)+.24*cos(5*a);
                    double t=a+.15*sin(b+5*a)+.06*sin(2*b);
                    put(q(r*cos(t)-.5),q(4+1.9*sin(b)+.5*sin(5*a)),q(r*sin(t)-.5),TWIST);
                }
            }
            for(int y=0;y<2;y++)ring(5,y,10,STRUT);
            ring(5,2,10,W);
            head(7,-2,EC);head(-7,-2,HELIUM);head(5,-5,OPTICS);
        }
        void mirror(){
            for(int z=-11;z<=11;z++){
                boolean plug=abs(z)==8||abs(z)==9;
                for(int j=0;j<56;j++){
                    double a=j*PI/28,r=plug?3:abs(z)>9?2:1.5;
                    put(q(r*cos(a)),3+q(r*sin(a)),z,plug?LTS:z%3==0?CU:GLASS);
                }
                if(z%3==0)put(0,0,z,STRUT);
            }
            head(3,-5,BEAM);head(-3,5,BEAM);head(-3,-5,HELIUM);head(3,5,PROBE);
        }
        void sphere(){
            for(int x=-5;x<5;x++)for(int y=-5;y<5;y++)for(int z=-5;z<5;z++){
                double r=hypot(hypot(x+.5,z+.5),y+.5);
                if(r>=4.14&&r<=5.16)put(x,11+y,z,y==0?GLASS:HULL);
            }
            for(int y:new int[]{-4,-2,1,3})for(int i=0;i<12;i++){
                double a=i*PI/6, edge=sqrt(24-pow(y+.5,2));
                put(q(edge*cos(a)-.5),11+y,q(edge*sin(a)-.5),PORT);
                if(i%3==0)put(q((edge+1)*cos(a)-.5),11+y,q((edge+1)*sin(a)-.5),PORT);
            }
            put(0,11,0,POD);
            for(int x:new int[]{-4,3})for(int z:new int[]{-4,3}){
                put(x,0,z,BANK);put(x,1,z,BANK);
                for(int y=13;y<22;y++)put(x,y,z,STRUT);
                put(x,12,z,BRASS);
            }
            for(int x:new int[]{-6,5})head(x,-4,LASER);
            head(2,-6,TARGET);head(-2,-6,SPECTRUM);
        }
        void disc(){
            for(int x=-16;x<=16;x++)for(int z=-16;z<=16;z++){
                double r=hypot(x,z);
                if(r>16.45)continue;
                put(x,0,z,r<4?DARK:GRID);
                if(r>13.3){
                    boolean bank=cos(36*atan2(z,x))>.05;
                    put(x,1,z,bank?BANK:SHELL);
                    put(x,2,z,bank?BANK:GRID);
                }else if(r>2)put(x,1,z,r<6?WHITE:SCREEN);
            }
            for(int i=0;i<36;i++)for(double r=2;r<=15;r+=.35){
                double a=i*PI/18;
                put(q(r*cos(a)),r<5?3:2,q(r*sin(a)),LINE);
            }
            ring(3,4,60,BRASS);ring(2,4,32,GLASS);
            for(int y=1;y<=5;y++)put(0,y,0,WIRE);
            head(-4,-16,PROBE);head(4,-16,OPTICS);
        }
        void bays(){
            for(int x:new int[]{-7,0,7}){
                for(int z=-4;z<=4;z++)for(int i=-2;i<=2;i++)
                    put(x+i,0,z,x<0?SHELL:x>0?WHITE:GRID);
                for(int y=1;y<7;y++)for(int z=-2;z<=2;z++){
                    if(x<0)put(x+q(2*sin(y)),y,z,y==3?HTS:LTS);
                    if(x==0)put(x+z,y,1,y==6?BRASS:W);
                    if(x>0)put(x,y,z,BLANKET);
                }
                put(x,1,-4,x<0?MAG:x>0?RIG:DIV);
                put(x,2,-4,x<0?COLD:x>0?REMOTE:EB);
                head(x,-5,x<0?HELIUM:x>0?PROBE:OPTICS);
            }
        }
    }
}