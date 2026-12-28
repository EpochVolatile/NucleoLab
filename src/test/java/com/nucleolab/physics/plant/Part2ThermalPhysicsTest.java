package com.nucleolab.physics.plant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Part2ThermalPhysicsTest {
    @Test
    void phwrCanduReachesCriticalityWithNaturalUraniumAndSupportsOnlineRefueling() {
        var lightWaterNatU = new PlantAssemblySpec(
                7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER,
                FuelRoute.NATURAL_URANIUM, LoopTopology.DUAL_STEAM_GENERATOR,
                true, true, true, false, false, false, true, 5, true, false, true, false, false);
        var bad = ReactorClassifier.classify(lightWaterNatU);
        assertFalse(bad.operable());
        assertEquals("natural_u_needs_heavy_water", bad.diagnosticCode());

        var phwr = new PlantAssemblySpec(
                7, 11, 12, 12, 0, 5, ModeratorType.HEAVY_WATER, CoolantType.HEAVY_WATER,
                FuelRoute.NATURAL_URANIUM, LoopTopology.DUAL_STEAM_GENERATOR,
                false, true, true, false, false, false, true, 5, true, false, true, false, false);
        var c = ReactorClassifier.classify(phwr);
        assertEquals(ReactorArchetype.PHWR_CANDU, c.archetype());
        assertTrue(c.operable());

        var state = ModularReactorState.COLD;
        var run = new ModularReactorControl(0.22, 1.0, false, true, false, true, false);
        for (int i = 0; i < 120; i++) state = ModularReactorSimulator.step(state, phwr, c, run, 0.25);
        assertTrue(state.thermalPowerMW() > 40.0, "PHWR natural uranium must sustain critical power");
        assertEquals(0.0, state.voidFraction(), 1e-6, "PHWR stays pressurized liquid heavy water");
        assertTrue(state.fuelDepletion() > 0.1, "Running PHWR must accumulate fuel depletion");

        // Trigger online refueling WITHOUT stopping the reactor!
        var refuel = new ModularReactorControl(0.22, 1.0, false, true, false, true, true);
        var after = ModularReactorSimulator.step(state, phwr, c, refuel, 0.25);
        assertFalse(after.scramLatched(), "Online refueling must NOT shut down PHWR");
        assertTrue(after.thermalPowerMW() > 30.0 && after.onlineRefuelCount() == 1
                && after.fuelDepletion() < state.fuelDepletion(),
                "Online refueling must reset fuel depletion while staying critical");
    }

    @Test
    void vhtrPebbleBedReachesHighTemperatureAndProducesProcessHeatHydrogen() {
        var vhtr = new PlantAssemblySpec(
                7, 11, 12, 12, 0, 5, ModeratorType.GRAPHITE, CoolantType.HELIUM_GAS,
                FuelRoute.TRISO_PEBBLE, LoopTopology.DUAL_STEAM_GENERATOR,
                false, true, true, false, false, false, true, 5, true, false, false, true, false);
        var c = ReactorClassifier.classify(vhtr);
        assertEquals(ReactorArchetype.HTGR_VHTR, c.archetype());
        assertTrue(c.genIV() && c.operable());

        var state = ModularReactorState.COLD;
        var island = PowerIslandState.IDLE;
        var ctrl = new ModularReactorControl(0.22, 1.0, false, true, false, true, false);
        for (int i = 0; i < 160; i++) {
            state = ModularReactorSimulator.step(state, vhtr, c, ctrl, 0.25);
            island = PowerIslandSimulator.step(island, vhtr, c, state, 1.0, 0.25);
        }
        assertFalse(state.scramLatched(), "TRISO pebble bed must tolerate >1000 K safely without SCRAM");
        assertTrue(state.coolantOutletK() > 950.0, "VHTR helium outlet must exceed 950 K, got " + state.coolantOutletK());
        assertTrue(state.processHeatMW() > 15.0 && state.hydrogenProgress() > 0.2,
                "VHTR with Process Heat Reformer must drive thermochemical hydrogen production");
        assertTrue(island.thermalEfficiency() > 0.40,
                "High-temp helium VHTR must exceed 40% efficiency, got " + island.thermalEfficiency());
    }

    @Test
    void rbmkExhibitsPositiveVoidFeedbackAndSafetyInterlockCatchesExcursion() {
        var rbmk = new PlantAssemblySpec(
                7, 11, 12, 12, 0, 5, ModeratorType.GRAPHITE, CoolantType.BOILING_WATER,
                FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE,
                false, true, false, false, false, false, true, 5, true, false, false, false, false);
        var c = ReactorClassifier.classify(rbmk);
        assertEquals(ReactorArchetype.GRAPHITE_WATER_RBMK, c.archetype());
        assertTrue(c.voidReactivityCoeff() > 0.0, "RBMK MUST have positive void reactivity coefficient");
        assertTrue(c.traits().contains("positive_void_warning"));

        // Warm up at steady full pump flow, then slash pump flow to provoke boiling voids!
        var state = ModularReactorState.COLD;
        var steady = new ModularReactorControl(0.24, 1.0, false, true, false, true, false);
        for (int i = 0; i < 60; i++) state = ModularReactorSimulator.step(state, rbmk, c, steady, 0.25);
        double kBeforeLowFlow = state.keff();

        // Cut cooling flow to 30% -> steam voids rise -> positive void coefficient pushes k_eff up until SCRAM interlock trips!
        var lowFlow = new ModularReactorControl(0.18, 0.30, false, true, false, true, false);
        boolean tripped = false;
        double peakVoid = 0.0;
        for (int i = 0; i < 120; i++) {
            state = ModularReactorSimulator.step(state, rbmk, c, lowFlow, 0.25);
            peakVoid = Math.max(peakVoid, state.voidFraction());
            if (state.scramLatched()) { tripped = true; break; }
        }
        assertTrue(peakVoid > 0.15, "Loss of flow in RBMK must build steam voids");
        assertTrue(tripped && "scram".equals(state.statusCode()),
                "RBMK positive void excursion must be caught cleanly by the safety interlock SCRAM (k0=" + kBeforeLowFlow + ")");
    }
}
