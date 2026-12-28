package com.nucleolab.machine;

import static java.lang.Math.*;

/** Classroom cutaways, in metres. Inactive parts show an exterior or service section. */
final class PlantDetails {
    private PlantDetails(){}
    private static final String AL="lab_alloy",BLACK="lab_carbon",COPPER="lab_winding",BLUE="lab_cobalt",
            DARK="lab_navy",GLASS="lab_teal",WHITE="lab_ceramic",GOLD="lab_brass",
            LAMP="lab_signal",VENT="lab_vent",SAFETY="lab_amber";

    // Short vertical section of the integral module, viewed through an open quadrant.
    static String skin(double x,double y,double z){
        double r=hypot(x,z);
        if(r>2.31||z<0&&abs(x)<1.66)return null;
        if(r>2.04)return y>.88?AL:abs(x)<1.71&&z<0?GOLD:WHITE;
        if(r>1.78)return null;
        if(r>1.54)return y<.16?GLASS:DARK;
        return null;
    }

    // Repeating helical tube segment. The pitch and tube count are exaggerated.
    static String helix(double x,double y,double z){
        double r=hypot(x,z);
        // The pressure shell and tube may share one block at a diagonal.
        if(r>1.5)return skin(x,y,z);
        if(r<.38)return y<.125?GOLD:AL;
        if(r<.74)return r>.51?null:DARK;
        double turn=y-atan2(z,x)/(2*PI);
        if(abs(r-1.17)<.14&&abs(IEEEremainder(turn,.5))<.10)return COPPER;
        if(abs(r-.84)<.11&&abs(IEEEremainder(turn+.25,.5))<.10)return GOLD;
        return abs(abs(x)-1.35)<.08&&abs(z)<.13?DARK:null;
    }

    // Oversized graphite spheres in a cut-open second high-temperature module.
    static String pebbles(double x,double y,double z){
        double r=hypot(x,z);
        if(r>1.44)return null;
        if(r>1.25)return z<-.4?null:y<.125?AL:DARK;
        double shift=y>.5?.125:-.125;
        double dx=IEEEremainder(x+shift,.5),dz=IEEEremainder(z+shift,.5);
        double dy=IEEEremainder(y-.25,.5);
        if(dx*dx+dy*dy+dz*dz>.0625)return null;
        return dy>.12?VENT:r>1?BLACK:DARK;
    }

    // Classroom external boiler. Front service cut, tube rack and top gooseneck.
    static String kettle(double x,double y,double z){
        double r=hypot(x,z),a=abs(x);
        if(y<.38&&r<1.43)return BLACK;
        if(y<1.25&&abs(a-.86)<.19&&abs(z)<.71)return AL;
        if(y<.94)return null;
        if(y>10.51&&r<.31)return y>11.61?GOLD:DARK;
        if(hypot(r,max(0,y-9.63))>1.42)return null;
        if(y<1.3||abs(y-5.6)<.19||abs(y-9.45)<.17)return r>1.09?GOLD:DARK;
        if(y>9.68)return AL;
        if(r>1.18&&(z>-.38||a>1))return y<2?BLACK:AL;
        if(r<.34)return DARK;
        if(r<.99&&abs(IEEEremainder(x,.375))<.08&&abs(IEEEremainder(z,.375))<.08)
            return z<0?COPPER:GOLD;
        return null;
    }

    // Bearing pedestal, axial fins and cap of a pool top drive.
    static String fins(double x,double y,double z) {
        double r=hypot(x,z);
        if(y<.25&&r<.96)return BLACK;
        if(y>2.34||r>.82)return null;
        if(y<.52||y>1.94)return y>2.17?AL:GOLD;
        if(r<.56)return DARK;
        return abs(sin(8*atan2(z,x)))<.58?GLASS:null;
    }

    // Open-face forced-air cooler. Twin fans, copper return bends and louvres.
    static String dry(double x,double y,double z){
        double a=abs(x),b=abs(z),v=y-2,r=hypot(a-1.18,v);
        if(a>2.46||b>1.32||y>3.63)return null;
        if(y<.5)return y<.19?BLACK:a>1.83||a<.23?AL:null;
        if(y<.69||y>3.35)return a>2.14?SAFETY:DARK;
        if(a>2.29||a<.10)return AL;
        if(z>.37){
            if(abs(a-1.18)>.78&&y%.5<.19)return COPPER;
            if(z>1.11||y%.25<.12)return VENT;
            return null;
        }
        if(r>1.06)return r<1.18?AL:DARK;
        if(r<.32)return z<-.91?GOLD:BLACK;
        if(z<-.25&&z>-.75&&cos(7*atan2(v,a-1.18)+r*2)>.03)return WHITE;
        return z< -1.08&&min(abs(a-1.18),abs(v))<.09?AL:null;
    }

    // Three isolated relay channels, travel indicators and a recorder.
    static String cabinet(int unit,double x,double y,double z){
        double a=abs(x);
        if(a>.49||abs(z)>.26||y>2.13)return null;
        if(y<.15||a>.43||y>2||z>.11)return DARK;
        if(y<.71)return y%.125<.06?VENT:AL;
        if(unit==0){
            if(abs(IEEEremainder(x,.25))<.074&&a<.37){
                if(y>1.74)return LAMP;
                if(y>1.21)return y%.1875<.07?AL:GLASS;
                if(y>.94)return GOLD;
            }
            return BLACK;
        }
        if(unit==1){
            if(abs(x)<.32&&y<1.91&&y>.81){
                double u=IEEEremainder(x,.1875);
                if(abs(u)<.047)return y<1.34+x?COPPER:AL;
                return BLACK;
            }
            return GOLD;
        }
        if(y>1&&a<.38&&y<1.9)return abs(y-1.4-.28*sin(x*22)*exp(-x*x*12))<.045?LAMP:BLUE;
        return y<.92&&x%.25<.08?GLASS:BLACK;
    }
}
