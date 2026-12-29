package com.nucleolab.physics.ocean;

/**
 * A compressed survey at Minecraft scale. Distances are in blocks, time is in 20 Hz
 * simulation steps. Pitch, propulsion, FE costs and trigger cuts are teaching values.
 */
public final class OceanModel {
    private OceanModel() {}
    public static final int BURN=96_000, ICE=36, LAMP=10, WINCH=160, CORER=240, BOTTLE=120;
    public static final int DEEP=16, RANGE=80, CABLE=8, RECORD=1200, PERIOD=20;
    public static final double PULSE_LOAD=.04;

    /** Two generating sets share one finite teaching charge. No credit while unloaded. */
    public record Supply(int reserve, int stored, int generated) {}
    public static Supply dispatch(int reserve, int stored, int capacity, boolean cooled) {
        if(capacity<0 || reserve<0 || reserve>BURN || stored<0 || stored>capacity)
            throw new IllegalArgumentException("invalid energy balance");
        int made=cooled ? Math.min(Math.min(16,reserve),capacity-stored):0;
        return new Supply(reserve-made,stored+made,made);
    }

    /** Clamped first-order thrust and quadratic drag. Deck speed is independent of network latency. */
    public record Helm(double speed,float yawChange,int cost){}
    public static Helm step(double speed, int throttle, int rudder, boolean brake) {
        if(!Double.isFinite(speed) || throttle < -1 || throttle>1 || rudder < -1 || rudder>1 || brake)
            return new Helm(0,0,0);
        double v=Math.clamp(speed,-.09,.18);
        double thrust=throttle==1?.009:throttle==-1?-.005:0;
        v=Math.clamp(v+thrust-v*(.018+.18*Math.abs(v)),-.09,.18);
        if(throttle==0){
            v=Math.copySign(Math.max(0,Math.abs(v)-.004),v);
        }
        int cost=(throttle==0 ? 0 : 3+(int)Math.ceil(9*Math.pow(Math.abs(v)/.18,3)))+(rudder==0?0:2);
        return new Helm(v,-rudder*2.4f,cost);
    }

    /** Game index of penetrating atmospheric muons. A shortened overburden scale,
     * never a measured flux or a reduction of the neutrino signal. */
    public static double background(double water) {
        if(!Double.isFinite(water) || water<=0)return 1;
        return StrictMath.pow(1+water/12,-1.7);
    }
    public static int noise(int depth) {return (int)Math.round(background(depth)*1000);}
    public static boolean powered(double fe) {return Double.isFinite(fe) && fe>=PULSE_LOAD;}
    public static int exposure(int depth, double fe) {
        if(depth<DEEP || !powered(fe))return 0;
        // Fixed integration window. Less background lets more coincidences survive selection.
        return (int)Math.round(100/(1+6*background(depth-CABLE/2.0)));
    }
    public static int echoMillis(int blocks){
        if(blocks<=0)return 0;
        // Two-way propagation, constant representative sound speed 1500 m/s.
        return (int)Math.round(2000.0*blocks/1500.0);
    }
    /** Three separate moorings must span an area. Coordinates relative to one line. */
    public static boolean triangle(int ax,int az,int bx,int bz) {
        return leg(ax,az)&&leg(bx,bz)&&leg(ax-bx,az-bz)&&Math.abs(ax*bz-az*bx)>=12;
    }
    private static boolean leg(int x,int z) {
        if(x< -14||x>14||z< -14||z>14)return false;
        int r=x*x+z*z;
        return r>=16&&r<=196;
    }
    public static int sector(int x,int z) {return 1<<(((z&15)/4)*4+(x&15)/4);}
}
