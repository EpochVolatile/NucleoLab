package com.nucleolab.machine;

import static java.lang.Math.*;

/** Local coordinates in blocks. The near side is cut away, not an operating vacuum boundary. */
final class MagnetSections {
    private MagnetSections() {}
    private static final String STEEL="lab_alloy", WHITE="lab_ceramic", COPPER="lab_winding",
            INK="lab_carbon", BLUE="lab_cobalt", TEAL="lab_teal", GOLD="lab_brass",
            NAVY="lab_navy", AMBER="lab_amber", ICE="lab_signal";

    private static double seam(double angle,int count) {
        return abs(IEEEremainder(angle,2*PI/count));
    }

    // Ø8 x 11 m mainframe. Stagger the cuts so the cryostat, both thermal
    // shields and vacuum vessel can be read in that order from the right.
    static String east(double x,double y,double z) {
        double r=hypot(x,z),u=abs(y-5.5),a=atan2(x,-z);
        double sector=seam(a,16),port=seam(a+PI/16,16);
        if(r>4)return null;
        boolean shell=z>=0 || x>3.42;
        boolean outer=z>-.75 || x>2.1;
        boolean inner=z>-1.35 || x>1.05 || x< -2.46;
        if(u>5.125)return r<3.625?(r>3.25?NAVY:WHITE):null;
        if(r<.5)return u<3.75?(u%1.25<.18?GOLD:COPPER):NAVY;
        if(r>3.74&&shell){
            if(u<.38&&port*r<.42)return null;
            return u>4.8||u<.55||abs(u-3.25)<.13?BLUE:sector<.026?STEEL:WHITE;
        }
        if(u>4.5&&r<3.42)return r<1.42?STEEL:u>4.9?WHITE:r>3?NAVY:null;
        if(u>2.81){
            if(r>2.62&&r<3.24&&sector<.07)return STEEL;
            if(r<1.15)return u>4?NAVY:STEEL;
            if(u<3.07&&r<3.44)return BLUE;
            return null;
        }
        // Open square equatorial ports through the rear shells.
        if(r>2.44&&u<.36&&port*r<.39&&inner){
            if(max(u,port*r)<.21)return null;
            return r>3.55?GOLD:INK;
        }
        // Outer shield Ø7 x 5.6 m, inner shield Ø6 x 3.3 m.
        if(outer&&r<=3.5&&(r>3.36||u>2.66))
            return sector<.023||abs(u-2.53)<.08?ICE:TEAL;
        double vessel=hypot((r-1.76+.32*pow(u/1.32,2))/.88,u/1.32);
        if(inner&&u<1.65&&r<=3&&r>.56&&(r>2.86||u>1.50))
            return sector<.031?NAVY:BLUE;
        if((z>-.7||abs(x)>1.02)&&vessel>.84&&vessel<1)
            return u>.99?INK:abs(u-.74)<.07?GOLD:WHITE;
        // Sixteen D ribs with a straight inboard limb and bowed return.
        if(z<0&&abs(x)<1.04&&u<1.47)return null;
        double d=hypot(max(0,r-1.18)/2.12,u/2.39);
        if(sector<.062&&d<=1&&(r<.85||d>.90))
            return sector<.032?COPPER:INK;
        if(u>1.76&&r>1.2&&r<2.14&&abs(u-2.03)<.15)return GOLD;
        if(u>2.36&&r>1.26&&r<2.48&&u<2.56)return COPPER;
        return null;
    }

    // MAST-U: retain the narrow centre column, a closed exhaust chamber on
    // each end and a radial gap between the lip and the outer target tiles.
    static String mast(double x,double y,double z) {
        double r=hypot(x,z),u=abs(y-3),a=atan2(x,-z);
        if(r>2.43)return null;
        double rib=seam(a,12);
        if(r<.2)return u>2.16?COPPER:u>.98?STEEL:INK;
        if(u>2.19){
            if(r<.53)return u<2.84?COPPER:NAVY;
            if(r<2&&u<2.34)return r>1.72?BLUE:STEEL;
            if(r<1.9&&r>1.5&&u<2.53)return COPPER;
            if(rib<.05&&r<1.72&&u<2.65)return NAVY;
            if(u>2.56&&r>1.45&&r<1.86&&rib<.142)return u>2.86?STEEL:NAVY;
            return null;
        }
        boolean cut=z<0&&abs(x)<1.68;
        if(r>1.87&&r<=2&&!cut)
            return u>2.04||abs(u-1)<.08?BLUE:u<.16?GOLD:WHITE;
        if(r>2&&r<2.27&&!cut&&rib<.052)return u<.17?ICE:NAVY;
        if(r>2&&abs(u-.97)<.09&&!cut&&r<2.16)return STEEL;
        if(r>1.87||u<1.02)return null;
        if(r<.48)return u<1.29?GOLD:u>1.88?STEEL:COPPER;
        if(z<-.18&&abs(x)<.56)return null;
        // The two lips stop short of each other. The lower and upper paths
        // bend away from the column. Bright edges mark the strike bands.
        if(r<.73&&u<1.37&&u>1.18)return INK;
        if(r>.89&&u<1.49&&u>1.19+.17*(r-.9))return r<1.02?TEAL:INK;
        if(r>1.68&&u>1.25)return u>1.79?STEEL:TEAL;
        if(u>1.84&&r>.53&&r<1.68){
            if(u<1.92&&abs(r-1.45)<.074)return AMBER;
            if(u<1.99)return seam(a,24)<.017?STEEL:INK;
            return u<2.08?GOLD:BLUE;
        }
        if(u>1.54&&u<1.73&&r>.48&&r<.7)return STEEL;
        return null;
    }

    // W7-X. Use distinct radial shells for the two winding families. Keeping
    // the half-width angular avoids fusing adjacent turns on the inner bend.
    static String wendelstein(double x,double y,double z) {
        double r=hypot(x,z),a=atan2(z,x),h=y-4.5,phase=5*a;
        if(r>8||r<2.7)return null;
        double dr=r-5.5-.38*cos(phase),v=h-.24*sin(phase);
        double q=hypot(dr,v),t=atan2(v,dr);
        double twist=.085*sin(t+phase)+.027*sin(2*t-phase);
        double curved=seam(a-twist,50),flat=seam(a+PI/20,20);
        if(q>=1.29&&q<=1.74&&curved<.029)
            return q<1.4?INK:q>1.63&&abs(v)<.2?GOLD:COPPER;
        // A plane through the machine axis, outside the non-planar winding.
        if(q>=1.96&&q<=2.16&&flat<.032)
            return abs(v)<.23?ICE:TEAL;
        // Ports and collars at the back of each module. Leave the front
        // vessel wall open at eye level so the bore can be seen between turns.
        if(q>.86&&q<1.055&&!(z<0&&r>5.3&&abs(v)<.49))
            return seam(a,20)<.017?BLUE:abs(v)<.13?NAVY:WHITE;
        if(abs(h)<.29&&r>7.57&&seam(a,5)<.096)return r>7.81?WHITE:NAVY;
        if(z>0&&r>7.56&&abs(h)<1.74&&seam(a,5)<.055)
            return r<7.75?STEEL:BLUE;
        if(abs(h)>1.91&&seam(a,10)*r<.5&&r>4.7&&r<6.3)
            return abs(h)>2.26?STEEL:NAVY;
        if(r>3.02&&r<3.28&&abs(h)<.94)return abs(h)>.68?GOLD:STEEL;
        return null;
    }

    // R=1.05 m. Leave a window in the front of the torus to see the graphite
    // lining and the transformer. Yoke, buswork and shoe sizes are illustrative.
    static String jtext(double x,double y,double z) {
        double a=abs(x),b=abs(z),u=abs(y-1.75);
        if(a>2.5||b>2.25||u>1.75)return null;
        // Two return legs, with stepped shoulders and paired keeper plates.
        if(y<.25&&abs(a-2.12)<.38&&b<.81)return y<.12?INK:STEEL;
        if(b<.31&&(u>1.39||abs(a-2.16)<.25)&&a+u<3.93){
            if(b>.19&&abs(a-2.17)<.09&&abs(u-1.25)<.1)return GOLD;
            return b>.19?(u>1.49||a>2.25?BLUE:NAVY):INK;
        }
        if(abs(a-2.16)<.31&&b<.39&&abs(u-.93)<.1)return STEEL;
        double r=hypot(x,z);
        if(r<.19)return INK;
        if(r<.32)return u>1.16?STEEL:u%.25<.06?GOLD:COPPER;
        double theta=atan2(x,-z),rib=seam(theta,16);
        // Water manifolds, twin risers and flat copper feeds.
        if(abs(r-1.39)<.09&&abs(u-.86)<.08)return y>1.75?TEAL:BLUE;
        if(z<0&&abs(b-.58)<.09&&a>1.1&&a<2.3){
            if(abs(u-.86)<.08)return a<1.62?TEAL:GOLD;
            if(abs(a-1.8)<.09&&u<.86)return abs(u-.54)<.09?STEEL:TEAL;
        }
        if(abs(a-1.04)<.12&&z<-.66&&z> -1.48&&y>.35&&y<.6)return COPPER;
        if(abs(a-1.04)<.12&&b<1.04&&y<.91&&b>.32)
            return y<.19?NAVY:abs(b-.72)<.12?STEEL:y>.74?BLUE:null;
        if(z<0&&a<.56&&u<.78)return null;
        if(z<0&&a>.55&&a<.69&&r>1.23&&r<1.74&&u<.15)return STEEL;
        double d=hypot(r-1.05,u);
        // Six turns per TF segment are grouped into a single rib at this pitch.
        if(d>.49&&d<.76&&rib<.129){
            if(u>.64)return r>1.05?GOLD:COPPER;
            return rib>.09&&d>.65?GOLD:COPPER;
        }
        if(d>.30&&d<.44){
            if(d<.37)return INK;
            return b<.09?WHITE:u<.08?TEAL:STEEL;
        }
        if(r>1.38&&r<1.97&&u<.16&&seam(theta+PI/16,8)*r<.14)
            return r<1.68?NAVY:r<1.83?GOLD:ICE;
        if(r>.63&&r<1.24&&abs(u-1.04)<.13)return u>1.1?STEEL:COPPER;
        if(u>1.11&&r<1.03&&rib<.12)return NAVY;
        return null;
    }

    // GDT. Mirror centres at +/-3.5 m. A stepped longitudinal cut exposes
    // the central bore and the probe insert in the near end plate.
    static String gdt(double x,double y,double z) {
        double a=abs(z),v=y-2,b=abs(x);
        if(a>6.5||b>1.5)return null;
        double r=hypot(x,v),m=abs(a-3.5);
        if(y<1.38&&(abs(a-5.46)<.24||m<.17||abs(a-1.5)<.14)){
            double foot=a>4?.86:a>3?.69:.43;
            if(y<.19&&b<foot+.24)return INK;
            if(abs(b-foot)<.13&&r>(a>4?1.23:a>3?1.07:.71))return y<.42?BLUE:STEEL;
        }
        boolean open=x<0&&v>-.28&&v<.78;
        if(a<4.06){
            if(open&&m>.23)return null;
            if(r<.5)return r>.375?(m<.28?GOLD:STEEL):null;
            if(m<.5&&r<1.14){
                if(m>.36||r>1.04)return m<.12?GOLD:NAVY;
                return m<.065?STEEL:COPPER;
            }
            if(a<3&&r<.79&&abs(IEEEremainder(z,.75))<.16)return r>.69?TEAL:COPPER;
            if(a<3&&r<.57&&abs(IEEEremainder(z,.75))<.21)return NAVY;
            return null;
        }
        // Ø2.6 m expanders. A study view of the ring electrodes at one
        // end and the movable central disk at the other, not a dated build.
        double angle=atan2(v,x);
        if(r>1.30)return null;
        if(!open){
            if(a<4.22&&r>.375)return r<.63?GOLD:BLUE;
            if(r>1.13&&(a<4.39||abs(a-5.46)<.1||a>6.21))
                return seam(angle,16)<.074&&r>1.2?STEEL:NAVY;
            if(r>1.2)return v<-.87?BLUE:WHITE;
        }
        if(z<0){
            if(a>5.68&&a<5.97&&r>.36&&r<.48)return NAVY;
            if(a>5.80&&a<6.01&&r<1.16)return r<.39?null:r<.5?GOLD:STEEL;
            if(a>5.54&&a<5.78&&r<.43)return r>.33?TEAL:v>.08&&b<.1?ICE:INK;
            if(a>5.73&&r<.16)return a>6.33?ICE:COPPER;
            if(a>=6&&a<6.38&&r<.55&&r>.22)return r>.46?BLUE:NAVY;
        }else{
            if(a>5.83&&a<6.01&&r<1.18)return INK;
            if(a>5.63&&a<5.84&&r<1.04)
                return r%.25<.07?INK:seam(angle,8)<.048?STEEL:r<.5?GOLD:COPPER;
            if(a>6&&r<1.15)return r>.95?NAVY:STEEL;
        }
        return null;
    }
}
