package com.nucleolab.machine;

import static java.lang.Math.*;

/** One metre slices along the local z axis. Keep all moving clearances above the floor. */
final class SpectrometerSections {
    private SpectrometerSections() {}
    private static final String A="lab_alloy", C="lab_winding", B="lab_cobalt", D="lab_carbon",
            T="lab_teal", G="lab_brass", L="lab_signal", W="lab_ceramic", N="lab_navy";

    static String undulator(int i,double x,double y,double z) {
        if(abs(z)>.5)return null;
        double d=(i+z+.5)%4.5, u=abs(x), h=y-1.25, v=abs(h);
        boolean stand=abs(d-.75)<.18||abs(d-3.75)<.18;
        if(hypot(x,h)<.06)return G;
        if(stand&&y<.125&&u<.88)return D;
        if(stand&&x>.44&&x<.75&&h<.72)return B;
        if(stand&&h<-.5&&u<.44)return A;
        if(stand&&v>.47&&v<.66&&u<.69)return B;
        if(u<.48&&v>.255&&v<.49)return d<.125||d>4.375?D:W;
        if(u<.32&&v>.0625&&v<.28)
            return d<.125||d>4.375?G:((int)(d*4)+(h<0?1:0))%2==0?C:T;
        return null;
    }

    static String transport(int kind,double x,double y,double z){
        if(abs(z)>.5)return null;
        double h=y-1.25,u=abs(x),v=abs(h),w=abs(z),r=hypot(x,h);
        if(r<.1)return A;
        if(kind==0)return null;
        if(kind==1){
            if(w<.15&&u<.125&&h<0)return D;
            if(w<.25&&u<.34&&y<.125)return B;
            if(w<.125&&r<.21)return G;
            return null;
        }
        if(kind==2||kind==3){ // RF cryostat, flange with power coupler
            if(kind==3&&w<.22){
                if(r<.56)return D;
                if(u<.35&&h<0)return y<.125?N:A;
                if(x<0&&x>-.94&&v<.14)return C;
                if(abs(x+.86)<.09&&h>0&&h<.74)return T;
            }
            if(r<.48)return x<0&&v<.17?w<.32?G:A:B;
            return null;
        }
        if(kind==4){ // quadrupole
            if(r<.74&&w<.47){
                if(r>.6)return N;
                if(r<.23)return G;
                if(abs(u-v)>.12)return r>.44?B:C;
            }
            if(u<.36&&h<-.5&&w<.32)return y<.125?N:A;
        }
        if(kind==5){ // cut one side of the dipole return iron away
            if(x>.73&&x<1.13&&v<.77)return N;
            if(u<1.13&&v>.43&&v<.79)return D;
            if(u<.94&&v>.14&&v<.48)return u<.45?A:C;
            if(u<.86&&h<-.68&&w<.32)return y<.125?D:B;
        }
        if(kind==6){
            if(u>.32&&u<.55&&v<.5&&w<.18)return v>.45?T:G;
            if(u<.55&&h<.88&&w<.12&&v>.45)return B;
            if(u<.39&&v<.38&&w<.084)return L;
        }
        if(kind==7){
            if(r<.56&&w<.4)return w>.24?W:T;
            if(u<.165&&w<.165&&h<.96)return N;
            if(u<.26&&w<.24&&h>.84&&h<1.12)return G;
        }
        return null;
    }

    static String muon(double x,double y,double z){
        double r=hypot(x,z);
        if(r<.34&&y>1.05)return y<1.36?G:y<1.57?N:null;
        if(r>3.4||y>1.24)return null;
        if(x<0&&z<0&&y>.12){
            if(r<.46&&y<.94)return L;
            if(abs(x)>.13&&abs(z)>.13)return null;
        }
        if(r>3.16||y<.13)return A;
        if(y>1.1)return W;
        return y<.3?B:T;
    }

    static String tile(double x,double y,double z){
        double u=abs(x),v=abs(z);
        if(y<.375&&u<.38&&v<.38)return y<.125?D:A;
        if(y<.5)return T;
        if(y<.57)return u>.39||v>.39?G:W;
        if(hypot(x,z)<.125&&y<.75)return N;
        return null;
    }

    static String waterCell(double x,double y,double z){
        double u=abs(x),v=abs(z),r=hypot(x,z);
        if(y<.13)return D;
        double second=hypot(x+1,z);
        if(second<.19&&y<.32)return G;
        if(hypot(second,y-.3125)<.16)return L;
        if(r<.35&&y<.385)return G;
        if(hypot(r,y-.375)<.33)return L;
        if(max(u,v)>2.38&&y<4.63){
            if((x<0&&v<2.2||z<0&&u<2.2)&&y>.25&&y<4.375)return null;
            return y>4.375?W:N;
        }
        // Open corner, exposing the submerged PMT and the light-tight dividers.
        if(x<.5&&z<.5)return null;
        if(y<4.625)return y>4.375?T:B;
        return null;
    }
}
