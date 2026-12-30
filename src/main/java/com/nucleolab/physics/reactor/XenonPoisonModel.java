package com.nucleolab.physics.reactor;

import com.nucleolab.physics.nuclide.NuclideRegistry;

/** Dimensionless populations and flux. Only the two game decay constants come from the nuclide chart. */
public final class XenonPoisonModel {
    private static final double I = NuclideRegistry.require("i135").decayConstant();
    private static final double X = NuclideRegistry.require("xe135").decayConstant();
    private static final double SOURCE_I = .021;
    private static final double SOURCE_X = .001;
    private static final double CAPTURE = .058;

    private XenonPoisonModel() {}

    public record State(double iodine, double xenon) {
        public static final State EMPTY = new State(0, 0);

        public State {
            if (!Double.isFinite(iodine + xenon) || iodine < 0 || xenon < 0) {
                throw new IllegalArgumentException("Invalid poison population");
            }
        }

        /** Bounded negative contribution to the game's multiplication factor. */
        public double deltaK() { return -.012 * xenon / (1 + xenon); }
    }

    public static State equilibrium(double flux) {
        if (flux < 0 || !Double.isFinite(flux)) throw new IllegalArgumentException("Flux");
        return new State(SOURCE_I * flux / I, (SOURCE_I + SOURCE_X) * flux / (X + CAPTURE * flux));
    }

    /** Analytic propagation at constant flux, including the limit where both removal rates coincide. */
    public static State step(State old, double flux, double seconds) {
        if (flux < 0 || seconds < 0 || !Double.isFinite(flux + seconds)) {
            throw new IllegalArgumentException("Invalid flux or time");
        }
        if (seconds == 0) return old;
        double removal = X + CAPTURE * flux;
        double gap = Math.abs(removal - I);
        double convolution = StrictMath.exp(-Math.min(I, removal) * seconds)
                * (gap == 0 ? seconds : integral(gap, seconds));
        double iodine = old.iodine * StrictMath.exp(-I * seconds) + SOURCE_I * flux * integral(I, seconds);
        double xenon = old.xenon * StrictMath.exp(-removal * seconds)
                + (SOURCE_X + SOURCE_I) * flux * integral(removal, seconds)
                + (I * old.iodine - SOURCE_I * flux) * convolution;
        return new State(iodine, Math.max(0, xenon));
    }

    private static double integral(double rate, double seconds) {
        return -StrictMath.expm1(-rate * seconds) / rate;
    }

    public enum Phase { BUILDING, TRANSIENT, PAST_PEAK }

    /** A peak requires an observed rise followed by a decline after a real reduction in model power. */
    public record Lesson(State state, Phase phase, double highFlux, double atDrop, double peak, double exposure) {
        public static final Lesson EMPTY = new Lesson(State.EMPTY, Phase.BUILDING, 0, 0, 0, 0);
        public static final double FULL_EXPOSURE = 10;

        public boolean spent() { return exposure >= FULL_EXPOSURE; }

        public Lesson advance(double flux, boolean scram, double seconds) {
            return advance(flux,scram,seconds,false);
        }

        public Lesson advance(double flux,boolean scram,double seconds,boolean clad){
            return advance(flux,scram,seconds,clad,false);
        }

        public Lesson advance(double flux,boolean scram,double seconds,boolean clad,boolean screened){
            var next = step(state, flux, seconds);
            // Residual flux after a swap or a late opt-in cannot stand in for prior operation.
            double high = scram ? highFlux : Math.max(highFlux, flux);
            double used = scram ? exposure : Math.min(FULL_EXPOSURE, com.nucleolab.physics.field.FieldPhysics.exposure(exposure,
                    screened?com.nucleolab.physics.xfel.Materials.cladWear(Math.max(0,flux*seconds)):flux*seconds,clad));
            Phase stage = phase;
            double start = atDrop, max = peak;
            if (stage != Phase.BUILDING && !scram && flux >= .85 * high) {
                stage = Phase.BUILDING;
                high = flux;
                start = max = 0;
            }
            if (stage == Phase.BUILDING && high > .06 && (scram || flux < .55 * high)) {
                stage = Phase.TRANSIENT;
                start = max = state.xenon;
            }
            if (stage == Phase.TRANSIENT) {
                max = Math.max(max, next.xenon);
                if (max > start * 1.02 + .0001 && next.xenon < max - 1e-8) stage = Phase.PAST_PEAK;
            }
            return new Lesson(next, stage, high, start, max, used);
        }
    }
}
