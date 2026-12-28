package com.nucleolab.physics.plant;

import com.nucleolab.physics.radiation.DoseBreakdown;

/**
 * Pure-Java Rankine/Brayton power island simulator coupling primary coolant pumps,
 * intermediate heat exchangers / steam generators, a multi-stage giant kinetic turbine-generator
 * with realistic rotational inertia, and a hyperbolic condenser cooling tower.
 */
public final class PowerIslandSimulator {
    private static final double AMBIENT_K = 300.0;
    public static final double MAX_PUMP_RPM = 1800.0;
    public static final double MAX_TURBINE_RPM = 3600.0;
    private static final double N16_HALF_LIFE_GAME_S = 12.0;

    private PowerIslandSimulator() {}

    public static PowerIslandState step(PowerIslandState prev, PlantAssemblySpec spec,
                                        ClassifiedReactor classified, ModularReactorState reactor,
                                        double pumpDemand, double dtSeconds) {
        return step(prev, spec, classified, reactor, pumpDemand, dtSeconds, null);
    }

    public static PowerIslandState step(PowerIslandState prev, PlantAssemblySpec spec,
                                        ClassifiedReactor classified, ModularReactorState reactor,
                                        double pumpDemand, double dtSeconds, PlantCycle route) {
        if (dtSeconds < 0 || !Double.isFinite(dtSeconds)) throw new IllegalArgumentException("Invalid dt");

        double targetPumpRpm = spec.hasPrimaryPump() && classified.operable() && !reactor.saltDrained()
                ? MAX_PUMP_RPM * Math.clamp(pumpDemand, 0.0, 1.0) : 0.0;
        double pumpRpm = approach(prev.pumpRpm(), targetPumpRpm, dtSeconds, 1.5);
        double flow = spec.hasPrimaryPump() ? (pumpRpm / MAX_PUMP_RPM)
                : (spec.hasIntegralModule() && classified.operable() && !reactor.scramLatched() ? 0.90 : 0.0);

        boolean steamPathValid = spec.hasTurbine() && classified.operable() && !reactor.saltDrained()
                && !reactor.scramLatched() && reactor.thermalPowerMW() > 2.0
                && (route == null ? hasValidHeatTransferToTurbine(spec, classified) : route.connected(spec));

        double heatDrop = switch (classified.archetype()) {
            case BWR, SCWR -> 0.98;
            case SFR -> 0.90; // two heat exchangers (IHX + SG)
            default -> 0.94;  // primary -> steam generator
        };
        double targetSteamK = steamPathValid
                ? AMBIENT_K + (reactor.coolantOutletK() - AMBIENT_K) * heatDrop : AMBIENT_K;
        double steamK = approach(prev.steamInletK(), targetSteamK, dtSeconds, 2.0);

        // Carnot-inspired teaching thermal efficiency boosted by hyperbolic cooling tower condensation
        double sinkK = spec.hasCoolingTower() ? 308.0 : 358.0;
        // Qualitative cold-end differences only. A dry air cooler has a larger approach.
        if (route != null && route.sink == PlantCycle.Sink.DRY) sinkK = AMBIENT_K + 24.0;
        double carnot = steamK > sinkK ? (1.0 - sinkK / steamK) : 0.0;
        double stageFactor = Math.min(1.15, 0.78 + 0.09 * Math.max(1, spec.turbineStages()));
        double towerMultiplier = spec.hasCoolingTower() ? 1.24 : 1.0;
        double eff = steamPathValid
                ? Math.clamp(carnot * 0.68 * spec.coolant().thermalEfficiencyFactor * stageFactor * towerMultiplier,
                        route==null ? 0.12 : 0.0, 0.50)
                : 0.0;

        if (route == PlantCycle.GFR && steamPathValid) {
            // Ideal-gas Brayton teaching relation, limited by available heat and shaft losses.
            // An illustrative pressure ratio, not a component design or plant rating.
            double idealGasCycle = 1.0 - Math.pow(3.0, -0.4);
            eff = Math.min(carnot, idealGasCycle) * 0.8 * stageFactor;
        }

        double targetTurbineRpm = steamPathValid
                ? Math.min(MAX_TURBINE_RPM,
                        MAX_TURBINE_RPM * Math.clamp(reactor.thermalPowerMW() / (140.0 * spec.scalePowerFactor()), 0.0, 1.0)
                                * (0.35 + 0.65 * flow))
                : 0.0;
        // Heavy turbine rotor spins up smoothly and coasts down realistically on SCRAM!
        double spinTau = targetTurbineRpm > prev.turbineRpm() ? 3.2 : 4.5;
        double turbineRpm = approach(prev.turbineRpm(), targetTurbineRpm, dtSeconds, spinTau);
        if (turbineRpm < 1.0 && targetTurbineRpm == 0.0) turbineRpm = 0.0;

        double speedRatio = turbineRpm / MAX_TURBINE_RPM;
        double electricalMW = steamPathValid ? reactor.thermalPowerMW() * eff * Math.sqrt(speedRatio) : 0.0;
        double fePerTick = electricalMW * 14.5;

        boolean rejectingHeatToTower = spec.hasCoolingTower() && classified.operable()
                && !reactor.saltDrained() && !reactor.scramLatched() && reactor.thermalPowerMW() > 5.0;
        double targetPlume = (route == null || route.sink.evaporative()) && (spec.hasCoolingTower() && (steamPathValid || rejectingHeatToTower))
                ? Math.clamp(reactor.thermalPowerMW() * (1.0 - eff) / 110.0, 0.08, 1.0)
                : 0.0;
        double plume = approach(prev.coolingPlumeIntensity(), targetPlume, dtSeconds, 2.5);

        // Short-lived N-16 gamma activation in BWR direct-cycle steam (decays away fast on shutdown!)
        double lambdaN16 = Math.log(2.0) / N16_HALF_LIFE_GAME_S;
        double targetN16 = ((classified.archetype() == ReactorArchetype.BWR || route==PlantCycle.RBMK || route==PlantCycle.SCWR) && steamPathValid)
                ? Math.min(48.0, 0.24 * reactor.thermalPowerMW())
                : 0.0;
        double n16Gamma = prev.bwrTurbineN16Gamma() * Math.exp(-lambdaN16 * dtSeconds)
                + targetN16 * (1.0 - Math.exp(-lambdaN16 * dtSeconds));
        if (n16Gamma < 0.05 && targetN16 == 0.0) n16Gamma = 0.0;

        return new PowerIslandState(pumpRpm, flow, steamK, turbineRpm, eff, fePerTick, plume, n16Gamma);
    }

    public static DoseBreakdown turbineRadiation(PowerIslandState state) {
        return state.bwrTurbineN16Gamma() > 0.05
                ? new DoseBreakdown(0, 0, state.bwrTurbineN16Gamma(), 0)
                : DoseBreakdown.ZERO;
    }

    private static boolean hasValidHeatTransferToTurbine(PlantAssemblySpec spec, ClassifiedReactor classified) {
        return switch (classified.archetype()) {
            case BWR, SCWR, GRAPHITE_WATER_RBMK -> true; // direct steam cycle!
            case SMR_INTEGRAL -> spec.hasIntegralModule() || spec.hasSteamGenerator();
            case SFR -> spec.hasIntermediateHx() && spec.hasSteamGenerator();
            default -> spec.hasSteamGenerator();
        };
    }

    private static double approach(double current, double target, double dt, double tau) {
        return current + (target - current) * (1.0 - Math.exp(-dt / tau));
    }
}
