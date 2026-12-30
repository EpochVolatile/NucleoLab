package com.nucleolab.physics.reactor;

import com.nucleolab.physics.radiation.DoseBreakdown;

import static com.nucleolab.physics.reactor.ReactorCellType.*;

/**
 * Dimensionless teaching model. The grid score, kinetics time scale and heat
 * capacity are deliberately game-specific. No transport or fuel design data.
 */
public final class ReactorSimulator {
    public static final double BETA_EFF = 0.0065;
    public static final double AMBIENT_K = 300;
    public static final double POOL_COOLING = 0.07;
    public static final double GLOW_THRESHOLD = 0.03;
    private static final double PROMPT_TIME = 0.05;
    private static final double PRECURSOR_RATE = 0.22;
    private static final double HEAT_CAPACITY = 4.0;
    private static final int[] DX = {-1, 1, 0, 0};
    private static final int[] DZ = {0, 0, -1, 1};

    private final double coldK;
    private final double rodWorth;
    private final boolean fueled;

    public ReactorSimulator(ReactorGrid grid) {
        int fuel = grid.count(LEU_FUEL_ROD);
        fueled = fuel > 0;
        double moderation = 0;
        int reflectors = 0;
        for (int z = 0; z < grid.size(); z++) {
            for (int x = 0; x < grid.size(); x++) {
                if (grid.cell(x, z) != LEU_FUEL_ROD) continue;
                int moderators = 0;
                for (int d = 0; d < 4; d++) {
                    switch (grid.cell(x + DX[d], z + DZ[d])) {
                        case WATER_COOLANT, GRAPHITE_MODERATOR -> moderators++;
                        case REFLECTOR -> reflectors++;
                        default -> {}
                    }
                }
                moderation += Math.min(1, moderators / 3.0);
            }
        }
        coldK = !fueled ? 0 : 0.56 + 0.452 * moderation / fuel
                + Math.min(0.02, 0.008 * (fuel - 1)) + 0.001 * reflectors / fuel;
        rodWorth = 0.24 + 0.02 * Math.min(2, grid.count(CONTROL_ROD));
    }

    public double keff(double insertion, double kelvin) {
        if (!fueled) return 0;
        return Math.max(0.01, coldK - rodWorth * StrictMath.pow(insertion, 1.6) - 0.00028 * (kelvin - AMBIENT_K));
    }

    /** Each controller update advances a small game-time interval, even for a cooled-down core. */
    public ReactorState step(ReactorState old, ReactorControlInput control, boolean waterCovered, double seconds) {
        return step(old, control, waterCovered, seconds, 0);
    }

    public ReactorState step(ReactorState old, ReactorControlInput control, boolean waterCovered, double seconds,
                             double deltaKXe) {
        if (!Double.isFinite(deltaKXe) || deltaKXe > 0) throw new IllegalArgumentException("Invalid xenon contribution");
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("Invalid step");
        double flux = old.neutronFlux();
        double precursors = old.delayedPrecursor();
        double temp = old.coreTempKelvin();
        String trip = old.scramActive() ? old.statusCode() : null;
        if (trip == null && control.scramRequested()) trip = "scram";
        if (trip == null && (!waterCovered || !fueled)) trip = "lost_water";
        int steps = Math.max(1, (int) Math.ceil(seconds / 0.025));
        double dt = seconds / steps;
        double k = 0;
        for (int i = 0; i <= steps; i++) {
            k = Math.max(0, keff(trip == null ? control.controlRodInsertion() : 1, temp) + deltaKXe);
            if (trip == null && control.safetyInterlockEnabled()) {
                if (temp > 520) trip = "overheat";
                else if (k > 1.015) trip = "high_k";
                if (trip != null) k = Math.max(0, keff(1, temp) + deltaKXe);
            }
            if (i == steps) break;
            // A single precursor group delays a fraction of the response.
            double delayed = PRECURSOR_RATE * precursors;
            double production = BETA_EFF * flux / PROMPT_TIME;
            double source = trip == null ? 0.004 : 0;
            double gain = ((k - 1) * flux / PROMPT_TIME - production) + delayed + source;
            precursors = Math.max(0, precursors + dt * (production - delayed));
            flux = Math.max(0, flux + dt * gain);
            // Implicit cooling keeps the heat balance stable even with a large sink.
            temp = AMBIENT_K + (temp - AMBIENT_K + dt * power(flux) / HEAT_CAPACITY)
                    / (1 + dt * control.coolingRateMWPerK() / HEAT_CAPACITY);
        }
        boolean tripped = trip != null;
        String status = tripped ? trip : k < 0.998 ? "subcritical" : k > 1.002 ? "rising" : "critical";
        double glow = waterCovered ? Math.clamp((flux - GLOW_THRESHOLD) / 0.6, 0, 1) : 0;
        return new ReactorState(flux, precursors, k, temp, power(flux), glow, tripped, waterCovered, status);
    }

    public record Coupled(ReactorState reactor, XenonPoisonModel.Lesson lesson) {}

    /** Hold flux fixed over at most one controller interval and feed back poison on every kinetics substep. */
    public Coupled stepWithXenon(ReactorState core, ReactorControlInput control, boolean covered, double seconds,
                                XenonPoisonModel.Lesson lesson) {
        return stepWithXenon(core,control,covered,seconds,lesson,false);
    }

    public Coupled stepWithXenon(ReactorState core, ReactorControlInput control, boolean covered, double seconds,
                                XenonPoisonModel.Lesson lesson, boolean clad) {
        return stepWithXenon(core,control,covered,seconds,lesson,clad,false);
    }

    public Coupled stepWithXenon(ReactorState core, ReactorControlInput control, boolean covered, double seconds,
                                XenonPoisonModel.Lesson lesson, boolean clad, boolean screened) {
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("Invalid step");
        int count = Math.max(1, (int) Math.ceil(seconds / .25));
        double dt = seconds / count;
        for (int i = 0; i < count; i++) {
            lesson = lesson.advance(core.neutronFlux(), core.scramActive() || control.scramRequested(),dt,clad,screened);
            core = step(core, control, covered, dt, lesson.state().deltaK());
        }
        return new Coupled(core, lesson);
    }

    public ReactorState reset(ReactorState old) {
        return reset(old, 0);
    }

    public ReactorState reset(ReactorState old, double deltaKXe) {
        if (!Double.isFinite(deltaKXe) || deltaKXe > 0) throw new IllegalArgumentException("Invalid xenon contribution");
        if (!old.waterCovered() || old.coreTempKelvin() > 520 || !fueled) return old;
        return new ReactorState(old.neutronFlux(), old.delayedPrecursor(), Math.max(0, keff(1, old.coreTempKelvin()) + deltaKXe),
                old.coreTempKelvin(), old.thermalPowerMW(), old.cherenkovIntensity(), false, true, "subcritical");
    }

    public static DoseBreakdown radiation(ReactorState state) {
        double flux = state.neutronFlux();
        return new DoseBreakdown(0, 0, flux * 80, flux * 40);
    }

    private static double power(double flux) {
        return flux * 5.0;
    }
}
