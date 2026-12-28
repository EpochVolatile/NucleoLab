package com.nucleolab.machine;

import static java.lang.Math.*;

/** Walk-up cutaways. Distances in metres, +y from the gallery floor. */
final class BeamInstruments {
    private BeamInstruments() {}
    private static final String A="lab_alloy", C="lab_winding", B="lab_cobalt", D="lab_carbon",
            T="lab_teal", G="lab_brass", L="lab_signal", W="lab_ceramic", N="lab_navy";

    // 3 m optical bench. The pixel model, pick outline and solid area all use this section.
    static String bench(int kind,double x,double y,double z){
        double u=abs(x), v=abs(z), h=y-1.375, r=hypot(z,h);
        if(u>1.4375||v>.45)return null;
        if(y<.875){
            if(y>.75)return v>.375?N:W;
            if(abs(u-1)<.18&&v<.32)return y<.125||y>.625?D:A;
            if(y>.25&&y<.375&&u<1&&v<.125)return T;
            if(x<-.2&&x>-.8&&v<.3125&&y>.375)return z<-.25&&y>.56?L:B;
            return null;
        }
        switch(kind){
            case 0 -> { // KB mirror assembly
                if(u<.25&&h<.18&&v<.25)return h<0?B:h<.1?A:L;
                if(u>.42&&abs(h-(u-.6)*.3)<.095&&v<.25)return x<0?C:G;
                if(u>.75&&u<1.25&&v<.13&&h<0)return D;
            }
            case 1 -> {
                if(u<.775&&v<.31){
                    if(abs(h)>.36&&abs(h)<.5)return N;
                    if(abs(h)<.41&&u>.575)return C;
                    if(hypot(x,z)<abs(h)*.7+.07&&abs(h)<.42)return abs(h)<.14?L:A;
                }
                if(x<-.9&&h<.375&&v<.25)return h>.19?G:D;
            }
            case 2 -> {
                if(hypot(x+.4,z)<.35&&h<-.125)return h<-.25?D:C;
                if(hypot(x+.4,z)<.16&&h<.32)return T;
                if(abs(x-.86)<.16&&h<.56)return x<.8&&abs(h)<.4&&v<.36?L:N;
                if(x<-1&&h<.2&&v<.2)return G;
            }
            case 3 -> {
                if(x<.05&&x>-.8&&r<.07-.4*x)return x<-.45?T:G;
                if(x<-.55&&x>-1&&h<0&&v<.25)return N;
                if(abs(x-.45-h)<.1&&v<.1&&h>0&&h<.56)return W;
                if(abs(x-1)<.14&&v<.15&&h<.68)return B;
                if(hypot(x-.25,z)<.18&&h<.1)return h<-.15?A:L;
                if(x>.5&&x<1&&abs(h-.56)<.09&&v<.125)return T;
            }
            case 4 -> {
                if(abs(x+.42)<.1&&h<1.28&&v<.2)return N;
                if(x>-.4&&x<.41&&abs(h-1.15)<.1&&v<.18)return B;
                if(hypot(x-.25,z)<.21&&h>0&&h<1.25)return h<.16?G:h% .375<.1?D:W;
                if(u<.76&&v<.31&&h<-.06)return h<-.25?A:T;
            }
            case 5 -> {
                if(u<.84&&v<.31&&(h<-.25||abs(h-.94)<.13))return B;
                if(abs(u-.625)<.1&&v<.125&&h<1)return A;
                if(u<.2&&v<.2&&h<.9&&(h<.06||h>.6))return D;
                if(u<.07&&v<.07&&h<.8)return C;
            }
            case 6 -> {
                if(abs(h+.35*x)<.11&&u<.46&&v<.31)return T;
                if(abs(h-.65*x)<.15&&x>.35&&x<1.31&&v<.25)return x>1?G:W;
                if(abs(x-1.18)<.08&&v<.13&&h<.8||u<.16&&h<0&&v<.18)return N;
                if(x<-.6&&r<.22)return x<-1?B:C;
                if(x<-1&&h<0&&v<.125)return D;
            }
            case 7 -> {
                if(abs(x-1)<.16&&h<.51)return x<.93&&v<.36&&abs(h)<.36?T:N;
                if(abs(x+.85)<.1&&h<.32&&v<.32&&r>.095)return G;
                if(u<.15&&v<.125&&h<.12)return h<0?B:L;
            }
            case 8 -> {
                double d=hypot(x-.34,h-.25);
                if(d<.675&&d>.31&&h>.125&&v<.34)return d>.54?A:C;
                if(abs(h-.16)<.15&&v<.19&&x>-.95&&x<.45)return T;
                if((abs(x+.8)<.18||abs(x-.8)<.18)&&v<.2&&h<.28)return D;
            }
            case 9 -> {
                if(x>-.65&&r<.32)return x<-.5||x>1.2?N:(x+.65)%.5<.1?C:A;
                if(x<-1&&h<.18&&v<.13)return h<-.13?D:L;
                if(abs(x-.4)<.72&&h<0&&v<.12)return B;
            }
            case 10 -> {
                if(u<.38&&v<.29&&h<.4)return u<.26&&abs(h)<.24?T:W;
                if(abs(h-.23)<.08&&u<1.1&&v<.1)return C;
                if(abs(u-1)<.14&&v<.18&&h<.48)return h>.31?G:B;
            }
            case 11 -> {
                double d=hypot(x,h+.55);
                if(d<1.35&&d>1.05&&v<.26)return d>1.225?N:cos(atan2(h+.55,x)*18)>-.4?T:G;
                if(u<.23&&h<.14&&v<.26)return h<-.06?B:L;
            }
            case 12 -> {
                if(u>.32&&u<1.28&&v<.23&&abs(h)<.23)return u<.47||u>1.12?G:T;
                if(abs(u-.8)<.1&&v<.19&&h<0)return N;
                if(u<.11&&v<.15&&h<.28)return h<-.1?D:L;
            }
            case 13 -> {
                if(abs(h-.5*x)<.075&&x>0&&x<1.26&&v<.105)return C;
                if(abs(h+.5*x)<.075&&x<0&&x>-1.26&&v<.105)return T;
                if(abs(u-1.16)<.19&&h<.72&&v<.24)return h>.4?B:D;
                if(u<.2&&v<.16&&h<.08)return h<-.15?W:L;
            }
        }
        return null;
    }

    // Floor-standing readout, chopper or sample assembly. Keep the through aisle open.
    static String upright(int kind,double x,double y,double z){
        double u=abs(x), v=abs(z), h=y-1.5, r=hypot(x,h), t=hypot(x,z);
        if(max(u,v)>.48)return null;
        if(y<.125)return D;
        if(y<.875&&u<.26&&v<.26)return y>.75?G:N;
        if(y<.75)return null;
        if(h<0&&z>.08&&z<.21&&u<.125)return D;
        switch(kind){
            case 0 -> {
                if(y<2.45&&t<(y>1&&y<1.9?.34:.22))return y%.375<.095?C:A;
                if(h>0&&h<.34&&u<.46&&v<.12)return T;
            }
            case 1 -> {
                if(u<.42&&h<.65&&v<.16)return z<-.07&&abs(h)<.56&&u<.36?L:W;
                if(hypot(x,h)<.29&&z>0)return z>.32?B:N;
            }
            case 2 -> {
                if(u<.34&&v<.26&&h<.84)return y%.45<.1?B:z<-.19&&x<0?L:A;
                if(z>.22&&v<.4&&u<.16&&h<.62)return C;
            }
            case 3 -> {
                if(r<.47&&abs(z)<.13)return r>.34?G:r<.15?T:N;
                if(abs(x-.36*h)<.13&&v<.13&&h<.94)return B;
                if(abs(x-.31)<.13&&abs(h-.85)<.16&&v<.21)return L;
            }
            case 4 -> {
                if(abs(x-.3)<.09&&v<.19&&h<.7)return N;
                if(u<.34&&v<.25&&abs(abs(h)-.22-x*.24)<.1)return h>0?G:T;
                if(u<.4&&v<.33&&y<1)return A;
            }
            case 5 -> {
                if(r>.125&&r<.475&&v<.35)return v>.23?G:B;
                if(u<.22&&v<.2&&h<-.35)return D;
            }
            case 6 -> {
                if(t<.425&&h<.22)return h<-.08?A:B;
                if(t<.36&&t>.19&&h<.45&&cos(8*atan2(z,x))>-.42)return W;
                if(abs(x+.32)<.085&&v<.08&&h<.74)return T;
                if(abs(h-.68)<.08&&v<.09&&x<.28&&x>-.32)return G;
            }
            case 7 -> {
                if(abs(h)<.74&&u<.45&&abs(z-x*x)<.12)return abs(h)>.62?D:(int)(x*16+8)%3==0?C:A;
            }
            case 8 -> {
                if(abs(h-x*.55)<.13&&v<.17)return x>.15?T:G;
                if(abs(x+.27)<.1&&h<-.08&&v<.2)return N;
                if(x>.19&&x<.38&&abs(h-.35)<.32&&v<.35)return W;
            }
            case 9 -> {
                if(t<.37&&h<.39)return h<.16?T:A;
                if(t<.16&&h<1)return h>.83?G:D;
            }
            case 10 -> {
                if(u<.45&&h<.47&&v<.19)return r<.12||z>0?D:u<.08||abs(h)<.08?G:B;
            }
            case 11 -> {
                if(r<.48&&v<.125&&(r<.18||cos(4*atan2(x,h))<.58))return r<.18?G:T;
                if(u<.2&&z>.08&&z<.34&&h<.17)return D;
            }
            case 12 -> {
                if(u<.42&&v<.15&&h<.66)return z>0||u>.34||abs(h)>.56?N:
                        ((int)(x*8+4)+(int)(y*8))%2==0?T:L;
            }
            case 13 -> {
                if(max(u,v)<.425&&h<.65){
                    if(h<-.4||h>.42)return B;
                    if(abs(h)+u<.38&&v<.3)return G;
                    if(u>.31&&v<.16)return A;
                }
            }
        }
        return null;
    }
}
