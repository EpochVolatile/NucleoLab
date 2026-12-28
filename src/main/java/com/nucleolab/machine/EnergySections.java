package com.nucleolab.machine;

import static java.lang.Math.*;

/** Small scientific displays. Material regions are sampled by the same raster
 * for the baked view, outline, and collision volume. */
final class EnergySections {
    private EnergySections() {}
    private static final String WHITE="lab_ceramic",BLUE="lab_navy",COPPER="lab_winding",GRAY="lab_alloy",
            DARK="lab_carbon",GREEN="lab_teal",WARN="lab_amber",BRASS="lab_brass",VENT="lab_vent",COLD="lab_cobalt";

    static String dewar(double x,double y,double z){
        double r=hypot(x,z),a=abs(x);
        if(y<.25&&r<1.49)return r>1.25?WARN:DARK;
        // Split roof on transverse guides. The front opening exposes the
        // stepped dark shroud and the sliding specimen cradle.
        if(y>=3.13){
            double arc=hypot(r,(y-3.12)*1.86);
            if(r<.28&&y<4)return GRAY;
            if(arc>1.48||arc<1.18||z<0&&a<.55)return null;
            return y<3.28?BRASS:r>.88?WHITE:GREEN;
        }
        if(y<.54&&abs(a-.43)<.08&&z<.4&&z> -1.43)return COPPER;
        if(z<0&&a<1.04)return null;
        if(r>1.48)return null;
        if(r>1.20)return y<.47||abs(y-2.8)<.14?GRAY:abs(x)<.19?COLD:WHITE;
        if(r>1.02)return y%.5<.14?GREEN:DARK;
        if(r>.91&&z>0&&abs(IEEEremainder(x,.45))<.07)return COPPER;
        return null;
    }

    static String thruster(double x,double y,double z){
        double a=abs(x),v=y-1.93,r=hypot(v,z);
        if(y<1.37&&abs(a-2.25)<.29&&abs(z)<1.18)return y<.25?DARK:GRAY;
        if(y>2.9&&y<3.88&&hypot(a-1.31,z)<.4)return y>3.58?DARK:GREEN;
        if(a>3.42)return null;
        // Port flange, offset end bell, cryopanel banks and the near cut wall.
        if(x>2.58){
            if(r>.58&&x<2.87&&r<1.27)return GRAY;
            if(r>.57)return null;
            if(r<.3)return x>3.22?DARK:null;
            return x>3.16||x<2.88?BRASS:WHITE;
        }
        if(x< -2.64){
            double d=hypot(r,1.74*(x+2.63));
            if(d>1.32)return null;
            return d>1.06?COLD:r<.65?VENT:BLUE;
        }
        if(z<0&&a<1.89&&v<.77&&v> -1.04)return null;
        if(r>1.34||r<.88)return null;
        if(r<1.09)return x%.375<.16&&x>0?GREEN:VENT;
        if(a>2.45||abs(a-2)<.11||abs(a-.71)<.1)return COPPER;
        return abs(v)<.25?BLUE:GRAY;
    }

    static String exchangeTower(boolean hot,double x,double y,double z){
        double r=hypot(x,z),a=abs(x),radius=hot?.81:.74;
        String color=hot?COPPER:GREEN;
        if(y<.25&&r<1.02)return DARK;
        if(hypot(x-(hot?1.07:-1.06),z)<.14&&y<4.22)return y%.82<.19?GRAY:color;
        if(y>4.02){
            if(hot)return r<.2?BRASS:hypot(r,y-4.02)<.8?GRAY:null;
            return y<4.32&&r<.92?COLD:r<.47&&y<4.77?WHITE:r<.23?BLUE:null;
        }
        if(r>radius+.09)return null;
        if(y<.77)return r<radius&&(a>.46||z>0)?BLUE:null;
        if(y<.93||abs(y-3.92)<.1||abs(y-2.63)<.1)return color;
        if(z<0&&a<.48){
            if(r<radius-.1&&y%.47<.13)return BRASS;
            if(a<.09&&y<3.78)return color;
            return null;
        }
        return r<radius-.11?VENT:r>radius?null:hot?GRAY:WHITE;
    }

    static String desalination(boolean large,double x,double y,double z){
        double r=hypot(x,z),a=abs(x),radius=large?1.19:.98;
        if(y<.48)return r<radius+.06&&r>radius-.31?DARK:null;
        if(y>4.03){
            if(r<.27)return WHITE;
            if(large)return hypot(r,1.72*(y-4.03))<radius?GREEN:null;
            return r<radius-(y-4.03)*1.45?COLD:null;
        }
        if(r>radius)return null;
        // Seven separate horizontal decks with an open bundle face.
        double layer=(y-.53)%.5;
        if(layer<.12)return r>radius-.18?COLD:GRAY;
        if(z<0&&a<.65){
            if(r<radius-.25&&abs(IEEEremainder(x,.31))<.08)return layer<.33?BRASS:GREEN;
            return null;
        }
        return r>radius-.15?WHITE:BLUE;
    }

    static String bell(double x,double y,double z){
        double r=hypot(x,z);
        double diameter=.53+1.28*pow(abs(y-2.04)/2.04,1.39);
        if(y<.21)diameter=1.84;
        if(z<0&&x>0&&y>.32&&y<2.87)return null;
        if(r>diameter||r<diameter-.32)return null;
        if(r<diameter-.16)return DARK;
        return y<.22||abs(y-2)<.16?BRASS:GRAY;
    }

    static String lid(double x,double y,double z){
        double r=hypot(x,z);
        if(r>4.48)return null;
        if(y<.26)return r>3.85?BRASS:VENT;
        if(r<.63)return y>1.67?WARN:GRAY;
        double shell=1.55-.06*r*r;
        if(y<=shell&&y>shell-.36)return r>3.91?GREEN:WHITE;
        return y>shell&&y<=shell+.26&&abs(sin(8*atan2(z,x)))*r<.86?GRAY:null;
    }

    static String port(double x,double y,double z){
        double r=hypot(x,y-1.5);
        if(abs(z)>1.25||r<.9||r>1.25)return null;
        if(abs(z)>.98)return r>1.06?GRAY:BRASS;
        return r>1.08?null:r<.97?DARK:WHITE;
    }

    static String cryopump(double x,double y,double z){
        double r=hypot(x,z);
        if(y<.19&&abs(x)<.94&&abs(z)<.94)return GRAY;
        if(y<1.44&&r<.69)return y%.29<.12?GRAY:COLD;
        if(y>=1.44&&y<1.88&&r<.99)return BRASS;
        if(y>1.86&&r<.58&&y<2.6)return GREEN;
        if(y>=2.52&&abs(x)<.48&&abs(z)<.47)return VENT;
        return null;
    }

    static String trolley(double x,double y,double z){
        double a=abs(x);
        if(abs(z)>.73||a>2.45)return null;
        if(y<.27)return abs(a-2.11)<.19?DARK:null;
        if(y<.55)return a>2?GRAY:WARN;
        if(y>1.73)return null;
        if(a<1.03&&abs(z)<.58){
            if(y<.75)return BLUE;
            if(hypot(z,y-1.23)<.44)return a>.75?BRASS:VENT;
        }
        if(a>1.17&&a<2.23&&abs(z)>.54)return y>1.57||abs(a-1.29)<.11||a>2?WARN:null;
        return null;
    }

    static String gauge(double x,double y,double z){
        if(abs(z)>.26||abs(x)>.26)return null;
        if(y<.12)return DARK;
        if(abs(z)>.12||abs(x)>.17)return null;
        if(y<1.03)return (int)(y*10)%2==0?WHITE:WARN;
        return null;
    }

    // Bench display for a small generator inside its transfer shield.
    static String transfer(double x,double y,double z){
        double a=abs(x);
        if(a>1.24||abs(z)>.48)return null;
        if(y<.15)return DARK;
        if(y<.98)return a>1.06||z>.15?GRAY:y>.84?WHITE:null;
        if(y>2.3)return y<2.48?GRAY:null;
        if(a>1.08||z>.36)return BLUE;
        if(a<.54&&y>2.08)return VENT;
        if(y<1.12)return WHITE;
        if(y<1.44&&z<.14&&hypot(x-.52,z+.13)<.11)return y<1.36?GREEN:BRASS;
        if(abs(x+.53)<.38&&abs(z)<.31&&y<1.73){
            if(y>1.58)return a<.56?GRAY:BRASS;
            return z<-.17?VENT:WHITE;
        }
        if(y>1.75&&y<1.94&&a<.32&&z<-.28)return WARN;
        return null;
    }

    static String cell(double x,double y,double z){
        double r=hypot(x,z);
        if(y<.22&&r<1.23)return DARK;
        if(r>1.19||y>2.91)return null;
        if(y>2.34)return r>1.02||abs(x)<.07||abs(z)<.07?GRAY:VENT;
        if(r<.38&&y>1.98)return COLD;
        if(r<.9&&y>2.11&&abs(sin(3*atan2(x,z)+r))<.6)return GREEN;
        if(y<.48||y>1.85&&y<2.03)return GREEN;
        if(r<.99&&y<1.9&&abs(IEEEremainder(x,.34))<.1)return VENT;
        if(r>1.03&&y<1.93)return z<0&&abs(x)<.56?null:y%.35<.11?GRAY:WHITE;
        return null;
    }

    static String hatch(double x,double y,double z){
        double a=abs(x),v=max(0,abs(y-1.27)-.61),r=hypot(x,v);
        if(abs(z)>.32)return null;
        if(y<.14&&a<1.02)return DARK;
        if(r<.69||r>1.04)return null;
        if(abs(z)>.2)return r>.87?null:WARN;
        if(r<.78)return DARK;
        return a>.83&&y>.73&&y<.97?COPPER:GRAY;
    }
}
