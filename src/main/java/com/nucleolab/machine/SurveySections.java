package com.nucleolab.machine;

import static java.lang.Math.*;

/** Display cutaways. Voxel faces, pointer targets and collision use the same sampled volumes. */
final class SurveySections {
    private SurveySections(){}
    private static final String D="lab_carbon", K="lab_navy", B="lab_cobalt", A="lab_brass",
            W="lab_winding", S="lab_alloy", P="lab_ceramic", T="lab_signal";

    static String shoe(double x,double y,double z){
        if(y<.15&&abs(x)<.42&&abs(z)<.42)return D;
        if(abs(x)>.32||abs(z)>.3)return null;
        if(y<.4||y>2.72)return A;
        if(abs(x)>.22||abs(z-.22)<.07)return W;
        if(y<.53||abs(y-1.5)<.1||y>2.52)return S;
        return null;
    }
    static String dial(double x,double y,double z){
        double r=hypot(x,y-1.25);
        if(r<.375&&abs(z)<.25){
            if(z>-.17)return r<.28?K:W;
            if(r>.31)return A;
            if(abs(x+(y-1.25)*.47)<.043&&y>1.19)return T;
            return r>.24&&y>1.22?D:P;
        }
        if(y<.18&&abs(x)<.44&&abs(z)<.36)return K;
        if(y<1.18&&abs(x)<.1&&abs(z)<.14)return S;
        if(y>.48&&y<.8&&abs(x)<.21&&abs(z)<.22)return W;
        return null;
    }

    static String head(boolean top,double x,double y,double z){
        double t=top?2-y:y, r=hypot(x,z);
        // The gold reference stripe is centred exactly 11/16 block from each outer end.
        if(abs(t-.6875)<.0625&&r<.45)return A;
        if(t<.18&&abs(x)<1.26&&abs(z)<.42)return D;
        if(abs(x)>.69&&abs(x)<1.02&&abs(z)<.14&&t<1.54)return S;
        if(abs(x)<1.15&&abs(t-1.46)<.1&&abs(z)<.1)return K;
        if(top){
            if(r<.25&&t<1.62)return t>.91&&t<1.34?W:D;
            if(r<.41&&t>.25&&t<.56)return S;
            if(r<.38&&t>.93&&t<1.34)return W;
            if(t>1.46&&t<1.96&&r<.16+.47*(t-1.46))return t>1.83?A:K;
        }else{
            if(t<.58&&r<.43)return B;
            if(t<1.86&&r<.34)return t<1?K:t<1.43?P:B;
            if(t>1.71&&t<1.93&&r<.49)return S;
            if(abs(x-1.05)<.25&&t<.94&&abs(z)<.38)return t>.62&&z<-.27?T:K;
        }
        return null;
    }
    static String gauge(boolean top,double x,double y,double z){
        if(abs(x)>.46 || abs(z)>.39)return null;
        if(abs(y-(top?.3125:.6875))<.0625)return A;
        if(x<-.24&&abs(y-.5)<.24)return P;
        return top?W:B;
    }

    // Three by five enamel numerals drawn into the face, not a floating text entity.
    private static final int[] TYPE={0b111101101101111,0b010110010010111,0b111001111100111,
            0b111001111001111,0b101101111001001,0b111100111001111,0b111100111101111,
            0b111001001001001,0b111101111101111,0b111101111001111};
    private static boolean digit(int n,int col,int row){
        return col>=0&&col<3&&row>=0&&row<5&&(TYPE[n]&(1<<(row*3+2-col)))!=0;
    }
    static String stop(int number,double x,double y,double z){
        if(y<.125&&abs(z)<.39)return S;
        if(y<.33&&abs(x)<.14&&abs(z)<.12)return K;
        if(y<.19||y>=.94||abs(z)>.14)return null;
        int col=(int)floor((x+.5)*8), row=(int)floor((y-.25)*8);
        if(z<-.0625 && (number<10?digit(number,col-2,row):
                digit(number/10,col,row)||digit(number%10,col-4,row)))return P;
        return y<.25||y>.87?A:K;
    }
    static String rule(double x,double y,double z){
        if(abs(z)>.21||y>=.19)return null;
        if(y>.12&&(abs(x)<.065||abs(abs(x)-.25)<.065&&z<0))return P;
        return K;
    }
    static String cuvette(double x,double y,double z){
        if(y<.16&&abs(z)<.38)return K;
        if(y<.93&&abs(z)<.09&&abs(x)<.14)return S;
        if(abs(z)>.23)return null;
        double r=hypot(x,y-1.2);
        if(r>.44)return null;
        return r>.34?A:r>.23?K:abs(z)<.1?B:null;
    }

    static String crank(double x,double y,double z){
        double r=hypot(x,y-1.34);
        if(abs(z)<.23&&r<.435){
            if(z>0)return r<.155?K:null;
            if(r>.34||r<.1)return A;
            if(abs(x)<.055||abs(y-1.34)<.055)return S;
        }
        if(y<.25&&abs(x)<.41&&abs(z)<.4)return D;
        if(y<1.35&&z>=.12&&z<.38&&abs(x)<.16)return K;
        if(y>.49&&y<.86&&abs(x)<.3&&abs(z)<.35)return y>.75?T:S;
        return null;
    }
    static String parcel(boolean frame,double x,double y,double z){
        if(abs(z)>.405)return null;
        if(abs(x)>.355 && abs(z)>.29 && y<1.65)return D;
        if(y>.64&&y<.82)return abs(IEEEremainder(x,.25))<.09?S:K;
        if(frame){
            if(y>1.52&&y<1.72)return A;
            if(abs(x)>.35&&y<1.53)return y>1.27?T:K;
        }else if(abs(x)<.32&&y>.77&&y<1.32&&abs(z)<.31)
            return y<.92?B:y>1.23?A:abs(x)<.1?W:P;
        return null;
    }
    static String desk(boolean view,double x,double y,double z){
        if(abs(z)>.42)return null;
        if(y<.2&&abs(x)<.43)return K;
        if(y<.92&&abs(x)<.34&&abs(z)<.23)return S;
        if(y>.81&&y<1.02)return K;
        if(y>1.02&&y<1.62&&abs(x)<.42&&z>.05&&z<.34){
            if(z>.17||abs(x)>.33||y<1.12||y>1.53)return K;
            if(abs(y-1.33)<.06||abs(x)<.05)return view?P:A;
            return view?B:D;
        }
        if(y>1&&y<1.15&&z<-.12&&abs(x)<.39)return abs(x)<.21?S:view?T:A;
        return null;
    }
    static String flask(boolean tall,double x,double y,double z){
        double rim=tall?.87:1.2, h=tall?4.68:3.07;
        double r=hypot(x,z);
        if(y<1.51&&abs(abs(x)-rim*.71)<.16&&abs(abs(z)-rim*.7)<.16)return y<.25?D:S;
        if(y<.27&&r<.68)return K;
        if(y<1&&r<.23)return y<.55?A:K;
        if(r<.245&&y>h&&y<h+1.23)return y>h+.93?D:S;
        if(r>rim+.15)return null;
        double dy=max(.92-y,y-h);
        if(dy>0){
            if(dy>.69)return null;
            return r<rim*sqrt(1-dy*dy/.49)?tall?S:W:null;
        }
        if(abs(y-1)<.11||abs(y-h+.05)<.13||abs(y-1.86)<.08)return r>rim-.12?A:D;
        if(abs(x)<.32&&z<-.5&&y>1.2&&y<h-.25)return abs(x)>.19?S:y<(tall?2.37:2.21)?W:K;
        if(r<rim)return abs(x)>.75*rim?S:tall?B:K;
        return null;
    }
    static String saltRead(double x,double y,double z){
        if(y<.22&&abs(z)<.36||y>.74&&y<.91&&abs(z)<.38)return D;
        if(y<.81&&abs(x)<.34&&abs(z)<.23)return K;
        if(y>.87&&y<1.66&&abs(abs(x)-.24)<.11&&abs(z)<.125)
            return y>1.52||y<1.01?S:x<0?W:B;
        return null;
    }
    static String trays(boolean wide,double x,double y,double z){
        double r=hypot(x,z),lim=wide?1.83:1.68;
        if(r>lim || y>=1&&y<3&&abs(x)>1.5&&(wide?x<0:x>0))return null;
        if(r>lim-.27){
            if(z<0&&abs(x)<1.23&&y>.28&&y<10.7)return null;
            if(y<.33||y>10.69||abs(y-5.5)<.17)return wide?W:B;
            if(z<0&&abs(x)<1.44)return A;
            return wide?P:S;
        }
        if(y>.3&&y<10.7&&z<0){
            double phase=(y+.5)%2;
            if(phase<.24&&z>-.85&&abs(x)<1.15)return A;
            if(z>-.78&&z<-.48&&abs(x)<1.1&&phase>.28&&phase<.5)return S;
            if(abs(abs(x)-.82)<.14&&z>-.33)return wide?W:B;
            if(abs(x)<.21 && z>-.66 && z<-.4&&phase<.84)return K;
        }
        return r>lim-.46&&z>=0?K:null;
    }
    static String pump(double x,double y,double z){
        if(abs(z)>.71)return null;
        if(y<.24&&abs(x)<1.43)return K;
        if(y<.6&&abs(abs(x)-.8)<.24&&abs(z)<.38)return S;
        if(abs(x-.76)<.64){
            double r=hypot(y-.97,z);
            if(r<.59)return abs(x-.76)>.48?S:abs(IEEEremainder(x,.25))<.06?K:B;
        }
        if(abs(x+.67)<.22&&y>.74&&y<2&&abs(z)<.25)return y>1.72?S:W;
        double radius=hypot(x+.67,y-.97);
        if(radius<.69&&abs(z)<.49)return radius>.51?D:radius<.29?A:B;
        if(radius<.32&&z<-.42)return S;
        return null;
    }
    static String plan(double x,double y,double z){
        if(abs(x)>.48||abs(z)>.31)return null;
        if(y<.13)return K;
        if(y<.88)return abs(x)<.11&&abs(z)<.13?S:null;
        if(y>=1.83||abs(z)>.13)return null;
        double a=x>.0?.21:.16,r=hypot(abs(x)-.23,abs(y-1.34)-.22);
        if(z<0&&r<a)return r<a-.08?B:A;
        return K;
    }
    static String coldPort(double x,double y,double z){
        if(abs(x)>.43||abs(z)>.43)return null;
        if(y<.18)return D;
        if(y<.66)return abs(x)<.22&&abs(z)<.23?B:null;
        if(y>1.75)return null;
        double r=hypot(x,y-1.17);
        if(r<.412)return z<-.26?r<.27?K:A:r<.29?B:P;
        if(z>0&&abs(x)<.1)return S;
        return null;
    }

    static String zero(double x,double y,double z){
        if(y<.12&&abs(z)<.42)return K;
        double r=hypot(x,y-.5);
        if(r<.33&&abs(z)<.31)return abs(z)<.07?A:r>.23?S:K;
        if(y<.5&&abs(x)<.1&&abs(z)<.2)return S;
        return null;
    }
    static String tick(int number,double x,double y,double z){
        if(y>.31||abs(x)>.43)return null;
        if(y<.13)return K;
        if(x<-.23&&abs(IEEEremainder(z,.25))<.042)return abs(z)<.09?A:P;
        if(x<-.18)return null;
        if(y>.19&&digit(number,(int)floor((x+.1)*8),(int)floor((z+.31)*8)))return P;
        return y<.2?B:null;
    }

    static String disc(boolean detector,double x,double y,double z){
        double r=hypot(z,y-.5);
        if(r>.48||abs(x)>.34)return null;
        if(r>.39)return detector?A:S;
        if(r>.32)return K;
        if(!detector)return r>.21?B:null;
        if(abs(x)>.16)return null;
        return abs(z)<.055||abs(y-.5)<.055?D:P;
    }
}
