package com.nucleolab.physics.precision;

import com.nucleolab.physics.precision.MuonG2Simulator.*;
import com.nucleolab.physics.precision.NeutronOpticsSimulator.*;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class PrecisionFrontierPhysicsTest {
    @Test
    void coldNeutronsAndNi58SupermirrorResolveEnzymeHydrogenBonds() {
        var noGuide = NeutronOpticsSimulator.evaluate(new OpticsInput(SampleTarget.HYDROGEN_ENZYME, 20, false, false, true));
        assertFalse(noGuide.braggPeakResolved());

        var warmThermal = NeutronOpticsSimulator.evaluate(new OpticsInput(SampleTarget.HYDROGEN_ENZYME, 300, true, false, true));
        assertFalse(warmThermal.braggPeakResolved());
        assertEquals(1.78, warmThermal.deBroglieAngstrom(), 0.05);

        var cold = NeutronOpticsSimulator.evaluate(new OpticsInput(SampleTarget.HYDROGEN_ENZYME, 20, true, false, true));
        assertTrue(cold.braggPeakResolved());
        assertTrue(cold.deBroglieAngstrom() > 6.5 && cold.deBroglieAngstrom() < 7.2);
        assertTrue(cold.guideFluxGain() >= 16.0);

        var magNoPol = NeutronOpticsSimulator.evaluate(new OpticsInput(SampleTarget.SUPERCONDUCTOR_SPIN, 20, true, false, true));
        assertFalse(magNoPol.braggPeakResolved());
        var magPol = NeutronOpticsSimulator.evaluate(new OpticsInput(SampleTarget.SUPERCONDUCTOR_SPIN, 20, true, true, true));
        assertTrue(magPol.spinContrastLocked());
    }

    @Test
    void ucnBottleVsBeamReproduces10SecondNeutronLifetimePuzzle() {
        var tooFast = UltracoldNeutronSimulator.evaluate(new UcnInput(MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU, 600, true, true, true));
        assertFalse(tooFast.ucnTrappedCleanly());

        var bottle = UltracoldNeutronSimulator.evaluate(new UcnInput(MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU, 150, true, true, true));
        var beam = UltracoldNeutronSimulator.evaluate(new UcnInput(MeasurementMethod.COLD_BEAM_PROTON_TRAP, 150, true, true, true));
        assertTrue(bottle.ucnTrappedCleanly() && beam.ucnTrappedCleanly());
        assertEquals(877.75, bottle.measuredTauSeconds(), 0.05);
        assertEquals(887.70, beam.measuredTauSeconds(), 0.05);
        assertTrue(bottle.bottleBeamDeltaSeconds() > 9.5 && bottle.bottleBeamDeltaSeconds() < 10.5);
        assertTrue(bottle.neutronVelocityMs() < 6.0);
    }

    @Test
    void muonG2MagicMomentum3094MeVCancelsElectricFieldSystematics() {
        var offMagic = MuonG2Simulator.evaluate(new G2Input(2000, true, true, true));
        assertFalse(offMagic.magicMomentumLocked() || offMagic.wiggleFitConverged());
        assertTrue(offMagic.eFieldSystematicsPpm() > 200.0);

        var magic = MuonG2Simulator.evaluate(new G2Input(3094, true, true, true));
        assertTrue(magic.magicMomentumLocked() && magic.wiggleFitConverged());
        assertEquals(29.30, magic.lorentzGamma(), 0.1);
        assertEquals(64.4, magic.dilatedLifetimeUs(), 0.4);
        assertTrue(magic.eFieldSystematicsPpm() < 2.0, "Magic gamma must cancel E-field term!");
        assertTrue(magic.precisionPpm() <= 0.25);
    }
}
