package com.nucleolab.physics.fusion;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.radiation.DoseBreakdown;

/** Zero-dimensional teaching response. No transport solver, operating limits or engineering predictions. */
public final class TokamakSimulator {
    private static final double BETA_LIMIT = .065;
    private static final double PRESSURE = .080535;
    private static final double GLOW_DECAY = .42;

    private TokamakSimulator() {}

    /** Dimensionless Gamow-like response normalized at the Lawson optimum, not a Bosch-Hale data fit. */
    public static double reactivity(FusionFuel fuel, double temperatureKeV) {
        requireFinite(temperatureKeV);
        if (!(temperatureKeV > 0)) return 0;
        double u = temperatureKeV / fuel.optimumKeV;
        if (u == 0) return 0;
        return StrictMath.exp(9 * (1 - 1 / StrictMath.cbrt(u)) - (u - 1) / 3 - (2.0 / 3) * StrictMath.log(u));
    }

    /** Same contour function drives the operating point and both reference curves. */
    public static double lawson(FusionFuel fuel, double temperatureKeV, double gain) {
        requireFinite(temperatureKeV, gain);
        double rate = reactivity(fuel, temperatureKeV);
        if (rate == 0) return Double.POSITIVE_INFINITY;
        double u = temperatureKeV / fuel.optimumKeV;
        return gain * fuel.minimumTriple * u * u / rate;
    }

    public static double confinement(TokamakConfig config, double field) {
        requireFinite(field);
        if (!config.ready() || !(field > 0)) return 0;
        return 2 * StrictMath.pow(field / 5, 1.3);
    }

    private static double approach(double from, double target, double dt, double time) {
        return from + (target - from) * -StrictMath.expm1(-dt / time);
    }

    private static TokamakState shutdown(TokamakState old, boolean latch, String reason, double dt) {
        double glow = old.plasmaGlow() * StrictMath.exp(-dt / GLOW_DECAY);
        return new TokamakState(0, 0, 0, 0, 0, 0, 0, 0, glow < .002 ? 0 : glow, false, latch, reason);
    }

    public static TokamakState reset(TokamakState state, TokamakConfig config) {
        requireFinite(state.temperatureKeV(), state.density1e20m3(), state.confinementTimeS(),
                state.tripleProduct(), state.fusionPowerMW(), state.inputPowerMW(), state.gainQ(),
                state.betaRatio(), state.plasmaGlow());
        return config.ready() && state.disruptionLatched() ? shutdown(state, false, "idle", 0) : state;
    }

    public static TokamakState step(TokamakState old, TokamakConfig config, TokamakControlInput input, double seconds) {
        if (!(seconds >= 0 && seconds <= 3600)) throw new IllegalArgumentException("Invalid simulation interval");
        if (old.disruptionLatched()) return shutdown(old, true, old.statusCode(), seconds);
        boolean active = old.inputPowerMW() > 0 || input.enabled();
        if (!config.sealed()) return shutdown(old, active, "vacuum", seconds);
        if (!config.cryoCooled()) return shutdown(old, active, "cryo", seconds);
        if (!input.enabled() || input.heatingPowerMW() == 0 || input.fuelInjection() == 0)
            return shutdown(old, false, "idle", seconds);
        double field = input.magneticFieldTesla();
        if (field == 0) return shutdown(old, true, "field", seconds);
        double tau = confinement(config, field);
        int steps = Math.max(1, (int) Math.ceil(seconds * 20));
        double dt = seconds / steps;
        var state = old;
        for (int i = 0; i < steps; i++) {
            double n = approach(state.density1e20m3(), input.fuelInjection(), dt, .85);
            double charged = state.gainQ() * input.fuel().chargedFraction();
            // Saturate the thermal response. The gain itself still follows the plotted contours.
            double equilibrium = .69 * input.heatingPowerMW() * StrictMath.pow(field / 5, .34)
                    * (1 + .32 * charged / (1 + charged)) / (.8 + .2 * n);
            double t = approach(state.temperatureKeV(), equilibrium, dt, 1.5);
            double beta = PRESSURE * n * t / (field * field * BETA_LIMIT);
            if (beta > 1) return shutdown(state, true, "beta", (steps - i) * dt);
            double triple = n * t * tau;
            double q = triple / lawson(input.fuel(), t, 1);
            double fusion = q * input.heatingPowerMW();
            double glow = approach(state.plasmaGlow(), Math.min(1, .18 + .52 * t / input.fuel().optimumKeV
                    + .3 * Math.min(q, 1)), dt, .38);
            // 'ignited' denotes the game's Q=5 burning milestone. The plasma always needs its auxiliary source.
            state = new TokamakState(t, n, tau, triple, fusion, input.heatingPowerMW(), q, beta, glow, q >= 5,
                    false, q >= 5 ? "burn" : q >= 1 ? "gain" : "heat");
        }
        return state;
    }

    /** One game FE per MW per tick. The auxiliary load is paid before any surplus is exported. */
    public static int netFe(TokamakState state) {
        return (int) StrictMath.floor(state.fusionPowerMW() - state.inputPowerMW());
    }

    public static double breedPerSecond(FusionFuel fuel, TokamakState state, int blankets) {
        requireFinite(state.fusionPowerMW());
        return fuel == FusionFuel.DT ? Math.min(1, Math.max(0, blankets) / (double) TokamakConfig.BLANKETS)
                * Math.clamp(state.fusionPowerMW() / 100, 0, 1) / 25 : 0;
    }

    public static DoseBreakdown emission(FusionFuel fuel, double fusionMW, int blankets) {
        double fast = Math.max(0, fusionMW) * fuel.neutronFraction;
        double escaping = fast * 7 * StrictMath.exp(-.085 * Math.max(0, blankets));
        return new DoseBreakdown(0, 0, .025 * escaping, escaping);
    }
}
