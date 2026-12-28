package com.nucleolab.machine;

import static java.lang.Math.*;

/** Metres from the centre of the floor tile. Negative z faces the aisle. */
final class CampusSections {
    private CampusSections() {}
    private static final String AL="lab_alloy", WHITE="lab_ceramic", CU="lab_winding",
            BLACK="lab_carbon", BLUE="lab_cobalt", SEA="lab_teal", GOLD="lab_brass",
            NAVY="lab_navy", LIT="lab_signal", YELLOW="lab_amber";

    // Deployed flight concept, distinct from the ground experiment. Twelve
    // radiator sectors, radial heat pipes, alternators and a cutaway pedestal.
    static String lunar(double x,double y,double z) {
        double r=hypot(x,z),phi=atan2(z,x);
        double spoke=abs(sin(6*phi))*r;
        if(r>2.42)return null;
        if(y>3.75&&r<.51)return r<.28?GOLD:WHITE;
        if(y>=3.5&&y<3.75){
            if(r<.64)return r<.36?NAVY:AL;
            if(r>2.26)return AL;
            if(spoke<.36)return GOLD;
            return sin(6*phi)>0?NAVY:BLUE;
        }
        if(y>=3.37&&y<3.5&&spoke<.51)return CU;
        if(y>=2.49&&y<3.5){
            if(r<.34)return BLACK;
            double p=hypot(r*cos(IEEEremainder(phi,PI/4))-.64,r*sin(IEEEremainder(phi,PI/4)));
            if(p<.21)return y<2.69?CU:y>3.23?GOLD:p<.14?AL:WHITE;
        }
        if(y>2.19&&y<2.51&&r<.96)return y>2.38?NAVY:AL;
        if(y>=1.37&&y<=2.19&&r<.43+(y-1.37)*.51)
            return y>1.99?GOLD:y>1.62?WHITE:AL;
        if(y<.18&&r<1.47)return r>1.28?YELLOW:NAVY;
        if(y<1.44&&r<.43)return y<.39||y>1.24?AL:r>.3&&z>-.12?NAVY:CU;
        if(y<2.26&&abs(r-1.27+y*.25)<.11&&abs(sin(2*phi+PI/2))<.29)return AL;
        return null;
    }

    // One tile, two selectable heights. A shielded capsule carrier with
    // a push handle, four casters, latch and a contrasting transfer collar.
    static String cart(double x,double y,double z) {
        double a=abs(x),b=abs(z),r=hypot(x,z);
        if(a>.46||b>.42)return null;
        if(y<.21)return a>.26&&a<.39&&hypot(y-.105,b-.27)<.11?BLACK:null;
        if(y<.39)return y<.28?NAVY:YELLOW;
        if(x<-.37&&y<1.13&&(abs(b-.32)<.055||y>1))return y>1?SEA:AL;
        if(r<.31&&y<1.19){
            if(y>1.09)return r<.14?SEA:AL;
            if(y>.94||y<.51)return GOLD;
            if(y>.65&&y<.78)return NAVY;
            return WHITE;
        }
        return b>.29&&a<.07&&y>.72&&y<1.06?BLACK:null;
    }

    static String target(double x,double y,double z) {
        double a=abs(x),r=hypot(x,y-1.31);
        if(abs(z)>.5||a>1.13)return null;
        if(y<.19)return NAVY;
        if(r<.72){
            if(z>.01)return r>.59?NAVY:AL;
            if(r>.54)return r>.65?AL:SEA;
            if(z<-.33&&r>.21)return null;
            if(r<.21)return r<.11?LIT:CU;
            return r>.42?BLACK:GOLD;
        }
        if(a>.86&&a<1.05&&z>.06&&y<1.87)return y>1.65?BLUE:AL;
        if(a<.41&&y<.88)return y<.38?AL:BLUE;
        if(a>.59&&a<.97&&abs(y-1.3)<.095&&abs(z-.19)<.09)return CU;
        return null;
    }

    // A one-pixel reference beside an enlarged segmented ring stack.
    static String mass(double x,double y,double z) {
        if(abs(z)>.44||abs(x)>1.47)return null;
        if(y<.83){
            if(y>.71)return y<.78?SEA:WHITE;
            if(abs(abs(x)-1.21)<.14)return y<.13?BLACK:AL;
            return z>.26&&y>.38?NAVY:null;
        }
        double r=hypot(x+.91,z);
        if(r<.41&&y<1.94){
            if(y<.94||y>1.83)return AL;
            if(r<.12)return z>0?SEA:null;
            if(z<-.07&&abs(x+.91)<.21||r<.29)return null;
            return (y-.94)%.1875<.06?BLACK:y>1.27&&y<1.49?CU:GOLD;
        }
        if(abs(x)<.36&&abs(z)<.2&&y<.97)return NAVY;
        if(abs(x)<.095&&abs(z)<.095&&y<1.125)return AL;
        if(x>=0&&x<.0625&&z>=0&&z<.0625&&y<1.1875)return GOLD;
        if(abs(x-.91)<.49&&abs(z-.19)<.12&&y<1.69){
            if(y<1.06)return abs(x-.91)<.09?AL:null;
            if(z>.18||y<1.13||y>1.62||abs(x-.91)>.41)return BLACK;
            return abs(y-1.48+.3*exp(-pow((x-.91)*13,2)))<.043?LIT:BLUE;
        }
        return null;
    }

    // ALPHA-g solenoid section. Three metres of winding, 0.50 m bore.
    static String trap(double x,double y,double z) {
        double r=hypot(x,z),v=y-.75;
        if(y<.25&&r<1.26)return r>1.1?GOLD:NAVY;
        if(r<.67&&(y<.75||y>3.75&&y<4.01))return y<.58?AL:BLACK;
        if(v>=0&&v<3){
            if(r<.12)return v%.75<.13?LIT:BLACK;
            if(z>-.06||abs(x)>.51){
                if(r<.25)return abs(v-1.5)<.27?GOLD:abs(abs(v-1.5)-.88)<.26?SEA:AL;
                if(r<.48)return v%.375<.09?GOLD:CU;
                if(r<.79)return v%.75<.14?AL:NAVY;
            }else if(r<.25&&z>-.19)return v%.375<.09?WHITE:SEA;
        }
        if(y<4.44&&abs(abs(x)-.99)<.12&&abs(z)<.18)return y>4.13?GOLD:AL;
        if(y>4.13&&y<4.38&&abs(x)<1&&abs(z)<.13)return SEA;
        if(y>3.97&&y<4.2&&r<.19)return AL;
        return null;
    }

    // Short perpendicular arms. Open longitudinal slots show the splitter
    // and beam axes. The full-size, extendable instrument stays in its own hall.
    static String arms(double x,double y,double z) {
        double u=x+3,v=z+1,h=y-1.44;
        for(int i=0;i<3;i++){
            double a=u-(i==1?6:0),b=v-(i==2?3:0),r=hypot(a,b);
            if(r>.83)continue;
            if(y<.25)return NAVY;
            if(y>2.31&&y<2.68)return r<.38?GOLD:AL;
            if(y<2.32&&r>.66&&(b>.06||abs(h)>.66||abs(a)>.58))
                return abs(h)>.89?AL:abs(h)<.13?GOLD:NAVY;
            if(abs(a)<.33&&abs(b)<.34&&abs(h)<.32&&abs(i==0?a+b:i==1?a:b)<.12)return SEA;
            if(y>1.69&&y<2.38&&abs(abs(a)-.22)<.075&&abs(b)<.08)return AL;
        }
        if(u>=0&&u<=6&&abs(v)<.68)return tube(u,h,v);
        if(v>=0&&v<=3&&abs(u)<.68)return tube(v,h,-u);
        return null;
    }

    private static String tube(double t,double h,double d) {
        double r=hypot(h,d);
        if(r<.10)return LIT;
        if(r<.63&&r>.46&&(d>0||abs(h)>.32))return t%1<.19?GOLD:AL;
        if(h<-.51&&abs(d)<.31&&abs(t%2-1)<.19)return BLUE;
        return null;
    }
}
