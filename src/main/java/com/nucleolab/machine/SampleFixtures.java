package com.nucleolab.machine;

import static java.lang.Math.*;

/** Exterior fittings only. Keep the growth chamber's empty centre and front controls clear. */
final class SampleFixtures {
    private SampleFixtures(){}
    private static final String P="lab_ceramic", T="lab_signal", S="lab_alloy", W="lab_winding",
            A="lab_brass", K="lab_navy", B="lab_cobalt", D="lab_carbon";

    // Vertical rim with a retractable side guide. View through the centre into the furnace.
    static String sight(double x,double y,double z){
        if(z<.18 || z>=.5 || abs(x)>=1.45 || y>=2.96)return null;
        double r=hypot(x,y-1.5);
        if(r<.8)return null;
        if(r<1.08)return z<.29?A:K;
        if(r<1.2||abs(x)>1.22||y<.25||y>2.75)return z>.35?S:B;
        return null;
    }

    static String pullHead(double x,double y,double z){
        if(abs(z)>.5)return null;
        double d=hypot(x,z);
        if(y<.22&&abs(x)<1.42)return K;
        if(d<.4)return y<.35||y>.86?S:y<.72?W:A;
        if(abs(x)>.91&&abs(x)<1.17&&abs(z)<.26)return y>.8?S:D;
        if(abs(x)<1.12&&y>.76&&abs(z)<.19)return B;
        return null;
    }

    static String meltZone(double x,double y,double z){
        if(abs(z)>.5||abs(x)>1.42)return null;
        if(y<.18)return D;
        double d=hypot(x,z);
        if(d<.38)return y<.86?W:D;
        if(abs(abs(x)-.94)<.34&&abs(z)<.38)return y<.71?S:abs(x)>.94?A:P;
        return null;
    }

    static String waveguide(double x,double y,double z){
        if(abs(z)>.46||abs(x)>1.48)return null;
        double r=hypot(x,z);
        if(r<.44&&y<.62)return y<.12||y>.51?S:P;
        if(abs(z)<.32&&x>-.29&&x<1.3&&y>.49&&y<.87)
            return x<-.14||x>.92?B:S;
        if(abs(x-1.08)<.32&&abs(z)<.4&&y<.94)return y<.44?K:B;
        if(x<-.7&&x> -1.22&&abs(z)<.33&&y<.85)return y<.63?D:A;
        if(x<=0&&x>=-1&&abs(z)<.09&&y>.12&&y<.27)return W;
        return null;
    }

    static String tray(double x,double y,double z){
        if(abs(z)>.42||abs(x)>.48)return null;
        if(y<.10||y>.90)return D;
        if(abs(x)>.38||z>.35)return S;
        if(y<.55)return z<-.35?B:K;
        if(y<.63)return A;
        double r=hypot(x,z);
        if(r<.29&&y<.73)return r>.22?W:T;
        return null;
    }

    static String lock(double x,double y,double z){
        if(abs(z)>=.48||abs(x)>.5)return null;
        double r=hypot(z,y-.56);
        if(y<.16&&abs(x)<.4)return D;
        if(r>.38)return null;
        if(abs(x)>.41||abs(x)<.08)return S;
        return r<.27?K:x<0?W:B;
    }

    static String spectrometerRack(double x,double y,double z){
        if(abs(z)>.44||abs(x)>.49)return null;
        if(y<.13||abs(x)>.4)return D;
        if(z>.36)return S;
        if(y>=.95&&y<1.08||y>1.87)return B;
        if(abs(z)<.16&&abs(abs(x)-.19)<.12){
            double t=y%1;
            if(t<.69)return t<.23?S:y<1?T:A;
            return t<.8?P:null;
        }
        return null;
    }

    // Two outward looking OD modules at the open edge. The wavelength shifter is
    // 10 pixels wide (0.625 m), and plate thickness is exaggerated to one pixel.
    static String veto(int side,double x,double y,double z){
        double h=y-.5;
        double depth=(side*x-z)/sqrt(2);
        double width=(side*x+z)/sqrt(2);
        double r=hypot(width,h);
        if(z>.33&&abs(x)<.21&&abs(h)<.22)return D;
        if(depth<-.03&&r<.08)return S;
        if(abs(width)<.313&&abs(h)<.313&&abs(depth)<.045)return r<.138?D:T;
        if(depth>0&&hypot(r,depth)<.135)return depth<.05?A:P;
        return null;
    }

    static String slice(double x,double y,double z){
        if(abs(x)>.49)return null;
        double r=hypot(y-.5,z);
        if(r>.48||r<.075)return null;
        if(r<.12)return S;
        if(y>.53&&z<=0&&r>.2&&x<.16)return null;
        return r<.2?T:r<.27?K:r<.32?A:r<.38?P:r<.42?W:B;
    }
}
