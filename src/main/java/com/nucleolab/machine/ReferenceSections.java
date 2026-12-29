package com.nucleolab.machine;

import static java.lang.Math.*;

/**
 * Physical comparisons, cut samples and operating stations. Dimensions below are
 * in sixteenths of a block. The labels distinguish reference lengths from
 * enlarged cutaways. No collision-only envelope is added around the fittings.
 */
final class ReferenceSections {
    private ReferenceSections() {}
    private static final String S="lab_alloy", P="lab_ceramic", D="lab_carbon", K="lab_navy",
            B="lab_cobalt", C="lab_teal", W="lab_winding", A="lab_brass", T="lab_signal";

    /** Open vertical shaft. 48 pixels, with opposed sensors bounding the four-pixel release. */
    static String gravity(double x,double y,double z) {
        double r=hypot(x,z),a=abs(y-24);
        if((a>21||a<20&&a>18)&&r<7)return a>22?K:S;
        if(abs(x)>5&&abs(x)<7&&abs(z)<1.3)return ((int)y%8==0)?P:D;
        if(a>19||r>5)return null;
        if(a>=2&&a<5)return r<3?T:A;
        if(r<=1)return a<2?P:W;
        if(z>=0&&r>3)return a<2?C:K;
        if(r>3&&a>6&&((int)y)%4==0)return S;
        return null;
    }

    /** Section of the observation ring with an optical port, height rod and a scale shoe. */
    static String port(double x,double y,double z) {
        if(x<-6&&abs(z)<2)return ((int)y%16==0)?T:((int)y%4==0?A:K);
        if(y<2&&hypot(x,z)<7.9)return D;
        if(x>5&&abs(z)<2&&y<25)return S;
        double r=hypot(x,y-24);
        if(r<6&&z<3&&z>-6)return r>4?(z<-4?A:K):z>-3?(r<2?C:B):null;
        if(y<21&&abs(x)<2&&abs(z)<2)return W;
        if(x>-6&&x<6&&abs(z)<1&&(y>=24&&y<26||y>62))return P;
        return null;
    }

    /** Three parallel frames 10 px apart along the tilted axis. Fine, coarse, fine. */
    static String tracker(double x,double y,double z) {
        double X=abs(x),h=y-20;
        double u=.8*z+.6*h, v=.8*h-.6*z;
        int i=(int)rint(u/10);
        double skin=u-10*i;
        if(X<9&&abs(v)<8.5&&abs(i)<=1&&abs(skin)<1.05){
            if(x<-6||x>7||v< -6.5||v>6.5)return abs(v)<1?A:K;
            int step=i==0?4:2;
            boolean strip=Math.floorMod((int)floor((skin<0?x:v)+7),step)==0;
            return strip?(i==0?A:P):i==0?W:C;
        }
        if(y<2&&X<11&&abs(z)<14&&(X>8||abs(z)>11))return D;
        if(X>=8&&X<10){
            if(abs(v)<1.1&&abs(u)<14)return (int)(u+15)%5==0?A:S;
            if(y<=21&&abs(z)<1.9)return D;
            if(y<=21&&abs(abs(z)-.55*(20-y))<1.2)return B;
            if(hypot(h,z)<3)return T;
        }
        if(X>=9&&X<=11&&hypot(h,z)<2)return A;
        // Coaxial sight, one open ring beyond the last panel.
        if(abs(u-15)<.7&&hypot(x,v)<4&&hypot(x,v)>2.5)return T;
        if(u>10&&u<=15&&abs(x)<1&&abs(v+4)<1)return A;
        return null;
    }

    /** Continuous 10–50 cm band represented by a two to eight pixel lens. */
    static String lens(double x,double y,double z) {
        if(abs(x)>7||abs(z)>5)return null;
        if(y<3)return D;
        double t=y-17-.28*x,d=1+3*(1-pow(x/7,2));
        if(z< -4&&x< -5&&y<29)return ((int)y%4==0)?A:K;
        if(abs(t)<d)return z< -2&&((int)x%3==0)?W:C;
        if(t>=d&&t<d+2)return P;
        if(t<0)return t< -8?K:abs(t+7)<1?A:S;
        return null;
    }

    /** Caliper holds the short original next to a five-stage enlarged tower in a split can. */
    static String ions(double x,double y,double z) {
        if(abs(x)<7.5&&abs(z)<6&&y<3)return y<2?D:S;
        double r=hypot(x-2,z);
        if(y<25&&r<2)return ((int)(y-3)%4==0)?P:W;
        if(y<26&&r<=4&&(y<5||y>=24))return A;
        if(y<25&&r>=4&&r<5.4&&(z>0||x>5))return y<7?K:C;
        if(x< -3&&x> -7&&abs(z+2)<2){
            if(y>=14&&y<16)return A;
            if(y<14||y<18&&z> -2)return K;
        }
        if(x<0&&x> -6&&abs(z+1)<1&&y>=16&&y<17)return P;
        return null;
    }

    static String specimen(double x,double y,double z) {
        double r=hypot(x,z+1);
        if(y<3&&abs(x)<7&&abs(z)<6)return K;
        if(abs(x)<3&&abs(z)<3&&y<15)return S;
        if(y>=13&&y<15&&abs(x)<7&&abs(z)<6)
            return z< -5?(floor(x)%2==0?P:D):x>5?W:K;
        if(y>=15&&y<16&&r<=3.25)return T;
        if(y>=15&&y<17&&r>3.25&&r<4.5)return A;
        if(z>3&&z<6&&abs(x)<2&&y<26)return C;
        if(y>=23&&y<26&&z> -2&&z<6&&abs(x)<2)return K;
        if(y>18&&y<25&&r<=2.5)return y<20?A:S;
        if(x>5&&x<8&&abs(z)<2&&y>=11&&y<15)return D;
        return null;
    }

    /** Folded reference path, sample face 10 by 4 with one contrasting pixel. */
    static String clock(double x,double y,double z) {
        if(abs(x)>7||abs(z)>6)return null;
        if(y<13&&abs(x)>4&&abs(z)>3)return D;
        if(y>=12&&y<14)return z< -5?S:K;
        if(y>=17&&y<21&&z> -3&&z<5&&abs(x)<5&&hypot(x+2,y-16)<7.55)
            return x>=0&&x<1&&y>=19&&y<20?T:z< -2?P:C;
        if(y>=14&&y<17&&abs(x)<5&&z>=0&&z<5)return A;
        if(y>=14&&y<22&&abs(x)>5&&z>=-5&&z<0)return W;
        if(y>=19&&y<20&&z>=-5&&z< -2&&(x>=0&&x<1||z< -4&&x>0&&x<6))return A;
        if(z< -4&&x>0&&x<1&&y>=14&&y<19)return D;
        return null;
    }

    /** The vessel floor and lip differ by 8 pixels. Two curvature radii, off-centre dipper. */
    static String basin(double x,double y,double z) {
        double X=x/(x<0?18:12),r=hypot(X,z/12);
        double low=9+8*(1-sqrt(max(0,1-r*r)));
        if(y>=low-2&&y<=low&&r<=1)return (int)floor(atan2(z,x)*6)%2==0?W:K;
        if(r>=.92&&r<=1.07&&y>=15&&y<17)return S;
        if(abs(x+3)<17&&abs(z)<10&&y<2&&(abs(x+3)>13||abs(z)>7))return D;
        if(abs(x+3)<14&&abs(z)<9&&abs(x+3)>10&&abs(z)>5&&y<low-1&&r<=1)return S;
        if(x>12&&x<15&&abs(z)<2&&y<30)return B;
        if(x> -6&&x<15&&abs(z)<2&&y>=28&&y<31)return y>=30?P:K;
        if(abs(x+4)<1&&abs(z)<1&&y>=18&&y<28)return S;
        if(abs(x+4)<3&&abs(z)<3&&y>=14&&y<19)return y<16?T:A;
        if(x< -14&&x> -17&&z> -10&&z< -8&&y>=1&&y<18)return y>=9&&y<17?C:P;
        return null;
    }

    static String parity(double x,double y,double z) {
        double r=hypot(x,z);
        if(y<2&&r<7)return D;
        if(y>=6&&y<26&&r<1.6)return C;
        if(r<4&&y>=26&&y<31)return y==26.5?A:K;
        if(r<5&&y>=2&&y<6)return y>4?(r<2?T:A):S;
        if(r>4&&r<6.6&&z>=0&&y>=4&&y<28)return y<6||y>=26?P:B;
        if(r<6&&y>=8&&y<10)return r<2?W:A;
        if(x>=3&&x<=7&&hypot(z+1,y-6)<2)return x>=6?K:S;
        return null;
    }

    // A visible, different external interface for each machine. These are not control blocks.
    static String east(double x,double y,double z) {
        double r=hypot(x,y-17);
        if(abs(z)<4&&r<8&&r>2) {
            if(z<0&&x<0&&y>17)return null;
            return r>6?S:r>4?C:W;
        }
        if(y<12&&abs(z)<3&&abs(x)<4)return y<2?D:K;
        if(y<2&&abs(z)<5&&abs(x)<7)return S;
        if(z>3&&z<6&&r<4)return A;
        if(x< -4&&abs(z)<1&&y<18)return P;
        return null;
    }

    static String returnYoke(double x,double y,double z) {
        double a=abs(x),b=abs(z),r=hypot(x,z);
        if(a<7&&b<5&&y<2)return S;
        if(a<7&&b<3&&(a>=5&&y<23||y<5||y>=21&&y<24))return K;
        if(r<4&&(y<10||y>=16&&y<22))return r<2?D:(int)y%3==0?A:W;
        if(r<5&&r>=2&&y>=11&&y<15)return y<12?D:C;
        if(a>4&&a<6&&b<1&&y<15)return S;
        if(x>2&&x<4&&z<0&&z> -6&&y>=6&&y<9)return W;
        if(x>2&&x<4&&z< -4&&z>=-6&&y>=2&&y<7)return P;
        return null;
    }

    static String mirror(double x,double y,double z) {
        double r=hypot(x,y-16),d=abs(z);
        if(r<7&&d>=5&&d<7) {
            if(z>0)return r<3?W:r<4?K:r<5?A:B;
            return r<2?T:r<3?D:r<5?C:S;
        }
        if(d<5&&r<2)return A;
        if(d<6&&abs(x)<1&&y<17)return K;
        if(y<2&&abs(x)<5&&d<7)return D;
        if(d<3&&y>=2&&y<5&&abs(x)<3)return A;
        return null;
    }

    static String exhaust(double x,double y,double z) {
        double r=hypot(x,z),h=abs(y-14);
        if(y<2&&r<7)return S;
        if(r<1.5&&h<13)return W;
        if(h>9&&h<12&&r<6)return x<0?A:K;
        if(r>3&&r<7&&z>0&&h<9)return h>6?C:S;
        if(z<=0&&z> -3&&abs(h-4-r)<1.15&&r<7)return T;
        if(z<=0&&z> -4&&x>3&&x<6&&h<4&&h>=2)return B;
        if(h<2&&abs(z+4)<1&&x>3&&x<6)return P;
        return null;
    }

    static String nozzle(double x,double y,double z) {
        double r=hypot(x,y-15);
        if(y<2&&abs(x)<7&&abs(z)<5)return D;
        if(y<16&&abs(x)<4&&abs(z)<2)return S;
        if(z>=1&&z<5&&r<=7)return r>6?K:sin(5*atan2(y-15,x)+r*.25)>0?W:B;
        if(z<1&&z> -5&&r>=2&&r<4)return C;
        if(z<=-5&&z> -7&&r<6&&r>=2)return r>4.5&&floor(atan2(y-15,x)*3)%2==0?A:P;
        if(z>=4&&z<7&&hypot(x+4,y-21)<2.5)return A;
        return null;
    }

    static String seedlings(double x,double y,double z) {
        if(abs(x)>=7||abs(z)>=5)return null;
        if(y<13&&abs(x)>5&&abs(z)>3)return K;
        if(y>=12&&y<15)return y==12.5?A:W;
        if(y<15)return null;
        double d=hypot(abs(x)-3,abs(z)-2);
        if(d<2&&y<17)return P;
        if(d<.8&&y<21+x*.4+z*.5)return C;
        if(d<2&&abs(y-19-x*.4-z*.5)<.85)return C;
        if(x>5&&z>3&&y<24)return y<21?P:T;
        if(x>2&&z>3&&y>=21&&y<24)return T;
        return null;
    }

    /** A louvred meteorological screen. Thermometer centre at pixel 20. */
    static String screen(double x,double y,double z) {
        if(y>=26||abs(x)>7||abs(z)>6)return null;
        if(y<15&&abs(x)>4&&abs(x)<6&&abs(z)>3&&abs(z)<5)return K;
        if(y>=14&&y<16&&abs(x)<6&&abs(z)<5)return C;
        if(y>=24)return y==24.5?S:P;
        if(y>=16&&abs(x)<6&&abs(z)<5){
            if(abs(x)>4||z>3||z< -3&&x<0)return (int)y%2==0?P:S;
            if(abs(x-2)<1&&abs(z)<1)return y>19&&y<21?T:B;
        }
        return null;
    }

    static String clouds(double x,double y,double z) {
        if(abs(x)>7||abs(z)>6)return null;
        if(y<13&&abs(x)>4&&abs(z)>3)return K;
        if(y>=12&&y<14)return S;
        if(y>=14&&y<16&&abs(x)<4&&abs(z)<4)return D;
        if(y>=16&&y<24&&abs(x)>3&&abs(x)<5&&abs(z)<4)return y>=22?K:W;
        if(y>=16&&y<24&&abs(x)<4&&z>=3&&z<4)return C;
        if(y>=16&&y<17&&abs(z-x*.55)<.65&&abs(x)<4)return P;
        if(y>=23&&y<24&&abs(x)<4&&abs(z)>=3&&abs(z)<4)return A;
        return null;
    }

    static String panels(int i,double x,double y,double z) {
        double a=abs(x),d=abs(z);
        if(y<2&&a<7&&d<4)return D;
        if(y<15&&a<2&&d<2)return K;
        if(y>=14&&y<16&&a<6&&d<3)return S;
        if(y>=16&&y<25&&a<5&&d<1)return i==0?W:i==1?C:K;
        if(y>=25&&y<27&&a<=i*2+1&&d<2)return A;
        if(hypot(x,y-19)<2.2&&z<=-1&&z>=-3)return T;
        return null;
    }

    static String tokamak(double x,double y,double z) {
        double r=hypot(x,z);
        if(r<7&&y<2)return D;
        if(r<2&&y<21)return W;
        if(y<=13&&y>11&&r<6)return K;
        if(hypot(r-4.5,y-13)<1.45)return C;
        if(abs(IEEEremainder(atan2(x,z),PI/4))<.18&&hypot(r-4.5,y-13)<3)return A;
        if(y>=4&&y<6&&r<6)return S;
        if(y>=5&&y<12&&abs(x)>3&&abs(x)<5&&abs(z)<2)return K;
        return null;
    }

    static String cyclotron(double x,double y,double z) {
        double r=hypot(x,z);
        if(y<2&&r<6||y<13&&r<2)return K;
        if(y>=11&&y<13&&r<7)return S;
        if(y>=13&&y<15&&r<6&&abs(x)>=1)return x<0?W:A;
        if(y>=16&&y<19&&r<5&&z>=0)return y<17?C:K;
        if(x> -1&&x<1&&z>=4&&z<6&&y>=12&&y<19)return S;
        if(y>=13&&y<15&&abs(z+2)<1&&x>=4&&x<8)return P;
        return null;
    }

    static String scattering(double x,double y,double z) {
        double r=hypot(x,z);
        if(y<12&&abs(x)<2&&abs(z)<2||y<2&&r<6)return D;
        if(y>=11&&y<13&&r<7)return S;
        if(y<13||y>19||r>7)return null;
        if(abs(x)<1&&abs(z)<2)return A;
        if(x>=2&&r>5&&y<=17)return ((int)z%2==0)?C:K;
        if(x< -3&&abs(z)<2&&y<=17)return T;
        if(y>=15&&y<16&&(x<0&&abs(z)<1||x>0&&abs(z-.5*x)<1.01))return P;
        return null;
    }

    static String cooling(double x,double y,double z) {
        double a=abs(x);
        if(y<2&&a<7&&abs(z)<5)return K;
        if(abs(z)<2&&a>=3&&a<6&&y<=21)return x<0?B:W;
        if(abs(z)<2&&a<6&&y>=19&&y<22)return S;
        if(abs(z)<2&&a<5&&y>=4&&y<7)return C;
        double r=hypot(x,y-16);
        if(r<4&&z> -5&&z<=1)return r>=3?A:z> -4?K:x<0?P:C;
        if(y<19&&y>=15&&a<.8&&abs(z+4)<1)return T;
        return null;
    }

    static String crossing(double x,double y,double z) {
        double r=hypot(x,z);
        if(y<13&&abs(x)<2&&abs(z)<2||y<2&&r<6)return D;
        if(y>=12&&y<14&&r<6)return S;
        if(y<14||y>19)return null;
        if(abs(z)<1&&abs(x)<7)return x>0?C:B;
        if(r<=2.5)return A;
        if(abs(x)<6&&abs(abs(z)-2.5)<1.4)return x<0?W:K;
        if(abs(x)<1&&abs(z)<6&&y>=15&&y<16)return T;
        return null;
    }

    static String routes(double x,double y,double z) {
        if(abs(z)>2)return null;
        if(y<2&&abs(x)<5)return D;
        if(y<26&&abs(x)<1)return K;
        if(y<16||y>=26||abs(z)>=1||abs(x)>7)return null;
        boolean upper=y>=21;
        double u=upper?x:-x;
        if(u>4&&abs(y-(upper?23.5:18.5))>1.0+(7-u))return null;
        return u>=4?A:upper?C:S;
    }

    static String counter(double x,double y,double z) {
        if(abs(x)>7||abs(z)>6||y>=31)return null;
        if(y<2||z>=4&&abs(x)>4)return K;
        if(z>1&&y>=2)return B;
        double r=hypot(x,y-16);
        if(r<=7&&z> -5)return r<5?(z< -2?A:W):r<6?P:S;
        if(y>=29||abs(x)>5&&z> -1)return P;
        if(x>=-5&&x< -3&&abs(z)<1)return S;
        return null;
    }

    static String sample(double x,double y,double z) {
        if(y<2&&abs(z)<5&&abs(x)<7)return D;
        if(abs(x)>4&&abs(x)<6&&abs(z)<2&&y<24)return C;
        if(y>=11&&y<13&&abs(x)<5&&abs(z)<3)return K;
        if(y>=22&&y<24&&abs(x)<5&&abs(z)<2)return S;
        double r=hypot(x,y-17);
        if(r<5&&abs(z)<2)return r>3?A:P;
        if(y>=9&&y<11&&abs(x)<2&&abs(z)<4)return W;
        return null;
    }
    /** Annular inspection flange with the return pipe behind a narrow sight glass. */
    static String sightGlass(double x,double y,double z) {
        double r=hypot(x,y-18);
        if(y<2&&abs(x)<7&&abs(z)<5)return D;
        if(y<17&&abs(x)<4&&abs(z)<3)return K;
        if(y<28&&hypot(x-4,z-3)<2)return W;
        if(r<=7&&z> -4&&z<4){
            if(r>=5)return z< -3&&cos(atan2(x,y-18)*8)>.6?A:S;
            if(z< -2)return abs(x)<.9||abs(y-18)<1?K:null;
            if(z<0)return null;
            return y<17?W:y<19?A:C;
        }
        if(y>=25&&y<28&&abs(x)<6&&abs(z-2)<2)return S;
        return null;
    }
}
