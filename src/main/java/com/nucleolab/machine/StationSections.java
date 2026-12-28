package com.nucleolab.machine;

import static java.lang.Math.*;

/**
 * Museum sections sampled in metres. The open side faces the entrance.
 * Internal colours, tube counts and blade pitch are illustrative.
 */
final class StationSections {
    private StationSections(){}
    private static final String A="lab_alloy",D="lab_carbon",W="lab_ceramic",C="lab_winding",
            V="lab_vent",B="lab_cobalt",T="lab_teal",Y="lab_amber",G="lab_brass",
            L="lab_signal",N="lab_navy";

    // A removable length of the turbine train in the laydown bay. Looking through
    // the missing quadrant reveals the tapered stages instead of just a barrel.
    static String stage(int style,double x,double y,double z){
        double a=abs(x),v=abs(z),h=y-2.5;
        if(a>2.45||v>2.23)return null;
        double r=hypot(h,z);
        if(y<.23)return a>2.22?Y:D;
        if(a>2.04&&a<2.31&&v<.65&&h<.12)return y<.58?D:h>-.72?G:A;
        if(r<.34)return a>2.24?C:D;
        if(a>2.02)return null;
        double span=switch(style){
            case 0 -> 1.33+.8*a/2;
            case 1 -> 1.69-.25*x;
            case 2 -> 1.84-.57*cos(x*1.95);
            default -> .93+.27*a;
        };
        if(h<-.6&&v<span*.64&&y>.2&&r>=span-.17)return abs(x)>1.78?D:V;
        if(r>span+.08)return null;
        if(z>-.05||h<-.5){
            if(abs(h+.50)<.13)return Y;
            if(r>span-.14||a>1.86)return a>1.76||a<.16?N:style==1?C:style==2?T:A;
        }
        if(r<.53)return a>1.84?G:C;
        double step=x*3;
        if(a<1.83&&abs(step-rint(step))<.3&&r<span-.24){
            if(r<.72)return D;
            if(r>span-.39)return G;
            if(cos(atan2(h,z)*14+r*2.8+round(step))>-.22)return style==1?G:W;
        }
        return null;
    }

    // A cropped length of a vertical heat exchanger. Hairpin tubes, helical
    // windings and straight banks deliberately have different silhouettes.
    static String exchanger(int style,double x,double y,double z){
        double a=abs(x),r=hypot(x,z);
        double top=switch(style){case 0->7.75;case 1->6.5;case 2->5.75;default->8.5;};
        if(y>=top)return null;
        double radius=style==0?(y<4?1.32:min(1.86,1.32+(y-4)*.62)):style==3?1.55:1.46;
        if(y<.25&&r<1.77)return D;
        if(y>top-.45)return r<.47?G:null;
        if(y>top-.68&&r<radius*.85)return A;
        double crown=max(0,y-top+1.55);
        double wall=hypot(r,crown);
        double lip=y<.53||abs(y-1.24)<.13||abs(y-top+1.6)<.14?.16:0;
        if(wall>radius+lip)return null;
        if(lip>0)return style==1?Y:style==3?C:A;
        if(wall>radius-.18&&(z>-.11||a>radius-.32||y>top-1.25||y<1))
            return style==3?V:style==1?G:style==2?B:W;
        if(y<1.26)return D;
        if(style==0){
            if(y>5.12&&r<1.42&&y<6.27)return y<5.32||y>6.03?N:cos(atan2(z,x)*10)>0?B:T;
            double u=hypot(x,max(0,y-3.69));
            if(u<1.05&&abs(u*3-rint(u*3))<.23&&abs(z)<.55)return C;
        }else if(style==2){
            if(r<.36)return A;
            if(abs(r-.91)<.16&&cos(y*12-atan2(x,z))>-.2)return C;
        }else if(r<1.17&&y<top-1.5){
            if(y%1.25<.14)return A;
            if(abs(x*2.5-rint(x*2.5))<.27&&abs(z*2.5-rint(z*2.5))<.27)return style==3?C:T;
        }
        return null;
    }

    static String condenser(double x,double y,double z){
        double a=abs(x),h=y-1.96,r=hypot(z,h);
        if(a>2.42||abs(z)>1.55)return null;
        if(y<.33&&abs(a-1.55)<.38)return D;
        if(y>2.8&&y<4.1&&a<1.35&&abs(z)<.72)return y>3.86?G:V;
        if(a>2.06)return r<.95?T:null;
        if(y<.91&&abs(a-1.55)<.3)return A;
        if(r>1.5)return null;
        if(a>1.76)return a>1.95?B:G;
        if(r>1.33&&z>=0)return A;
        if(r<1.26&&(a<.1||abs(a-1)<.11))return N;
        if(r<1.26&&abs(h*2.6-rint(h*2.6))<.26&&abs(z*2.6-rint(z*2.6))<.26)return C;
        return null;
    }

    static String face(double x,double y,double z){
        double a=abs(x),h=y-2.62,r=hypot(x,h);
        if(y<.55&&a<2.29&&abs(z)<1.1)return y<.24?D:A;
        if(y<1.87&&abs(a-1.49)<.24&&abs(z)<.65)return B;
        if(r>2.23||abs(z)>.82)return null;
        if(r>1.87&&z>-.34)return r>2.10?T:A;
        if(r>1.87)return null;
        if(z>-.14)return D;
        double d=hypot(x-.5*rint(2*x),h-.5*rint(2*h));
        return d<.19&&r<1.78?z>-.61?C:d<.12?N:W:null;
    }

    static String pump(double x,double y,double z){
        double r=hypot(x,z);
        if(y<.62)return r<1.48?y<.26?D:G:null;
        if(y>4.45)return r<1.02&&y<4.76?A:null;
        if(y>2.0&&r<1.05+.07*cos(atan2(x,z)*24))
            return y<2.28||y>4.18?N:r>.85&&z>-.54?T:r<.47?C:r<.68?D:null;
        if(y<1.06&&r<1.21)return A;
        if(r<.24)return C;
        if(r<1.02&&r>.73&&cos(atan2(x,z)*6)>.7)return D;
        return null;
    }

    static String recuperator(double x,double y,double z){
        double a=abs(x),v=abs(z);
        if(y<.35&&a<2.18&&v<1.37)return N;
        if(abs(a-1.69)<.53&&v<.78&&y<4.5)
            return hypot(a-1.69,.65*z)<.5?y%1<.17?G:B:null;
        if(a<1.6&&v<1&&y>.41&&y<4.2){
            if(abs(y-2.3)>1.68||a>1.41)return A;
            if(y%.52<.14)return C;
            if(abs(z)<.89&&cos(18*x+signum(sin(y*6))*z*5)>.17)return T;
        }
        return null;
    }

    static String marine(double x,double y,double z){
        double a=abs(x),h=y-1.55,v=abs(z),r=hypot(h,z);
        if(a>2.47)return null;
        if(y<.32&&v<1.24)return N;
        if(r<.27)return G;
        if(a>1.2&&a<1.66&&v<.54&&h<.18)return h<-.5?D:B;
        if(abs(a-1.43)<.21&&r<.61)return A;
        if(a>.94)return null;
        if(r<1.27){
            if(a>.77)return r>1.02?G:B;
            if(r>1.11&&z>0)return A;
            if(r<.86)return cos(atan2(h,z)*18)>.12?C:D;
        }
        return null;
    }

    static String drum(double x,double y,double z){
        double h=y-1.54,r=hypot(x,h);
        if(abs(x)<1.81&&y<.46&&abs(z)<1.04)return D;
        if(abs(z)>.82||r>1.34)return null;
        if(z>-.28)return r>1.02?Y:V;
        if(r>1.13||r<.45)return A;
        if(cos(atan2(x,h)*8)>.56)return Y;
        return null;
    }

    static String fan(double x,double y,double z){
        double r=hypot(x,z);
        if(r>1.65||y>.89)return null;
        if(r>1.43)return y<.35?D:A;
        if(r<.37)return Y;
        if(y<.34&&(abs(x)<.11||abs(z)<.11))return D;
        return y>.26&&y<.59&&cos(atan2(x,z)*7+2*r)>.15?T:null;
    }
}
