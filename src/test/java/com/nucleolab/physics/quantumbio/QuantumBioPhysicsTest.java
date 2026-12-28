package com.nucleolab.physics.quantumbio;

import com.nucleolab.physics.quantumbio.NuclearMriSimulator.*;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator.*;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class QuantumBioPhysicsTest {
    @Test
    void mriProtonLarmorFrequencyZeroIonizingDoseAndSafety() {
        var t1 = NuclearMriSimulator.evaluate(new MriInput(PulseSequence.T1_WEIGHTED, 3.0, true, true, true, true));
        var t2 = NuclearMriSimulator.evaluate(new MriInput(PulseSequence.T2_WEIGHTED, 3.0, true, true, true, true));
        var quench = NuclearMriSimulator.evaluate(new MriInput(PulseSequence.T1_WEIGHTED, 3.0, false, true, true, true));
        var ferro = NuclearMriSimulator.evaluate(new MriInput(PulseSequence.T1_WEIGHTED, 3.0, true, true, false, true));

        assertEquals(0.0, t1.ionizingDoseUSv());
        assertEquals(0.0, t2.ionizingDoseUSv());
        assertEquals(127.73, t1.larmorFreqMHz(), 0.05);
        assertTrue(t1.scanDiagnostic());
        assertTrue(t2.scanDiagnostic());
        assertTrue(t1.whiteMatterSignal() > t1.csfFluidSignal(), "T1 must show White Matter brighter than CSF!");
        assertTrue(t2.csfFluidSignal() > t2.whiteMatterSignal(), "T2 must show CSF fluid brighter than White Matter!");
        assertFalse(quench.scanDiagnostic());
        assertEquals("magnet_quenched_no_lhe", quench.statusCode());
        assertFalse(ferro.scanDiagnostic());
        assertEquals("ferromagnetic_missile_hazard", ferro.statusCode());
    }

    @Test
    void highLetCarbon12DefeatsHypoxicTumorWhileFractionationSparesNormalTissue() {
        var xrayHypoxic = RadiobiologyLetSimulator.evaluate(new BioInput(RadiationBeam.GAMMA_XRAY, true, true, true, true));
        var c12Hypoxic = RadiobiologyLetSimulator.evaluate(new BioInput(RadiationBeam.CARBON12_ION, true, true, true, true));
        var acuteXray = RadiobiologyLetSimulator.evaluate(new BioInput(RadiationBeam.GAMMA_XRAY, false, false, false, true));
        var fracXray = RadiobiologyLetSimulator.evaluate(new BioInput(RadiationBeam.GAMMA_XRAY, false, true, true, true));

        assertFalse(xrayHypoxic.therapeuticWindowPassed(), "Low-LET X-ray loses potency in hypoxic tumor core (OER 2.9)");
        assertTrue(c12Hypoxic.therapeuticWindowPassed(), "High-LET Carbon-12 (RBE 3.1, OER 1.35) conquers hypoxic tumor!");
        assertEquals("high_let_hypoxia_conquered", c12Hypoxic.statusCode());
        assertTrue(fracXray.healthySurvivalPct() > acuteXray.healthySurvivalPct(),
                "2 Gy fractionation with 24h repair must significantly spare normal tissue!");
    }

    @Test
    void thorium229NuclearClockNeedsUhvCaf2And148nmVuvComb() {
        var locked = ThoriumNuclearClockSimulator.evaluate(new ClockInput(ClockReference.THORIUM229_NUCLEAR, true, true, true, true, true));
        var air = ThoriumNuclearClockSimulator.evaluate(new ClockInput(ClockReference.THORIUM229_NUCLEAR, true, false, true, true, true));
        var cesium = ThoriumNuclearClockSimulator.evaluate(new ClockInput(ClockReference.CESIUM_MICROWAVE, true, true, true, true, true));

        assertTrue(locked.nuclearLockAchieved());
        assertEquals("th229_nuclear_clock_locked", locked.statusCode());
        assertTrue(locked.stabilityNegLog10() >= 19.5);
        assertTrue(locked.gravityHeightMm() < 1.0, "10^-19.6 stability resolves sub-millimeter gravitational redshift!");
        assertFalse(air.nuclearLockAchieved());
        assertEquals("air_absorbs_148nm_vuv", air.statusCode());
        assertTrue(locked.stabilityNegLog10() > cesium.stabilityNegLog10() + 3.0);
    }
}
