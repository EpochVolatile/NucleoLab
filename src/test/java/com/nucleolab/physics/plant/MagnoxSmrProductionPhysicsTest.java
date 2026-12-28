package com.nucleolab.physics.plant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MagnoxSmrProductionPhysicsTest {
    @Test
    void britishMagnoxRunsNaturalUraniumWithCo2OnlineRefuelAndAgrRunsHotterWithLeu() {
        var magnox = new PlantAssemblySpec(
                9, 13, 25, 24, 0, 9, ModeratorType.GRAPHITE, CoolantType.CARBON_DIOXIDE,
                FuelRoute.NATURAL_URANIUM, LoopTopology.DUAL_STEAM_GENERATOR,
                false, true, true, false, false, false, true, 5, true, false, true, false, false);
        var agr = new PlantAssemblySpec(
                9, 13, 25, 24, 0, 9, ModeratorType.GRAPHITE, CoolantType.CARBON_DIOXIDE,
                FuelRoute.LEU_OXIDE, LoopTopology.DUAL_STEAM_GENERATOR,
                false, true, true, false, false, false, true, 5, true, false, true, false, false);
        var mc = ReactorClassifier.classify(magnox);
        var ac = ReactorClassifier.classify(agr);
        assertEquals(ReactorArchetype.MAGNOX_AGR, mc.archetype());
        assertEquals(ReactorArchetype.MAGNOX_AGR, ac.archetype());
        assertTrue(mc.operable() && ac.operable());
        assertTrue(mc.traits().contains("co2_boudouard_limit"));

        var mState = ModularReactorState.COLD;
        var aState = ModularReactorState.COLD;
        var mCtrl = new ModularReactorControl(0.22, 1.0, false, true, false, true, false);
        var aCtrl = new ModularReactorControl(0.20, 1.0, false, true, false, true, false);
        for (int i = 0; i < 120; i++) {
            mState = ModularReactorSimulator.step(mState, magnox, mc, mCtrl, 0.25);
            aState = ModularReactorSimulator.step(aState, agr, ac, aCtrl, 0.25);
        }
        assertTrue(mState.thermalPowerMW() > 50.0 && mState.pressureMPa() > 2.0 && mState.pressureMPa() < 3.0,
                "Magnox CO2 runs at ~2.4 MPa on natural uranium (MW=" + mState.thermalPowerMW() + ", P=" + mState.pressureMPa() + ")");
        assertTrue(aState.coolantOutletK() > mState.coolantOutletK() + 120.0 && aState.pressureMPa() > 3.5,
                "AGR runs hotter & higher pressure than Magnox (aOut=" + aState.coolantOutletK()
                        + ", mOut=" + mState.coolantOutletK() + ", aP=" + aState.pressureMPa() + ")");

        // Online refueling works on Magnox/AGR without shutting down!
        var refuel = new ModularReactorControl(0.22, 1.0, false, true, false, true, true);
        var after = ModularReactorSimulator.step(mState, magnox, mc, refuel, 0.25);
        assertFalse(after.scramLatched());
        assertEquals(1, after.onlineRefuelCount());
    }

    @Test
    void integralSmrOperatesByPassiveNaturalCirculationWithZeroExternalPrimaryLoop() {
        var smr = new PlantAssemblySpec(
                5, 13, 5, 4, 0, 1, ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER,
                FuelRoute.LEU_OXIDE, LoopTopology.INTEGRAL_PASSIVE,
                true, false, true, false, false, false, true, 4, true, false, false, false, false, true);
        var c = ReactorClassifier.classify(smr);
        assertEquals(ReactorArchetype.SMR_INTEGRAL, c.archetype());
        assertTrue(c.operable(), "Integral SMR must operate via passive natural circulation with no external pump");
        assertTrue(c.traits().contains("integral_natural_circulation"));

        var state = ModularReactorState.COLD;
        var island = PowerIslandState.IDLE;
        var ctrl = new ModularReactorControl(0.16, 1.0, false, true, false, true, false);
        for (int i = 0; i < 100; i++) {
            state = ModularReactorSimulator.step(state, smr, c, ctrl, 0.25);
            island = PowerIslandSimulator.step(island, smr, c, state, 1.0, 0.25);
        }
        assertTrue(state.pressureMPa() > 12.0 && state.voidFraction() == 0.0,
                "Integral SMR stays pressurized subcooled via internal pressurizer dome");
        assertTrue(island.electricalFePerTick() > 200.0 && island.bwrTurbineN16Gamma() == 0.0,
                "Integral SMR drives clean secondary steam turbine directly from internal SG");
    }

    @Test
    void dedicatedProductionReactorBreedsPu239AndRejectsHeatDirectlyToCoolingTower() {
        var prod = new PlantAssemblySpec(
                9, 11, 9, 0, 40, 9, ModeratorType.NONE, CoolantType.LIQUID_SODIUM,
                FuelRoute.MOX_PLUTONIUM, LoopTopology.TRIPLE_INTERMEDIATE_LOOP,
                false, true, false, true, false, false, false, 0, true, false);
        var c = ReactorClassifier.classify(prod);
        assertEquals(ReactorArchetype.SFR, c.archetype());
        assertEquals(ReactorPurpose.PRODUCTION_BREEDER, c.purpose());
        assertTrue(c.operable() && c.breedingRatioPotential() > 1.20);

        var state = ModularReactorState.COLD;
        var island = PowerIslandState.IDLE;
        var ctrl = new ModularReactorControl(0.24, 1.0, false, true, false, true, false);
        for (int i = 0; i < 100; i++) {
            state = ModularReactorSimulator.step(state, prod, c, ctrl, 0.25);
            island = PowerIslandSimulator.step(island, prod, c, state, 1.0, 0.25);
        }
        assertEquals(0.0, island.electricalFePerTick(), 1e-6, "Dedicated production reactor has no turbine");
        assertTrue(island.coolingPlumeIntensity() > 0.3, "Production pile rejects heat directly to hyperbolic cooling tower");
        assertTrue(state.breedingProgress() > 0.05, "Production pile breeds Pu-239 rapidly");
    }
}
