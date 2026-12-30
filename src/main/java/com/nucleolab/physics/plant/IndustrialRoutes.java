package com.nucleolab.physics.plant;

/** Game balance, not a ranking of plant designs. Temperatures are Kelvin. */
public enum IndustrialRoutes {
    GRID, HEAT, MEDICAL, RECYCLE, OTHER;
    public static IndustrialRoutes of(ReactorArchetype a){
        if(a==null)return OTHER;
        return switch(a){
            case PWR,BWR,SMR_INTEGRAL -> GRID;
            case GFR,HTGR_VHTR -> HEAT;
            case PHWR_CANDU -> MEDICAL;
            case MSR_THERMAL,MSR_FAST,SFR,LFR -> RECYCLE;
            default -> OTHER;
        };
    }
    public boolean industrial(double outletK){
        return this==HEAT&&Double.isFinite(outletK)&&outletK>=1123.15;
    }
    public PowerIslandState dispatch(PowerIslandState s,boolean trained){
        double credit=(this==GRID?1.35:1)*(trained?1.08:1);
        if(credit==1||s.electricalFePerTick()<=0)return s;
        return new PowerIslandState(s.pumpRpm(),s.coolantFlowFraction(),s.steamInletK(),s.turbineRpm(),
                s.thermalEfficiency(),s.electricalFePerTick()*credit,s.coolingPlumeIntensity(),s.bwrTurbineN16Gamma());
    }
    public int accrue(int current,double mw,boolean running){
        if(!running||mw<=1||!Double.isFinite(mw)||this!=MEDICAL&&this!=RECYCLE)return current;
        return Math.min(100,current+1);
    }
}
