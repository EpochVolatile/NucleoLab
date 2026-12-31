package com.nucleolab.physics.oncology;

import static com.nucleolab.physics.Quantities.requireFinite;

/** Reference kinetics and a separate, reversible classroom score. Time inputs are explicit. */
public final class Exposure {
    private Exposure() {}
    public static final double REFERENCE = 100, OUTDOOR = 10;
    private static final double DECAY = Math.log(2)/(3.8235*24);
    public static double radon(double initial, double sourcePerHour, double airChanges, double hours) {
        requireFinite(initial, sourcePerHour, airChanges, hours);
        double k = DECAY + Math.max(0, airChanges);
        double elapsed = Math.max(0,hours);
        double change = -Math.expm1(-k * elapsed);
        double result = Math.max(0,initial) * Math.exp(-k * elapsed)
                + Math.max(0,sourcePerHour) * (change / k) + OUTDOOR * (Math.max(0,airChanges) / k) * change;
        return com.nucleolab.physics.Quantities.nonnegative(result);
    }
    public static double room(double initial, boolean deep, int rocks, int ore, boolean open,
                              boolean exhaust, double seconds) {
        double source = 35 + (deep ? 28 : 0) + Math.clamp(rocks,0,20)*2 + Math.clamp(ore,0,3)*40;
        // 20 game seconds represent one hour of air exchange.
        return radon(initial,source,exhaust ? 8 : open ? 4 : .14,seconds/20);
    }
    /** Linear dose proxy, in microSv. The shared voxel field supplies the actual attenuated rate. */
    public static double lnt(double rate, double seconds, double metres, double opticalDepth) {
        requireFinite(rate, seconds, metres, opticalDepth);
        double attenuated = Math.max(0,rate) / (1+metres*metres) * Math.exp(-Math.max(0,opticalDepth));
        return com.nucleolab.physics.Quantities.nonnegative(attenuated * (Math.max(0,seconds)/3600));
    }
    public record Rules(boolean enabled, boolean spontaneous, double riskRate, double progressionRate) {}
    public record Air(double radon, double pm, double doseRate) {
        public double load() {
            requireFinite(radon, pm, doseRate);
            return Math.min(1, Math.max(0,radon-REFERENCE)/400 + Math.max(0,pm-60)/90
                    + lnt(Math.max(0,doseRate-1),3600,0,0)/100);
        }
    }
    public enum Lesion {
        NONE, THYROID, SOLID, METASTATIC, GLIOMA;
        public String imaging() {
            return switch(this) {
                case THYROID -> "spect";
                case GLIOMA -> "mri";
                default -> "pet";
            };
        }
    }
    public record Health(double score, Lesion lesion, double elapsed, boolean screened, boolean boron,
                         long episode, double protection) {
        public static final Health CLEAR = new Health(0,Lesion.NONE,0,false,false,0,0);
        public int stage() { return lesion==Lesion.NONE ? 0 : elapsed<3600 ? 1 : elapsed<10800 ? 2 : 3; }
        public Health onset(Lesion type) {
            return new Health(score,type,0,false,false,episode==Long.MAX_VALUE?episode:episode+1,0);
        }
        public Health screen() { return new Health(score,lesion,elapsed,true,boron,episode,protection); }
        public Health infuse() { return new Health(score,lesion,elapsed,screened,true,episode,protection); }
        public Health recover() { return new Health(0,Lesion.NONE,0,false,false,episode,600); }
        public Health advance(Air air, Rules rules, double seconds, double draw, int variant) {
            requireFinite(seconds, draw, rules.riskRate, rules.progressionRate);
            if(!rules.enabled || seconds<=0)return this;
            double shield = Math.max(0,protection-seconds);
            double stress = air.load();
            double delta = stress>0 ? stress/36 : -1.0/18;
            double next = Math.clamp(score+delta*seconds*rules.riskRate*(protection>0 && delta>0?.1:1),0,100);
            double age = stage()==0 ? 0 : Math.min(10800,elapsed+seconds*rules.progressionRate);
            Health state = new Health(next,lesion,age,screened,boron,episode,shield);
            if(stage()!=0 || protection>0 || rules.riskRate<=0)return state;
            // Poisson sampling, approximately one spontaneous finding per 500 loaded hours.
            double frequency = (next>=100 ? 1.0/240 : 0) + (rules.spontaneous ? 1.0/1800000 : 0);
            if(draw < -Math.expm1(-frequency*seconds*rules.riskRate))
                return state.onset(Lesion.values()[1+Math.floorMod(variant,4)]);
            return state;
        }
    }
}
