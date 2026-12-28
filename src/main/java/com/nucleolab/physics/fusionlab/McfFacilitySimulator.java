package com.nucleolab.physics.fusionlab;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.radiation.DoseBreakdown;

/**
 * Pure-Java 0D physics simulator for all 7 Magnetic Confinement Fusion experimental routes:
 * Superconducting Tokamak (ITER/BEST/HL-3/EAST/KSTAR), Compact HTS High-Field Tokamak (SPARC),
 * Copper-Coil Pulsed Tokamak (J-TEXT), Stellarator (W7-X/LHD, zero plasma current & disruption-free),
 * Spherical Tokamak (NSTX-U/MAST-U/EXL-50U, high-beta cored apple), Reversed-Field Pinch (KTX/RFX/MST,
 * self-organized edge field reversal F < 0), and Tandem Magnetic Mirror (GDT/WHAM, loss cone 1/R_m).
 *
 * Strictly distinguishes scientific plasma gain Q_plasma = P_fus / P_aux from overall wall-plug
 * gain Q_wall = P_fus / P_wall, emphasizing that MCF devices are experimental science platforms.
 */
public final class McfFacilitySimulator {
    /** Exact SI beta prefactor: 2 * 1e20 * 1 keV / (1 T^2 / (2 mu_0)) = 0.080535. */
    private static final double SI_BETA_FACTOR = 0.080535;
    private static final double GLOW_DECAY = 0.45;
    private static final double WALL_HEATING_EFFICIENCY = 0.55;

    private McfFacilitySimulator() {}

    /** Dimensionless Gamow-like thermal reactivity normalized to 1.0 at fuel.optimumKeV. */
    public static double reactivity(FusionPlasmaFuel fuel, double temperatureKeV) {
        requireFinite(temperatureKeV);
        if (!(temperatureKeV > 0.0)) return 0.0;
        double u = temperatureKeV / fuel.optimumKeV;
        if (u == 0) return 0;
        return StrictMath.exp(9.0 * (1.0 - 1.0 / StrictMath.cbrt(u)) - (u - 1.0) / 3.0
                - (2.0 / 3.0) * StrictMath.log(u));
    }

    /** Lawson triple product contour n * T * tau_E (in 10^20 keV s m^-3) required for gain Q. */
    public static double lawson(FusionPlasmaFuel fuel, double temperatureKeV, double gain) {
        requireFinite(temperatureKeV, gain);
        double rate = reactivity(fuel, temperatureKeV);
        if (rate <= 0.0) return Double.POSITIVE_INFINITY;
        double u = temperatureKeV / fuel.optimumKeV;
        return gain * fuel.minimumTriple * u * u / rate;
    }

    public static McfFacilityState reset(McfFacilityState state, McfFacilitySpec spec) {
        requireFinite(state.temperatureKeV(), state.density1e20m3(), state.confinementTimeS(),
                state.tripleProduct(), state.plasmaCurrentMA(), state.betaPercent(), state.betaFraction(),
                state.fieldReversalF(), state.lossConeFraction(), state.divertorHeatFluxMWm2(),
                state.fusionPowerMW(), state.auxHeatingMW(), state.wallPlugInputMW(), state.qPlasma(),
                state.qWall(), state.pulseElapsedSeconds(), state.coilThermalFraction(), state.plasmaGlow(),
                spec.majorRadiusM(), spec.minorRadiusM(), spec.baseMirrorRatio());
        if (!spec.ready()) return state;
        if (!state.disruptionLatched() && !"copper_overheat".equals(state.statusCode())) return state;
        return new McfFacilityState(0, 0, 0, 0, 0, 0, 0, 1.0,
                spec.archetype() == FusionArchetype.MAGNETIC_MIRROR ? 1.0 / Math.max(1.5, spec.baseMirrorRatio()) : 0.0,
                0, 0, 0, 0, 0, 0, 0, Math.max(0.0, state.coilThermalFraction() * 0.25), 0, false, false, "idle");
    }

    public static McfFacilityState step(McfFacilityState old, McfFacilitySpec spec,
                                        McfControlInput input, double seconds) {
        if (!(seconds >= 0.0 && seconds <= 3600.0)) {
            throw new IllegalArgumentException("Invalid simulation interval: " + seconds);
        }
        double mirrorRatio = effectiveMirrorRatio(spec, input);
        double lossCone = spec.archetype() == FusionArchetype.MAGNETIC_MIRROR ? 1.0 / mirrorRatio : 0.0;

        if (old.disruptionLatched()) {
            return coolDown(old, true, old.statusCode(), lossCone, seconds);
        }
        boolean wasRunning = old.auxHeatingMW() > 0.0 || old.plasmaGlow() > 0.05;
        if (!spec.vacuumSealed()) {
            return coolDown(old, wasRunning && spec.archetype().hasPlasmaCurrent, "vacuum", lossCone, seconds);
        }
        if (spec.coilCount() < 4) {
            return coolDown(old, false, "coils", lossCone, seconds);
        }
        if (!spec.cryoSatisfied()) {
            return coolDown(old, wasRunning && spec.archetype().hasPlasmaCurrent, "cryo", lossCone, seconds);
        }
        if ("copper_overheat".equals(old.statusCode()) && old.coilThermalFraction() > 0.20) {
            return coolDown(old, false, "copper_overheat", lossCone, seconds);
        }
        if (!input.enabled() || input.heatingPowerMW() <= 0.0) {
            return coolDown(old, false, "idle", lossCone, seconds);
        }

        double maxField = spec.magnetTech().maxFieldTesla;
        double field = Math.min(input.magneticFieldTesla(), maxField);
        if (field <= 0.05) {
            return coolDown(old, wasRunning && spec.archetype().hasPlasmaCurrent, "field", lossCone, seconds);
        }

        // Stellarators and Mirrors carry zero net plasma current and strictly require external RF/NBI heating.
        double effectiveHeating = spec.heatingInjectorCount() > 0
                ? input.heatingPowerMW()
                : (spec.archetype().hasPlasmaCurrent ? Math.min(input.heatingPowerMW(), 12.0) : 0.0);
        if (effectiveHeating <= 0.0) {
            return coolDown(old, false, "no_heating", lossCone, seconds);
        }

        int steps = Math.max(1, (int) Math.ceil(seconds * 20.0));
        double dt = seconds / steps;
        var state = old;
        for (int i = 0; i < steps; i++) {
            double coilHeat = state.coilThermalFraction();
            if (spec.magnetTech() == MagnetTechnology.COPPER_PULSE) {
                double heatRate = Math.pow(field / 2.6, 2.0) / Math.max(10.0, spec.magnetTech().maxPulseSeconds);
                coilHeat = Math.min(1.0, coilHeat + heatRate * dt);
                if (coilHeat >= 1.0) {
                    return new McfFacilityState(0, 0, 0, 0, 0, 0, 0, 1.0, lossCone, 0, 0, 0, 0, 0, 0,
                            state.pulseElapsedSeconds(), 1.0, state.plasmaGlow() * 0.5, false, false, "copper_overheat");
                }
            } else {
                coilHeat = Math.max(0.0, coilHeat - dt * 0.10);
            }

            double n = approach(state.density1e20m3(), input.fuelDensityTarget(), dt, 0.90);
            boolean hMode = supportsHMode(spec) && effectiveHeating >= lhThresholdMW(spec, field, n);
            double tau = confinementTime(spec, field, mirrorRatio, lossCone, hMode);
            double ip = plasmaCurrentMA(spec, field);
            double fReversal = spec.archetype() == FusionArchetype.REVERSED_FIELD_PINCH
                    ? -Math.min(0.45, 0.14 + 0.09 * Math.min(2.5, ip))
                    : 1.0;

            double chargedSelfHeat = state.qPlasma() * input.fuel().chargedFraction();
            double selfHeatBoost = 1.0 + 0.58 * chargedSelfHeat / (1.0 + 0.45 * chargedSelfHeat);
            double lossFactor = spec.archetype() == FusionArchetype.MAGNETIC_MIRROR
                    ? Math.max(0.20, 1.0 - 0.85 * lossCone)
                    : 1.0;
            double geomFactor = Math.pow(Math.max(1.5, spec.majorRadiusM()) / 3.5, 0.25);
            double tEq = 0.27 * Math.pow(effectiveHeating, 0.72) * Math.pow(tau, 0.55)
                    * selfHeatBoost * lossFactor * geomFactor / (0.65 + 0.35 * n);

            // Stellarator has zero net plasma current (I_p = 0) -> disruption-free soft beta saturation!
            double bEff = effectiveBetaField(spec, field, ip);
            double betaLimit = spec.archetype().betaLimit;
            boolean betaClamped = false;
            if (!spec.archetype().hasPlasmaCurrent && betaLimit > 0.0) {
                double maxStableT = 0.96 * betaLimit * bEff * bEff / Math.max(1e-6, SI_BETA_FACTOR * n);
                if (tEq > maxStableT) {
                    tEq = maxStableT;
                    betaClamped = true;
                }
            }

            double temp = approach(state.temperatureKeV(), tEq, dt, 1.40);
            double beta = SI_BETA_FACTOR * n * temp / Math.max(0.04, bEff * bEff);
            double betaFrac = betaLimit > 0.0 ? beta / betaLimit : 0.0;

            if (spec.archetype().hasPlasmaCurrent && betaFrac > 1.0) {
                return coolDown(state, true, "disruption_beta", lossCone, (steps - i) * dt);
            }

            double triple = n * temp * tau;
            double qPlasma = triple / lawson(input.fuel(), temp, 1.0);
            double fusionMW = qPlasma * effectiveHeating;

            double magnetWallMW = spec.magnetTech() == MagnetTechnology.COPPER_PULSE
                    ? spec.magnetTech().baselinePowerMW * Math.pow(field / 2.5, 2.0)
                    : spec.magnetTech().baselinePowerMW;
            double wallPlugMW = effectiveHeating / WALL_HEATING_EFFICIENCY + magnetWallMW + 4.0;
            double qWall = wallPlugMW > 0.0 ? fusionMW / wallPlugMW : 0.0;

            double exhaustMW = effectiveHeating + fusionMW * input.fuel().chargedFraction();
            double divertorAreaM2 = Math.max(4.0, spec.divertorCount() * 1.4 + spec.majorRadiusM() * 1.2);
            double divertorFlux = exhaustMW / divertorAreaM2;

            double targetGlow = Math.min(1.0, 0.22 + 0.48 * Math.min(1.2, temp / Math.max(4.0, input.fuel().optimumKeV * 0.75))
                    + 0.25 * Math.min(1.0, qPlasma) + (hMode ? 0.12 : 0.0));
            double glow = approach(state.plasmaGlow(), targetGlow, dt, 0.35);

            String status = determineStatus(spec.archetype(), qPlasma, hMode, betaClamped, fReversal);
            state = new McfFacilityState(
                    temp, n, tau, triple, ip, beta * 100.0, betaFrac, fReversal, lossCone,
                    divertorFlux, fusionMW, effectiveHeating, wallPlugMW, qPlasma, qWall,
                    state.pulseElapsedSeconds() + dt, coilHeat, glow, hMode, false, status
            );
        }
        return state;
    }

    public static DoseBreakdown emission(FusionPlasmaFuel fuel, double fusionMW, int blankets) {
        double fast = Math.max(0.0, fusionMW) * fuel.neutronFraction;
        double escaping = fast * 1.4 * StrictMath.exp(-0.045 * Math.max(0, blankets));
        return new DoseBreakdown(0.0, 0.0, 0.025 * escaping, escaping);
    }

    /** Wall-plug electrical consumption in game FE/t required to operate the experimental facility. */
    public static int wallPlugFePerTick(McfFacilityState state) {
        return Math.max(0, (int) Math.round(state.wallPlugInputMW() * 2.0));
    }

    private static double effectiveMirrorRatio(McfFacilitySpec spec, McfControlInput input) {
        if (spec.archetype() != FusionArchetype.MAGNETIC_MIRROR) return 1.0;
        double base = Math.max(2.0, spec.baseMirrorRatio());
        return Math.max(1.5, Math.min(12.0, input.mirrorRatioSetting() > 0 ? input.mirrorRatioSetting() : base));
    }

    private static boolean supportsHMode(McfFacilitySpec spec) {
        return (spec.archetype().isTokamakFamily() || spec.archetype() == FusionArchetype.STELLARATOR)
                && spec.divertorCount() >= 4;
    }

    private static double lhThresholdMW(McfFacilitySpec spec, double field, double n) {
        return Math.max(8.0, 4.5 * Math.pow(Math.max(0.4, n), 0.7) * Math.pow(Math.max(0.5, field), 0.8)
                * Math.pow(Math.max(1.5, spec.majorRadiusM()) / 3.0, 1.1));
    }

    private static double confinementTime(McfFacilitySpec spec, double field, double mirrorRatio,
                                          double lossCone, boolean hMode) {
        double sizeScale = Math.pow(Math.max(1.5, spec.majorRadiusM()) / 3.2, 1.10)
                * Math.pow(Math.max(0.6, spec.minorRadiusM()) / 1.1, 0.70);
        double fieldScale = Math.pow(Math.max(0.3, field) / 5.0, 1.35);
        double base = switch (spec.archetype()) {
            case TOKAMAK_SUPERCONDUCTING -> 1.20 * sizeScale * fieldScale;
            case TOKAMAK_HTS_COMPACT -> 1.48 * sizeScale * fieldScale;
            case TOKAMAK_COPPER -> 0.82 * sizeScale * fieldScale;
            case STELLARATOR -> 1.12 * sizeScale * fieldScale;
            case SPHERICAL_TOKAMAK -> 1.15 * sizeScale * Math.pow(Math.max(0.3, field) / 2.0, 1.05);
            case REVERSED_FIELD_PINCH -> 0.30 * sizeScale * Math.pow(Math.max(0.3, field) / 1.2, 0.85);
            case MAGNETIC_MIRROR -> 0.55 * Math.max(0.15, 1.0 - lossCone)
                    * Math.sqrt(Math.max(1.5, mirrorRatio) / 3.0) * Math.pow(Math.max(0.4, field) / 2.5, 0.90);
            default -> 0.0;
        };
        return base * (hMode ? 1.42 : 1.0);
    }

    private static double plasmaCurrentMA(McfFacilitySpec spec, double field) {
        if (!spec.archetype().hasPlasmaCurrent) return 0.0;
        double a = Math.max(0.6, spec.minorRadiusM());
        double r0 = Math.max(1.5, spec.majorRadiusM());
        return switch (spec.archetype()) {
            case TOKAMAK_SUPERCONDUCTING -> 2.1 * field * a * a / r0;
            case TOKAMAK_HTS_COMPACT -> 2.0 * field * a * a / r0;
            case TOKAMAK_COPPER -> 1.6 * field * a * a / r0;
            case SPHERICAL_TOKAMAK -> 2.6 * field * a * a / r0;
            case REVERSED_FIELD_PINCH -> 1.8 * field * a;
            default -> 0.0;
        };
    }

    private static double effectiveBetaField(McfFacilitySpec spec, double field, double ipMA) {
        if (spec.archetype() == FusionArchetype.REVERSED_FIELD_PINCH) {
            double bPol = 0.20 * ipMA / Math.max(0.5, spec.minorRadiusM());
            return Math.hypot(field, bPol);
        }
        return field;
    }

    private static String determineStatus(FusionArchetype arch, double qPlasma, boolean hMode,
                                          boolean betaClamped, double fReversal) {
        if (arch == FusionArchetype.REVERSED_FIELD_PINCH && fReversal < 0.0) return "field_reversed";
        if (arch == FusionArchetype.MAGNETIC_MIRROR) return "mirror_trapped";
        if (qPlasma >= 5.0) return "burning_plasma";
        if (betaClamped) return "beta_clamped";
        if (hMode) return "h_mode_steady";
        return "experimental_pulse";
    }

    private static McfFacilityState coolDown(McfFacilityState old, boolean latch, String reason,
                                             double lossCone, double dt) {
        double glow = old.plasmaGlow() * StrictMath.exp(-dt / GLOW_DECAY);
        if (glow < 0.002) glow = 0.0;
        double coilHeat = Math.max(0.0, old.coilThermalFraction() - dt * 0.08);
        return new McfFacilityState(0, 0, 0, 0, 0, 0, 0, 1.0, lossCone, 0, 0, 0, 0, 0, 0,
                0, coilHeat, glow, false, latch, reason);
    }

    private static double approach(double from, double target, double dt, double tau) {
        return from + (target - from) * -StrictMath.expm1(-dt / tau);
    }
}
