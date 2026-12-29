package com.nucleolab.physics.hvgrid;

/**
 * Two tanks holding a fixed inventory of salt. The heat content is stored in
 * integral joules above the cold reference. No rounding into free electricity.
 */
public final class SensibleHeat {
    private SensibleHeat() {}
    public static final int COLD=290,HOT=565;
    public static final double MASS_KG=12_000, CP=1500;
    public static final long CAPACITY=(long)energy(MASS_KG,CP,HOT-COLD);
    public static final int IN_J=960, OUT_J=2500;
    public static final int CHARGE=512*Transmission.PERIOD, RETURN=256*Transmission.PERIOD;
    public static double energy(double kg,double cp,double deltaK) {
        if(!Double.isFinite(kg*cp*deltaK)||kg<0||cp<=0||deltaK<0)
            throw new IllegalArgumentException("Invalid thermal inventory");
        return kg*cp*deltaK;
    }
    public static long safe(long q){return Math.clamp(q,0,CAPACITY);}
    public static double fraction(long q){return safe(q)/(double)CAPACITY;}
    public static double meanCelsius(long q){return COLD+safe(q)/(MASS_KG*CP);}
    public static int room(long q){return (int)Math.min(CHARGE,(CAPACITY-safe(q))/IN_J);}
    public static int reserve(long q){return (int)Math.min(RETURN,safe(q)/OUT_J);}
    public static long charge(long q,int fe){return safe(q)+(long)Math.clamp(fe,0,room(q))*IN_J;}
    public static long release(long q,int fe){return safe(q)-(long)Math.clamp(fe,0,reserve(q))*OUT_J;}
    /** Heat lost to insulation, in loaded model seconds only. */
    public static long hold(long q,long seconds){
        if(seconds<0)throw new IllegalArgumentException("Reversed clock");
        return (long)Math.floor(safe(q)*Math.exp(-seconds/120_000.0));
    }
}
