package com.nucleolab.physics.cosmos;

import com.nucleolab.physics.cosmos.AntimatterFactorySimulator.*;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator.*;
import com.nucleolab.physics.cosmos.SolarCoreFusionSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class CosmosAntimatterPhysicsTest {
    @Test
    void alphaGProvesAntimatterFallsDownAnd1S2SMatchesHydrogenTo1e12() {
        var noElena = AntimatterFactorySimulator.evaluate(new AntimatterInput(ExperimentMode.ALPHA_G_GRAVITY_DROP, false, true, true, true));
        assertFalse(noElena.antihydrogenSynthesized());

        var drop = AntimatterFactorySimulator.evaluate(new AntimatterInput(ExperimentMode.ALPHA_G_GRAVITY_DROP, true, true, true, true));
        assertTrue(drop.antihydrogenSynthesized() && drop.gravityOrCptVerified());
        assertTrue(drop.measuredGravityOverG() > 0.5 && drop.downwardEscapeFraction() > 0.70, "Antimatter must fall DOWN!");

        var laser = AntimatterFactorySimulator.evaluate(new AntimatterInput(ExperimentMode.LASER_1S2S_CPT, true, true, true, true));
        assertTrue(laser.cptPrecisionLog10() >= 12.0);
    }

    @Test
    void gw170817KilonovaAndSn1987aCo56RequireQuietInterferometer() {
        var noisy = KilonovaMultimessengerSimulator.evaluate(new KilonovaInput(CosmicEvent.GW170817_KILONOVA, false, true, true, true));
        assertFalse(noisy.multimessengerLocked());

        var bns = KilonovaMultimessengerSimulator.evaluate(new KilonovaInput(CosmicEvent.GW170817_KILONOVA, true, true, true, true));
        assertTrue(bns.multimessengerLocked());
        assertTrue(bns.strainSensitivityLog10() <= -22.0);
        assertTrue(bns.rProcessGoldEarthMasses() > 5.0);

        var sn = KilonovaMultimessengerSimulator.evaluate(new KilonovaInput(CosmicEvent.SN1987A_CORE_COLLAPSE, true, true, true, true));
        assertTrue(sn.multimessengerLocked());
        assertEquals(77.24, sn.co56DecaySlopeDays(), 0.1);
    }

    @Test
    void solarCoreTransitionsFromPpT4At15MKToCnoT17At24MK() {
        var dirty = SolarCoreFusionSimulator.evaluate(new SolarInput(15, false, true, true));
        assertFalse(dirty.ppChainVerified() || dirty.cnoCycleVerified());

        var sun = SolarCoreFusionSimulator.evaluate(new SolarInput(16, true, true, true));
        assertTrue(sun.ppChainVerified() && sun.cnoCycleVerified());
        assertTrue(sun.ppPowerFractionPct() > 95.0, "Sun at 16 MK must be pp-dominated!");
        assertTrue(sun.cnoPowerFractionPct() > 0.5 && sun.cnoPowerFractionPct() < 5.0);

        var massiveStar = SolarCoreFusionSimulator.evaluate(new SolarInput(24, true, true, true));
        assertTrue(massiveStar.cnoCycleVerified());
        assertTrue(massiveStar.cnoPowerFractionPct() > 50.0, "Massive star at 24 MK must be CNO-dominated via T^17!");
    }
}
