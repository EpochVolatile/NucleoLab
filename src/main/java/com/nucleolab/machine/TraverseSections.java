package com.nucleolab.machine;

import static java.lang.Math.*;

/**
 * Original Earth analogue. Coordinates in game metres. Both the visible shell
 * and its collision are sliced from these surfaces by FieldMeshes.
 */
final class TraverseSections {
    private TraverseSections() {}
    private static final String SKIN="field_fabric", SEAM="field_seam", COPPER="lab_amber",
            RAIL="lab_carbon", WHITE="lab_ceramic", GLASS="lab_pane", SEA="lab_teal",
            FRAME="lab_alloy", NAVY="lab_navy", BRIGHT="lab_signal";

    // Mirrored on the back so the same letter reads correctly on the return journey.
    private static final int[][] LETTERS={
        {14,17,17,31,17,17,17}, {30,17,17,30,17,17,30}, {15,16,16,16,16,16,15}
    };
    static String marker(int index,double x,double y,double z) {
        double r=hypot(x,z);
        if (y<.19) return r<.29 ? (y<.13?NAVY:FRAME) : null;
        if (y<1.06) return r<.11 ? (y>.82?COPPER:RAIL) : null;
        double u=abs(x),v=abs(y-1.5);
        if (u>.44 || v>.44 || u+v>.74 || abs(z)>.126) return null;
        String trim=switch (index) { case 0->SEA; case 1->COPPER; default->FRAME; };
        if (max(u,v)>.37 || u+v>.675) return trim;
        if (abs(z)<.0625) return NAVY;
        // Five dots by seven, plus a single column of breathing space.
        int row=(int)floor((1.75-y)*16), col=(int)floor((z<0?x:-x)*16)+2;
        if (row>=0 && row<7 && col>=0 && col<5 && (LETTERS[index][row]&(16>>col))!=0) return SKIN;
        return y<1.265 && y>1.185 && u<.25 ? trim : NAVY;
    }

    private static String collar(double x,double y,double z) {
        // An arched tunnel with a vertical lower wall and flush sill.
        double r=hypot(z,max(0,y-2.12));
        if (r<1.35 || r>1.73 || x>7.43 || x<4.69) return null;
        if (x>7.12 || x<5.34) {
            if (r<1.51) return y>3.4?BRIGHT:SEA;
            return r<1.63?NAVY:COPPER;
        }
        if (abs(x-6.15)<.13) return WHITE;
        if (r>1.6) return null;
        return abs(z)>1.2&&y>1.72&&y<2.74?GLASS:WHITE;
    }

    static String habitat(double x,double y,double z) {
        if (x>4.64 && abs(z)<1.78 && y<4.05) {
            var tube=collar(x,y,z);
            if (tube!=null || hypot(z,max(0,y-2.12))<1.38) return tube;
        }
        double r=hypot(x,z),h=max(0,y-3),d=hypot(r,h);
        if (d>5.5 || d<5.0) return null;
        double bearing=atan2(z,x);
        if (y<1.65) return y<1.23?NAVY:y<1.39?COPPER:RAIL;
        if (y<3.48) {
            // Recess the glazing into two circular ledges. The first bay
            // towards the entrance is solid where the tunnel meets the skin.
            double bay=abs(IEEEremainder(bearing+PI/12,PI/6))*r;
            double ellipse=hypot(bay/.94,(y-2.55)/.78);
            if (ellipse<.80) return d<5.30 && d>5.12 ? GLASS : null;
            if (ellipse<1.04) return ellipse<.91?NAVY:WHITE;
            if (bay>1.23) return y<2?COPPER:FRAME;
            return d<5.32?SKIN:null;
        }
        if (y<3.88) return y<3.63 || d<5.16 ? NAVY:SEA;
        if (r<.95) return r<.74 ? (d>5.18 && d<5.36?GLASS:null) : COPPER;
        if (r<1.15) return NAVY;
        // Alternate the vertices by half a panel on each latitude.
        // Two oblique seams and a belt meet in a brass fastener.
        double latitude=atan2(h,r);
        double row=(latitude-.162)*3.5;
        double sector=bearing*6/PI;
        double u=abs(IEEEremainder(sector+row*.5,1))*r*PI/6;
        double v=abs(IEEEremainder(sector-row*.5,1))*r*PI/6;
        double belt=abs(IEEEremainder(row,1))*1.5;
        boolean stud=u<.16 && v<.16 && belt<.13;
        if (stud) return d>5.16?COPPER:RAIL;
        if (min(u,v)<.078 || belt<.074) return d<5.38?SEAM:null;
        return d<=5.26?SKIN:null;
    }

    // Offset-feed dish, tipped back on a twin trunnion and a bolted plinth.
    static String dish(double x,double y,double z) {
        double r=hypot(x,z-.22);
        if (y<.24 && r<=1.13) return r<.84?FRAME:RAIL;
        if (y<.55 && r<=.79) return y<.38?SEA:WHITE;
        if (y<1.88 && r<.32) return y<.84?COPPER:FRAME;
        if (y>=1.30 && y<2.56 && abs(z-.31)<.23 && abs(x)<.67) {
            if (abs(x)>.43) return y>2.24?COPPER:RAIL;
            if (y<1.62) return NAVY;
        }
        double dy=y-2.57;
        double depth=.60*dy-.80*z;
        double v=.80*dy+.60*z;
        double radius=hypot(x,v);
        if (radius<.43 && depth>-.56 && depth<0) return FRAME;
        if (abs(dy+.19)<.183 && abs(z-.29)<.19 && abs(x)<.83) return SEA;
        if (radius<1.72) {
            double shell=depth-.155*radius*radius;
            if (radius>1.51 && shell>-.17 && shell<.18) return radius>1.62?SEA:FRAME;
            if (shell>=-.14 && shell<.08) return SKIN;
            double line=abs(IEEEremainder(atan2(v,x),PI/4))*radius;
            if (shell>=-.3 && shell<-.14 && line<.086) return FRAME;
            if (depth>=.50 && depth<1.44 && abs(radius-(1.54-depth)*1.44)<.114
                    && min(abs(x),abs(v))<.097) return RAIL;
        }
        if (depth>=1.25 && depth<1.68 && radius<.254) return depth<1.5?COPPER:WHITE;
        return null;
    }

    // Annular aperture and narrow feet around a removable one-block exhibit.
    static String cradle(double x,double y,double z) {
        double a=abs(z),b=abs(x);
        if (b<=.5 && a<=.5 && y>=1 && y<2) return null;
        double r=hypot(y-1.5,z);
        if (b<.73 && r<1.09 && r>=.56) {
            if (b>.55 && (r<.69 || r>.95)) return COPPER;
            if (b>.55) return r>.8125?NAVY:FRAME;
            return r<.70?RAIL:r<.92?WHITE:SEA;
        }
        if (y<.24 && b<.81 && a<1.23) return RAIL;
        if (y<.75 && abs(a-.48)<.17 && b<.5) return y<.37?SEA:FRAME;
        if (y<.57 && b<.54 && a<.49) return WHITE;
        return null;
    }
}
