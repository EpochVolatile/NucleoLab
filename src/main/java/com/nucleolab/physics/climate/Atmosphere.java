package com.nucleolab.physics.climate;

import static com.nucleolab.physics.Quantities.requireFinite;

/** Classroom atmosphere. One ppm in the finite game reservoir represents 10 kg.
 * Lifecycle comparisons are distinct from direct, at-stack emissions. */
public final class Atmosphere {
    private Atmosphere() {}
    public static final double COAL=820, NUCLEAR=12, START=360, MIN=315, MAX=900;
    public static final int FE_PER_KWH=4000, FE_PER_COAL=16000;
    public enum Stage { CLEAR, HAZE, WARM, ALERT }
    public static double ppm(double value) {return Double.isFinite(value)?Math.clamp(value,MIN,MAX):START;}
    public static double rate(double value) {return Double.isFinite(value)?Math.clamp(value,0,10):1;}
    public static Stage stage(double c) {
        return c<380?Stage.CLEAR:c<450?Stage.HAZE:c<=550?Stage.WARM:Stage.ALERT;
    }
    public static double forcing(double c) {
        if (!(c>0) || !Double.isFinite(c)) throw new IllegalArgumentException("CO2");
        return 5.35*(Math.log(c)-Math.log(280));
    }
    public static double warming(double c) {
        double lo=c<380?280:c<450?380:450,hi=c<380?380:c<450?450:550;
        double fraction=(forcing(c)-forcing(lo))/(forcing(hi)-forcing(lo));
        return c<380?.8*fraction:c<450?.8+.7*fraction:1.5+fraction;
    }
    public static double grams(long fe, boolean clean) {return (clean?NUCLEAR:COAL)*Math.max(0,fe)/FE_PER_KWH;}
    public static double fuel(int units, boolean charcoal) {return Math.max(0,units)*grams(FE_PER_COAL,false)*(charcoal?.8:1);}
    public static double boiler(){return 50;}
    public static double tree(){return 900;}
    public static double netCapture(int fe, boolean nuclear) {
        return 6000-grams(fe,nuclear);
    }
    public static final int DAC_FE=32000;
    /** Signed classroom grams at the configured simulation rate. */
    public static double scaledGrams(double grams,double speed) {return grams*rate(speed);}
    public static double change(double c,double grams,double speed) {return ppm(c+scaledGrams(grams,speed)/10000);}
    public static double particles(double current,double grams,double speed) {
        requireFinite(current, grams, speed);
        return Math.clamp(current+Math.max(0,grams)*rate(speed)/160,0,160);
    }
    public static double disperse(double pm,long ticks){
        requireFinite(pm);
        return Math.max(0,pm)*Math.exp(-Math.max(0,ticks)/2400.);
    }
    public static double growthPenalty(Stage s){return switch(s){case CLEAR->0;case HAZE->.12;case WARM->.32;case ALERT->.60;};}
    public static long shieldReading(){
        return Math.round(100*Math.exp(-com.nucleolab.physics.radiation.ShieldingProfile.LEAD.muGamma()));
    }
    public static double cleanPercent(long nuclear,long fossil){
        return nuclear<=0?0:100.0*nuclear/(nuclear+(double)Math.max(0,fossil));
    }
}
