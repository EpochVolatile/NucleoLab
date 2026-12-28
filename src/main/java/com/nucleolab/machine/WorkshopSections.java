package com.nucleolab.machine;

import static java.lang.Math.*;

/** Cutaway beam enclosures and horizontal magnet assembly tooling. Units are blocks.
 * The aperture and the copper turns are visible even from the service aisle. */
final class WorkshopSections {
    private WorkshopSections() {}
    private static final String METAL="lab_alloy", DARK="lab_carbon", WHITE="lab_ceramic",
            COPPER="lab_winding", VENT="lab_vent", BLUE="lab_cobalt", TEAL="lab_teal",
            GOLD="lab_amber", BRASS="lab_brass", LIGHT="lab_signal", NAVY="lab_navy";

    // One bundle, two columns by four rows. 6/16 m clear width per optical window.
    static String bundle(double x,double y,double z,int type){
        if (abs(x)>.5) return null;
        double dx=abs(abs(x)-.25),dy=abs(y%.5-.25);
        double r=max(dx,dy);
        if (abs(z)>.375) {
            if (r>.1875) return type==2?BRASS:METAL;
            if (type==1) return r<.074?LIGHT:r<.14?TEAL:BLUE;
            if (type==2) return dx<.04?LIGHT:TEAL;
            return null;
        }
        if (r>.1875) {
            if (type==2 && abs(x)>.4375) return y%.5<.125?GOLD:COPPER;
            return type==0?WHITE:NAVY;
        }
        if (type==2 && abs(z-.55*x)<.045) return BLUE;
        return null;
    }

    // Reference envelope 12 x 21 m. One limb is straight, the return limb elliptical.
    // Lift the top of the straight limb off to expose the pack and its insulation.
    static String winding(double x,double y,double z){
        if(y>3.25)return null;
        double u=x+2;
        double a=abs(z);
        double d=u<0 ? hypot(u/4,max(0,a-6)/4.5) : hypot(u/8,a/10.5);
        double inner=u<0 ? hypot(u/1.75,max(0,a-6)/2.25) : hypot(u/5.75,a/8.25);
        if(d>1 || inner<1)return null;
        boolean opened=x< -3 && a<4.5;
        if(y<.25)return DARK;
        if(!opened && y>=3)return d>.955||inner<1.07?DARK:a>6.2&&a<6.65?GOLD:METAL;
        if(d>.955 || inner<1.07){
            if(opened && x< -5 && y>.65)return null;
            return y<.55||y>2.7?BLUE:METAL;
        }
        if(opened){
            if(y>2.8)return null;
            if(a>4)return TEAL;
            return y%.5<.125||abs(x)%.5<.125?NAVY:COPPER;
        }
        if(y>2.45&&a>6.2&&a<6.65)return GOLD;
        if(y%1.125<.25)return BRASS;
        return WHITE;
    }

    // A transverse conductor drum. The axis is above the axle stands.
    static String reel(double x,double y,double z){
        double a=abs(x),r=hypot(y-2.125,z);
        if(a>2.45)return null;
        if(a>1.93&&abs(z)<1.56&&y<.32)return BLUE;
        if(a>1.96&&y<2.28&&abs(z)<1.44-y*.49)return METAL;
        if(r<.22)return BRASS;
        if(a>1.91)return null;
        if(a>1.56 && r<1.98){
            if(r>1.72||r<.52)return TEAL;
            if(abs(sin(4*atan2(y-2.125,z)))<.24)return WHITE;
            return null;
        }
        if(a<=1.56&&r<1.48)return a%.375<.125?BRASS:COPPER;
        return null;
    }

    static String rollers(double x,double y,double z) {
        double a=abs(x);
        if(a>1.45||abs(z)>1.44)return null;
        if(y<.19)return DARK;
        if(a>.99&&a<1.34&&y<1.75)return y>.99?GOLD:BLUE;
        if(y<.75)return METAL;
        if(a<.19&&abs(y-1.43)<.17)return COPPER;
        if(hypot(y-1.12,abs(z-round(z)))<.3)return a<.2?DARK:WHITE;
        if(hypot(y-1.78,abs(abs(z)-.5))<.31)return a<.2?DARK:TEAL;
        return null;
    }

    static String bogie(double x,double y,double z) {
        if(abs(x)>.5||abs(z)>1.48)return null;
        double r=hypot(y-.475,abs(z)-.75);
        if(r<.48)return r<.21?BRASS:r<.32?METAL:DARK;
        if(y>.68&&abs(x)<.37)return y>.875?GOLD:NAVY;
        return null;
    }
}
