package com.nucleolab.physics.plant;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.radiation.DoseBreakdown;

/**
 * Pure-Java multi-spectrum modular reactor simulator supporting PWR, BWR, MSR (thermal & fast),
 * SFR, and Part 2 archetypes via unified point-kinetics, void feedback, pressure, breeding,
 * and passive MSR freeze-plug drainage.
 */
public final class ModularReactorSimulator {
    private static final double AMBIENT_K = 300.0;
    private static final double BETA_EFF = 0.0065;
    private static final double PRECURSOR_LAMBDA = 0.12;
    private static final double GENERATION_TIME = 0.08;
    public static final double FREEZE_PLUG_MELT_K = 1020.0;

    private ModularReactorSimulator() {}

    public static double coldKeff(PlantAssemblySpec spec, ClassifiedReactor classified, double rodInsertion) {
        requireFinite(rodInsertion, classified.voidReactivityCoeff(), classified.xenonSensitivity(),
                classified.breedingRatioPotential());
        if (!classified.operable() || spec.fuelColumns() <= 0) return 0.45;
        double fuelTerm = 0.90 + 0.08 * spec.fuel().baseReactivityFactor;
        double modTerm = switch (classified.spectrum()) {
            case THERMAL -> {
                double ratio = (double) spec.moderatorColumns() / Math.max(1, spec.fuelColumns());
                double modBonus = 0.075 * Math.min(1.0, Math.sqrt(Math.max(0.0, ratio)));
                if (spec.moderator() == ModeratorType.HEAVY_WATER) modBonus += 0.045;
                if (spec.moderator() == ModeratorType.GRAPHITE && spec.fuel() == FuelRoute.NATURAL_URANIUM) {
                    modBonus += 0.042;
                }
                yield modBonus;
            }
            case FAST -> spec.fuel().fastCapable ? 0.075 : -0.35;
        };
        double sizeBonus = Math.min(0.04, 0.015 * Math.log(1.0 + spec.fuelColumns()));
        double rodWorth = 0.34 * Math.clamp(rodInsertion, 0.0, 1.0);
        double k0 = fuelTerm + modTerm + sizeBonus - rodWorth;
        return Math.clamp(k0, 0.35, 1.15);
    }

    public static ModularReactorState step(ModularReactorState prev, PlantAssemblySpec spec,
                                           ClassifiedReactor classified, ModularReactorControl control,
                                           double dtSeconds) {
        if (dtSeconds < 0 || !Double.isFinite(dtSeconds)) throw new IllegalArgumentException("Invalid dt");
        if (!classified.operable()) {
            double cooled = approach(prev.coreTempK(), AMBIENT_K, dtSeconds, 6.0);
            double outlet = approach(prev.coolantOutletK(), AMBIENT_K, dtSeconds, 4.0);
            double glow = approach(prev.coreGlow(), 0.0, dtSeconds, 0.8);
            return new ModularReactorState(0, 0, coldKeff(spec, classified, 1.0), cooled, outlet,
                    0.1, 0, 0, 0, classified.breedingRatioPotential(), prev.breedingProgress(), glow,
                    prev.freezePlugMelted(), prev.saltDrained(), prev.scramLatched(), classified.diagnosticCode(),
                    0.0, prev.hydrogenProgress(), prev.fuelDepletion(), prev.onlineRefuelCount());
        }
        if (prev.saltDrained()) {
            double cooled = approach(prev.coreTempK(), AMBIENT_K, dtSeconds, 5.0);
            double outlet = approach(prev.coolantOutletK(), AMBIENT_K, dtSeconds, 4.0);
            double glow = approach(prev.coreGlow(), 0.0, dtSeconds, 0.6);
            return new ModularReactorState(0, 0, 0.0, cooled, outlet, 0.1, 0, 0, 0,
                    classified.breedingRatioPotential(), prev.breedingProgress(), glow,
                    true, true, true, "drained",
                    0.0, prev.hydrogenProgress(), prev.fuelDepletion(), prev.onlineRefuelCount());
        }
        if (control.testFreezePlug() && spec.hasFreezePlug() && spec.hasDrainTank()
                && spec.coolant() == CoolantType.MOLTEN_SALT) {
            return new ModularReactorState(0, 0, 0.0, prev.coreTempK(), prev.coolantOutletK(), 0.1, 0, 0, 0,
                    classified.breedingRatioPotential(), prev.breedingProgress(), 0.2,
                    true, true, true, "drained",
                    0.0, prev.hydrogenProgress(), prev.fuelDepletion(), prev.onlineRefuelCount());
        }

        int steps = Math.max(1, (int) Math.ceil(dtSeconds / 0.05));
        double h = dtSeconds / steps;

        double flux = prev.neutronFlux();
        double prec = prev.delayedPrecursor();
        double temp = prev.coreTempK();
        double outlet = prev.coolantOutletK();
        double pressure = prev.pressureMPa();
        double voidFrac = prev.voidFraction();
        double xeDelta = prev.xenonDeltaK();
        double breedProg = prev.breedingProgress();
        double glow = prev.coreGlow();
        double processHeatMW = prev.processHeatMW();
        double hydrogenProg = prev.hydrogenProgress();
        double depletion = prev.fuelDepletion();
        int refuelCount = prev.onlineRefuelCount();
        boolean scram = prev.scramLatched() || control.scramRequested();
        boolean melted = prev.freezePlugMelted();
        boolean drained = prev.saltDrained();
        double keff = prev.keff();
        double thermalMW = prev.thermalPowerMW();

        // CANDU / PHWR and British Magnox/AGR support online refueling without shutting down!
        if (control.onlineRefuelRequested() && spec.hasOnlineRefueler()
                && (classified.archetype() == ReactorArchetype.PHWR_CANDU
                        || classified.archetype() == ReactorArchetype.MAGNOX_AGR)
                && !scram && control.enabled()) {
            depletion = 0.0;
            refuelCount++;
        }

        double nominalTempK = nominalOperatingTempK(spec.coolant(), spec.fuel());
        double tripTempK = switch (spec.coolant()) {
            case HELIUM_GAS -> spec.fuel() == FuelRoute.TRISO_PEBBLE ? 1520.0 : 1320.0;
            case CARBON_DIOXIDE -> spec.fuel() == FuelRoute.NATURAL_URANIUM ? 860.0 : 1040.0;
            case MOLTEN_SALT -> 1080.0;
            case LIQUID_SODIUM, LEAD_BISMUTH -> 1040.0;
            case SUPERCRITICAL_WATER -> 960.0;
            default -> 760.0;
        };

        for (int i = 0; i < steps; i++) {
            double effectiveInsertion = (!control.enabled() || scram) ? 1.0 : control.rodInsertion();
            double targetPressure = targetPressureMPa(spec, temp, control.enabled() && !scram);
            pressure = approach(pressure, targetPressure, h, 2.0);

            // Boiling void fraction: PWR/PHWR stay subcooled, BWR/RBMK boil in-core, SCWR has no boiling boundary!
            double targetVoid = computeVoidFraction(spec, classified, temp, pressure);
            voidFrac = approach(voidFrac, targetVoid, h, 1.2);
            if (targetVoid == 0.0 && voidFrac < 1e-3) voidFrac = 0.0;

            // Equilibrium xenon worth scaled strongly by spectrum (fast reactors ~6% of thermal!)
            double targetXe = -0.006 * classified.xenonSensitivity() * (flux / (15.0 + flux));
            xeDelta = approach(xeDelta, targetXe, h, 18.0);

            double baseK = coldKeff(spec, classified, effectiveInsertion);
            double dopplerFeedback = -0.021 * Math.max(0.0, temp - AMBIENT_K) / Math.max(100.0, nominalTempK - AMBIENT_K);
            double voidFeedback = classified.voidReactivityCoeff() * voidFrac;
            double burnupPenalty = (classified.archetype() == ReactorArchetype.PHWR_CANDU
                    || classified.archetype() == ReactorArchetype.MAGNOX_AGR) ? -0.015 * depletion : 0.0;
            keff = Math.clamp(baseK + dopplerFeedback + voidFeedback + xeDelta + burnupPenalty, 0.25, 1.15);

            // Safety interlock & MSR passive freeze-plug check
            if (spec.coolant() == CoolantType.MOLTEN_SALT && spec.hasFreezePlug() && spec.hasDrainTank()
                    && temp >= FREEZE_PLUG_MELT_K) {
                melted = true;
                drained = true;
                scram = true;
                flux = 0;
                prec = 0;
                keff = 0;
                thermalMW = 0;
                break;
            }
            if (control.safetyInterlock() && !scram && (temp >= tripTempK || keff > 1.035)) {
                scram = true;
                keff = Math.min(keff, coldKeff(spec, classified, 1.0));
            }

            if (control.enabled() && !scram) {
                double sourceTerm = 1.2;
                double rho = (keff - 1.0) / Math.max(0.1, keff);
                double dFlux = ((rho - BETA_EFF) / GENERATION_TIME) * flux + PRECURSOR_LAMBDA * prec + sourceTerm;
                double dPrec = (BETA_EFF / GENERATION_TIME) * flux - PRECURSOR_LAMBDA * prec;
                flux = Math.clamp(flux + dFlux * h, 0.0, 260.0);
                prec = Math.clamp(prec + dPrec * h, 0.0, 400.0);
            } else {
                flux = Math.max(0.0, flux * Math.exp(-h * 2.8));
                prec = Math.max(0.0, prec * Math.exp(-h * 0.45));
            }

            thermalMW = flux * 1.15 * spec.scalePowerFactor();
            double flow = spec.hasPrimaryPump() ? (0.12 + 0.88 * control.pumpDemand())
                    : (spec.hasIntegralModule() ? 0.90 : 0.10);
            double nominalRemoval = (115.0 * spec.scalePowerFactor()) / Math.max(100.0, nominalTempK - AMBIENT_K);
            double heatRemovalCoeff = nominalRemoval * flow;
            double targetTemp = AMBIENT_K + thermalMW / Math.max(0.05, heatRemovalCoeff);
            targetTemp = Math.min(targetTemp, 1280.0);
            temp = approach(temp, targetTemp, h, 3.0);
            double targetOutlet = AMBIENT_K + (temp - AMBIENT_K) * (0.76 + 0.18 * flow);
            outlet = approach(outlet, targetOutlet, h, 1.8);

            if (classified.breederCapable() && thermalMW > 10.0) {
                double rate = (classified.breedingRatioPotential() - 0.95) * (thermalMW / 140.0) / 18.0;
                breedProg = Math.min(1.0, breedProg + rate * h);
            }
            if ((classified.archetype() == ReactorArchetype.PHWR_CANDU
                    || classified.archetype() == ReactorArchetype.MAGNOX_AGR) && thermalMW > 10.0) {
                depletion = Math.min(1.0, depletion + (thermalMW / (140.0 * spec.scalePowerFactor())) * h / 45.0);
            }
            if (spec.hasProcessHeatReformer() && outlet >= 850.0 && thermalMW > 10.0 && !scram && control.enabled()) {
                double targetHeat = thermalMW * 0.35 * Math.clamp((outlet - 800.0) / 300.0, 0.25, 1.0);
                processHeatMW = approach(processHeatMW, targetHeat, h, 2.0);
                hydrogenProg = Math.min(1.0, hydrogenProg + (processHeatMW / 45.0) * h / 10.0);
            } else {
                processHeatMW = approach(processHeatMW, 0.0, h, 2.0);
            }

            double targetGlow = drained ? 0.0
                    : Math.clamp(thermalMW / (90.0 * spec.scalePowerFactor())
                    * (temp / nominalTempK), 0.0, 1.0);
            glow = approach(glow, targetGlow, h, 0.9);
        }

        String status = drained ? "drained"
                : scram ? "scram"
                : !control.enabled() ? "idle"
                : keff > 1.008 ? "rising"
                : thermalMW > 5.0 && keff >= 0.97 ? "operating"
                : "subcritical";

        return new ModularReactorState(
                flux, prec, keff, temp, outlet, pressure, thermalMW, voidFrac, xeDelta,
                classified.breedingRatioPotential(), breedProg, glow,
                melted, drained, scram, status,
                processHeatMW, hydrogenProg, depletion, refuelCount);
    }

    public static ModularReactorState reset(ModularReactorState prev, PlantAssemblySpec spec, ClassifiedReactor classified) {
        requireFinite(prev.neutronFlux(), prev.delayedPrecursor(), prev.keff(), prev.coreTempK(),
                prev.coolantOutletK(), prev.pressureMPa(), prev.thermalPowerMW(), prev.voidFraction(),
                prev.xenonDeltaK(), prev.breedingRatio(), prev.breedingProgress(), prev.coreGlow(),
                prev.processHeatMW(), prev.hydrogenProgress(), prev.fuelDepletion(),
                classified.voidReactivityCoeff(), classified.xenonSensitivity(),
                classified.breedingRatioPotential());
        return new ModularReactorState(
                0, 0, coldKeff(spec, classified, 1.0), prev.coreTempK(), prev.coolantOutletK(),
                0.1, 0, 0, prev.xenonDeltaK(), classified.breedingRatioPotential(), prev.breedingProgress(),
                0, false, false, false, "idle",
                0.0, prev.hydrogenProgress(), prev.fuelDepletion(), prev.onlineRefuelCount());
    }

    public static DoseBreakdown coreRadiation(ModularReactorState state, ClassifiedReactor classified) {
        if (state.thermalPowerMW() <= 0.1 || state.saltDrained()) return DoseBreakdown.ZERO;
        double scale = Math.min(3.5, state.thermalPowerMW() / 80.0);
        double gamma = 65.0 * scale;
        double neutron = (classified.spectrum() == NeutronSpectrum.FAST ? 95.0 : 35.0) * scale;
        return new DoseBreakdown(0, 0, gamma, neutron);
    }

    private static double nominalOperatingTempK(CoolantType coolant, FuelRoute fuel) {
        return switch (coolant) {
            case PRESSURIZED_WATER -> 575.0;
            case BOILING_WATER -> 560.0;
            case HEAVY_WATER -> 575.0;
            case CARBON_DIOXIDE -> fuel == FuelRoute.NATURAL_URANIUM ? 670.0 : 900.0;
            case SUPERCRITICAL_WATER -> 770.0;
            case LIQUID_SODIUM -> 810.0;
            case LEAD_BISMUTH -> 820.0;
            case MOLTEN_SALT -> 920.0;
            case HELIUM_GAS -> 1120.0;
        };
    }

    private static double targetPressureMPa(PlantAssemblySpec spec, double tempK, boolean active) {
        if (!active && tempK < 340.0) return 0.1;
        double ramp = Math.clamp((tempK - AMBIENT_K) / 220.0, 0.0, 1.0);
        double target = spec.coolant().nominalPressureMPa;
        if (spec.coolant() == CoolantType.CARBON_DIOXIDE && spec.fuel() == FuelRoute.NATURAL_URANIUM) target = 2.4;
        if (spec.coolant() == CoolantType.PRESSURIZED_WATER && !spec.hasPressurizer() && !spec.hasIntegralModule()) target = 4.0;
        return 0.1 + (target - 0.1) * ramp;
    }

    private static double computeVoidFraction(PlantAssemblySpec spec, ClassifiedReactor classified,
                                              double tempK, double pressureMPa) {
        if ((classified.archetype() == ReactorArchetype.PWR || classified.archetype() == ReactorArchetype.SMR_INTEGRAL)
                && (spec.hasPressurizer() || spec.hasIntegralModule()) && pressureMPa >= 12.0
                && tempK < spec.coolant().boilingPointK) {
            return 0.0; // Pressurized subcooled water does not boil in-core!
        }
        if (classified.archetype() == ReactorArchetype.PHWR_CANDU && tempK < spec.coolant().boilingPointK) {
            return 0.0; // Pressurized heavy water stays liquid inside CANDU pressure tubes!
        }
        if (classified.archetype() == ReactorArchetype.SCWR) {
            return 0.0; // Above 22.1 MPa critical point: single supercritical fluid phase, zero boiling void!
        }
        if (classified.archetype() == ReactorArchetype.GRAPHITE_WATER_RBMK) {
            return Math.clamp((tempK - 435.0) / 140.0, 0.0, 0.72);
        }
        if (spec.coolant() == CoolantType.BOILING_WATER) {
            return Math.clamp((tempK - 420.0) / 160.0, 0.0, 0.55);
        }
        if (tempK > spec.coolant().boilingPointK) {
            return Math.clamp((tempK - spec.coolant().boilingPointK) / 120.0, 0.0, 0.8);
        }
        return 0.0;
    }

    private static double approach(double current, double target, double dt, double tau) {
        return current + (target - current) * (1.0 - Math.exp(-dt / tau));
    }
}
