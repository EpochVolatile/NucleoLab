package com.nucleolab.machine;

import static java.lang.Math.*;

/** Ancillary equipment for the historic plants, metrology rooms and field stations. */
final class GallerySections {
    private GallerySections() {}
    private static final String S="lab_alloy", P="lab_ceramic", D="lab_carbon", K="lab_navy",
            B="lab_cobalt", C="lab_teal", W="lab_winding", A="lab_brass", T="lab_signal";

    static String rotor(double x,double y,double z){
        double t=y-2.5,r=hypot(x,t);
        if(r>1.975||abs(z)>.45)return null;
        if(r>1.71)return z<-.25?A:abs(z)<.21?K:S;
        if(r<.37)return z<-.22?W:D;
        if(z<-.24){
            if(abs(r-1.34)<.06||abs(r-.69)<.06||abs(t)<.06||abs(x)<.06)return S;
            return null;
        }
        double blade=IEEEremainder(atan2(t,x)+.47*r,PI/4);
        if(abs(z)<.25&&abs(blade)<.185)return blade>.08?P:B;
        if(z>.26&&(abs(t)<.18||abs(x)<.18))return K;
        return null;
    }
    static String saddle(double x,double y,double z){
        if(abs(x)>.27||abs(z)>.46)return null;
        if(y<.13)return K;
        if(y<1&&abs(z)>.29)return W;
        if(y<1&&abs(z)>.13&&abs(y-.71)<.09)return S;
        return null;
    }
    static String window(double x,double y,double z){
        if(abs(z)>.28)return null;
        double r=hypot(x,y-1.5);
        if(r>.49&&y>1.5)return null;
        if(y<.18||y>1.5&&r>.37||abs(x)>.37)return S;
        if(abs(x)<.055||abs(y-.84)<.05||abs(y-1.45)<.046)return z<0?P:D;
        return z>.07?B:null;
    }
    static String lectern(double x,double y,double z){
        if(y<.16&&abs(x)<.41&&abs(z)<.33)return D;
        if(y<.98&&abs(x)<.15&&abs(z)<.18)return W;
        if(y<.79||abs(z)>.36||abs(y-.98-.49*z)>.115)return null;
        if(abs(x)>.42||abs(z)>.28)return K;
        if(abs(x-.13)<.09||abs(x+.17)<.07&&z<.13)return A;
        return P;
    }

    // Independent field shapes for labelled comparisons. Originals stay at physical size.
    private static String stand(double x,double y,double z){
        if(y>=.91||abs(x)>.47||abs(z)>.41)return null;
        if(y<.13||y>.8)return K;
        if(abs(x)<.17&&abs(z)<.22)return S;
        return null;
    }
    static String globe(double x,double y,double z){
        // 10 times the 53.4 mm standard. Open the right quadrant to expose the centre.
        if(y<=.91)return stand(x,y,z);
        if(y<1.13&&abs(x)<.09&&abs(z)<.13)return A;
        if(abs(y-1.31)<.06&&abs(z)<.06&&x>0&&x<.37)return W;
        double r=sqrt(x*x+z*z+pow(y-1.31,2));
        if(r>.267||x>0&&z<0)return null;
        if(r<.095)return A;
        if(r<.2)return null;
        return z<0?D:S;
    }

    static String optical(double x,double y,double z){
        if(y<=.91)return stand(x,y,z);
        if(y<1.01&&hypot(x,z)<.43)return S;
        if(hypot(x,z)<.065&&y<1.46)return y>1.38?T:P;
        // The section is deliberately open at the top to make all three lines of sight readable.
        for(int i=0;i<3;i++){
            double theta=2*PI*i/3,along=x*sin(theta)+z*cos(theta),across=x*cos(theta)-z*sin(theta);
            double r=hypot(across,y-1.17);
            if(along<.09||along>.445)continue;
            if(r<.105)return along<.18?A:along>.36?B:K;
            if(abs(across)<.07&&y<1.17&&along>.23)return D;
        }
        return null;
    }
    static String tubes(double x,double y,double z){
        if(y<=.91)return stand(x,y,z);
        if(y<1.04&&abs(x)<.43&&abs(z)<.27)return S;
        for(int i=-1;i<=1;i++){
            double r=hypot(x-.25*i,z);
            if(r<.085&&y<1.38+.08*i)return y>1.29+.08*i?i==0?T:A:P;
        }
        if(y>1.1&&y<1.18&&abs(x)<.44&&abs(z)<.21)return K;
        return null;
    }
    static String port(double x,double y,double z){
        if(y<=.91)return stand(x,y,z);
        double r=hypot(x,y-1.31);
        if(r<.34&&abs(z)<.26){
            if(r<.1)return null;
            if(r<.14)return A;
            if(r<.28)return z<-.12?S:D;
            return K;
        }
        if(y<1.29&&abs(x)<.11&&abs(z)<.13)return C;
        return null;
    }
    static String bathPump(double x,double y,double z){
        if(y<.14&&abs(z)<.43)return D;
        if(y>1.53||abs(z)>.32)return null;
        if(abs(x)<.32&&y<.71)return y>.56?C:K;
        for(int s:new int[]{-1,1}){
            double r=hypot(x-s*.19,z);
            if(r<.092)return y>1.41?A:y<.93?S:B;
        }
        if(abs(x)<.22&&y>1.36&&abs(z)<.09)return S;
        return null;
    }
    static String flaskBath(double x,double y,double z){
        if(y<.16&&abs(z)<.42)return K;
        if(y>1.26||abs(x)>.41||abs(z)>.39)return null;
        if(y<.86)return y<.23||y>.72?P:abs(x)<.33&&z<-.31?B:S;
        if(abs(x)>.11&&abs(x)<.22&&abs(z)<.09)return A;
        if(y>1.13&&abs(z)<.1&&abs(x)<.23)return K;
        return null;
    }
    static String leadCastle(double x,double y,double z){
        if(y<=.91)return stand(x,y,z);
        if(hypot(x,z)<.15&&y<1.3)return y<1.24?B:P;
        if(y>1.43||abs(x)>.375||abs(z)>.33)return null;
        if(z>.22||abs(x)>.27)return y>1.27?A:S;
        return null;
    }
    static String phantom(double x,double y,double z){
        if(y<.11&&abs(x)<.46&&abs(z)<.33)return D;
        if(y<.55&&abs(x)<.16&&abs(z)<.19)return S;
        if(y>=.42&&y<.82&&abs(x)<.23&&abs(z)<.22){
            if(y>.76||y<.48||abs(x)>.175)return P;
            return abs(x)<.055?A:B;
        }
        return null;
    }
    static String shield(double x,double y,double z){
        if(y<=.91)return stand(x,y,z);
        if(abs(x)>.46||y>1.79||abs(z)>.416)return null;
        if(y>1.61||y<1.1)return y>1.72?A:D;
        if(abs(x)>.28||z>.26)return S;
        if(abs(x)<.07&&y<1.33)return A;
        if(y>1.48&&abs(x)>.12)return C;
        return null;
    }
    static String magnetic(double x,double y,double z){
        if(y<=.91)return stand(x,y,z);
        // A transverse slice at true vertical scale. The exhibit width is illustrative.
        if(y>=1.4375||abs(z)>.25)return null;
        double r=hypot(x,y-1.4375);
        if(r<.37||r>.5)return null;
        double angle=atan2(x,1.4375-y);
        return ((int)floor(6*angle)&1)==0?W:B;
    }
    static String routes(double x,double y,double z){
        if(y<.14&&abs(z)<.28)return D;
        if(abs(x)>.43||y>1.5||abs(z)>.22)return null;
        if(abs(x)>.32||y>1.35)return K;
        if(abs(z)>.09)return null;
        if(abs(x)<.08)return y<.86?W:S;
        if(abs(abs(x)-.225)<.065)return y<.6?B:A;
        return null;
    }
}
