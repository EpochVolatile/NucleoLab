package com.nucleolab.physics.nobel;

import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.*;
import com.nucleolab.physics.nobel.MossbauerGravitySimulator.*;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NobelPhysicsTest {
    @Test
    void nuclideRegistryReaches58CoreNuclidesWithCo57Bi209Ar39() {
        assertTrue(NuclideRegistry.core().size() >= 58);
        assertEquals("fe57", NuclideRegistry.require("co57").branches().get(0).daughterId());
        assertTrue(NuclideRegistry.require("fe57").stable());
        assertTrue(NuclideRegistry.require("bi209").stable());
        assertEquals("k39", NuclideRegistry.require("ar39").branches().get(0).daughterId());
        assertTrue(MonumentalKind.values().length >= 15);
        assertTrue(NuclearQuizBank.QUESTIONS.size() >= 50);
    }

    @Test
    void bubbleChamberRequiresSuperheatAndMagneticFieldForCurvature() {
        var noExpand = BubbleChamberSimulator.evaluate(new ChamberInput(
                BubbleEventKind.PAIR_PRODUCTION_EE, 27.0, false, 2.5, true, false));
        assertFalse(noExpand.eventIdentified());
        var zeroB = BubbleChamberSimulator.evaluate(new ChamberInput(
                BubbleEventKind.PAIR_PRODUCTION_EE, 27.0, true, 0.0, true, false));
        assertFalse(zeroB.eventIdentified());
        var pair = BubbleChamberSimulator.evaluate(new ChamberInput(
                BubbleEventKind.PAIR_PRODUCTION_EE, 27.0, true, 2.5, true, true));
        assertTrue(pair.eventIdentified());
        assertEquals(0.35 / (0.299792458 * 2.5), pair.gyroradiusMeters(), 1e-4);
        var nc = BubbleChamberSimulator.evaluate(new ChamberInput(
                BubbleEventKind.GARGAMELLE_NEUTRAL_CURRENT, 27.0, true, 2.5, true, true));
        assertTrue(nc.eventIdentified() && nc.statusKey().contains("gargamelle"));
    }

    @Test
    void superKAndSnoSolveAtmosphericAndSolarNeutrinoOscillations() {
        var surface = SolarNeutrinoSimulator.evaluate(new NeutrinoObsInput(
                ObservatoryMode.SUPER_KAMIOKANDE_H2O, RingChannel.MUON_SHARP_RING, true, false, false, 180.0, false));
        assertFalse(surface.nobelDiscoveryLocked());
        var superKUp = SolarNeutrinoSimulator.evaluate(new NeutrinoObsInput(
                ObservatoryMode.SUPER_KAMIOKANDE_H2O, RingChannel.MUON_SHARP_RING, true, false, true, 180.0, true));
        assertTrue(superKUp.nobelDiscoveryLocked());
        assertEquals(41.4, superKUp.cherenkovAngleDeg(), 0.25);
        assertTrue(superKUp.survivalProbability() < 0.60, "Upward atmospheric nu_mu must show ~50% disappearance!");

        var snoCc = SolarNeutrinoSimulator.evaluate(new NeutrinoObsInput(
                ObservatoryMode.SNO_HEAVY_WATER_D2O, RingChannel.SNO_CC_VE_ONLY, true, true, true, 90.0, false));
        var snoNc = SolarNeutrinoSimulator.evaluate(new NeutrinoObsInput(
                ObservatoryMode.SNO_HEAVY_WATER_D2O, RingChannel.SNO_NC_ALL_FLAVORS, true, true, true, 90.0, true));
        assertTrue(snoCc.nobelDiscoveryLocked() && snoCc.measuredSolarFluxFraction() < 0.40);
        assertTrue(snoNc.nobelDiscoveryLocked() && snoNc.measuredSolarFluxFraction() > 0.95);
        assertEquals(144, snoNc.pmtRing12x12().length);
    }

    @Test
    void mossbauerLatticeEliminatesRecoilAndMeasuresPoundRebkaGravityShift() {
        var freeGas = MossbauerGravitySimulator.evaluate(new MossbauerInput(true, false, 22.5, 0.74, false, false));
        assertFalse(freeGas.gravityRedshiftMeasured());
        var wrongVel = MossbauerGravitySimulator.evaluate(new MossbauerInput(true, true, 22.5, 0.0, false, false));
        assertFalse(wrongVel.gravityRedshiftMeasured());
        var tower = MossbauerGravitySimulator.evaluate(new MossbauerInput(true, true, 22.5, 0.736, false, true));
        assertTrue(tower.gravityRedshiftMeasured());
        // Exact Pound-Rebka Δf/f = g*22.5 / c^2 ≈ 2.455e-15
        assertEquals(2.455, tower.gravitationalShift1e15(), 0.02);
        assertEquals(0.736, tower.requiredVelocityUmPerSec(), 0.01);
        assertEquals(24, tower.spectrum24().length);
    }
}
