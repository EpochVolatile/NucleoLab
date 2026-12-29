package com.nucleolab.expedition;

import com.nucleolab.light.LightMesh;
import com.nucleolab.light.LightMesh.Build;
import net.minecraft.core.Direction;

/** Two generator envelopes, a removable drawer and an independent readout arm. */
public final class TerminalMesh {
    private TerminalMesh() {}
    private static final LightMesh[][] VIEWS=new LightMesh[12][4];
    static {
        for (int n=0;n<VIEWS.length;n++) {
            var shape=make(n%6,n>=6);
            for (int t=0;t<4;t++) VIEWS[n][t]=shape.draw(t);
        }
    }
    static int sockets(Cells cells) {
        var lot=cells.lot();
        int module=lot==null?0:switch (lot.isotope().family) {
            case DIRECT -> 2;
            case THERMAL -> 4;
            case TRANSMISSION -> throw new IllegalStateException("Not an electrical source");
        };
        return module+(cells.hasDrawer()?1:0);
    }
    public static LightMesh get(int fitted,boolean slate,Direction face) {
        return VIEWS[fitted+(slate?6:0)][LightMesh.orientation(face)];
    }
    private static void cap(Build b,double y,double height,double radius,String face) {
        double h=.45*radius;
        b.box(8-radius,y,9.7-h,8+radius,y+height,9.7+h,face);
        b.box(8-h,y,9.7-radius,8+h,y+height,9.7-h,face);
        b.box(8-h,y,9.7+h,8+h,y+height,9.7+radius,face);
        for (int x:new int[]{-1,1}) for (int z:new int[]{-1,1}) {
            double x0=8+(x<0?-.78*radius:h);
            double z0=9.7+(z<0?-.78*radius:h);
            b.box(x0,y,z0,x0+.33*radius,y+height,z0+.33*radius,face);
        }
    }
    private static Build make(int n,boolean card) {
        var b=new Build();
        for (double x:new double[]{1.32,12.48}) {
            for (double z:new double[]{1.29,12.16}) b.box(x,0,z,x+2.20,.8,z+2.44,"carbon");
            b.box(x+.27,.8,1.7,x+1.93,1.17,14.2,"metal");
        }
        b.box(2.34,1.17,1.9,13.66,1.47,14.04,"metal");
        b.box(2.62,1.47,2.13,3.93,4.12,13.74,"orange");
        b.box(12.07,1.47,2.13,13.38,4.12,13.74,"orange");
        b.box(3.93,1.47,9.54,12.07,4.12,13.74,"carbon");
        b.box(7.1,1.6,13.74,8.9,3.25,16,"bus");
        b.box(6.94,0,8.83,9.06,1.17,10.94,"bus");
        if ((n&1)!=0) {
            b.box(4.464,1.48,2.68,11.536,4.056,9.4,"carbon");
            b.box(4.1392,1.48,2.42,11.8608,4.056,2.68,"drawer");
            for (double x:new double[]{4.57,10.9}) b.box(x,1.82,2.2,x+.53,3.63,2.42,"white");
            b.box(7.31,2.18,2.23,8.69,2.88,2.42,"led");
        }
        b.box(2.34,4.12,2.04,13.66,4.52,14.04,"white");
        cap(b,4.52,.41,4.24,"brass");
        if (n>=4) {
            // 640 mm across fin tips and 660 mm between end plates.
            cap(b,4.93,.54,3.08,"metal");
            cap(b,5.47,9.48,2.67,"carbon");
            cap(b,14.95,.54,3.08,"metal");
            for (int side:new int[]{-1,1}) {
                double a=side<0?-5.12:2.67;
                b.box(8+a,5.48,9.33,8+a+2.45,14.94,10.07,"blue");
                b.box(7.63,5.48,9.7+a,8.37,14.94,9.7+a+2.45,"blue");
                for (int back:new int[]{-1,1}) for (int k=0;k<4;k++) {
                    double x=8+side*(2.18+k*.458);
                    double z=9.7+back*(2.18+k*.458);
                    b.box(x-.32,5.51,z-.32,x+.32,14.91,z+.32,"metal");
                }
            }
            cap(b,15.49,.37,1.54,"orange");
        } else if (n>=2) {
            // The low-profile direct converter has no thermoelectric fins.
            // Its face, edge connectors and top strip repeat the rover cassette.
            b.box(3.36,4.93,5.06,12.64,7.33,14.34,"white");
            b.box(3.94,7.33,5.86,12.06,8.21,13.54,"direct");
            b.box(5.28,5.54,4.83,10.72,6.84,5.06,"carbon");
            for (double x:new double[]{4.12,10.98})
                b.box(x,5.36,4.72,x+.9,6.92,5.06,"brass");
            for (int k=0;k<3;k++)
                b.box(5.28,8.21,7.74+1.52*k,10.72,8.36,8.37+1.52*k,"metal");
        } else {
            cap(b,4.93,.22,2.58,"idle");
            for (double x:new double[]{5.95,9.28}) b.box(x,5.15,8.8,x+.77,5.75,10.6,"brass");
        }
        b.box(3.1,4.52,2.22,4.28,12.64,3.46,"metal");
        b.box(1.97,8.46,1.59,9.43,13.16,3.12,"white");
        b.box(2.31,8.84,1.34,9.09,12.78,1.59,"carbon");
        b.box(2.57,9.54,1.19,7.97,12.48,1.34,"trace");
        b.box(8.32,10.93,1.1,8.84,12.17,1.34,"led");
        b.box(10.08,4.52,2.68,13.44,6.48,4.02,"carbon");
        b.box(10.07,5.57,2.39,13.45,6.13,2.68,"brass");
        if (card) b.box(10.6,6.48,2.85,13.09,9.8,3.52,"slate");
        return b;
    }
}
