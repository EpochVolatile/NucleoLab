package com.nucleolab.physics.reactor;

import com.nucleolab.physics.radiation.DoseBreakdown;

/** Heat is a remaining fraction of the game's initial cooling load. Only submerged time earns cooling credit. */
public final class DecayHeatModel {
    public enum Stage { HOT, COOLING, COOLED }
    public static final double INITIAL = 1;
    public static final double COOLED = 1.0 / 16;
    public static final int HALF_SECONDS = 5;
    public static final int WET_SECONDS = 4 * HALF_SECONDS;
    public static final DoseBreakdown SEALED_WASTE = new DoseBreakdown(0, 0, .035, 0);

    private DecayHeatModel() {}

    public static Stage stage(double heat) {
        if (!(heat >= 0 && heat <= INITIAL)) throw new IllegalArgumentException("Invalid heat");
        return heat <= COOLED ? Stage.COOLED : heat > .5 ? Stage.HOT : Stage.COOLING;
    }

    public static double step(double heat, boolean submerged, double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("Invalid cooling time");
        if (stage(heat) == Stage.COOLED || !submerged) return heat;
        double remaining = heat * StrictMath.pow(.5, seconds / HALF_SECONDS);
        return remaining <= COOLED + 1e-12 ? COOLED : remaining;
    }

    public static double wetSeconds(double heat) {
        if (stage(heat) == Stage.COOLED) return WET_SECONDS;
        return -HALF_SECONDS * StrictMath.log(heat) / StrictMath.log(2);
    }

    public static DoseBreakdown field(double heat, boolean submerged) {
        stage(heat);
        // The rack represents a complete pool in miniature. Ordinary intervening blocks still attenuate the ray.
        return new DoseBreakdown(0, 0, (3 + 90 * heat) * (submerged ? .012 : 1), 0);
    }
}
