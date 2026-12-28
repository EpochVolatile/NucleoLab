package com.nucleolab.machine;

import static java.lang.Math.*;

/** Pixel sections sampled in metres. The fronts of the cutaways face negative local z. */
final class ArchiveSections {
    private ArchiveSections(){}
    private static final String A="lab_alloy",D="lab_carbon",W="lab_ceramic",C="lab_winding",
            V="lab_vent",B="lab_cobalt",T="lab_teal",Y="lab_amber",G="lab_brass",
            L="lab_signal",N="lab_navy";

    static String camera(double x,double y,double z) {
        double r=hypot(x,y-1.13);
        if(z<-.46 && r<.47 && z>-1.15) {
            if(r>.385)return z<-.99?G:N;
            if(z>-.86)return r<.29?T:B;
            return null;
        }
        if(abs(x)<.6&&y>.68&&y<1.54&&abs(z)<.55)return y>1.4?A:V;
        for(int s:new int[]{-1,1})if(hypot(x-.32*s,y-1.78)<.32&&abs(z)<.24)
            return hypot(x-.32*s,y-1.78)<.11?G:D;
        if(y<.7&&abs(z)<.33&&abs(x)<.22+.39*(.7-y))return y>.55?G:A;
        return null;
    }

    static String vessel(double x,double y,double z){
        double r=hypot(x,z);
        if(r>1.85)return null;
        if(y<.4||y>3.7)return r<1.45?A:D;
        if(z<0&&abs(x)<1.2)return null;
        if(r>1.58)return y%1<.25?G:W;
        if(r>1.37)return y<.75?B:T;
        if(y<.78)return C;
        return null;
    }

    static String gravity(boolean upper,double x,double y,double z){
        double a=abs(x),v=abs(z),r=hypot(x,z);
        if(a>.82||v>.46)return null;
        if(y<.75)return y<.12?D:a>.62?A:upper?N:V;
        if(y<.89)return upper?G:T;
        double h=upper?2-y:y-.875;
        if(r<.32&&h>0&&h<1.12)return h<.15?C:h<.28?G:h<.8?W:upper?B:N;
        if(a>.55&&y<1.81&&v<.1)return y>1.6?L:A;
        return null;
    }

    // Room-temperature vacuum flange and enlarged five-cell electrode insert.
    static String trap(double x,double y,double z) {
        double r=hypot(x,z),q=y-.77;
        if(abs(x)>1.29||abs(z)>.72)return null;
        if(q<0)return bench(x,y,z);
        if(r<.7&&(q<.21||q>1.95&&q<2.16))
            return r>.51&&cos(10*atan2(z,x))>.47?D:A;
        if(r<.33&&q<2)return q%.35<.1?D:q%.35<.27?G:C;
        if(r>.50&&r<.59&&q<2&&(z>=0||abs(x)>.42))return y% .25<.065?A:B;
        if(abs(abs(x)-.89)<.115&&abs(z)<.16&&q<2.12)return q>1.94?C:V;
        if(y<1.62&&y>1.35&&abs(z)<.14&&x>.48)return x>1.1?G:T;
        return null;
    }
    private static String bench(double x,double y,double z) {
        if(y>.63)return A;
        return abs(x)>1&&abs(z)>.37?y<.12?D:V:null;
    }

    static String dewar(double x,double y,double z) {
        double a=abs(x),v=abs(z),r=hypot(x,z);
        if(a>1.19||v>.69)return null;
        if(y<.18)return D;
        if(a>.93&&v<.15&&y<2.72||y>2.56&&y<2.75&&v<.22)return G;
        if(r<.62&&y>.37&&y<2.18) {
            if(y>2||y<.5)return y>2?A:V;
            if(z>0||a>.23) {
                if(r>.49)return A;
                if(r>.32&&r<.415)return T;
                if(r>.19&&r<.27)return B;
            }
            if(r<.13)return y<.76?C:y<.89?G:y<1?W:T;
        }
        if(r<.16&&y>=2.18&&y<2.6)return D;
        if(y<1.02&&y>.61&&a>.62&&v<.2)return a>.9?V:N;
        return null;
    }

    static String generator(double x,double y,double z){
        double r=hypot(x,z),a=abs(x),v=abs(z);
        if(a>.76||v>1.16)return null;
        if(y<.29&&abs(v-.82)<.16&&a>.51)return D;
        if(y>.24&&y<.45)return v>.94?Y:V;
        if(z>.95&&y<1.09&&(a>.6||y>.98))return G;
        if(v<.63&&a>.57&&y<.62&&y>.44)return C;
        if(r<.27&&y<.63&&y>.44)return A;
        // 0.64 m fin span, 0.66 m tall. Eight radial fins, stepped hatch.
        if(r<.32&&y>=.625&&y<1.285){
            if(r<.16)return y>1.19||y<.75?G:N;
            if(min(min(a,v),abs(a-v)/sqrt(2))<.038)return y>1.19?A:W;
        }
        return null;
    }

    static String telescope(double x,double y,double z){
        double a=abs(x),v=abs(z);
        if(y<.19&&a<.88&&v<1.28)return a>.72?D:A;
        if(a>.60&&a<.76&&v<.13&&y<1.46)return y>1.17?G:V;
        double r=hypot(y-1.27,z);
        if(a>.48&&a<.61&&r>.55&&r<.66)
            return cos(24*atan2(y-1.27,z))>.49?G:N;
        double u=.866*z+.5*(y-1.27),h=.866*(y-1.27)-.5*z;
        if(abs(u)>1.05||abs(h)>.56||a>.54)return null;
        if(a>.4&&abs(h)>.41)return V;
        if(abs(IEEEremainder(u,.91))<.095){
            if(a>.4||abs(h)>.4)return u<-.45?G:u>.45?B:T;
            return abs(IEEEremainder(x,.13))<.036?W:A;
        }
        return null;
    }

    static String strata(double x,double y,double z){
        if(abs(z)>.89||abs(x)>1.48)return null;
        double base=.48+.12*x+.16*z,thickness=.44-.14*abs(x);
        if(y<base)return y>base-.16?C:G;
        if(y<base+thickness)return D;
        if(y<base+thickness+.37+.13*z)return y<base+thickness+.12?V:Y;
        return null;
    }
    static String desk(double x,double y,double z){
        if(abs(x)>1.39||abs(z)>.7)return null;
        if(y<.77)return bench(x,y,z);
        if(z<-.13&&y<.86)return cos(18*x)>.45?G:D;
        if(z<-.04||y>1.54)return null;
        double r=hypot(IEEEremainder(x,.86),y-1.2);
        if(r<.29&&z<.19)return r>.235?G:abs(IEEEremainder(x,.86)-.46*(y-1.2))<.05?D:W;
        return N;
    }

    static String bowl(double x,double y,double z){
        double r=hypot(x/(x<0?.94:.76),z/.68);
        if(abs(x)>1.29||abs(z)>.77)return null;
        if(y<.77)return bench(x,y,z);
        if(y<1.34&&r<1.07){
            double floor=.79+.49*r*r;
            if(y<floor)return V;
            if(y<floor+.09)return cos(22*atan2(z,x))>.1?C:G;
        }
        if(abs(x+1.09)<.11&&abs(z)<.16&&y<2.19)return A;
        if(x>-1.12&&x<.16&&y>2&&y<2.18&&abs(z)<.15)return D;
        if(hypot(x,z)<.16&&y>1.29&&y<2)return y<1.44?G:A;
        return null;
    }
    static String guide(double x,double y,double z){
        double r=hypot(y-1.16,z);
        if(r<.15)return abs(x)>1.33?G:A;
        if(r<.29&&abs(IEEEremainder(x-.5,1))<.09)return r>.21?N:C;
        if(y<1.05&&abs(z)<.18&&abs(abs(x)-1)<.13)return y<.2?D:T;
        return null;
    }
    static String detector(double x,double y,double z){
        double a=abs(x),r=hypot(x,z);
        if(y<.31&&a<1.19&&abs(z)<.85)return V;
        if(a>.9&&a<1.09&&abs(z)<.14&&y<2.94)return y%1<.1?G:A;
        if(y>.32&&y<2.82&&r<.81){
            if(y<.51||y>2.63)return N;
            if(r<.1)return L;
            if(r<.31)return y% .38<.21?C:G;
            if(z<0&&a<.51)return null;
            if(r>.66)return y% .36<.12?T:V;
            return cos(14*atan2(z,x))>.35?B:A;
        }
        return null;
    }

    static String microscope(double x,double y,double z){
        double a=abs(x),v=abs(z),r=hypot(x,z);
        if(a>1.31||v>.75)return null;
        if(y<.77)return bench(x,y,z);
        if(y<.93&&a<.94&&v<.55)return v>.34?V:A;
        if(a<.53&&v<.35&&y<1.04)return D;
        if(r<.32&&y<1.16)return r>.25?T:G;
        if(z>.37&&a<.16&&y<2.22)return N;
        if(y>1.19&&y<2.22&&r<.25)return y<1.33?G:y>1.96?B:W;
        if(y>1.83&&y<2.05&&z>0&&a<.15)return A;
        if(hypot(y-1.75,z)<.13&&x>0&&x<.66)return V;
        if(x>.6&&x<1.18&&v<.24&&y>1.49&&y<1.98)return z<-.12?T:D;
        if(x<-1&&y<1.13)return y>1?T:N;
        return null;
    }

    // A folded path on a breadboard. The VUV colour is a diagram convention.
    static String optics(boolean clock,double x,double y,double z) {
        if(abs(x)>1.45||abs(z)>1.06)return null;
        if(y<.77)return bench(x,y,z);
        if(y<.91)return cos(24*x)>.5&&cos(24*z)>.4?V:A;
        double a=abs(x),v=abs(z);
        if(clock&&x<-.85&&hypot(y-1.18,z)<.19)return a>1.22?T:V;
        if(clock&&x>.34&&x<.91&&v<.23&&y<1.36)return y>1.13?T:G;
        if(abs(a-.95)<.16&&abs(v-.62)<.16&&y<1.49)return y<1.09?D:y>1.37?G:W;
        if(!clock&&abs(x+z)<.09&&hypot(x,z)<.29&&y<1.51)return y>1.09?T:D;
        if(abs(y-1.22)<.044&&a<1&&v<.68)
            if(clock?(abs(v-.62)<.04||abs(a-.95)<.04||v<.04):(a<.04||v<.04))return clock?B:C;
        if(!clock&&hypot(y-1.22,z)<.17&&x>.83)return a>1.12?G:A;
        return null;
    }

    static String mirror(double x,double y,double z){
        double a=abs(x),v=abs(z),r=hypot(x,y-1.1);
        if(a>.78||v>.57)return null;
        if(y<.2)return D;
        if(y>2.17)return null;
        if(y>1.97||a>.56&&v<.23)return B;
        if(r<.17&&v<.1)return z<0?T:W;
        if(r<.25&&v<.12)return G;
        if(abs(a-.16)<.05&&v<.066&&y>1.19)return A;
        if(a<.4&&v<.22&&y>1.48&&y<1.89)return y<1.66?V:A;
        return null;
    }
    static String selector(double x,double y,double z){
        if(abs(x)>1.42||abs(z)>.62)return null;
        if(y<.77)return bench(x,y,z);
        if(y<.94)return abs(z)<.22?A:V;
        double a=abs(IEEEremainder(x,.86));
        if(hypot(a,y-1.34)<.19&&abs(z)<.14)return abs(x)<.39?T:B;
        if(hypot(a,y-1.34)<.31&&abs(z)<.17)return G;
        if(y<1.34&&a<.12&&abs(z)<.12)return D;
        return null;
    }
}
