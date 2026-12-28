package com.nucleolab.machine;

import static java.lang.Math.*;

/** Sectioned teaching models and exposed transfer mechanisms. Coordinates in metres. */
final class BeamExhibits {
    private BeamExhibits(){}
    private static final String A="lab_alloy", C="lab_winding", B="lab_cobalt", D="lab_carbon",
            T="lab_teal", G="lab_brass", L="lab_signal", W="lab_ceramic", N="lab_navy";

    static String sextant(double x,double y,double z){
        double r=hypot(x,z), a=abs(IEEEremainder(atan2(z,x),PI/3));
        if(r>2.42)return null;
        if(y<.25&&r<2.26)return N;
        if(r<.44&&y<1.44)return y>1.29?L:G;
        if(y<.64)return r<2.25?A:null;
        if(abs(y-1.05)<.08&&r<2.28)return T;
        if(a>.37||r<.68)return null;
        if(r>2.03&&y<2)return B;
        if(y<.93||y>1.18&&y<1.56)return C;
        if(y>1.55&&y<1.94)return W;
        return null;
    }

    static String tandem(double x,double y,double z){
        double h=y-1.56,r=hypot(h,z),u=abs(x),d=hypot(r,max(0,u-2.1));
        if(abs(u-1.7)<.23&&y<1.29&&abs(z)<.73)return y<.22?D:N;
        if(d>.97)return null;
        if(z<0&&abs(h)<.57&&u<1.82){
            if(r<.14)return T;
            if(u<.4&&r<.48)return G;
            if(r<.39&&u%.375<.12)return W;
            return null;
        }
        return u<1.9?u%.625<.12?N:A:u<2.1?C:B;
    }

    static String waterTarget(double x,double y,double z){
        double r=hypot(x,z);
        if(r>2.44)return null;
        if(y<.375)return D;
        if(y>3.56&&y<4.24&&r<1.68)return y>4?G:W;
        if(y>3.56)return null;
        if(z<0&&abs(x)<1.51&&y<2.84){
            if(r<.46&&y<2.25)return y<.87?G:L;
            if(r>.99&&r<1.32)return T;
            return null;
        }
        return y>3.12?A:y>2.75||y<.68?T:abs(IEEEremainder(atan2(z,x),PI/6))<.07?C:W;
    }

    static String targetColumn(double x,double y,double z){
        double r=hypot(x,z);
        if(r>2.36)return null;
        if(y<.375)return N;
        if(r<.36&&y<7.75)return y>7.35?L:y<3.34?G:T;
        if(y>5.72)return r<.86&&y<6.56?D:null;
        if(z<0&&abs(x)<1.8&&y<5.16){
            if(abs(r-1.05)<.19&&y<4.38)return y>4?C:B;
            if(abs(z+1.92)<.14&&abs(x)<.19&&y<1.53)return G;
            return null;
        }
        if(r<1.68)return N;
        return y%1.75<.26?D:y>4.94?G:r>2.14?A:C;
    }

    static String g2(double x,double y,double z){
        double r=hypot(x,z),a=atan2(z,x);
        if(r<2.32||r>4.33)return null;
        if(y<.32&&r>2.74&&abs(IEEEremainder(a,PI/6))<.19)return D;
        if(r<2.8&&abs(IEEEremainder(a,PI/12))<.08&&y<1.26)
            return y<.7?N:r<2.48?T:W;
        if(r>4.03&&y>.31&&y<2.15)return B;
        if(r>2.86&&y>.31&&y<2.16){
            if(y<.68||y>1.8&&z>-.8)return abs(IEEEremainder(a,PI/6))<.033?N:A;
            if(r>3.66&&(abs(y-.8)<.125||abs(y-1.66)<.125))return C;
            if(abs(r-3.49)<.09&&abs(y-1.24)<.14)return G;
        }
        return null;
    }

    static String suspension(double x,double y,double z){
        double u=abs(x), v=abs(z);
        if(u>.46||v>.45)return null;
        if(y<.16||y>3.8)return N;
        if(u>.35&&v<.28)return A;
        if(y>1.8&&abs(y% .62-.22)<.12&&u<.32&&v<.25)return y<2.5?C:D;
        if(y>.92&&abs(u-.22)<.044&&v<.11)return G;
        if(hypot(x,y-1.08)<.29&&v<.14)return z<-.07?L:T;
        return null;
    }

    static String port(double x,double y,double z){
        double h=y-1.32,r=hypot(h,x),v=abs(z);
        if(v>.5||abs(x)>.5)return null;
        if(y<.22||v<.18&&abs(x)<.13&&h<0)return D;
        if(r<.34)return v<.25?r<.14?L:C:r<.17?T:v>.4?G:N;
        if(abs(x-.32)<.09&&h<.73&&v<.12)return A;
        if(hypot(x-.31,h-.72)<.16&&v<.17)return B;
        return null;
    }

    static String kicker(double x,double y,double z){
        double h=y-1.45,u=abs(x),v=abs(z);
        if(u>.48||v>1.5)return null;
        if(y<.17)return N;
        if(abs(v-1)<.18&&h<-.38&&u<.31)return A;
        if(abs(h)<.11&&u<.11)return G;
        if(abs(h)>.13&&abs(h)<.42&&u<.44)return v%.375<.09?B:C;
        if(x>.24&&abs(h)<.48)return D;
        if(h>.41&&h<.73&&v<.48&&u<.22)return T;
        return null;
    }

    static String halo(double x,double y,double z){
        double r=hypot(x,z);
        if(y<.25&&r<1.75)return N;
        if(y>3.09)return r<1.14&&y<3.5?G:null;
        if(r>1.66||y>.5&&y<2.5&&z<0&&abs(x)<1.16)return null;
        return y<.52||y>2.6?W:r>1.39?B:abs(IEEEremainder(atan2(z,x),PI/5))<.18?C:T;
    }

    static String barrel(double x,double y,double z){
        double r=hypot(x,y-2.04),v=abs(z),u=abs(x);
        if(v>1.72)return null;
        if(abs(u-1.2)<.25&&y<1.25)return N;
        if(r>1.92||r<.38)return null;
        if(v>1.48)return r>1.68?W:r>1.32?B:r>.95?C:r>.68?G:T;
        if(y>2.54&&x<-.19)return null;
        return r>1.47?v<.31?N:B:r>1.12?C:r>.87?W:T;
    }

    static String ruler(double x,double y,double z){
        if(abs(z)>.13||abs(x)>.34)return null;
        if(y<.13)return D;
        if(abs(x)>.12&&y%1>.13&&!(x<0&&y%.5<.09))return null;
        return y%1<.13?G:y%.5<.09?T:W;
    }
}
