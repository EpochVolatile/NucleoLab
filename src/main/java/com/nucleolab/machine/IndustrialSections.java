package com.nucleolab.machine;

import static java.lang.Math.*;

/** Display sections in metres. Service cutaways and colour bands are museum features. */
final class IndustrialSections {
    private IndustrialSections() {}
    private static final String A="lab_alloy", C="lab_winding", B="lab_cobalt", D="lab_carbon",
            T="lab_teal", G="lab_brass", L="lab_signal", W="lab_ceramic", Y="lab_amber",
            V="lab_vent", N="lab_navy";

    static String evaporator(double radius,double x,double y,double z) {
        double r=hypot(x,z);
        if(r>radius)return null;
        boolean large=radius>5;
        String trim=large?T:B;
        if(y<1)return r>radius-.5?D:A;
        if(y>=36){
            // Two different heads with a concentric service hatch.
            if(r<1.12)return y>38.5?G:V;
            double roof=large?38-.34*r:36+2*sqrt(1-r*r/(radius*radius));
            return y<roof?y>roof-.5?W:A:null;
        }
        double phase=(y-1)%5;
        if(r>=radius-.5){
            if(y>2 && y<35 && z<0 && abs(x)<radius*.57 && phase>.48)return null;
            if(phase<.5)return trim;
            if(abs(x)<.3||abs(z)<.3)return V;
            return y<2?D:W;
        }
        if(phase<.5)return r>radius-1?G:A;
        if(phase<1 && r>radius-1.25)return T;
        // Seven stacked trays, with enlarged vertical tube bundles visible through the cut.
        if(z>-.65&&z<.4&&abs(x)<radius*.77&&abs(IEEEremainder(x,1))<.27)
            return phase>4.4||phase<1.15?G:large?C:A;
        if(r>radius-1&&z>0)return N;
        return null;
    }

    static String historical(boolean wide,double x,double y,double z){
        double r=hypot(x,z),radius=wide?1.83:1.68;
        if(y>=36.5||r>radius)return null;
        if(y<.5)return D;
        if(y>34.75){
            if(r<.47)return y>36.2?G:V;
            return y<34.75+1.38*sqrt(1-r*r/(radius*radius))?wide?C:T:null;
        }
        if(y<2)return r<radius-.38?null:V;
        if(y>34)return wide?G:T;
        if(y%5.5<.32)return r>radius-.31?wide?C:B:D;
        if(z<0 && abs(x)<.84 && y<14 && y>3)return null;
        if(r>radius-.3)return abs(x)<.15?A:wide?W:A;
        return r>radius-.5?N:null;
    }

    static String column(double x,double y,double z){
        double r=hypot(x,z);
        if(r>1.06)return null;
        if(y<.37||y>6.56)return r>.9?T:V;
        if(r<.19)return y%1<.25?G:C;
        if(r<.5)return y%1<.125?A:null;
        if(r<.72)return null;
        if(y<1||y>6)return r>.91?A:B;
        if(z<0&&abs(x)<.62)return null;
        return y%1<.19?T:r<.88?N:W;
    }

    static String engine(double x,double y,double z){
        double r=hypot(x,z);
        if(r>1.30||y>6.91)return null;
        if(y<2.62){
            double bell=.32+.96*pow(abs(1-y/1.94),1.36);
            if(y<.15)bell=1.30;
            if(r>bell||r<bell-.24)return null;
            return y<.15||abs(y-1.94)<.12?G:r<bell-.13?D:V;
        }
        if(y<3.08)return r<.85?C:null;
        if(y>5.78){
            if(r<.4)return y>6.48?V:A;
            if(r<.82&&y<6.21)return B;
            return abs(r-.97)<.13&&abs(sin(4*atan2(z,x)))<.46?G:null;
        }
        if(y<3.36||y>5.49)return r>1.05?N:A;
        return r<1.17?abs(sin(8*atan2(z,x)))<.36?A:y<3.73?T:W:null;
    }

    static String duct(double x,double y,double z){
        if(abs(x)>1.52||z< -1.48||z>3.45)return null;
        double depth=1.85-sqrt(max(0,1.55*1.55-pow(min(0,z-0.07),2)));
        if(abs(x)>1.22)return y<1.7?y>1.4?Y:V:null;
        if(y<depth)return y>depth-.2?A:D;
        return null;
    }

    static String exchanger(double x,double y,double z){
        double u=abs(x),v=abs(z),r=hypot(z,y-1.5);
        if(u>3.35)return null;
        if(u>2.62)return hypot(u-2.62,r)<.73?A:null;
        if(r<.98&&abs(u-2.42)<.17)return B;
        if(r<.82){
            if(z<0&&abs(y-1.5)<.43&&u<1.85){
                if(z<-.29)return null;
                return abs(IEEEremainder(y-.12,.375))<.105?C:null;
            }
            return r>.65?T:D;
        }
        if(abs(u-1.65)<.27&&y<1.36&&v<.75)return y<.23?N:A;
        return abs(u-2.08)<.25&&v<.22&&y>2&&y<2.73?y>2.5?G:V:null;
    }

    static String cask(double x,double y,double z){
        double r=hypot(x,z);
        if(r>1.4)return null;
        if(y<.5||y>3.5)return r>1.19?D:y>3.75?A:G;
        return r<1.13?y<1||y>3?Y:V:abs(sin(8*atan2(z,x)))<.48?A:null;
    }

    static String balance(double x,double y,double z){
        double a=abs(x);
        if(abs(z)>.46||a>.67)return null;
        if(y<.23)return N;
        if(y<.47)return a>.45?T:A;
        if(y>.84)return a<.32?V:null;
        if(abs(a-.19)<.072&&abs(z)<.27)return C;
        if(abs(z)<.09&&y>.59&&y<.74)return a>.47?G:A;
        return null;
    }

    static String sample(int kind,double x,double y,double z){
        double a=abs(x),v=abs(z);
        if(a>1.48||v>.47)return null;
        if(y<.84){
            if(y>.68)return kind==0?G:kind==1?B:kind==2?T:A;
            return abs(a-1.04)<.19?y<.17?V:N:null;
        }
        if(kind==0){ // Twin remote manipulators and a recessed coupon.
            if(a<.34&&v<.25&&y<1.04)return C;
            if(y>2.54&&y<2.82)return D;
            if(y<2.54&&y>1.32&&abs(a-(.36+.5*(y-1.32)))<.12&&v<.15)return y<1.54?G:A;
            if(abs(a-.88)<.22&&y>2.22&&y<2.56&&v<.26)return Y;
            if(a>1.31&&y<2.59)return V;
        }else if(kind==1){ // Sample carousel and an upright spectrum head.
            if(hypot(x+.51,z)<.46&&y<1.1)return V;
            if(abs(x+.51)<.43&&abs(IEEEremainder(x+.5,.33))<.09&&v<.12&&y<1.41)return y>1.28?G:T;
            if(abs(x-.66)<.34&&v<.34&&y<2.02)return y<1.25?N:z<-.21?L:B;
        }else if(kind==2){ // Bedding, separate rock core and a hand lens.
            if(x<-.16&&y<1.58+.19*sin(5*x))return y<1.13?D:y<1.31?G:C;
            if(abs(x-.19)<.16&&v<.16&&y<1.7)return y%.29<.14?A:C;
            double ring=hypot(x-.83,y-1.66);
            if(ring>.29&&ring<.44&&v<.13)return T;
            if(abs(x-.83)<.09&&v<.11&&y<1.31)return A;
        }else{ // Open inspection C-frame, probe above the test coupon.
            if(y<1.04)return a<.53?T:D;
            if(x<-.88&&y<2.37||x<.48&&y>2.04&&y<2.37)return V;
            if(hypot(x,z)<.26&&y<2.07&&y>1.31)return y<1.48?G:A;
            if(x>.76&&y<1.41)return y>1.28?L:B;
        }
        return null;
    }
}
