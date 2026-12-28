package com.nucleolab.machine;

import static java.lang.Math.*;

/** Pixel sections of the visible steam plant and cutaway access ports. */
final class StationFittings {
    private StationFittings(){}
    private static final String WHITE="lab_ceramic",BLUE="lab_navy",COPPER="lab_winding",GRAY="lab_alloy",
            DARK="lab_carbon",GREEN="lab_teal",WARN="lab_amber",BRASS="lab_brass",VENT="lab_vent";

    // Horizontal moisture separator with two saddles, an exposed demister and drain.
    static String drum(double x,double y,double z){
        double a=abs(x),b=abs(z),r=hypot(y-1.62,z);
        if(y<1&&abs(a-1.5)<.28&&b<1.1)return y<.2?DARK:GRAY;
        if(a<.27&&b<.24&&y<1)return BLUE;
        if(y>2&&y<3&&abs(a-.85)<.24&&b<.25)return y>2.8?BRASS:BLUE;
        if(hypot(max(0,a-1.65),r)>.84)return null;
        if(abs(a-1.54)<.12)return BRASS;
        if(a>1.64||r>.68&&(z>0||y<1.35))return WHITE;
        if(r<.51&&abs(IEEEremainder(x,.25))<.07)return y<1.4?COPPER:VENT;
        return b<.21?GRAY:null;
    }

    // One of several short, removable condenser sections. The cut face looks towards the aisle.
    static String condenser(double x,double y,double z){
        double a=abs(x),v=y-1.33,d=hypot(max(0,a-.94),v);
        if(y<.25&&a<1.86&&abs(z)<.5)return DARK;
        if(abs(z)>.42||d>1.18)return null;
        if(d>1.01)return z<-.25?GREEN:GRAY;
        if(z>.19)return BLUE;
        if(abs(v)<.12)return GRAY;
        if(abs(IEEEremainder(x,.375))<.1&&abs(IEEEremainder(v,.375))<.1)return COPPER;
        return null;
    }

    // A 4.9 m opening surrounded by a split collar and bolt heads. The sill is flat.
    static String hatch(double x,double y,double z){
        double v=y-2.5, r=hypot(x,v);
        if(r<2.45||r>3.33||abs(z)>.46)return null;
        if(abs(z)>.27){
            if(r<2.64)return WARN;
            if(abs(r-2.95)<.14&&abs(sin(12*atan2(v,x)))<.49)return BRASS;
            return null;
        }
        if(r>3.12)return DARK;
        return r<2.68?WHITE:GRAY;
    }

    // Multi-service collar, shown in section with separate coloured conduits.
    static String sleeve(double x,double y,double z){
        double v=y-1.44,r=hypot(x,v);
        if(r>1.39||abs(z)>.46)return null;
        if(r>1.1)return abs(z)<.25?GRAY:r>1.21?BLUE:BRASS;
        for(int i=0;i<3;i++){
            double angle=2*PI*i/3;
            double d=hypot(x-.59*sin(angle),v-.59*cos(angle));
            if(d<.38)return d>.22?i==0?GREEN:i==1?COPPER:WHITE:z>.13?DARK:null;
        }
        return null;
    }
}
