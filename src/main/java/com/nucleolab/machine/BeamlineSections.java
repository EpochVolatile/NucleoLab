package com.nucleolab.machine;

import static java.lang.Math.*;

/** Hall coordinates in metres. Exposed windings and optical elements are enlarged for visibility. */
final class BeamlineSections {
    private BeamlineSections() {}
    private static final String A="lab_alloy", C="lab_winding", B="lab_cobalt", D="lab_carbon",
            T="lab_teal", G="lab_brass", L="lab_signal", W="lab_ceramic", Y="lab_amber",
            V="lab_vent", N="lab_navy";

    static String src(double x,double y,double z) {
        // Six separate pole pairs. Cut the front of the return yoke away above the median plane.
        double r=hypot(x,z), a=abs(IEEEremainder(atan2(z,x),PI/3)), side=r*sin(PI/8-a);
        if(r>9.2||y>7.7)return null;
        double h=abs(y-3.85);
        if(r<1.35)return r<.64?null:h>3.3?G:h>2.9?C:D;
        if(h<.18 && (abs(r-5.36)<.14||abs(r-3.56)<.14))return L;
        if(y>4 && z<-1 && abs(x)<5.6)return null;
        if(y<.5)return r>8.75?T:D;
        if(r>8.25 && side>.55 && (z>0||abs(x)>6)){
            if(h<.5&&x>0&&abs(z)<1)return null;
            return h>3.25?B:side<1?W:h>2.8?G:V;
        }
        if(side>0 && r<8.55){
            if(h<.35)return null;
            double edge=min(side,min(8.55-r,r-1.35));
            if(h<1.55)return edge<.52?C:edge<.82?G:D;
            if(h<2.25)return edge<.32?T:N;
            if(h<3.3)return edge<.36?W:B;
            if(edge>.48)return edge<.83?A:V;
        }
        if(side<-.28 && r<6.9 && r>2 && h<1.12)
            return h<.21?null:h>.88?G:r%1<.27?C:A;
        return null;
    }

    // One axial slice of a cryostat. The near shell is sectioned to reveal the cavity string.
    static String cold(int kind,double x,double y,double z) {
        double r=hypot(z,y-1.5), u=abs(x);
        if(r<.17)return D;
        if(kind==0) {
            if(r<.64 && u<.45)return r<.36?G:r<.52?C:A;
            if(abs(z)<.26 && y<1)return y<.22?N:V;
        } else {
            if(kind==2 && abs(z)<.24 && u<.2 && y>2.4 && y<3)return y>2.78?G:V;
            if(r<1.15 && kind==2)return u>.3?A:r>1.02?T:N;
            if(r<1.04 && (z>0||abs(y-1.5)>.62))return r<.88?D:u>.38?W:kind==1?B:T;
            if(r<.35+.32*pow(cos(PI*x*(kind==1?1:2)),2))return r>.48?G:C;
            if(kind==2 && abs(z)<1.04 && y<1)return y<.22?D:A;
        }
        return null;
    }

    static String tandem(double x,double y,double z) {
        double a=abs(x), r=hypot(y-1.75,z);
        if(hypot(max(0,a-6.1),r)<1.4 && (z>0 || a>5.75 || abs(y-1.75)>.88))
            return a>7?N:abs(a-5.7)<.16?C:r<1.2?D:abs(a-4.75)<.19?T:W;
        if(a<1.1 && r<.76)return a>.87?C:G;
        if(r<.21)return V;
        if(a%.5<.26 && r<.57)return a<3?A:C;
        if(abs(a-4.75)<.35 && y<1.1 && abs(z)<1.2)return y<.25?D:B;
        return null;
    }

    static String turn(double x,double y,double z) {
        double r=hypot(x+1.5,z+1.5), h=abs(y-1.5);
        if(r<2.57 && r>.45){
            if(h<.2)return r>2.2?V:abs(r-1.5)<.16?A:null;
            if(h<.64)return abs(r-1.5)>.66?C:G;
            if(h<1.08)return h>.91?B:N;
            if(y<.45 && abs(r-1.5)<.75)return D;
        }
        return null;
    }

    static String wheel(double x,double y,double z) {
        double r=hypot(x,y-2.5);
        if(abs(z)<.34 && r>1.54 && r<2.1)return r<1.73?G:r>1.96?A:B;
        return null;
    }

    static String shield(double x,double y,double z) {
        double r=hypot(x,z);
        if(r>4.5 || y>12.8)return null;
        if(y>10.4)return r<1.4?y>12.25?Y:V:null;
        if(z<0 && abs(x)<3.25 && y<8.4 && y>.6){
            if(r<.65)return y<3.7?G:T;
            if(r<2.1 && y<6.4)return y<1?D:y>6?C:abs(r-1.88)<.2?B:null;
            return null;
        }
        if(y>9.1)return r<3.45?A:null;
        if(r<2.65)return r<.66?T:D;
        if(y<.63||abs(y-4)<.24||y>8.55)return D;
        return r<3.3?C:abs(IEEEremainder(atan2(z,x),PI/6))<.035?V:y>7.65?Y:W;
    }

    // Meter-high bench, separate sample pin, then a distinct instrument envelope.
    static String station(int k,double x,double y,double z) {
        double u=abs(x),v=abs(z),h=y-1.52,r=hypot(x,h);
        if(u>1.49||v>.98)return null;
        if(y<.84) {
            if(y<.15&&v<.72&&u<1.22)return D;
            if(u>.76&&u<1.09&&v<.56)return y<.37?V:N;
            if(y>.66&&u<1.3&&v<.64)return T;
        }
        if(hypot(x,z)<.19&&y>.79&&y<1.69)return y>1.42?L:C;
        if(k==0){ // nanoprobe, mirror pair and objective
            if(abs(h)<.11 && v<.16 && u>.22)return u<.46?G:D;
            if(abs(x+.79)<.35 && v<.39 && abs(h-.4*(x+.79))<.22)return T;
            if(abs(x-.95)<.26 && v<.48 && y>.8 && y<2.36)return abs(h)<.31?B:A;
            if(x<-.57 && x>-1.07 && v<.29 && y>.81&&y<1.48)return V;
        }else if(k==1){ // open Eulerian cradle with rotating analyser arm
            if(r<1.17 && r>.79 && v<.24 && (x<.41||h<.55))return r>.99?C:G;
            if(abs(x+.96)<.28 && v<.41 && y>.81&&y<1.6)return N;
            if(abs(x-h)<.18 && x>.11 && x<1.36 && v<.17)return x<.87?V:T;
            if(abs(x+h-2.14)<.27 && abs(x-h)<.63 && v<.4)return x+h>2.2?B:W;
        }else if(k==2){ // vertical tomography column
            if(v<.32 && u>.83 && u<1.12 && y>.78 && y<2.87)return y>2.64?Y:V;
            if(y>2.48&&y<2.75&&v<.36&&u<1.01)return W;
            if(hypot(x,z)<.43 && y>1.94 && y<2.6)return y<2.1?G:T;
            if(hypot(x,z)<.46 && y>.8 && y<1.26)return y>1.1?A:B;
        }else{ // scattering vessel with a front window
            double d=hypot(x,z);
            if(d<.94&&y>.78&&y<2.63){
                if(y>2.3||y<1.06)return d>.84?G:D;
                if(d>.77 && (z>0||u>.58))return y>2?A:B;
            }
            if(d<.39&&y>2.57&&y<2.96)return y>2.8?T:A;
            if(u>.83&&abs(h)<.17&&v<.19)return C;
        }
        return null;
    }

    static String insertion(double x,double y,double z) {
        double h=abs(y-1.5),v=abs(z);
        if(h<.11&&v<.1)return A;
        if(h>.16&&h<.57&&v<.55)return (int)floor(4*x)%2==0?C:G;
        if(h>=.57&&h<.79&&v<.71)return B;
        if(abs(x)>.3&&abs(z-.56)<.12&&h<.71)return D;
        if(y<.73&&v<.35)return V;
        return null;
    }
}
