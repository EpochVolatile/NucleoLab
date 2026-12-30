package com.nucleolab.physics.orbital;

/** Two opposed mounts thrust in parallel. The pulse schedule is compressed
 * for a lesson. No gravitational parameter, real ephemeris or height mapping.
 * The beam data refer to NEXT PM1 at one reported operating point. */
public final class StationKeeping {
    private StationKeeping(){}
    public static final double G0=9.80665, THRUST_N=.237, ISP_S=4190, VEHICLE_KG=108000;
    public static final int ENGINES=2, WATTS=6900, TANK_UG=1_000_000;
    public static final int TICKS=20, PERIOD=600, BURN=80, SETTLE=24;
    public enum Phase { BOOST, DAMP, COAST }
    public static Phase phase(int tick){
        if(tick<0||tick>=PERIOD)throw new IllegalArgumentException("Arc position");
        return tick<BURN?Phase.BOOST:tick<BURN+SETTLE?Phase.DAMP:Phase.COAST;
    }
    public static double flowKgS(){return ENGINES*THRUST_N/(G0*ISP_S);}
    public static double beamWatts(){return ENGINES*THRUST_N*ISP_S*G0*.5;}
    /** Quantize cumulative xenon, not each 50 ms sample. */
    public static int propellant(int tick){
        if(phase(tick)!=Phase.BOOST)return 0;
        double perTick=flowKgS()*1e9/TICKS;
        return (int)(Math.round((tick+1)*perTick)-Math.round(tick*perTick));
    }
    /** Small impulse approximation. Opposing mean disturbance balances a whole cycle. */
    public static double trimMS(int elapsed){
        if(elapsed<0||elapsed>PERIOD)throw new IllegalArgumentException("Flight time");
        return (Math.min(elapsed,BURN)-(double)elapsed*BURN/PERIOD)*ENGINES*THRUST_N/(TICKS*VEHICLE_KG);
    }
    public static double manoeuvreMS(long poweredTicks){
        if(poweredTicks<0)throw new IllegalArgumentException("Negative duration");
        return poweredTicks*THRUST_N*ENGINES/(TICKS*VEHICLE_KG);
    }
    public static double ringG(double radius,double rpm){
        if(!Double.isFinite(radius+rpm)||radius<0||Math.abs(rpm)>1000)throw new IllegalArgumentException("Ring");
        double omega=rpm*Math.PI/30;
        return omega*omega*radius/G0;
    }
}
