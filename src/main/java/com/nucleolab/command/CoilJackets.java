package com.nucleolab.command;

import com.nucleolab.fusionlab.FusionDesign;
import com.nucleolab.machine.Vault;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.machine.ArcSection.Rim.*;

/** Coil jackets in the installation frame. The winding, diagnostics and their
 * service ports remain the original FusionInstallation components. */
final class CoilJackets {
    private CoilJackets() {}
    static void draw(FusionDesign d,Vault v) {
        switch(d) {
            case ITER -> tokamak(v,7,8.25,5.8,6.2,12);
            case EAST -> tokamak(v,6,7.0,4.4,4.9,10);
            case SPARC -> tokamak(v,4,4.75,3.7,3.45,8);
            case JTEXT -> tokamak(v,5,5.8,3.3,3.5,10);
            case ST -> tokamak(v,5,5.55,5.1,5.3,6);
            case RFP -> {
                for(int h:new int[]{1,3,5})v.ring(0,h,6,6,6);
                v.rim(WINDING,0,4,6);
                for(int x:new int[]{-5,5})v.bow(x,2,6,4,3,true,false);
            }
            case W7X -> {
                // Opposed helical bands on the five-period non-planar winding.
                for(int j=0;j<480;j++){
                    double a=PI*j/240;
                    for(int s:new int[]{-1,1}){
                        double r=6.15+s*1.65*cos(5*a+.4),h=4.7+3.35*s*sin(5*a+.4);
                        v.set(px(r*cos(a)),px(h),7+px(r*sin(a)),j%24<3?SEA_LANTERN:
                                s>0?WAXED_CUT_COPPER:PURPUR_PILLAR);
                    }
                }
                for(int k=0;k<10;k++) {
                    double a=k*PI/5;
                    for(int j=0;j<90;j++) {
                        double t=PI*j/45, r=5.3+2.45*cos(t),b=a+.265*sin(t)*cos(5*a);
                        double dr=-2.45*sin(t),db=.265*cos(t)*cos(5*a);
                        double dx=dr*cos(b)-r*sin(b)*db,dz=dr*sin(b)+r*cos(b)*db;
                        int x=px(r*cos(b)),y=px(4.6+3.65*sin(t)),z=7+px(r*sin(b));
                        // Project the tangent into the most nearly face-on vertical plane.
                        boolean side=abs(dz)>abs(dx);
                        var segment=com.nucleolab.machine.ArcSection.tangent(
                                side?v.forward().getCounterClockWise():v.forward(),true,
                                -3.65*cos(t),side?dz:dx,0);
                        if(j%15==0)v.set(x,y,z,SEA_LANTERN);
                        else v.pen().put(x,y,z,segment);
                    }
                }
                v.rim(CRYO,0,3,7);
            }
            case NIF -> {
                for(int h:new int[]{2,5,8,10}){
                    double r=sqrt(38-(h-5)*(h-5));
                    v.ring(0,h,5,r,r);
                }
                for(int s:new int[]{-1,1}){
                    v.bow(s*3,5,5,5.55,5.55,true,true);
                    v.rim(PORT,0,5,5+s*6);
                    v.rim(PORT,s*4,6,5+s*4);
                }
                v.bow(0,5,5,6.2,6.2,false,true);
            }
            case Z -> {
                v.ring(0,3,6,6.55,6.55);
                v.rim(FLANGE,0,5,6);
                v.rim(CRYO,0,4,6);
                for(int k=0;k<16;k++) {
                    double a=k*PI/8;
                    v.strut(2*cos(a),4,6+2*sin(a),6*cos(a),2,6+6*sin(a),
                            k%2==0?WAXED_CUT_COPPER:LIGHT_BLUE_STAINED_GLASS);
                }
            }
            case MIRROR -> {
                for(int z:new int[]{0,2,5,9,12,14}){
                    double r=z<3||z>11?3.65:2.85;
                    v.bow(0,3,z,r,r,false,true);
                }
                v.rim(PORT,0,3,-1);
                v.rim(PORT,0,3,15);
            }
            case CRAFT -> {
                v.bow(0,2,8,6,7,false,false);
                v.bow(0,2,9,5.5,6,false,false);
                v.rim(FLANGE,-4,6,5);
                v.rim(PORT,3,4,6);
            }
        }
    }
    private static int px(double n){return (int)round(n);}
    private static void tokamak(Vault v,int center,double radius,double height,double h,int n){
        v.ring(0,px(height),center,radius,radius);
        v.ring(0,px(height+h),center,radius*.72,radius*.72);
        v.ring(0,px(height+h)-1,center,radius*.84,radius*.84);
        for(int coil=0;coil<n;coil++){
            double a=(coil+.5)*PI*2/n;
            for(int j=0;j<128;j++){
                double angle=j*PI/64;
                double r=radius*(.61+.43*max(-.88,cos(angle)));
                int y=px(height+h*sin(angle));
                v.set(px(r*cos(a)),y,center+px(r*sin(a)),j%32<3?SEA_LANTERN:
                        n==6?WAXED_WEATHERED_COPPER:n==8?BLUE_TERRACOTTA:WAXED_CUT_COPPER);
            }
        }
        v.rim(radius>6?CRYO:FLANGE,0,px(height+h),center);
    }
}
