package com.nucleolab.physics.safety;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * A turn advances a self-contained training model, never a plant controller.
 * Heat, pressure, xenon burden and time are dimensionless classroom scales.
 * The input snapshot alone is in engineering units. No real setpoints or procedures.
 */
public final class Defence {
    private Defence() {}

    public enum Case {
        PUMP(7), LEAK(7), HYDROGEN(7), XENON(11), HEAT(7);
        private final int quick;
        Case(int quick) { this.quick = quick; }
        public String id() { return name().toLowerCase(Locale.ROOT); }
        public int targetTurns() { return quick; }
        public int limit() { return quick + 5; }
    }
    public static final List<Case> CASES = List.of(Case.values());
    public enum Grade {
        B(5), A(25), S(80);
        private final int credits;
        Grade(int credits) { this.credits = credits; }
        public int credits() { return credits; }
    }
    public enum Move { FIRST, SECOND, THIRD, WAIT }
    private static double bounded(double x, double lo, double hi) { return Math.clamp(x,lo,hi); }
    private static boolean physical(double n) { return Double.isFinite(n) && n >= 0; }

    public record Snapshot(double thermalMW, double coreK, double pressureMPa, double freeSalt) {
        public Snapshot {
            if (!physical(thermalMW) || thermalMW <= 0 || !physical(coreK) || coreK <= 0
                    || !physical(pressureMPa) || !physical(freeSalt) || freeSalt>1) {
                throw new IllegalArgumentException("Invalid operating snapshot");
            }
        }
    }

    /** All fields are copies. Steam demand and capacity are ratios to pre-event values. */
    public record Trial(Case event, int turn, double load, double heat, double pressure,
                        double reserve, double burden, double trim, int actions, int stable,
                        double peak, double pressureSwing, double error, boolean release, boolean restored) {
        public double margin() { return 1-peak; }
        public boolean done() { return restored || turn >= event.limit(); }
        public boolean engaged(int action) { return (actions & (1 << action))!=0; }
        public Grade grade() {
            if (!restored || release || margin()<.08 || pressureSwing>.26 || error>.30) return Grade.B;
            if (turn > event.targetTurns() || margin()<.21 || pressureSwing>.155 || error>.145
                    || (event==Case.HEAT && !engaged(0))) return Grade.A;
            return Grade.S;
        }
    }
    public static Trial start(Case event, Snapshot s) {
        Objects.requireNonNull(event);
        double heat=.51+.04*Math.tanh(s.coreK/1000)+.025*Math.tanh(s.thermalMW/1000);
        double pressure=1+.02*Math.tanh(s.pressureMPa/12);
        double reserve=switch(event) {
            case PUMP -> .51;
            case LEAK -> .91;
            case HYDROGEN -> .26;
            case XENON -> 1;
            case HEAT -> s.freeSalt;
        };
        return new Trial(event,0,event==Case.XENON?.60:1,heat,pressure,reserve,0,0,0,0,
                heat,pressure-1,0,false,false);
    }

    /** One decision and one observation. Passive systems persist after verification. */
    public static Trial next(Trial old, Move move) {
        Objects.requireNonNull(move);
        if (old.done()) return old;
        int turn=old.turn+1;
        double load=old.load, heat=old.heat, pressure=old.pressure;
        double reserve=old.reserve, burden=old.burden, trim=old.trim, error=old.error;
        boolean a=move==Move.FIRST, b=move==Move.SECOND, c=move==Move.THIRD;
        int flags=old.actions;
        boolean settled,release=old.release;
        double imbalance,pressureTarget;
        switch (old.event) {
            case PUMP -> {
                if (a) flags|=1;
                if (b || c) flags|=2;
                double reduction=c?.49:b?.23:0;
                if(c) error=Math.max(error,.24);
                load=Math.max(.23,load-reduction);
                reserve=.65*reserve+.35*((flags&1)!=0?.52:.06);
                imbalance=load+.05-reserve;
                pressureTarget=1+.21*imbalance;
                settled=(flags&3)==3 && load<=.36 && reserve>.42;
            }
            case LEAK -> {
                if (a) flags|=1;
                if (b) flags|=2;
                if (c) flags|=4;
                load=Math.max(.14,load*.70);
                reserve=bounded(reserve-((flags&4)==0?.075:0)+(b?.19:0),0,1.35);
                double cooling=((flags&1)==0?.13:.54)*Math.min(1,reserve);
                imbalance=load+.12-cooling;
                pressureTarget=.24+.76*reserve+.10*imbalance;
                settled=(flags&7)==7 && reserve>=.92 && reserve<=1.13 && load<.29;
                if (reserve<.30) release=true;
            }
            case HYDROGEN -> {
                if (a) flags|=1;
                if (b) flags|=2;
                if (c) flags|=4;
                load=Math.max(.16,load*.68);
                // A passive recombiner removes gas. Spray reduces steam pressure, not hydrogen.
                reserve=bounded(reserve+((flags&4)==0?.097:.014)-((flags&1)!=0?.144:0),0,1.6);
                double steam=(flags&4)!=0?.57*burden:.96*burden+.065+.04*load;
                burden=bounded(steam-(b?.19:0),-.32,.80);
                pressureTarget=1+.29*reserve+burden;
                imbalance=load-((flags&4)!=0?.55:.35);
                settled=(flags&7)==7 && reserve<.085 && Math.abs(burden)<.08;
                if (reserve>.80) release=true;
            }
            case XENON -> {
                // After a power reduction: delayed production from iodine versus loss.
                // These two pools are the excess over the new steady state.
                burden=.68*burden+.45*reserve;
                reserve*=.69;
                trim=bounded(trim+(a?.10:b?-.10:c?-.5*trim:0),-.20,.60);
                load=bounded(.60+trim-.48*burden,.04,1.25);
                error=Math.max(error,Math.abs(load-.60));
                imbalance=load-.60;
                pressureTarget=1+.38*imbalance;
                settled=turn>=8 && burden<.27 && Math.abs(imbalance)<.105 && Math.abs(trim)<.14;
            }
            case HEAT -> {
                if (b) load=Math.max(.26,load-.17);
                if (c) { load=Math.max(.26,load-.36);error=Math.max(error,.22); }
                // Borrowed thermal headroom is a copy. No charging or extraction in the world.
                double sink=turn<4?.37:.51;
                if (a && reserve>=.04 && load>sink) flags|=1;
                double dispatched=(flags&1)==0?0:Math.min(Math.min(.41,reserve*2.5),Math.max(0,load-sink));
                reserve=Math.max(0,reserve-dispatched*.40);
                burden=dispatched;
                imbalance=load-sink-dispatched;
                pressureTarget=1+.40*imbalance;
                settled=turn>=4 && load<=sink+.015 && dispatched<.02;
            }
            default -> throw new IllegalStateException();
        }
        heat=bounded(heat+.20*imbalance-.14*(heat-.54),.28,1.8);
        pressure=bounded(.5*pressure+.5*pressureTarget+.07*(heat-.54),.25,1.95);
        double peak=Math.max(old.peak,heat), swing=Math.max(old.pressureSwing,Math.abs(pressure-1));
        release|=heat>=1 || swing>=.48;
        int stable=settled && heat<=.70 && Math.abs(pressure-1)<=.125?old.stable+1:0;
        return new Trial(old.event,turn,load,heat,pressure,reserve,burden,trim,flags,stable,
                peak,swing,error,release,stable>=2);
    }
}
