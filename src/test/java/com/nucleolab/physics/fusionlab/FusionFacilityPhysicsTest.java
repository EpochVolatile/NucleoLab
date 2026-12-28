package com.nucleolab.physics.fusionlab;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FusionFacilityPhysicsTest {

    @Test
    void catalogCoversAllTenRealWorldExperimentalRoutes() {
        assertEquals(10, FusionArchetype.CATALOG.size());
        long mcf = FusionArchetype.CATALOG.stream().filter(a -> a.category == ConfinementCategory.MAGNETIC).count();
        long icf = FusionArchetype.CATALOG.stream().filter(a -> a.category == ConfinementCategory.INERTIAL).count();
        long eng = FusionArchetype.CATALOG.stream().filter(a -> a.category == ConfinementCategory.ENGINEERING).count();
        assertEquals(7, mcf);
        assertEquals(2, icf);
        assertEquals(1, eng);
    }

    @Test
    void iterBurningPlasmaEastLongPulseSparcHighFieldAndJtextCopperPulseLimit() {
        // 1. ITER 15x11x15 D-T burning plasma: high Q_plasma >= 5, honest Q_wall < Q_plasma
        var iterSpec = McfFacilitySpec.iterReference();
        var iterIn = new McfControlInput(FusionPlasmaFuel.DT, 5.3, 50.0, 1.0, 1.0, true);
        var iter = McfFacilitySimulator.step(McfFacilityState.idle(), iterSpec, iterIn, 40.0);
        assertFalse(iter.disruptionLatched(), iter.statusCode());
        assertTrue(iter.hMode(), "ITER should reach H-mode");
        assertTrue(iter.qPlasma() >= 5.0, "ITER D-T should reach burning plasma Q>=5, got " + iter.qPlasma());
        assertTrue(iter.qWall() < iter.qPlasma(), "Wall-plug gain must always be below plasma gain");
        assertTrue(iter.wallPlugInputMW() > iter.auxHeatingMW());
        assertTrue(iter.plasmaCurrentMA() > 5.0);

        // 2. EAST 15x11x15 D-D long-pulse steady-state H-mode > 1000 s with zero coil heating
        var eastSpec = McfFacilitySpec.eastReference();
        var eastIn = new McfControlInput(FusionPlasmaFuel.DD, 3.5, 25.0, 0.7, 1.0, true);
        var east = McfFacilitySimulator.step(McfFacilityState.idle(), eastSpec, eastIn, 1050.0);
        assertFalse(east.disruptionLatched(), east.statusCode());
        assertTrue(east.hMode(), "EAST should sustain H-mode");
        assertTrue(east.pulseElapsedSeconds() >= 1000.0, "EAST must exceed 1000 s steady-state pulse");
        assertEquals(0.0, east.coilThermalFraction(), 1e-6);
        assertTrue(east.qPlasma() < 0.5, "Experimental D-D EAST has Q_plasma << 1");

        // 3. SPARC 9x7x9 compact HTS 12 T high-field tokamak reaches high Q_plasma despite small radius
        var sparcSpec = McfFacilitySpec.sparcReference();
        var sparcIn = new McfControlInput(FusionPlasmaFuel.DT, 11.8, 25.0, 1.8, 1.0, true);
        var sparc = McfFacilitySimulator.step(McfFacilityState.idle(), sparcSpec, sparcIn, 35.0);
        assertFalse(sparc.disruptionLatched(), sparc.statusCode());
        assertTrue(sparc.qPlasma() >= 2.0, "SPARC 12T HTS compact tokamak should reach Q>=2, got " + sparc.qPlasma());
        assertTrue(sparc.betaPercent() < sparcSpec.archetype().betaLimit * 100.0);

        // 4. J-TEXT copper-coil tokamak runs without cryo, then cleanly hits copper_overheat pulse limit
        var jtextSpec = McfFacilitySpec.jtextReference();
        assertTrue(jtextSpec.cryoSatisfied(), "Copper coils do not require cryogenics");
        var jtextIn = new McfControlInput(FusionPlasmaFuel.DD, 3.0, 12.0, 0.5, 1.0, true);
        var midPulse = McfFacilitySimulator.step(McfFacilityState.idle(), jtextSpec, jtextIn, 8.0);
        assertFalse(midPulse.disruptionLatched());
        assertTrue(midPulse.plasmaGlow() > 0.2);
        assertTrue(midPulse.coilThermalFraction() > 0.15);
        var endPulse = McfFacilitySimulator.step(midPulse, jtextSpec, jtextIn, 45.0);
        assertEquals("copper_overheat", endPulse.statusCode(), "Copper coils must hit Joule pulse thermal limit");
        assertFalse(endPulse.disruptionLatched(), "Thermal pulse end is a clean stop, not a disruption");
    }

    @Test
    void stellaratorZeroCurrentIsImmuneToBetaDisruptionsAndNeedsExternalHeating() {
        var w7x = McfFacilitySpec.stellaratorReference();
        // Extreme over-heating at modest B that would violently disrupt a conventional Tokamak
        var extremeIn = new McfControlInput(FusionPlasmaFuel.DD, 2.2, 110.0, 2.4, 1.0, true);
        var w7xState = McfFacilitySimulator.step(McfFacilityState.idle(), w7x, extremeIn, 30.0);
        assertEquals(0.0, w7xState.plasmaCurrentMA(), 1e-9, "Stellarator carries zero net plasma current");
        assertFalse(w7xState.disruptionLatched(), "Stellarator must never suffer current-driven disruption");
        assertTrue(w7xState.plasmaGlow() > 0.3, "Stellarator stays steadily glowing under soft beta clamp");
        assertTrue(w7xState.betaFraction() <= 1.05, "Soft clamp keeps beta near limit");

        // Compare against current-carrying Tokamak under the same extreme low-B high-pressure load
        var tokState = McfFacilitySimulator.step(McfFacilityState.idle(), McfFacilitySpec.iterReference(), extremeIn, 30.0);
        assertTrue(tokState.disruptionLatched(), "Current-carrying Tokamak must disrupt on beta overload");
        assertEquals("disruption_beta", tokState.statusCode());

        // Stellarator without RF/NBI heating injectors cannot ohmic-heat
        var noHeat = new McfFacilitySpec(FusionArchetype.STELLARATOR, MagnetTechnology.LTS_SUPERCONDUCTING,
                15, 9, 15, 5.2, 1.2, 40, 24, 10, 0, 4, false, true, false, true, 1.0);
        var cold = McfFacilitySimulator.step(McfFacilityState.idle(), noHeat,
                new McfControlInput(FusionPlasmaFuel.DD, 3.0, 20.0, 0.8, 1.0, true), 10.0);
        assertEquals("no_heating", cold.statusCode());
    }

    @Test
    void sphericalTokamakSustainsHighBetaWhileConventionalTokamakDisrupts() {
        var st = McfFacilitySpec.sphericalTokamakReference();
        assertTrue(st.aspectRatio() < 1.8, "Spherical tokamak has cored-apple low aspect ratio");
        var highBetaIn = new McfControlInput(FusionPlasmaFuel.DD, 1.15, 18.0, 1.1, 1.0, true);
        var stState = McfFacilitySimulator.step(McfFacilityState.idle(), st, highBetaIn, 10.0);
        assertFalse(stState.disruptionLatched(), "ST should run stably at high beta, got " + stState.statusCode());
        assertTrue(stState.betaPercent() > 14.0, "ST should sustain >14% beta, got " + stState.betaPercent());

        var convState = McfFacilitySimulator.step(McfFacilityState.idle(), McfFacilitySpec.iterReference(), highBetaIn, 10.0);
        assertTrue(convState.disruptionLatched(), "Conventional tokamak disrupts at high beta (>6%)");
        assertEquals("disruption_beta", convState.statusCode());
    }

    @Test
    void rfpShowsEdgeFieldReversalAndMirrorRespondsToLossConeRatio() {
        var rfp = McfFacilitySpec.rfpReference();
        var rfpState = McfFacilitySimulator.step(McfFacilityState.idle(), rfp,
                new McfControlInput(FusionPlasmaFuel.DD, 0.8, 10.0, 0.5, 1.0, true), 10.0);
        assertFalse(rfpState.disruptionLatched());
        assertTrue(rfpState.fieldReversalF() < 0.0, "RFP must show reversed edge toroidal field F < 0");
        assertEquals("field_reversed", rfpState.statusCode());
        assertTrue(rfpState.plasmaCurrentMA() > 0.5);

        var mirror = McfFacilitySpec.mirrorReference();
        var lowRm = McfFacilitySimulator.step(McfFacilityState.idle(), mirror,
                new McfControlInput(FusionPlasmaFuel.DD, 2.0, 15.0, 0.6, 2.5, true), 20.0);
        var highRm = McfFacilitySimulator.step(McfFacilityState.idle(), mirror,
                new McfControlInput(FusionPlasmaFuel.DD, 2.0, 15.0, 0.6, 8.0, true), 20.0);
        assertEquals(1.0 / 2.5, lowRm.lossConeFraction(), 1e-6);
        assertEquals(1.0 / 8.0, highRm.lossConeFraction(), 1e-6);
        assertTrue(highRm.lossConeFraction() < lowRm.lossConeFraction());
        assertTrue(highRm.confinementTimeS() > lowRm.confinementTimeS(), "Higher mirror ratio improves tau_E");
        assertTrue(highRm.temperatureKeV() > lowRm.temperatureKeV(), "Lower end loss raises plasma temperature");
        assertEquals(0.0, highRm.plasmaCurrentMA(), 1e-9);
    }

    @Test
    void icfLaserTargetVsWallGainZPinchScalingAndCraftQualification() {
        // NIF Dec 2022 scientific target ignition vs wall-plug reality
        var nif = IcfPulseSimulator.fireLaserShot(2.05, 16, IcfPulseSimulator.LaserDriveMode.INDIRECT_HOHLRAUM, FusionPlasmaFuel.DT);
        assertTrue(nif.targetIgnitionAchieved(), "NIF 2.05 MJ Hohlraum DT should achieve Q_target > 1, got " + nif.qTarget());
        assertTrue(nif.qTarget() > 1.2 && nif.qTarget() < 2.2, "Expected NIF-like Q_target ~1.5, got " + nif.qTarget());
        assertTrue(nif.qWall() < 0.025, "Laser wall-plug Q_wall remains << 1 (~0.01), got " + nif.qWall());
        assertTrue(nif.wallEnergyMJ() > 250.0);

        var direct = IcfPulseSimulator.fireLaserShot(2.05, 16, IcfPulseSimulator.LaserDriveMode.DIRECT_DRIVE, FusionPlasmaFuel.DT);
        assertTrue(nif.implosionSymmetry() > direct.implosionSymmetry(), "Hohlraum indirect drive improves symmetry");

        // Z-Pinch exact I^2 / r^2 magnetic pinch pressure scaling (24 MA @ 1 mm = 4800 T -> 91.7 MBar)
        var z1 = IcfPulseSimulator.fireZPinchShot(12.0, 2.0, FusionPlasmaFuel.DT);
        var z2 = IcfPulseSimulator.fireZPinchShot(24.0, 2.0, FusionPlasmaFuel.DT);
        var z3 = IcfPulseSimulator.fireZPinchShot(24.0, 1.0, FusionPlasmaFuel.DT);
        assertEquals(4.0, z2.pinchPressureMBar() / z1.pinchPressureMBar(), 1e-6, "P_B scales strictly as I^2");
        assertEquals(4.0, z3.pinchPressureMBar() / z2.pinchPressureMBar(), 1e-6, "P_B scales strictly as 1/r^2");
        assertEquals(4800.0, z3.magneticFieldTesla(), 0.5, "Exact SI B_theta = mu0*I/(2*pi*r)");
        assertTrue(z3.pinchPressureMBar() > 90.0 && z3.pinchPressureMBar() < 95.0,
                "Expected ~91.7 MBar at 24 MA / 1 mm, got " + z3.pinchPressureMBar());

        // CRAFT engineering platform qualification (not a plasma-burning reactor)
        var failNoCryo = CraftTestbedSimulator.evaluate(52.0, false, 15.0, 1.0, 12);
        assertFalse(failNoCryo.magnetQualified());
        assertFalse(failNoCryo.allQualified());

        var passCraft = CraftTestbedSimulator.evaluate(52.0, true, 15.0, 1.2, 12);
        assertTrue(passCraft.magnetQualified());
        assertTrue(passCraft.divertorQualified());
        assertTrue(passCraft.blanketQualified());
        assertTrue(passCraft.tritiumBreedingRatio() >= 1.05);
        assertTrue(passCraft.allQualified());
    }
}
