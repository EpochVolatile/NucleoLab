package com.nucleolab.machine;

import static java.lang.Math.*;

/** Removable classroom cuts outside the required functional blocks. Coordinates are
 * relative to the centre column and the floor, in the builder's local frame. */
final class CoilSections {
    private CoilSections() {}
    private static final String STEEL="lab_alloy", COPPER="lab_winding", COLD="lab_teal",
            DARK="lab_carbon", GOLD="lab_brass", BLUE="lab_cobalt", TILE="lab_ceramic",
            SIGNAL="lab_signal", NAVY="lab_navy";

    private static double pitch(double x,double z,int n){
        return hypot(x,z)*abs(IEEEremainder(atan2(z,x)-PI/n,2*PI/n));
    }

    // Eighteen D-shaped cases, six outer PF bands and the exposed top of the solenoid.
    static String iter(double x,double y,double z){
        double r=hypot(x,z),a=abs(y-6.25),p=pitch(x,z,18);
        if(r<1.68&&y>9)return r>1.42?STEEL:y%1.25<.26?DARK:COPPER;
        if(z<0&&abs(x)<2.7&&y<9.5)return null;
        double ring=a>4.7?6.25:a>3?7.85:8.55;
        if(abs(r-ring)<.34&&min(min(abs(a-5.7),abs(a-4)),abs(a-1.65))<.29)
            return p<.32?STEEL:COPPER;
        if(a>5.85||p>.46)return null;
        double outer=4.28+3.94*sqrt(max(0,1-pow(a/5.85,2)));
        if(r<2.07||r>outer+.23||r>2.62&&r<outer-.36&&a<5.43)return null;
        return p>.22||abs(r-outer)>.28&&a>5.43?STEEL:BLUE;
    }
    // The front cut exposes the two sides of each thermal shield.
    static String east(double x,double y,double z){
        double r=hypot(x,z),a=abs(y-4.65);
        if(z<0&&x>-.5&&a<3.15)return null;
        double radius=6.94-.47*max(0,a-2.2);
        if(a>4.5||r<radius-1.2||r>radius+.16)return null;
        if(pitch(x,z,16)<.24)return a<3.5?COLD:BLUE;
        if(a>4.04)return r>radius-.32?GOLD:TILE;
        if(abs(r-radius)<.155||abs(r-radius+.83)<.155)return a<.35?BLUE:TILE;
        return a>3.64?COLD:null;
    }

    static String sparc(double x,double y,double z){
        double r=hypot(x,z),a=abs(y-4),p=pitch(x,z,18);
        if(a>3.9||r<1.46||r>5.02)return null;
        if(a>3.35&&r<4.12)return p<.23?GOLD:r>3.74||r<1.87?DARK:STEEL;
        if(z<0&&abs(x)<2.35&&a<2.4)return null;
        double outer=4.84-.56*max(0,a-1.22);
        if(abs(r-outer)<.4&&p<.39)return p<.18?BLUE:NAVY;
        if(abs(r-outer-.15)<.22&&abs(a-2.4)<.26)return COLD;
        return null;
    }
    // Separated iron returns with copper window windings.
    static String yoke(double x,double y,double z){
        double w=abs(x);
        if(w>6.25||y>7.85)return null;
        double slot=abs(abs(z)-1.95);
        if(y>6.88&&slot<.54)return w>5.12?STEEL:DARK;
        if(w<4.48||slot>1.04)return null;
        double post=max(abs(w-5.34),slot);
        if(post<.44)return DARK;
        if(y<2.5||y>6.65)return null;
        if(post<.8)return y%1<.22?GOLD:COPPER;
        return null;
    }
    static String sphere(double x,double y,double z){
        double r=hypot(x,z);
        if(r<.76)return y%1.25<.2?DARK:COPPER;
        if(z<0&&x<1.7&&x> -3.25&&y<7.5)return null;
        double a=abs(y-5.4), shell=hypot(r-1.38,(y-5.4)*.88);
        if(a>5)return null;
        if(abs(shell-4.16)<.24&&pitch(x,z,12)<.31)return a>3.6?COLD:COPPER;
        if(y<2.15&&r>3.4&&r<5.74&&abs(y-.42-.55*(r-3.4))<.25)return r<5?DARK:GOLD;
        if(y>8.65&&abs(r-2.25)<.28)return y>9.75?COLD:STEEL;
        return null;
    }
    static String load(double x,double y,double z){
        if(y>3.65)return null;
        double r=hypot(x,z);
        if(r>1.42)return null;
        if(y<.46||y>3.16)return r>1.16?GOLD:STEEL;
        if(r<.34)return SIGNAL;
        if(abs(r-.91)<.116&&pitch(x,z,12)<.081)return TILE;
        if(abs(x)>1.17&&abs(z)<.26)return COPPER;
        if(abs(r-1.18)<.19&&(y<.72||y>2.93))return NAVY;
        return null;
    }
    static String terminal(double x,double y,double z){
        if(abs(z)>.46)return null;
        double w=abs(x),d=hypot(w-.56,z);
        if(y<.19&&w<1.31)return DARK;
        if(y<1.35&&d<.36)return y%0.25<.09?COLD:TILE;
        if(y>1.27&&y<1.52&&abs(z)<.24&&w<1.29)return COPPER;
        if(y>1.46&&y<1.74&&d<.19)return GOLD;
        return null;
    }
    static String bundle(double x,double y,double z){
        if(abs(z)>2.5||y>2||abs(x)>.85)return null;
        double edge=max(abs(x),abs(y-1));
        if(abs(abs(z)-2)<.16||abs(z)<.15)return edge<.54?SIGNAL:edge<.68?DARK:STEEL;
        if(y<.25)return NAVY;
        if(edge<.38)return BLUE;
        if(edge<.5)return TILE;
        return abs(x)>.63&&abs(y-1)<.104?GOLD:null;
    }

    // Slanted cradle behind a single cassette. Twin ports return to the water header.
    static String returnPlate(double x,double y,double z){
        double u=abs(x);
        if(u>1.69||abs(z)>=.5||y>2.55)return null;
        double incline=z+.34-y*.27;
        if(y<.27&&u<1.45)return DARK;
        if(u<.52&&y<1.42&&abs(z)<.38){
            double d=hypot(u-.28,y-.78);
            if(d<.217)return d>.148?GOLD:NAVY;
            if(z>0&&abs(u-.28)<.12&&y<.7)return COLD;
        }
        if(u>1.42&&y<1.68&&z>.12)return STEEL;
        if(abs(incline)<.11&&u>.55&&u<1.33+.12*y)
            return u>1.22?DARK:abs(u-.84)<.088?COPPER:y%.5<.07?STEEL:BLUE;
        if(u<.56&&abs(incline)<.1&&y<1.42)return TILE;
        return null;
    }

    static String jack(double x,double y,double z){
        if(abs(z)>.5||abs(x)>.5)return null;
        double u=abs(x),w=abs(z);
        if(y<.24||y>2.78)return w>.41?GOLD:DARK;
        if(y<.55||y>2.45)return u<.41&&w<.41?STEEL:null;
        if(hypot(x,z)<.206)return y%1<.18?COPPER:COLD;
        if(abs(u-.34)<.082&&(w<.11||abs(w-.28)<.066))return STEEL;
        if(y>1.24&&y<1.47&&max(u,w)<.41)return GOLD;
        return null;
    }

    static String endCap(double x,double y,double z){
        if(abs(x)>.5)return null;
        double r=hypot(y-1.55,z);
        if(y<.26&&abs(z)<1.28)return DARK;
        if(y<1.35&&abs(abs(z)-.83)<.16&&abs(x)<.25)return STEEL;
        if(r>1.4)return null;
        if(r>1.12)return abs(x)>.37?NAVY:abs(x)<.14?GOLD:BLUE;
        if(r<.32)return r>.18?COLD:SIGNAL;
        if(pitch(y-1.55,z,8)<.09&&abs(x)<.22)return STEEL;
        if(r>.73&&r<.98&&abs(x)<.36)return COPPER;
        return null;
    }
}
