package com.nucleolab.machine;

import static java.lang.Math.*;

/** Metres from the centre of the floor tile. The dimensions of housings are
 * visual references. The open panels, colours and internal parts are schematic. */
final class ClinicalSections {
    private ClinicalSections() {}
    private static final String METAL="lab_alloy", TILE="lab_ceramic", WIRE="lab_winding",
            DARK="lab_carbon", BLUE="lab_cobalt", SEA="lab_teal", BRASS="lab_brass",
            INDIGO="lab_navy", LIGHT="lab_signal", AMBER="lab_amber";

    // Mobile electron research head. Twin forks, swivel, tapered applicator and wheels.
    static String mobile(double x,double y,double z) {
        String couch=table(x,y,z+1.44);
        if(couch!=null)return couch;
        double a=abs(x),r=hypot(x,z+.625);
        if(a>.5625||abs(z)>1.125)return null;
        if(y<.25 && a>.31 && a<.5 && hypot(y-.125,abs(z)-.875)<.13)return DARK;
        if(y>=.19&&y<.44&&(z>.1||abs(a-.375)<.16))
            return y<.27?INDIGO:z<-.87?AMBER:METAL;
        if(a<.45&&z>.27&&y<1.9&&y>=.375){
            if(z>1&&abs(y-1.25)<.35&&abs(x)<.31)return y%.1875<.07?DARK:INDIGO;
            return y<.56?INDIGO:abs(y-1.58)<.08?SEA:TILE;
        }
        if(hypot(z-.55,y-1.88)<.34)return a>.47?BLUE:a>.37?DARK:METAL;
        if(hypot(z+.625,y-1.94)<.20&&a>.28)return a>.48?LIGHT:BLUE;
        if(a>.31&&a<.48&&abs(y-1.94)<.155&&z>-.625&&z<.625)return INDIGO;
        if(y>=1.48&&y<2.6875&&r<.35){
            if(y>2.56||abs(y-1.64)<.08)return SEA;
            if(y>2.26&&a>.27&&y%.125<.07)return METAL;
            return TILE;
        }
        if(y>1.25&&y<1.5&&r<.14+(y-1.25)*.6)return y<1.32?BRASS:DARK;
        if(y>=.94&&y<=1.25&&r<.13&&r>.06)return y<1.04?LIGHT:METAL;
        return null;
    }

    // Cantilevered phantom table enters between the fork arms from the front.
    private static String table(double x,double y,double z) {
        double a=abs(x);
        if(a>.31||abs(z)>.99)return null;
        if(y>.81&&y<.94&&hypot(x,z-.81)<.17)return y>.88?BRASS:SEA;
        if(y>.68&&y<=.81)return y>.75?TILE:INDIGO;
        if(z>-.18||z<-.94)return null;
        if(y<.13)return DARK;
        return abs(z+.56)<.23&&a<.19?(y<.44?METAL:BLUE):null;
    }

    static String meter(double x,double y,double z) {
        double a=abs(x);
        if(a>.375||abs(z)>.32)return null;
        if(y<.125)return a>.21&&abs(z)>.18?DARK:null;
        if(y<.2||y>.74&&y<.82)return INDIGO;
        if(y<=.74)return a<.31?(z<-.21&&y%.19<.07?METAL:TILE):null;
        if(z>.18||z<-.13||y>1.25||a>.32)return null;
        if(z>0||y<.89||y>1.18||a>.25)return DARK;
        return abs(y-1-.1*sin(x*26))<.044?LIGHT:BLUE;
    }

    // BNCT horizontal aperture. A section through the stepped beam port
    // and a separate patient positioner with headrest and adjustable foot plate.
    static String port(double x,double y,double z) {
        double r=hypot(x,y-1.375);
        if(abs(x)>1.44||y>2.81||abs(z)>.5)return null;
        if(r<.09)return null;
        if(r<.25)return z<-.31?BRASS:DARK;
        if(r<.5&&z>-.375)return r>.4?SEA:TILE;
        if(r<.88&&z>-.19)return r>.75?INDIGO:METAL;
        if(z<0)return null;
        if(r<1.31)return abs(r-1.1)<.065?LIGHT:abs(IEEEremainder(atan2(y-1.375,x),PI/6))<.042?METAL:BLUE;
        return TILE;
    }

    static String chair(double x,double y,double z) {
        double a=abs(x);
        if(y<.125&&a<.39&&abs(z)<.45)return DARK;
        if(y<.49&&hypot(x,z)<.19)return y<.31?METAL:INDIGO;
        if(abs(z)<.29&&y>.43&&y<.63&&a<.32)return y<.52?METAL:SEA;
        if(abs(z-.25-(y-.6)*.13)<.075&&y>.5&&y<1.2&&a<.3)return z>.32?TILE:SEA;
        if(z>.32&&z<.5&&a<.18&&y>1.1&&y<1.56)return y<1.25?METAL:INDIGO;
        if(a>.25&&a<.38&&abs(z)<.25&&y>.5&&y<.88)
            return y>.81?INDIGO:abs(z)<.09?METAL:null;
        if(a<.25&&z<-.25&&abs(y-.19)<.06)return BLUE;
        if(a<.08&&z<-.19&&z>-.32&&y>.15&&y<.5)return METAL;
        return null;
    }

    // The lab bench carries either a receive coil and sample rack or
    // a ring sector with crystal blocks, photodetectors and readout cards.
    static String rack(double x,double y,double z,boolean coil) {
        if(abs(x)>.48||abs(z)>.38)return null;
        if(y<.75)return abs(x)>.32&&abs(z)>.2?INDIGO:null;
        if(y<.875)return TILE;
        if(!coil){
            if(z>.05&&abs(x)<.44&&y<1.35)return y>1.25?WIRE:abs(IEEEremainder(x,.25))<.04?METAL:SEA;
            if(z<-.06&&abs(x)<.38&&y<1.19)return y<1?DARK:y<1.07?BLUE:abs(IEEEremainder(x,.1875))<.07?LIGHT:null;
        }else{
            double r=hypot(x+.19,y-1.125);
            if(r>.15&&r<.25&&abs(z)<.25)return abs(z)>.14?WIRE:abs(x+.19)<.06?null:TILE;
            if(x>.1&&x<.44&&abs(z)<.25){
                if(y<1)return BLUE;
                if(y<1.19&&abs(IEEEremainder(z,.1875))<.07)return y<1.12?LIGHT:x>.25?AMBER:SEA;
            }
        }
        return null;
    }

    // CT at the entry, PET at the rear. The exposed sector shows the detector blocks.
    static String pet(double x,double y,double z) {
        double r=hypot(x,y-1.125),a=abs(x),d=abs(z);
        if(d<.69&&r>=.375&&r<1.125){
            if(r<.45)return d>.56?LIGHT:METAL;
            if(d<.07)return DARK;
            if(z>0&&x>.32&&y>1.1){
                if(r>.88)return null;
                if(r>.77)return abs(IEEEremainder(atan2(x,y-1.125),PI/12))<.09?WIRE:DARK;
                return r>.58?SEA:LIGHT;
            }
            if(d>.56&&r<.72)return z<0?BLUE:SEA;
            return y<.25?INDIGO:TILE;
        }
        if(y<.5&&a<1.0&&d<.63)return INDIGO;
        if(a<.25&&z<.38&&z>-2.44&&y>.68&&y<.88)return y>.81?SEA:DARK;
        if(abs(z+1.75)<.45&&a<.32&&y<.75)return y<.15?INDIGO:TILE;
        return null;
    }
}
