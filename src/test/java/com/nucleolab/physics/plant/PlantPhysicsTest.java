package com.nucleolab.physics.plant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlantPhysicsTest {
    private static PlantAssemblySpec pwr(boolean pressurizer, boolean sg, boolean tower) {
        return new PlantAssemblySpec(7, 11, 9, 12, 0, 5,
                ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER, FuelRoute.LEU_OXIDE,
                LoopTopology.DUAL_STEAM_GENERATOR, pressurizer, true, sg, false, false, false,
                true, 5, tower, false);
    }

    private static PlantAssemblySpec bwr(boolean tower) {
        return new PlantAssemblySpec(7, 11, 9, 12, 0, 5,
                ModeratorType.LIGHT_WATER, CoolantType.BOILING_WATER, FuelRoute.LEU_OXIDE,
                LoopTopology.DIRECT_SINGLE, false, true, false, false, false, false,
                true, 5, tower, false);
    }

    private static PlantAssemblySpec msr(ModeratorType mod, boolean plug) {
        return new PlantAssemblySpec(7, 11, 9, mod == ModeratorType.GRAPHITE ? 12 : 0, 6, 5,
                mod, CoolantType.MOLTEN_SALT, FuelRoute.THORIUM_MOLTEN_SALT,
                LoopTopology.SALT_DRAIN_LOOP, false, true, true, false, plug, plug,
                true, 5, true, false);
    }

    private static PlantAssemblySpec sfr(boolean ihx, int blankets) {
        return new PlantAssemblySpec(7, 11, 9, 0, blankets, 5,
                ModeratorType.NONE, CoolantType.LIQUID_SODIUM, FuelRoute.MOX_PLUTONIUM,
                LoopTopology.TRIPLE_INTERMEDIATE_LOOP, false, true, true, ihx, false, false,
                true, 5, true, !ihx);
    }

    @Test
    void orthogonalClassifierSeparatesAllElevenRealArchetypes() {
        assertEquals(ReactorArchetype.PWR, ReactorClassifier.classify(pwr(true, true, true)).archetype());
        assertEquals(ReactorArchetype.BWR, ReactorClassifier.classify(bwr(true)).archetype());
        assertEquals(ReactorArchetype.MSR_THERMAL, ReactorClassifier.classify(msr(ModeratorType.GRAPHITE, true)).archetype());
        assertEquals(ReactorArchetype.MSR_FAST, ReactorClassifier.classify(msr(ModeratorType.NONE, true)).archetype());
        assertEquals(ReactorArchetype.SFR, ReactorClassifier.classify(sfr(true, 4)).archetype());

        var phwr = new PlantAssemblySpec(7, 11, 9, 12, 0, 5, ModeratorType.HEAVY_WATER, CoolantType.HEAVY_WATER,
                FuelRoute.NATURAL_URANIUM, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false,
                true, 5, true, false);
        assertEquals(ReactorArchetype.PHWR_CANDU, ReactorClassifier.classify(phwr).archetype());
        assertTrue(ReactorClassifier.classify(phwr).operable());

        var vhtr = new PlantAssemblySpec(7, 11, 9, 12, 0, 5, ModeratorType.GRAPHITE, CoolantType.HELIUM_GAS,
                FuelRoute.TRISO_PEBBLE, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false,
                true, 5, true, false);
        assertEquals(ReactorArchetype.HTGR_VHTR, ReactorClassifier.classify(vhtr).archetype());
        assertTrue(ReactorClassifier.classify(vhtr).genIV());

        var rbmk = new PlantAssemblySpec(9, 11, 12, 16, 0, 5, ModeratorType.GRAPHITE, CoolantType.BOILING_WATER,
                FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE, false, true, false, false, false, false,
                true, 5, true, false);
        var rbmkClass = ReactorClassifier.classify(rbmk);
        assertEquals(ReactorArchetype.GRAPHITE_WATER_RBMK, rbmkClass.archetype());
        assertTrue(rbmkClass.voidReactivityCoeff() > 0, "RBMK must carry positive void coefficient warning");

        var lfr = new PlantAssemblySpec(7, 11, 9, 0, 8, 5, ModeratorType.NONE, CoolantType.LEAD_BISMUTH,
                FuelRoute.MOX_PLUTONIUM, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false,
                true, 5, true, false);
        assertEquals(ReactorArchetype.LFR, ReactorClassifier.classify(lfr).archetype());
        assertEquals(NeutronSpectrum.FAST, ReactorClassifier.classify(lfr).spectrum());

        var gfr = new PlantAssemblySpec(7, 11, 9, 0, 8, 5, ModeratorType.NONE, CoolantType.HELIUM_GAS,
                FuelRoute.MOX_PLUTONIUM, LoopTopology.DIRECT_SINGLE, false, true, true, false, false, false,
                true, 5, true, false);
        assertEquals(ReactorArchetype.GFR, ReactorClassifier.classify(gfr).archetype());

        var scwr = new PlantAssemblySpec(7, 11, 9, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.SUPERCRITICAL_WATER,
                FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE, false, true, false, false, false, false,
                true, 5, true, false);
        assertEquals(ReactorArchetype.SCWR, ReactorClassifier.classify(scwr).archetype());
        assertTrue(ReactorClassifier.classify(scwr).genIV());
    }

    @Test
    void safetyInterlocksRejectSodiumWaterHazardMissingPressurizerAndBadNaturalU() {
        var badSfr = ReactorClassifier.classify(sfr(false, 4));
        assertFalse(badSfr.operable());
        assertEquals("sodium_water_hazard", badSfr.diagnosticCode());

        var badPwr = ReactorClassifier.classify(pwr(false, true, true));
        assertFalse(badPwr.operable());
        assertEquals("pwr_needs_pressurizer", badPwr.diagnosticCode());

        var natInLightWater = new PlantAssemblySpec(7, 11, 9, 12, 0, 5, ModeratorType.LIGHT_WATER,
                CoolantType.PRESSURIZED_WATER, FuelRoute.NATURAL_URANIUM, LoopTopology.DUAL_STEAM_GENERATOR,
                true, true, true, false, false, false, true, 5, true, false);
        assertFalse(ReactorClassifier.classify(natInLightWater).operable());
        assertEquals("natural_u_needs_heavy_water", ReactorClassifier.classify(natInLightWater).diagnosticCode());
    }

    @Test
    void pwrStaysSubcooledWhileBwrBoilsAndEmitsShortLivedN16AtTurbine() {
        var pwrSpec = pwr(true, true, true);
        var pwrClass = ReactorClassifier.classify(pwrSpec);
        var bwrSpec = bwr(true);
        var bwrClass = ReactorClassifier.classify(bwrSpec);
        var ctrl = new ModularReactorControl(0.20, 1.0, false, true, false, true);

        var ps = ModularReactorState.COLD;
        var pi = PowerIslandState.IDLE;
        var bs = ModularReactorState.COLD;
        var bi = PowerIslandState.IDLE;
        for (int i = 0; i < 80; i++) {
            ps = ModularReactorSimulator.step(ps, pwrSpec, pwrClass, ctrl, 0.25);
            pi = PowerIslandSimulator.step(pi, pwrSpec, pwrClass, ps, 1.0, 0.25);
            bs = ModularReactorSimulator.step(bs, bwrSpec, bwrClass, ctrl, 0.25);
            bi = PowerIslandSimulator.step(bi, bwrSpec, bwrClass, bs, 1.0, 0.25);
        }
        assertTrue(ps.pressureMPa() > 12.0, "PWR must pressurize");
        assertEquals(0.0, ps.voidFraction(), 1e-6, "PWR must stay subcooled");
        assertEquals(0.0, pi.bwrTurbineN16Gamma(), 1e-6, "PWR turbine has clean secondary steam");
        assertTrue(bs.voidFraction() > 0.05, "BWR boils directly in core");
        assertTrue(bi.bwrTurbineN16Gamma() > 5.0, "BWR direct-cycle steam carries N-16 gamma");
        assertTrue(pi.turbineRpm() > 1200.0 && pi.electricalFePerTick() > 200.0);

        // After SCRAM, BWR N-16 gamma decays rapidly and turbine coasts down smoothly
        var scram = new ModularReactorControl(1.0, 1.0, true, true, false, false);
        double beforeRpm = bi.turbineRpm();
        double beforeN16 = bi.bwrTurbineN16Gamma();
        bs = ModularReactorSimulator.step(bs, bwrSpec, bwrClass, scram, 0.25);
        bi = PowerIslandSimulator.step(bi, bwrSpec, bwrClass, bs, 1.0, 0.25);
        assertTrue(bi.turbineRpm() > 0 && bi.turbineRpm() < beforeRpm, "Turbine must coast down with inertia");
        for (int i = 0; i < 120; i++) {
            bs = ModularReactorSimulator.step(bs, bwrSpec, bwrClass, scram, 0.5);
            bi = PowerIslandSimulator.step(bi, bwrSpec, bwrClass, bs, 1.0, 0.5);
        }
        assertTrue(bi.bwrTurbineN16Gamma() < beforeN16 * 0.05, "Short-lived N-16 decays rapidly after shutdown");
        assertEquals(0.0, bi.turbineRpm(), 1e-6);
    }

    @Test
    void msrRunsAtAtmosphericPressureAndPassivelyDrainsViaFreezePlug() {
        var spec = msr(ModeratorType.GRAPHITE, true);
        var classified = ReactorClassifier.classify(spec);
        var s = ModularReactorState.COLD;
        var run = new ModularReactorControl(0.22, 1.0, false, true, false, true);
        for (int i = 0; i < 60; i++) s = ModularReactorSimulator.step(s, spec, classified, run, 0.25);
        assertEquals(0.1, s.pressureMPa(), 0.02, "MSR runs at atmospheric pressure");
        assertTrue(s.thermalPowerMW() > 20.0);
        assertTrue(classified.breederCapable(), "Thorium MSR supports breeding");

        // Trigger freeze plug test or loss-of-cooling overheat -> passive drain to zero reactivity
        var testPlug = new ModularReactorControl(0.25, 0.0, false, false, true, true);
        s = ModularReactorSimulator.step(s, spec, classified, testPlug, 0.25);
        assertTrue(s.freezePlugMelted() && s.saltDrained());
        assertEquals(0.0, s.keff(), 1e-9);
        assertEquals(0.0, s.thermalPowerMW(), 1e-9);
        assertEquals("drained", s.statusCode());
    }

    @Test
    void sfrBreedsPlutoniumAndHasMuchLowerXenonSensitivityThanThermalPwr() {
        var sfrSpec = sfr(true, 4);
        var sfrClass = ReactorClassifier.classify(sfrSpec);
        var pwrClass = ReactorClassifier.classify(pwr(true, true, true));
        assertTrue(sfrClass.breedingRatioPotential() > 1.05, "SFR with blanket must achieve BR > 1");
        assertTrue(sfrClass.xenonSensitivity() < pwrClass.xenonSensitivity() * 0.15,
                "Fast spectrum dramatically reduces Xe-135 poisoning");

        var s = ModularReactorState.COLD;
        var run = new ModularReactorControl(0.26, 1.0, false, true, false, true);
        for (int i = 0; i < 160; i++) s = ModularReactorSimulator.step(s, sfrSpec, sfrClass, run, 0.25);
        assertTrue(s.breedingProgress() > 0.1, "SFR must accumulate breeding progress while operating");
        assertTrue(ModularReactorSimulator.coreRadiation(s, sfrClass).neutron()
                > ModularReactorSimulator.coreRadiation(s, pwrClass).neutron());
    }

    @Test
    void coolingTowerBoostsNetElectricalOutputAndProducesCleanSteamPlume() {
        var withTower = pwr(true, true, true);
        var noTower = pwr(true, true, false);
        var c1 = ReactorClassifier.classify(withTower);
        var c2 = ReactorClassifier.classify(noTower);
        var ctrl = new ModularReactorControl(0.20, 1.0, false, true, false, true);
        var r1 = ModularReactorState.COLD;
        var p1 = PowerIslandState.IDLE;
        var r2 = ModularReactorState.COLD;
        var p2 = PowerIslandState.IDLE;
        for (int i = 0; i < 100; i++) {
            r1 = ModularReactorSimulator.step(r1, withTower, c1, ctrl, 0.25);
            p1 = PowerIslandSimulator.step(p1, withTower, c1, r1, 1.0, 0.25);
            r2 = ModularReactorSimulator.step(r2, noTower, c2, ctrl, 0.25);
            p2 = PowerIslandSimulator.step(p2, noTower, c2, r2, 1.0, 0.25);
        }
        assertTrue(p1.electricalFePerTick() > p2.electricalFePerTick() * 1.15,
                "Condenser cooling tower must boost electrical output");
        assertTrue(p1.coolingPlumeIntensity() > 0.2);
        assertEquals(0.0, p2.coolingPlumeIntensity(), 1e-9);
    }
}
