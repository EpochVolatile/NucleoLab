package com.nucleolab.physics.orbital;

/** Teaching scale for buoyancy mixing and motion of a solidification front.
 * Defect index is a game metric. Doping, non-proportionality, guard ring,
 * electronics, temperature, and moisture effects remain separate. */
public final class FlightCrystal {
    private FlightCrystal(){}
    public enum Kind { LYSO, NAI, GERMANIUM }
    public static final double HUB_G=1e-6;
    public static double defectsPerMillion(double residualG,double jitter){
        if(!Double.isFinite(residualG+jitter)||residualG<0||residualG>100||jitter<0||jitter>1)
            throw new IllegalArgumentException("Growth");
        return .12+180*StrictMath.sqrt(residualG)+48*jitter*jitter;
    }
    public static double defects(StationKeeping.Phase phase,boolean isolated){
        return defectsPerMillion(HUB_G,switch(phase){
            case BOOST->.55;
            case DAMP->.2;
            case COAST->isolated?.005:.028;
        });
    }
    public static boolean qualified(double defects){
        return Double.isFinite(defects) && defects>=0 && defects<.5;
    }
    public static double yieldMultiplier(Kind kind){
        return switch(kind){case LYSO->1.16;case NAI->1.12;case GERMANIUM->1;};
    }
    public static double intrinsicMultiplier(Kind kind){
        return switch(kind){case LYSO->.72;case NAI->.76;case GERMANIUM->1;};
    }
    // Selected contacts and lower capacitance reduce only the electronic noise term.
    public static double noiseKeV(boolean flight){return flight?.31:.68;}
}
