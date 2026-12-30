package com.nucleolab.physics.reactor;

/** Recirculating classroom loop. The FE scale is a gameplay conversion. */
public final class HeatCycle {
    public static final int WATER_CHARGE_MB = 1000;
    private static final double EXCHANGE_MW_PER_K = 0.035;
    private static final double FE_PER_MW_SECOND = 2400;

    private HeatCycle() {}

    public static double cooling(ReactorState core, int water, int space) {
        if (!core.waterCovered() || core.scramActive() || water < WATER_CHARGE_MB || space <= 0
                || core.neutronFlux() <= ReactorSimulator.GLOW_THRESHOLD || core.keff() < 0.98 || core.keff() > 1.02) {
            return 0;
        }
        return EXCHANGE_MW_PER_K;
    }

    /** Starter balance only. 600 FE/t, 90% conversion before the cap. */
    public static int teaching(int gross,double seconds){
        return (int)Math.max(0,Math.min(gross*.9,12000*seconds));
    }
    public static int generated(ReactorState before, ReactorState after, double sink, double seconds, int space) {
        if (after.scramActive() || !after.waterCovered() || space <= 0 || sink <= 0 || seconds <= 0) return 0;
        double meanRise = Math.max(0, (before.coreTempKelvin() + after.coreTempKelvin()) / 2 - ReactorSimulator.AMBIENT_K);
        return (int) Math.min(space, meanRise * sink * seconds * FE_PER_MW_SECOND);
    }
}
