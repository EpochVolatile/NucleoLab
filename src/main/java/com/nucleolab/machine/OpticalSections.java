package com.nucleolab.machine;

import static java.lang.Math.*;

/** Teaching cutaways. Grid spacing is set by FieldMeshes; one metre per block. */
final class OpticalSections {
    private OpticalSections() {}
    private static final String S="lab_alloy", D="lab_carbon", P="lab_ceramic", B="lab_cobalt",
            W="lab_winding", T="lab_signal", K="lab_navy", A="lab_brass";

    // Enlarged mounts on an unscaled half-metre diameter comparator.
    static String stringGauge(double x,double y,double z){
        double r=hypot(x,z);
        if(y<.125 && r<.45)return K;
        if(y<.1875 && r<.38)return A;
        if(y>=1.8125 && r<.46)return y<1.875?T:S;
        if(abs(x)>.35&&abs(x)<.43&&abs(z)<.063)return S;
        if(y>1.56&&r<.08)return D;
        if(y>1.44&&r<.26)return W;
        if(y<.31||r>.25)return null;
        if(r<.085)return K;
        if(abs(x)<.04||abs(z)<.04)return W;
        return ((int)(16*y))%3==0?D:A;
    }

    // Six different radii, staggered end faces and a stepped access sector.
    static String teachingBarrel(double x,double y,double z){
        y-=5.5;
        double r=hypot(x,y);
        if(r<.18||r>5.12||abs(z)>4.48)return null;
        if(abs(x)<1.5&&y< -1.65&&z<=-1.5)return null;
        if(x>.24&&y>.24&&r>1+max(0,z+3)*.75)return null;
        double phi=atan2(y,x)*6/PI;
        boolean edge=abs(phi-rint(phi))*r<.31;
        if(r<.57)return abs(z)>3.25?null:r<.34?S:T;
        if(r<1.36)return abs(z)>3.52||r<.86?null:edge?D:B;
        if(r<1.92)return abs(z)>3.75||r<1.47?null:edge?T:P;
        if(r<2.56)return abs(z)>4?null:edge?D:A;
        if(r<3.2)return r<2.74?null:abs(z)>4?S:W;
        if(r<3.43)return null;
        if(edge)return K;
        if(r<3.72||abs(r-4.21)<.16||r>4.83)return B;
        return abs(z)%1.75>1.42?D:T;
    }

    // Horizontal comparison ruler with three colour bands for the nested vessels.
    static String diameters(double x,double y,double z){
        if(abs(z)>.085)return null;
        double length=abs(x);
        if(y<.08)return length<1.45?D:null;
        if(y>.88)return length<1.45?S:null;
        if(length>1.41)return null;
        int band=(int)((y-.08)/.27);
        if(band==0&&length<.85)return A;
        if(band==1&&length<1.15)return T;
        if(band==2&&length<1.37)return S;
        return K;
    }

    // Barrel steel and the two intermediate instrument gaps. One exposed sector.
    static String yoke(double x,double y,double z){
        if(abs(z)>.5||abs(x)>1.5||y>=3.5)return null;
        double w=abs(x);
        if(y<.23||y>3.25)return K;
        if(w>1.25)return abs(z)<.27?S:null;
        if(y<.87||abs(y-1.75)<.32||y>=2.6)return z<-.25?B:S;
        if(abs(z)>.31)return null;
        return y%1.75<1.08?T:W;
    }
}
