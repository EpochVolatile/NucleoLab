package com.nucleolab.machine;

import static java.lang.Math.*;

/** Cut planes face -Z. Dimensions in blocks, measured from the top of the floor. */
final class ClassroomSections {
    private ClassroomSections() {}
    private static final String A="lab_alloy",D="lab_carbon",W="lab_ceramic",C="lab_winding",
            V="lab_vent",B="lab_cobalt",T="lab_teal",Y="lab_amber",G="lab_brass",
            L="lab_signal",N="lab_navy";

    static String mri(double x,double y,double z) {
        double r=hypot(x,y-1.06), a=abs(x);
        if(abs(z)<.94 && r<1.035 && r>.345) {
            if(r<.45)return z<-.78?L:N;
            if(r<.51||r>.88&&r<.94)return T;
            if(z<-.82&&x>.44&&y>1.03&&y<1.23)return D;
            if(y>1.68&&x<-.12&&z>-.68&&z<.63)return r>.73?A:C;
            return abs(z)<.57?A:W;
        }
        if(abs(z)<.86&&y<.39&&a<.8)return y<.13?D:B;
        if(z<.42&&z> -2.74&&a<.29&&y>.71&&y<.86)return y>.8?W:T;
        if(z< -1.1&&z> -2.52&&a<.23&&y<=.72)return y<.14?N:y<.28?A:W;
        return null;
    }

    static String sphere(double x,double y,double z){
        double v=y-2.55,r=sqrt(x*x+v*v+z*z);
        if(r<1.37&&r>1.19&&(z>=0||abs(x)>.8||v<-.75))return abs(v)<.14?G:T;
        if(r>1.69&&r<1.89&&(z>0||abs(x)>1.34))return A;
        if(r>2.02&&r<2.24&&(z>=0||abs(x)>1.61)){
            double phi=atan2(z,x);
            if(abs(sin(10*phi))<.55&&abs(sin(v*5))<.56)return L;
            return abs(v)<.17?C:N;
        }
        if(hypot(x,z)<.23&&v>1.24)return G;
        if(abs(abs(x)-.87)<.085&&abs(z)<.09&&v>.8)return A;
        if(y<.68&&hypot(x,z)<1.14)return y<.22?D:B;
        return null;
    }

    static String torus(double x,double y,double z){
        double q=hypot(x,z),r=hypot(q-1.52,y-1.72);
        if(q<.53)return y%.5<.13?G:N;
        if(r<1.03 && abs(cos(7*atan2(z,x)))>.79 && (z>=0||abs(x)>1.05))
            return r>.81?C:D;
        if(r<.69&&r>.45&&(z>=0||abs(x)>1.1))return A;
        if(q>1.16&&q<1.91&&y<.92&&(y<.19||abs(sin(4*atan2(z,x)))<.26))return B;
        return null;
    }

    static String gun(double x,double y,double z){
        if(y<.2)return D;
        if(y<1.4&&abs(x)<.2&&abs(z)<.2)return A;
        if(y<1.41&&y>1.2)return C;
        if(y>1.36&&y<2.1){
            double r=hypot(abs(x)-.23,abs(y-1.72)-.17);
            if(r<.16)return z<-.3?N:z>.3?G:T;
        }
        return null;
    }

    static String column(double x,double y,double z) {
        double r=hypot(x,z);
        if(r>.89)return null;
        if(y<.24)return D;
        if(y>4.46)return r<.51?T:null;
        if(y>4.19)return r<.72?A:null;
        if(y% .57 <.14)return G;
        if(z<0&&abs(x)<.51){
            if(abs(x)<.23)return T;
            return y%.57<.28?C:null;
        }
        return r>.68?W:N;
    }

    static String vessel(double x,double y,double z,boolean vacuum){
        // Horizontal chamber with a cutaway shutter, or opposing FRC formation banks.
        double a=abs(x),r=hypot(y-1.77,z);
        if(a>3.24)return null;
        if(y<1.5&&abs(a-2.23)<.27&&abs(z)<1.04)return y<.21?D:A;
        if(vacuum){
            if(a>3)return r<1.15?T:null;
            if(r>1.41||r<1.08||z<0&&a<1.72&&y<2.75)return null;
            if(a>2.69||a%1<.16)return G;
            return r<1.24?N:A;
        }
        double radius=a>2.24?1.24:a>1.19?.71:.87;
        if(a>3.02&&r<1.12)return r<.44?L:V;
        if(a<1.05&&z<0&&y>1.21&&y<2.25)return null;
        if(r<radius-.22 || r>radius+.15)return null;
        if(a<1.2)return a>.94?B:r<radius?T:A;
        if(a<2.23)return a%.39<.23?C:D;
        return x<0?B:Y;
    }

    static String neck(double x,double y,double z){
        double r=hypot(x,z);
        if(r<.16||r<.35&&(y<.22||y>1.76))return y>1.72?G:A;
        if(y>.88&&y<1.13&&x>0&&abs(z)<.11)return T;
        return null;
    }

    static String riser(double x,double y,double z){
        double r=hypot(x,z);
        if(r>.45)return null;
        if(y<.27||y>3.74)return D;
        if(y%1<.18)return G;
        if(r<.26)return B;
        return z<-.12&&abs(x)<.26?null:A;
    }
}
