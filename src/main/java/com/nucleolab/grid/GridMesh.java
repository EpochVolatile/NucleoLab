package com.nucleolab.grid;

import com.nucleolab.light.LightMesh;
import com.nucleolab.light.LightMesh.Build;
import net.minecraft.core.Direction;

/** Metre-based housings expressed in model pixels (1/16 m).
 * The outer rack, socket heads, feet and trunk are installation hardware.
 * The datagen mesh and the server use these same solids, including the handles. */
public final class GridMesh {
    private GridMesh() {}
    private static final LightMesh[][][] UNITS=new LightMesh[4][5][4];
    private static final LightMesh[] TRUNKS=new LightMesh[64];
    static {
        for (int mode=0;mode<=4;mode++) for (var kind:Grid.Kind.values()) {
            var unit=switch(kind) {
                case HUB -> inverter(mode);
                case RACK -> frame(mode);
                case BANK -> load(mode);
                case TAP -> tap(mode);
            };
            for (int turn=0;turn<4;turn++) UNITS[kind.ordinal()][mode][turn]=unit.draw(turn);
        }
        for (int i=0;i<64;i++) TRUNKS[i]=cable(i).draw(0);
    }
    public static LightMesh unit(Grid.Kind kind,int mode,Direction front) {
        return UNITS[kind.ordinal()][mode][LightMesh.orientation(front)];
    }
    public static LightMesh trunk(int mask) { return TRUNKS[mask]; }

    // Cabinet 467 x 612 x 242 mm, rounded cheeks, separate mounting cradle.
    private static Build inverter(int mode) {
        var b=new Build();
        b.box(3.5,0,4.75,12.5,.65,11.25,"metal");
        b.box(5.5,.65,6.5,10.5,2.6,9.5,"carbon");
        b.box(6.25,12.392,6.5,9.75,16,9.5,"bus");
        b.box(6,14.6,6.3,10,15.15,9.7,"metal");
        b.box(4.264,3.23,6.65,11.736,11.762,9.4,"white");
        b.box(4.9,2.6,6.65,11.1,3.23,9.4,"carbon");
        b.box(4.9,11.762,6.65,11.1,12.392,9.4,"orange");
        b.box(4.264,8.1,6.46,11.736,11.762,6.65,"orange");
        b.box(5.1,4.54,6.39,10.9,8.1,6.65,"carbon");
        b.box(5.4,4.92,6.16,9.12,7.74,6.39,"scope");
        b.box(9.49,6.89,6.064,10.45,7.69,6.39,"led");
        b.box(9.49,5.65,6.064,10.45,6.45,6.39,mode>=3?"red":mode==2?"gold":"blue");
        for (int i=0;i<8;i++) {
            double x=4.62+.89*i;
            b.box(x,3.95,9.4,x+.35,11.38,9.936,"metal");
        }
        for (int i=0;i<4;i++) b.box(5.5+i*1.35,3.55,6.43,6.45+i*1.35,4,6.65,"vent");
        b.box(0,6.5,7,4.264,8.5,9,"bus");
        b.box(11.736,6.5,7,16,8.5,9,"carbon");
        b.box(7,6.5,9.936,9,8.5,16,"carbon");
        for (double x:new double[]{.35,14.85}) b.box(x,6.3,6.8,x+.8,8.7,9.2,"brass");
        return b;
    }

    // Drawer body 442 x 161 x 420 mm. Mounting ears span 482.6 mm.
    private static Build frame(int count) {
        var b=new Build();
        b.box(3.48,0,3.61,12.52,.84,12.39,"metal");
        for (double x:new double[]{3.72,11.88}) {
            for (double z:new double[]{4.36,11.1}) b.box(x,.84,z,x+.4,13.45,z+.62,"blue");
            b.box(x,.84,4.98,x+.4,1.64,11.1,"metal");
        }
        b.box(3.55,13.45,4.2,12.45,13.96,11.92,"metal");
        b.box(12.28,6.5,7,16,8.5,9,"bus");
        b.box(14.85,6.3,6.8,15.65,8.7,9.2,"brass");
        b.box(11.54,3.04,7.45,12.28,12.5,8.55,"orange");
        b.box(4.12,1.64,11.46,11.88,13.45,11.74,"vent");
        for (int i=0;i<4;i++) {
            double y=1.64+2.94*i;
            b.box(4.12,y-.24,4.84,11.88,y,11.46,"metal");
            if (i>=count) continue;
            b.box(4.464,y,4.74,11.536,y+2.576,11.46,"carbon");
            b.box(4.1392,y,4.56,11.8608,y+2.576,4.74,"drawer");
            for (double x:new double[]{4.66,10.9}) {
                b.box(x,y+.36,4.42,x+.42,y+2.19,4.56,"metal");
                b.box(x,y+.36,4.26,x+.42,y+.69,4.42,"white");
                b.box(x,y+1.86,4.26,x+.42,y+2.19,4.42,"white");
                b.box(x,y+.69,4.26,x+.42,y+1.86,4.36,"white");
            }
            b.box(5.6,y+.76,4.32,6.52,y+1.67,4.56,"red");
            b.box(6.81,y+.76,4.32,7.73,y+1.67,4.56,"carbon");
            b.box(8.45,y+.87,4.39,10.26,y+1.42,4.56,"led");
        }
        return b;
    }

    // Distribution head 290 x 170 x 80 mm on a separate vertical riser.
    private static Build tap(int mode) {
        var b=new Build();
        b.box(6.5,0,6.8,9.5,1,9.2,"metal");
        b.box(6.92,1,7,9.08,15.5,9,"bus");
        b.box(6.42,15.5,6.42,9.58,16,9.58,"metal");
        b.box(5.68,1.31,6.02,10.32,4.03,7,"blue");
        String band=switch(mode) { case 0 -> "red"; case 1 -> "blue"; case 2 -> "gold"; default -> "carbon"; };
        b.box(5.84,1.43,5.72,10.16,2.46,6.02,band);
        for (int i=0;i<4;i++) {
            double x=6.05+1.02*i;
            b.box(x,2.93,5.81,x+.73,3.62,6.02,"led");
            b.box(x,0,6.1,x+.73,1.31,6.76,"brass");
        }
        b.box(6.26,5.32,6.65,9.74,6.78,9.35,band);
        b.box(6.6,12,6.83,9.4,12.49,9.17,"brass");
        return b;
    }
    // Portable load chassis 579 x 638 x 278 mm. Inset fan with stepped guard,
    // four detents, a side air path and two raised carry handles.
    private static Build load(int mode) {
        var b=new Build();
        b.box(3.368,.48,6.44,12.632,8.82,9.9,"gold");
        for (double x:new double[]{3.6,10.88}) {
            b.box(x,0,6.58,x+1.5,.48,9.7,"carbon");
            b.box(x,8.82,6.58,x+.7,9.8,7.12,"metal");
            b.box(x,8.82,9.03,x+.7,9.8,9.57,"metal");
            b.box(x,9.8,6.58,x+.7,10.208,9.57,"carbon");
        }
        b.box(4.12,.82,6.24,11.88,7.41,6.44,"carbon");
        b.box(4.8,.91,6.12,11.2,7.31,6.24,"fan");
        for (int i=0;i<3;i++) {
            double edge=3.2-i*.35;
            double half=1.31+i*.68;
            b.box(8-half,4.11-edge,5.98,8+half,4.46-edge,6.12,"metal");
            b.box(8-half,3.76+edge,5.98,8+half,4.11+edge,6.12,"metal");
            b.box(8-edge,4.11-half,5.98,8.35-edge,4.11+half,6.12,"metal");
            b.box(7.65+edge,4.11-half,5.98,8+edge,4.11+half,6.12,"metal");
        }
        b.box(7.34,3.45,5.86,8.66,4.77,6.12,"brass");
        b.box(4.2,7.5,6.12,11.8,8.68,6.44,"carbon");
        b.box(4.68,7.67,5.776,5.79,8.51,6.12,"red");
        b.box(6.5,7.75,5.98,7.38,8.43,6.12,"led");
        for (int j=0;j<4;j++) b.box(8.19+.84*j,7.71,5.91,8.74+.84*j,8.49,6.12,j<mode?"white":"metal");
        for (int i=0;i<7;i++) b.box(4.4,1.57+.92*i,9.9,11.6,2.12+.92*i,10.224,"vent");
        // Only the game riser reaches the socket above the measured enclosure.
        b.box(6.97,8.82,7,9.03,16,9,"carbon");
        b.box(6.54,15.1,6.8,9.46,16,9.2,"brass");
        return b;
    }

    private static Build cable(int mask) {
        var b=new Build();
        b.box(5.88,5.88,5.88,10.12,10.12,10.12,"metal");
        for (var d:Direction.values()) if ((mask & 1<<d.ordinal())!=0) {
            double x=d.getStepX(), y=d.getStepY(), z=d.getStepZ();
            for (int i=0;i<3;i++) {
                double a=i==0?2.12:i==1?4:5, u=i==0?4:i==1?5:8, r=i==1?1.92:1.56;
                double cx=8+(a+u)*x/2, cy=8+(a+u)*y/2, cz=8+(a+u)*z/2;
                double dx=x==0?r:(u-a)/2, dy=y==0?r:(u-a)/2, dz=z==0?r:(u-a)/2;
                b.box(cx-dx,cy-dy,cz-dz,cx+dx,cy+dy,cz+dz,i==1?"carbon":"bus");
                if (i==1) {
                    if (x!=0) b.box(cx-.34,cy+dy,cz-.65,cx+.34,cy+dy+.15,cz+.65,"brass");
                    else b.box(cx+dx,cy-.35,cz-.35,cx+dx+.15,cy+.35,cz+.35,"brass");
                }
            }
        }
        return b;
    }
}
