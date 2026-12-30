package com.nucleolab.physics.plant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Part2GenIVPhysicsTest {
    @Test
    void saltLoopFinishesBatchesWithoutDisablingEitherDrainPath() {
        // Geometry scanned from the seven-wide demo. The controls are game settings.
        var spec = new PlantAssemblySpec(7, 11, 5, 4, 16, 5, ModeratorType.GRAPHITE, CoolantType.MOLTEN_SALT,
                FuelRoute.THORIUM_MOLTEN_SALT, LoopTopology.SALT_DRAIN_LOOP,
                false, true, true, false, true, true, true, 5, true, false, false, false, false, false);
        var reactor = ReactorClassifier.classify(spec);
        assertEquals(ReactorArchetype.MSR_THERMAL, reactor.archetype());
        var old = new ModularReactorControl(.16, 1, false, true, false, true);
        var run = new ModularReactorControl(.18, 1, false, true, false, true);
        var trip = new ModularReactorControl(.18, 1, false, true, true, true);
        var state = ModularReactorState.COLD;
        var hot = ModularReactorState.COLD;
        for (int step = 1; step <= 7200; step++) {
            state = ModularReactorSimulator.step(state, spec, reactor, run, .25);
            assertFalse(state.saltDrained());
            if (step <= 80) hot = ModularReactorSimulator.step(hot, spec, reactor, old, .25);
            if (step % 80 == 0) assertTrue(state.thermalPowerMW() > 0);
        }
        assertTrue(hot.saltDrained(), "The hotter start must still trip the automatic drain");
        var drained = ModularReactorSimulator.step(state, spec, reactor, trip, .25);
        assertTrue(drained.saltDrained());
        assertEquals(0, drained.thermalPowerMW());
    }

    @Test
    void lfrRunsDirectTwoLoopWithWaterSgNeedsFreezeHeaterAndBreeds() {
        // Without freeze-protection heater -> refused with lfr_needs_heater
        var coldLfr = new PlantAssemblySpec(
                7, 11, 10, 0, 10, 5, ModeratorType.NONE, CoolantType.LEAD_BISMUTH,
                FuelRoute.MOX_PLUTONIUM, LoopTopology.DUAL_STEAM_GENERATOR,
                false, true, true, false, false, false, true, 5, true, false, false, false, false);
        var coldC = ReactorClassifier.classify(coldLfr);
        assertEquals(ReactorArchetype.LFR, coldC.archetype());
        assertFalse(coldC.operable());
        assertEquals("lfr_needs_heater", coldC.diagnosticCode());

        // With freeze-protection heater -> direct 2-loop SG operates cleanly (NO sodium-water hazard!)
        var lfr = new PlantAssemblySpec(
                7, 11, 10, 0, 10, 5, ModeratorType.NONE, CoolantType.LEAD_BISMUTH,
                FuelRoute.MOX_PLUTONIUM, LoopTopology.DUAL_STEAM_GENERATOR,
                false, true, true, false, false, false, true, 5, true, false, false, false, true);
        var c = ReactorClassifier.classify(lfr);
        assertTrue(c.operable() && c.genIV() && c.spectrum() == NeutronSpectrum.FAST);
        assertTrue(c.breedingRatioPotential() > 1.05, "LFR with fertile blanket must breed Pu-239");

        var state = ModularReactorState.COLD;
        var island = PowerIslandState.IDLE;
        var ctrl = new ModularReactorControl(0.24, 1.0, false, true, false, true, false);
        for (int i = 0; i < 100; i++) {
            state = ModularReactorSimulator.step(state, lfr, c, ctrl, 0.25);
            island = PowerIslandSimulator.step(island, lfr, c, state, 1.0, 0.25);
        }
        assertTrue(state.thermalPowerMW() > 40.0 && state.breedingProgress() > 0.02);
        assertTrue(island.electricalFePerTick() > 300.0);
    }

    @Test
    void gfrRunsFastHeliumBreedsAndDrivesHighTempProcessHeat() {
        var gfr = new PlantAssemblySpec(
                7, 11, 10, 0, 10, 5, ModeratorType.NONE, CoolantType.HELIUM_GAS,
                FuelRoute.MOX_PLUTONIUM, LoopTopology.DUAL_STEAM_GENERATOR,
                false, true, true, false, false, false, true, 5, true, false, false, true, false);
        var c = ReactorClassifier.classify(gfr);
        assertEquals(ReactorArchetype.GFR, c.archetype());
        assertTrue(c.operable() && c.genIV() && c.spectrum() == NeutronSpectrum.FAST);

        var state = ModularReactorState.COLD;
        var ctrl = new ModularReactorControl(0.22, 1.0, false, true, false, true, false);
        for (int i = 0; i < 140; i++) state = ModularReactorSimulator.step(state, gfr, c, ctrl, 0.25);
        assertFalse(state.scramLatched());
        assertTrue(state.coolantOutletK() > 920.0 && state.processHeatMW() > 10.0,
                "Fast-spectrum helium GFR must deliver high-temp outlet & process heat");
        assertTrue(state.breedingRatio() > 1.05 && state.breedingProgress() > 0.02);
    }

    @Test
    void scwrOperatesAt25MPaWithZeroBoilingVoidAndHigherEfficiencyThanPwr() {
        var noPz = new PlantAssemblySpec(
                7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.SUPERCRITICAL_WATER,
                FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE,
                false, true, false, false, false, false, true, 5, false, false);
        assertEquals("scwr_needs_pressurizer", ReactorClassifier.classify(noPz).diagnosticCode());

        var scwr = new PlantAssemblySpec(
                7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.SUPERCRITICAL_WATER,
                FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE,
                true, true, false, false, false, false, true, 5, false, false);
        var pwr = new PlantAssemblySpec(
                7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER,
                FuelRoute.LEU_OXIDE, LoopTopology.DUAL_STEAM_GENERATOR,
                true, true, true, false, false, false, true, 5, false, false);
        var scC = ReactorClassifier.classify(scwr);
        var pwC = ReactorClassifier.classify(pwr);
        assertEquals(ReactorArchetype.SCWR, scC.archetype());
        assertTrue(scC.operable() && scC.genIV());

        var sState = ModularReactorState.COLD;
        var sIsland = PowerIslandState.IDLE;
        var pState = ModularReactorState.COLD;
        var pIsland = PowerIslandState.IDLE;
        var ctrl = new ModularReactorControl(0.20, 1.0, false, true, false, true, false);
        for (int i = 0; i < 120; i++) {
            sState = ModularReactorSimulator.step(sState, scwr, scC, ctrl, 0.25);
            sIsland = PowerIslandSimulator.step(sIsland, scwr, scC, sState, 1.0, 0.25);
            pState = ModularReactorSimulator.step(pState, pwr, pwC, ctrl, 0.25);
            pIsland = PowerIslandSimulator.step(pIsland, pwr, pwC, pState, 1.0, 0.25);
        }
        assertTrue(sState.pressureMPa() > 22.1, "SCWR must exceed water's 22.1 MPa critical pressure");
        assertEquals(0.0, sState.voidFraction(), 1e-6, "Supercritical water has no boiling phase boundary");
        assertTrue(sState.coreTempK() > 680.0, "SCWR runs above 647 K critical temperature");
        assertTrue(sIsland.thermalEfficiency() > pIsland.thermalEfficiency() + 0.08,
                "SCWR efficiency (" + sIsland.thermalEfficiency() + ") must beat PWR (" + pIsland.thermalEfficiency() + ")");
    }

    @Test
    void compactNavalCoreClassifiesAsNavalPropulsionPurpose() {
        var naval = new PlantAssemblySpec(
                5, 7, 5, 4, 0, 1, ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER,
                FuelRoute.HEU_COMPACT, LoopTopology.DUAL_STEAM_GENERATOR,
                true, true, true, false, false, false, true, 5, false, false);
        var c = ReactorClassifier.classify(naval);
        assertEquals(ReactorArchetype.PWR, c.archetype());
        assertEquals(ReactorPurpose.POWER_NAVAL_COMPACT, c.purpose());
        assertTrue(c.operable() && c.traits().contains("naval_propulsion"));

        var state = ModularReactorState.COLD;
        var ctrl = new ModularReactorControl(0.20, 1.0, false, true, false, true, false);
        for (int i = 0; i < 80; i++) state = ModularReactorSimulator.step(state, naval, c, ctrl, 0.25);
        assertTrue(state.thermalPowerMW() > 30.0 && state.pressureMPa() > 12.0 && state.voidFraction() == 0.0,
                "Compact naval PWR failed: MW=" + state.thermalPowerMW() + " P=" + state.pressureMPa()
                        + " T=" + state.coreTempK() + " void=" + state.voidFraction() + " status=" + state.statusCode());
    }
}
