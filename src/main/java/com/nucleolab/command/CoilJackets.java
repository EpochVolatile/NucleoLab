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
            case ITER -> {
                cut(v,"dcase",0,0,7);
                v.rim(CRYO,0,11,7);
            }
            case EAST -> {
                cut(v,"shields",0,0,6);
                for(int s:new int[]{-1,1})cut(v,"terminal",s*5,8,6);
                v.rim(CRYO,0,8,6);
            }
            case SPARC -> cut(v,"clamp",0,0,4);
            case JTEXT -> {
                cut(v,"return",0,0,5);
                v.ring(0,6,5,3.8,3.8);
            }
            case ST -> cut(v,"exhaust",0,0,5);
            case RFP -> {
                for(int s:new int[]{-1,1}){
                    cut(v,"terminal",s*4,4,6+3*s);
                    for(int i=-2;i<=2;i++)v.set(6*s,2,6+i,WAXED_CUT_COPPER);
                }
                for(int h:new int[]{1,3})v.ring(0,h,6,5.8,5.8);
                v.ring(0,4,6,4.35,4.35);
            }
            case W7X -> {
                for(int k=0;k<5;k++){
                    double a=2*PI*k/5;
                    int x=px(5.9*cos(a)),z=7+px(5.9*sin(a));
                    v.column(x,z,1,2,Vault.MAGNET);
                    v.strut(x,2,z,3.5*cos(a),2,7+3.5*sin(a),WAXED_WEATHERED_COPPER);
                    v.set(x,7,z,SEA_LANTERN);
                }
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
                cut(v,"arm",-8,3,5);
                for(int z:new int[]{3,7}){
                    v.column(-8,z,1,2,Vault.STEEL);
                    v.set(-7,4,z,BLUE_STAINED_GLASS);
                }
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
                cut(v,"wirearray",0,2,6);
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
                for(int z:new int[]{2,12}){
                    v.bow(0,3,z,1.28,1.28,false,true);
                    v.bow(0,3,z,2.34,2.34,false,true);
                }
                for(int x=-2;x<=2;x++){
                    v.set(x,5,-1,x==0?SEA_LANTERN:BLUE_CONCRETE);
                    v.set(x,3,15,x==0?TINTED_GLASS:WAXED_CUT_COPPER);
                }
                for(int z:new int[]{0,2,5,9,12,14}){
                    double r=z<3||z>11?3.65:2.85;
                    v.bow(0,3,z,r,r,false,true);
                }
                v.rim(PORT,0,3,-1);
                v.rim(PORT,0,3,15);
            }
            case CRAFT -> {
                for(int y:new int[]{2,4,6})v.ring(-4,y,5,2.25,2.25);
                for(int i:new int[]{1,2}){
                    v.ring(2,i,3,2.4,1.58);
                    v.set(2,i,3,i==1?WAXED_CUT_COPPER:IRON_BLOCK);
                }
                v.bow(0,2,8,6,7,false,false);
                v.bow(0,2,9,5.5,6,false,false);
                v.rim(FLANGE,-4,6,5);
                v.rim(PORT,3,4,6);
            }
        }
    }
    private static int px(double n){return (int)round(n);}
    private static void cut(Vault v,String name,int x,int y,int z){
        com.nucleolab.machine.FieldMeshes.draw(name,v.forward(),(p,s)->
                v.pen().put(x+p.getX(),y+p.getY(),z+p.getZ(),s));
    }
}
