package com.nucleolab.fusionlab;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import static java.lang.Math.*;
import static com.nucleolab.fusionlab.FusionDesign.Part.*;

/** Local axes are right, height above the apron and depth from the front console.
 * Body dimensions exclude auxiliary equipment. No world access or registry initialization here. */
public enum FusionDesign {
    ITER("iter_tokamak","ITER","燃烧托卡马克",15,11,15),
    EAST("east_tokamak","EAST","长脉冲托卡马克",13,9,13),
    SPARC("sparc_tokamak","SPARC","紧凑高场",9,7,9),
    JTEXT("jtext_tokamak","J-TEXT","常温铜线圈",11,7,11),
    W7X("stellarator_w7x","W7-X","五周期仿星器",15,9,15),
    ST("spherical_tokamak","MAST-U","球形托卡马克",11,9,11),
    RFP("rfp_ktx","KTX / RFP","反场箍缩",13,5,13),
    MIRROR("magnetic_mirror","GDT","串列磁镜",7,7,15),
    NIF("laser_icf_nif","NIF / ICF","激光靶室",11,11,11),
    Z("z_pinch","Z-Pinch","脉冲功率台",13,7,13),
    CRAFT("craft_platform","CRAFT","工程试验台",13,7,13);

    public final String id,label,zh;
    public final int width,height,depth;
    FusionDesign(String id,String label,String zh,int w,int h,int d) {
        this.id=id;this.label=label;this.zh=zh;width=w;height=h;depth=d;
    }
    public enum Part {
        LTS, HTS, CU, TWIST, CS, W, SHELL, GLASS, BLANKET, BANK, HULL, PORT, POD, WIRE, LINE,
        MAG, COLD, DIV, RIG, STRUT, WHITE, BRASS, DARK, PANEL, BLUE, AQUA, RED, LIGHT, SCREEN, GRID,
        BEAM, LH, EC, RF, HELIUM, COOLER, PROBE, OPTICS, NEUTRON, SPECTRUM, LASER, TARGET, REMOTE, TBM, EB, BASE, KEY
    }
    public record Point(int x,int y,int z) {}
    public Map<Point,Part> draw() {
        var b=new Drawing();
        switch(this) {
            case ITER -> b.iter();
            case EAST -> b.east();
            case SPARC -> b.sparc();
            case JTEXT -> b.jtext();
            case W7X -> b.stellarator();
            case ST -> b.spherical();
            case RFP -> b.pinch();
            case MIRROR -> b.mirror();
            case NIF -> b.laser();
            case Z -> b.deck();
            case CRAFT -> b.craft();
        }
        b.put(0,0,0,BASE);
        b.put(0,0,1,KEY);
        b.map.remove(new Point(0,1,0));
        return Collections.unmodifiableMap(b.map);
    }

    private static final class Drawing {
        private final Map<Point,Part> map=new LinkedHashMap<>();
        private static final int[] BOTH={-1,1};
        private void put(int x,int y,int z,Part k) { map.put(new Point(x,y,z),k); }
        private void post(int x,int z,int lo,int hi,Part k) { for(int y=lo;y<=hi;y++)put(x,y,z,k); }
        private int px(double v) {return (int)round(v);}
        private void orbit(int z,int y,double radius,Part part) {
            for(int j=0;j<180;j++) {
                double t=j*PI/90;
                put(px(radius*cos(t)),y,z+px(radius*sin(t)),part);
            }
        }
        private void leg(int x,int z,int y,Part part) {
            post(x,z,0,y-1,STRUT);put(x,y,z,part);
        }
        private void rim(int z,int y,int r,int n,Part k) {
            for(int j=0;j<n;j++){
                double a=(j+.5)*2*PI/n;
                put(px(r*cos(a)),y,z+px(r*sin(a)),k);
            }
        }

        private void iter() {
            // Armoured lower bowl, stepped service cells at three elevations and an overhead rail.
            for(int y=0;y<=10;y++){
                double r=switch(y){case 0,10->4;case 1,9->5;case 2,8->6;default->7;};
                orbit(7,y,r,y==5?GLASS:y==10?BRASS:SHELL);
                if(y>1&&y<9)orbit(7,y,2,BLANKET);
                if(y==2||y==8)orbit(7,y,4,W);
                for(int j=0;j<18;j++){
                    double a=(j+.5)*PI/9;
                    int x=px(r*cos(a)),z=7+px(r*sin(a));
                    put(x,y,z,LTS);
                    if(y==1||y==9)for(int q=2;q<=4;q++)put(px(q*cos(a)),y,7+px(q*sin(a)),LTS);
                }
                if(y>0&&y<10)for(int x=-1;x<=1;x++)post(x,7,y,y,CS);
            }
            for(int s:BOTH) {
                for(int z:new int[]{4,10}) {
                    post(s*7,z,0,10,STRUT);
                    put(s*7,10,z,BRASS);
                    for(int y:new int[]{2,5,8}){
                        for(int a=6;a<=8;a++)put(a*s,y,z,WHITE);
                        put(8*s,y+1,z,y==5?SCREEN:BLUE);
                    }
                }
                for(int z=2;z<=12;z++) put(s*7,11,z,BRASS);
                for(int x=-7;x<=7;x++)put(x,11,7+s,GRID);
                for(int y=2;y<=8;y+=3) {
                    put(s*3,y,1,WHITE);put(s*3,y,0,SCREEN);put(s*3,y+1,0,BRASS);
                }
            }
            orbit(7,10,6,GRID);orbit(7,11,5,BRASS);
            for(int x=6;x<=11;x++){
                for(int z=5;z<=7;z++)put(x,4,z,z==6?BRASS:BLUE);
                put(x,5,6,WHITE);put(x,3,6,DARK);
            }
            for(int x:new int[]{8,11})post(x,6,0,3,STRUT);
            put(10,4,4,BEAM);
            for(int x=-10;x<=-7;x++){put(x,3,7,AQUA);put(x,2,7,WHITE);}
            leg(-10,7,3,HELIUM);leg(-9,6,2,TBM);leg(-5,1,2,NEUTRON);
        }
        private void east() {
            // Sixteen winding packs. Upper and lower divertor bands flank the viewing belt.
            for(int y=1;y<=7;y++){
                int r=(y==1||y==7)?3:(y==2||y==6)?4:5;
                orbit(6,y,r,y==4?GLASS:WHITE);
                rim(6,y,r,16,LTS);
                if(y==2||y==6){orbit(6,y,3,W);orbit(6,y,5,AQUA);}
            }
            post(0,6,0,8,CS);
            for(int y:new int[]{1,6}){
                orbit(6,y,6,GRID);rim(6,y+1,6,12,SCREEN);
            }
            for(int j=0;j<8;j++){
                double a=j*PI/4;int x=px(5.7*cos(a)),z=6+px(5.7*sin(a));
                post(x,z,0,6,BLUE);put(x,7,z,LIGHT);
            }
            for(int s:BOTH){
                for(int x=4;x<=8;x++){
                    put(s*x,3,5,BRASS);put(s*x,4,5,WHITE);
                    put(s*x,4,6,BLUE);
                }
                post(s*8,5,0,2,STRUT);
                put(s*8,3,4,s<0?LH:EC);
                leg(s*6,2,2,s<0?HELIUM:OPTICS);
                for(int i=0;i<6;i++)put(s*6,i,12-i,GRID);
            }
            rim(6,8,3,8,AQUA);
        }
        private void sparc() {
            for(int y=1;y<=6;y++){
                double r=y==1||y==6?2.6:3.6;
                orbit(4,y,r,y==3?GLASS:DARK);
                rim(4,y,px(r),18,HTS);
                if(y==1||y==6)orbit(4,y,1.8,W);
            }
            post(0,4,0,6,CS);
            for(int s:BOTH) {
                for(int z:new int[]{2,6}){
                    post(4*s,z,0,6,BRASS);
                    for(int x=1;x<4;x++)put(s*x,6,z,STRUT);
                }
                for(int z=1;z<8;z++)put(5*s,0,z,GRID);
            }
            leg(-5,3,2,COOLER);leg(5,3,2,RF);leg(-3,0,1,PROBE);
            put(4,2,3,BRASS);put(-4,2,3,AQUA);
        }
        private void jtext() {
            // Exposed copper busbars, open optical bench and pulse banks.
            for(int y=1;y<=5;y++){
                orbit(5,y,3.3,y==3?GLASS:STRUT);
                rim(5,y,4,12,CU);
            }
            for(int y:new int[]{1,5}){orbit(5,y,4.7,BRASS);orbit(5,y,2.2,CU);}
            post(0,5,0,6,CS);
            for(int z=2;z<=8;z++){
                post(-6,z,0,z%2+1,BANK);put(-5,1,z,BRASS);
                put(5,1,z,WHITE);
            }
            for(int s:BOTH){leg(5,5+s*2,2,s<0?OPTICS:PROBE);leg(3*s,2,1,DARK);}
            leg(-5,1,2,RF);
        }
        private void stellarator() {
            // The winding planes tilt and the vessel centreline rises five times per revolution.
            for(int j=0;j<300;j++){
                double a=2*PI*j/300, h=4+sin(5*a), r=5+.55*cos(5*a);
                for(int dy=-1;dy<=1;dy++)
                    put(px(r*cos(a)),px(h)+dy,7+px(r*sin(a)),dy==0?GLASS:SHELL);
            }
            for(int j=0;j<15;j++){
                double a=2*PI*j/15;
                for(int step=0;step<64;step++) {
                    double t=step*PI/32, r=4.9+1.9*cos(t)+.35*cos(5*a), b=a+.19*sin(t+5*a)+.10*sin(2*t);
                    put(px(r*cos(b)),px(4+2.6*sin(t)+.8*sin(5*a)),7+px(r*sin(b)),TWIST);
                }
            }
            for(int j=0;j<5;j++){
                double a=2*PI*j/5;
                int x=px(5*cos(a)),z=7+px(5*sin(a));
                post(x,z,0,1,STRUT);
                for(int s:BOTH)put(px(4*cos(a+s*.28)),1,7+px(4*sin(a+s*.28)),W);
                for(int k=0;k<=10;k++){
                    double b=a+2*PI/5;
                    put(px(.7*((10-k)*cos(a)+k*cos(b))),0,7+px(.7*((10-k)*sin(a)+k*sin(b))),BLUE);
                }
            }
            for(int z=4;z<=10;z++){put(8,3,z,BRASS);put(8,4,z,WHITE);}
            for(int x=6;x<=9;x++)put(x,3,7,BRASS);
            leg(9,6,3,EC);leg(9,9,3,EC);leg(-7,5,2,HELIUM);leg(4,0,2,OPTICS);
        }
        private void spherical() {
            for(int y=1;y<=8;y++){
                double r=1+3.4*sqrt(max(0,1-pow((y-4.8)/3.8,2)));
                orbit(5,y,r,(y>=3&&y<=6)?GLASS:CU);
                rim(5,y,px(r),8,CU);
            }
            post(0,5,0,8,CS);
            // Low, outward exhaust gallery under the narrow plasma waist.
            orbit(5,0,3,DARK);
            orbit(5,0,4,AQUA);
            orbit(5,1,3,W);
            orbit(5,1,4.7,W);
            rim(5,2,5,12,BRASS);
            for(int s:BOTH){
                for(int x=2;x<=6;x++)put(x*s,3,5+3*s,BLUE);
                leg(6*s,5+3*s,3,BEAM);
                post(s*4,5,0,2,STRUT);
            }
            leg(4,1,2,OPTICS);
        }
        private void pinch() {
            for(int y=1;y<=3;y++){
                orbit(6,y,5,y==2?GLASS:BRASS);
                rim(6,y,6,24,CU);
            }
            for(int y:new int[]{1,3})orbit(6,y,4,CU);
            for(int j=0;j<12;j++){
                double a=PI*j/6;
                int x=px(5*cos(a)),z=6+px(5*sin(a));
                put(x,0,z,DARK);put(x,4,z,j%2==0?PROBE:RED);
            }
            leg(4,1,1,PROBE);
        }
        private void mirror() {
            for(int z=0;z<15;z++){
                boolean plug=z==2||z==3||z==11||z==12;
                double r=plug?3:z==0||z==14?2.5:1.7;
                for(int j=0;j<64;j++){
                    double t=PI*j/32;
                    put(px(r*cos(t)),3+px(r*sin(t)),z,plug?LTS:(z<2||z>12)?BRASS:z%2==0?GLASS:SHELL);
                }
                if(plug)post(0,z,0,1,STRUT);
            }
            for(int s:BOTH){
                leg(4*s,7,2,BEAM);put(3*s,2,7,WHITE);put(2*s,2,7,BLUE);
                post(s*2,0,0,1,STRUT);post(s*2,14,0,1,STRUT);
            }
            leg(-4,2,2,HELIUM);leg(4,2,2,PROBE);
        }
        private void laser() {
            for(int y=-5;y<=5;y++)for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++){
                double r=sqrt(x*x+y*y+z*z);
                if(r<4.15||r>5.55)continue;
                boolean port=abs(y)==3 && (abs(x)==4||abs(z)==4) ||
                        y==0 && abs(x)+abs(z)==7 || abs(y)==4 && abs(x)+abs(z)==3;
                put(x,5+y,5+z,port?PORT:y==0||y==-1&&z<0?GLASS:HULL);
            }
            put(0,5,5,POD);
            for(int s:BOTH){
                for(int z=3;z<=7;z++)put(s*6,1,z,BANK);
                for(int z=1;z<=9;z++){
                    put(s*6,5,z,BLUE);put(s*6,6,z,WHITE);
                    if(z%4==1)post(s*6,z,0,4,STRUT);
                }
                for(int z:new int[]{2,8}) {put(s*5,5,z,BRASS);put(s*6,5,z,LASER);}
                for(int z=1;z<=9;z++)put(s*5,0,z,GRID);
                leg(s*4,0,2,s<0?SPECTRUM:TARGET);
            }
            for(int x=1;x<4;x++)put(x,2,0,BRASS);
            put(1,2,1,PORT);
        }
        private void deck() {
            for(int z=-6;z<=6;z++)for(int x=-6;x<=6;x++){
                double r=hypot(x,z);
                if(r>6.45)continue;
                if(r>=5)post(x,6+z,0,((x+z)&1)==0?2:1,((x+z)&1)==0?BANK:SHELL);
                else {
                    put(x,0,6+z,DARK);
                    if(x==0||z==0||abs(x)==abs(z))put(x,1,6+z,LINE);
                }
            }
            post(0,6,1,5,WIRE);orbit(6,2,2,BRASS);
            for(int s:BOTH) {
                post(5*s,6,2,6,STRUT);leg(4*s,1,2,PROBE);
            }
            for(int x=-5;x<=5;x++)put(x,6,6,x==0?LIGHT:RED);
        }
        private void craft() {
            for(int s:BOTH){
                for(int x=2;x<=6;x++)for(int z=3;z<=7;z++)put(x*s,0,z,s<0?BLUE:DARK);
                post(6*s,8,0,6,STRUT);
            }
            for(int x=-6;x<=6;x++)put(x,6,8,x%3==0?LIGHT:BRASS);
            for(int y=1;y<=5;y++)for(int k=0;k<32;k++){
                double t=k*PI/16;
                int x=px(1.5*cos(t)),z=px(1.5*sin(t));
                put(-4+x,y,5+z,y==3?GLASS:y==5?LTS:x<0?HTS:WHITE);
            }
            put(-4,1,5,MAG);put(-4,1,6,COLD);leg(-4,2,2,HELIUM);
            for(int x=-2;x<=2;x++){
                post(x,9,0,1,W);put(x,5,9,STRUT);
                put(x,0,8,DARK);
            }
            post(-2,9,2,4,STRUT);post(2,9,2,4,STRUT);
            put(0,1,8,DIV);put(0,4,9,EB);put(0,3,9,BRASS);
            for(int y=1;y<=3;y++)for(int z=4;z<=7;z++)put(5,y,z,BLANKET);
            put(4,1,5,RIG);
            post(3,6,1,4,RED);put(3,4,5,BRASS);put(3,4,4,RED);
            put(3,3,4,REMOTE);leg(4,2,1,PROBE);
        }
    }
}
