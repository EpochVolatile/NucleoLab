package com.nucleolab.physics.plant;

/**
 * Immutable structural summary produced by scanning a giant modular reactor vessel
 * and its connected coolant piping, auxiliary vessels, turbine, and cooling tower.
 */
public record PlantAssemblySpec(
        int vesselWidth,
        int vesselHeight,
        int fuelColumns,
        int moderatorColumns,
        int fertileBlankets,
        int crdmCount,
        ModeratorType moderator,
        CoolantType coolant,
        FuelRoute fuel,
        LoopTopology topology,
        boolean hasPressurizer,
        boolean hasPrimaryPump,
        boolean hasSteamGenerator,
        boolean hasIntermediateHx,
        boolean hasFreezePlug,
        boolean hasDrainTank,
        boolean hasTurbine,
        int turbineStages,
        boolean hasCoolingTower,
        boolean sodiumWaterHazard,
        boolean hasOnlineRefueler,
        boolean hasProcessHeatReformer,
        boolean hasCoolantHeater,
        boolean hasIntegralModule
) {
    public PlantAssemblySpec(
            int vesselWidth, int vesselHeight, int fuelColumns, int moderatorColumns, int fertileBlankets, int crdmCount,
            ModeratorType moderator, CoolantType coolant, FuelRoute fuel, LoopTopology topology,
            boolean hasPressurizer, boolean hasPrimaryPump, boolean hasSteamGenerator, boolean hasIntermediateHx,
            boolean hasFreezePlug, boolean hasDrainTank, boolean hasTurbine, int turbineStages,
            boolean hasCoolingTower, boolean sodiumWaterHazard,
            boolean hasOnlineRefueler, boolean hasProcessHeatReformer, boolean hasCoolantHeater) {
        this(vesselWidth, vesselHeight, fuelColumns, moderatorColumns, fertileBlankets, crdmCount,
                moderator, coolant, fuel, topology, hasPressurizer, hasPrimaryPump, hasSteamGenerator,
                hasIntermediateHx, hasFreezePlug, hasDrainTank, hasTurbine, turbineStages, hasCoolingTower,
                sodiumWaterHazard, hasOnlineRefueler, hasProcessHeatReformer, hasCoolantHeater, false);
    }

    public PlantAssemblySpec(
            int vesselWidth, int vesselHeight, int fuelColumns, int moderatorColumns, int fertileBlankets, int crdmCount,
            ModeratorType moderator, CoolantType coolant, FuelRoute fuel, LoopTopology topology,
            boolean hasPressurizer, boolean hasPrimaryPump, boolean hasSteamGenerator, boolean hasIntermediateHx,
            boolean hasFreezePlug, boolean hasDrainTank, boolean hasTurbine, int turbineStages,
            boolean hasCoolingTower, boolean sodiumWaterHazard) {
        this(vesselWidth, vesselHeight, fuelColumns, moderatorColumns, fertileBlankets, crdmCount,
                moderator, coolant, fuel, topology, hasPressurizer, hasPrimaryPump, hasSteamGenerator,
                hasIntermediateHx, hasFreezePlug, hasDrainTank, hasTurbine, turbineStages, hasCoolingTower,
                sodiumWaterHazard, false, false, false, false);
    }
    public boolean vesselValid() {
        return vesselWidth >= 5 && vesselWidth <= 13 && vesselHeight >= 7 && vesselHeight <= 17;
    }

    public double fertileBlanketFraction() {
        int total = fuelColumns + fertileBlankets;
        return total == 0 ? 0.0 : (double) fertileBlankets / total;
    }

    public double scalePowerFactor() {
        return Math.max(0.8, fuelColumns / 6.0) * Math.min(3.5, (vesselHeight - 2) / 5.0);
    }
}
