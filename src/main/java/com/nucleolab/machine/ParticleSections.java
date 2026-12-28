package com.nucleolab.machine;

import static java.lang.Math.*;

/** Pixel sections in hall coordinates. The optical axis points into the detector. */
final class ParticleSections {
    private ParticleSections() {}
    private static final String A="lab_alloy", C="lab_winding", B="lab_cobalt", D="lab_carbon",
            T="lab_teal", G="lab_brass", L="lab_signal", W="lab_ceramic", Y="lab_amber",
            V="lab_vent", N="lab_navy";

    // The face normal is quantized to the nearest axial, edge or corner direction.
    // Separate rear shoe, neck, equator seal, photocathode and glass highlight.
    static String eye(int style,int i,int j,int k,double x,double y,double z) {
        y-=.5;
        double d=(x*i+y*j+z*k)/sqrt(i*i+j*j+k*k);
        double r=sqrt(max(0,x*x+y*y+z*z-d*d));
        double back=i!=0?x*i:j!=0?y*j:z*k;
        if(back<-.37 || d<-.27 && r<.36) {
            if(style==2 && r>.48)return null;
            return r<.26?C:r<.43?D:style==1?N:A;
        }
        if(d<-.10)return r<.18?A:null;
        if(style==2) {
            if(d<.14 && r<.33+d*.65)return r<.21?T:d>.02?G:D;
            return d<.29 && hypot(r,d-.11)<.215?L:null;
        }
        if(d<.10 && r<.385)return r>.29?style==0?W:C:D;
        if(d<.18 && r<.33)return style==0?B:G;
        if(hypot(r,d-.105)<.294){
            if(y>.10 && x<0 && d>.22 || d>.365)return L;
            return style==0?d>.27?T:B:d>.27?Y:G;
        }
        return null;
    }

    // One transverse slice, repeated along the beam. Narrow radial gaps show
    // the twelve muon sectors. The detached end disk carries its own cabling.
    static String barrel(int mode,double x,double y,double z) {
        if(abs(z)>.5)return null;
        y-=7.5;
        double r=hypot(x,y);
        if(r>7.32 || r<.32)return null;
        double sector=atan2(y,x)*6/PI;
        double gap=abs(sector-rint(sector))*r;
        if(mode==2){
            if(r>6.86||r<3.68||x>0 && y>.2)return null;
            if(r<3.94||r>6.48)return C;
            if(gap<.52)return z<0?G:D;
            if(r<4.32||r>6.14)return D;
            return z<-.26?(r<4.72?T:r>5.8?A:B):V;
        }
        if(r<.48)return W;
        if(r<.74)return T;
        if(r<1.35)return r<1.16?D:B;
        if(r<1.9)return gap<.1?D:G;
        if(r<2.73)return gap<.14?C:r<2.48?Y:D;
        if(r<3.52)return r<2.96||r>3.32?A:C;
        if(gap<.36)return z<-.25?G:D;
        if(r<3.90)return N;
        if(mode==1)return r<6.98?gap<.61?A:abs(z)<.27?C:D:null;
        if(r>7.03)return gap<.59?A:N;
        if(r<4.17 || r>6.78 || abs(r-5.01)<.14 || abs(r-5.97)<.14)return T;
        if(gap<.6)return W;
        return z<-.27 && r>6.34?V:r<4.85?B:r<5.82?N:B;
    }

    // Enlarged view of the 14 hanging strings. The inner and outer wavelength
    // shifting curtains are cut away on the viewing side.
    static String strings(double x,double y,double z) {
        double r=hypot(x,z), a=atan2(z,x);
        if(y>=3.75 && r<1.34)return r>1.18?G:D;
        if(y>3.14 && r<1.06 && y<3.34)return r<.5?T:A;
        if(y<.16 && r<1.18)return D;
        if(y<3.75 && (abs(r-1.14)<.05 && (z>0||abs(x)>1.)||abs(r-.49)<.04 && z>0))
            return y<.26||y>3.42?W:cos(a*36)>0?L:T;
        double phi=2*PI*rint(a*14/(2*PI))/14;
        double dx=x-.81*cos(phi),dz=z-.81*sin(phi);
        double q=hypot(dx,dz);
        if(q>.168 || y<.32)return null;
        if(y>2.85)return q<.076?C:y>3.40?G:null;
        double h=(y-.32)%.5;
        if(abs(dx)>.092 && abs(dz)<.057)return C;
        if(h<.075||h>.456)return q<.162?D:null;
        if(h<.134 || h>.39)return q<.16?T:null;
        return q<.134?dx<-.045?Y:G:null;
    }

    // Two split balloon outlines, shown on staggered meridians.
    static String balloon(double x,double y,double z) {
        y-=6.;
        double r=sqrt(x*x+y*y+z*z);
        if(r<4.03||r>5.87)return null;
        boolean inner=r<5.;
        if(abs(r-(inner?4.25:5.75))>.14)return null;
        if(abs(y)<.17||abs(x)<.16||abs(z)<.16)return inner?G:A;
        if(z<0 && (inner?x>-.4:x<1.5))return null;
        double sector=atan2(x,z)*(inner?5:7)/PI;
        if(abs(sector-rint(sector))*hypot(x,z)<.37)return inner?Y:W;
        if(abs(abs(y)-(inner?2.5:3.5))<.16)return inner?C:T;
        return null;
    }
}
