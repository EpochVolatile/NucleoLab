package com.nucleolab.machine;

import static java.lang.Math.*;

/** Section drawings. Coordinates in metres, +Z away from the observer. */
final class LabSections {
    private static final String A="lab_alloy", C="lab_winding", B="lab_cobalt", D="lab_carbon",
            T="lab_teal", G="lab_brass", L="lab_signal", W="lab_ceramic", Y="lab_amber", V="lab_vent";

    // FZ-35 envelope, open front, two drive columns, axial feed and pull shafts.
    static String silicon(double x,double y,double z) {
        double a=abs(x),b=abs(z),r=hypot(x,z);
        if(a>1.9||b>2.025||y>11.55)return null;
        if(y<.25)return a>1.65||b>1.8?B:D;
        if(y<.75&&b<1.56)return a>1.25?A:D;
        if(a>1.51&&b<.32)return y%1<.125?W:B;
        if(y>11.15&&b<.32)return A;
        if(z>1.4&&a<1.1&&y<5.5)return a>.85?D:y%1.25<.16?T:V;
        if(y>3.3&&y<6.55) {
            if((y<3.55||y>6.3)&&r<1.5&&r>.18)return B;
            if((abs(y-3.77)<.10||abs(y-6)<.1)&&r>1.15&&r<1.47)return G;
            if(r>1.12&&r<1.32&&(z>-.28||a>1.03))return (y%.75)<.07?A:W;
            if(abs(y-4.8)<.14&&r>.19&&r<.81)return C;
            if(z>.53&&a<.2&&abs(y-4.8)<.14)return C;
            if(r<.11)return abs(y-4.8)<.19?L:y>4.8?A:B;
            if(a>1.29&&b<.2&&abs(y-4.8)<.28)return D;
            if(x<-.48&&x>-.94&&abs(y-4.8)<.22&&z<-.2&&z>-.98)return z<-.8?T:D;
            return null;
        }
        if(r<.23)return y%1<.2?D:A;
        if(r<.52&&(y<1.8||y>9.25))return y%1<.2?G:D;
        if(a<1.7&&b<.28&&(abs(y-1.4)<.22||abs(y-10.35)<.22))return W;
        if(a>1.1&&a<1.39&&b<.19&&y<3.55)return T;
        return null;
    }

    // Horizontal travelling coil and removable Ge boat, exposed on the viewer's side.
    static String germanium(double x,double y,double z) {
        double a=abs(x),b=abs(z),r=hypot(y-1.31,z);
        if(a>1.45||b>.48)return null;
        if(y<.8&&a>1.08&&b<.37)return y<.14?D:B;
        if(y>.75&&y<.88)return A;
        if(a<1.3&&y>.88&&y<.99&&abs(b-.25)<.07)return G;
        if(a>1.03&&y>.81&&y<1.55&&b<.24)return a>1.25?V:T;
        if(a<1.15&&r<.18&&r>.1&&z>-.05)return W;
        if(a<.31&&b<.12&&y>1.19&&y<1.29)return D;
        if(a<.31&&b<.09&&y>=1.29&&y<1.38)return a<.08?Y:A;
        if(a<.25&&r>.19&&r<.36&&a%.19<.09)return C;
        if(a<.24&&b<.31&&y>=.86&&y<1.04)return B;
        if(a<1.16&&r<.08&&a>.31)return A;
        return null;
    }

    // Exploded 3-GEM with staggered foils. Holes, clearances and strip pitch enlarged.
    static String gem(double x,double y,double z) {
        double b=abs(z);
        if(y<.25&&abs(x)<1.72&&b<1.27)return D;
        if(y<.82&&abs(x)<1.55&&abs(abs(x)-1.28)<.16&&b<1.15)return T;
        if(y>=.75&&y<.88&&abs(x)<1.72&&b<1.22)return A;
        if(y>=.88&&y<1&&abs(x)<1.65&&abs(b-.8)<.11)return G;
        for(int i=0;i<5;i++) {
            double t=x-(i-2)*.64, q=max(abs(y-1.81),b);
            if(q>.82||abs(t)>.12)continue;
            if(q>.68)return q>.74&&abs(t)>.06?D:i==0?W:i==4?B:T;
            if(abs(t)>.055)continue;
            if(i==0)return b<.58&&abs(y-1.81)<.52?null:A;
            if(i==4)return (z+1)%.19<.09||y%.19<.09?G:D;
            if((z+1)%.25<.125&&y%.25<.125)return null;
            return i==2?Y:C;
        }
        if(x>1.22&&x<1.55&&b>.72&&b<1.01&&y>.82&&y<2.42)return y%.25<.125?L:D;
        return null;
    }

    // Compact side consoles tied to the probes by a return running along the rear edge.
    static String readout(int n,double x,double y,double z) {
        double a=abs(x),b=abs(z);
        if(a>.5||b>.43)return null;
        if(y<.56&&a<.42&&b<.34)return y<.08?D:(x<-.15?V:B);
        if(y>=.56&&y<.625)return A;
        if(z>.28&&z<.36&&y>=.625&&y<.69)return D;
        if(n==1) {
            if(a<.35&&b<.30&&y<1.18&&y>=.625){
                if(y>1.07)return W;
                if(z<-.2&&y>.81)return a<.23?L:D;
                return z<-.19&&x>0?G:T;
            }
        } else if(n==2) {
            if(y>=.625&&y<1.31&&a<.4&&b<.32){
                if(z<-.21&&y>.82&&x<.15)return y<.94+.18*abs(sin(11*x))?L:D;
                if(z<-.24&&x>.21)return y%.19<.09?G:B;
                return y<.75?W:B;
            }
        } else if(n==3) {
            if(hypot(x,y-.94)<.30&&b<.25)return z<-.15?(hypot(x,y-.94)>.2?Y:x<0?D:L):D;
            if(a<.36&&b<.24&&y>=.625&&y<.81)return Y;
        } else if(n==4){
            if(hypot(x,z)<.36&&y>=.625&&y<1.3)return y%.25<.08?G:y>1.17?D:A;
            if(x<0&&b<.11&&y>.81&&y<.94)return C;
        } else if(n==5){
            if(a<.41&&b<.31&&y>=.625&&y<.75)return T;
            if(z>.12&&z<.26&&a<.35&&y>=.75&&y<1.41)return a>.23||y>1.29?W:D;
            if(y>1.17&&y<1.31&&z<.21&&a<.19)return W;
            if(hypot(x,z+.17)<.13&&y>.86&&y<1.31)return y<.95?L:B;
        } else {
            if(a<.39&&b<.34&&y>=.625&&y<1.14)return z<-.23&&a<.28&&y<1?Y:D;
            if(y>=1.13&&y<1.32&&b<.3&&a<.39&&floor(16*x)%2==0)return C;
        }
        return null;
    }

    // Free-standing cutaways behind the three operational spectrometer heads.
    static String optics(int n,double x,double y,double z) {
        double a=abs(x),b=abs(z),r=hypot(y-1.28,z);
        if(a>1.45||b>.47)return null;
        if(y<.75&&a>.88&&a<1.15&&b<.4)return y<.13?D:A;
        if(y>=.75&&y<.88)return D;
        if(n==1){
            if(y>=.87&&y<1.04&&hypot(x,z)<.45)return W;
            if(a<.2&&b<.19&&y>=1.03&&y<1.4)return y>1.31||y<1.1?G:T;
            if(a<.33&&z>.18&&y>.86&&y<1.96)return B;
            if(y>1.57&&y<1.96&&hypot(x,z)<.39)return hypot(x,z)<.13?null:A;
            if(a>.8&&a<1.2&&b<.3&&y>=.87&&y<1.26)return x<0?V:C;
        }else if(n==2){
            if(a>.7&&a<.92&&b<.23&&y>.87&&y<1.24)return A;
            if(a<1.18&&r<.37){
                if(x<-.96||x>.99)return D;
                if(x<-.38)return r<.31?Y:G;
                if(x<-.25)return W;
                if(r>.25)return z<-.05?null:B;
                if(x>.77)return T;
                return (x+.26)%.25<.12&&abs(y-1.28-.12*sin(12*x))<.12?C:null;
            }
        }else{
            if(x>.50&&x<1.12&&b<.27&&y>=.87&&y<1.93)return y%.25<.08?V:B;
            if(x>-.57&&x<.94&&b<.21&&y>1.53&&y<1.94)return T;
            if(hypot(x+.48,z)<.2&&y>1.14&&y<1.76)return y<1.27?G:y<1.4?D:A;
            if(hypot(x+.48,z)<.36&&y>=.87&&y<1.02)return W;
        }
        return null;
    }
}
