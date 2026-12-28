package com.nucleolab.physics.advanced;

import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerInput;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerKind;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztElectrode;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.LaBr3Input;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.SddInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.XrfTarget;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.BadgeState;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.DosimeterKind;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdvancedDetectorPhysicsTest {

    @Test
    void la138CoreNuclideConservesZaAndBranching() {
        var la = NuclideRegistry.require("la138");
        assertEquals(57, la.atomicNumberZ());
        assertEquals(138, la.massNumberA());
        assertTrue(NuclideRegistry.core().contains(la), "la138 must be in core nuclide registry");
        double sum = la.branches().stream().mapToDouble(b -> b.branchingRatio()).sum();
        assertEquals(1.0, sum, 1e-6);
    }

    @Test
    void cztFrischGridEliminatesPlanarHoleTailingAndTeInclusions() {
        var frisch = ModernSpectrometerSimulator.evaluateCzt(
                new CztInput(CztElectrode.FRISCH_GRID_PIXEL, true, 800.0, "cs137"));
        var planar = ModernSpectrometerSimulator.evaluateCzt(
                new CztInput(CztElectrode.PLANAR, true, 800.0, "cs137"));
        var unannealed = ModernSpectrometerSimulator.evaluateCzt(
                new CztInput(CztElectrode.FRISCH_GRID_PIXEL, false, 800.0, "cs137"));

        assertTrue(frisch.spectroscopyPass());
        assertTrue(frisch.fwhmPercent662() < 1.8, "Room-temp Frisch CZT must reach ~1.4% FWHM");
        assertEquals("cs137", frisch.identifiedId());
        assertFalse(planar.spectroscopyPass());
        assertTrue(planar.holeTailingRatio() > frisch.holeTailingRatio() * 5.0,
                "Planar CZT must exhibit severe hole tailing");
        assertTrue(planar.fwhmPercent662() > 4.0);
        assertFalse(unannealed.spectroscopyPass());
        assertEquals("czt_te_inclusions_anneal_needed", unannealed.statusCode());
    }

    @Test
    void labr3Shows28PctFwhmLa138SelfBackgroundAndExtremeDeliquescence() {
        var emptyBg = ModernSpectrometerSimulator.evaluateLaBr3(new LaBr3Input(true, 0.0, true, ""));
        var cs = ModernSpectrometerSimulator.evaluateLaBr3(new LaBr3Input(true, 0.0, false, "cs137"));
        var ruined = ModernSpectrometerSimulator.evaluateLaBr3(new LaBr3Input(false, 0.65, false, "cs137"));

        assertTrue(emptyBg.intrinsicLa138Visible());
        assertEquals("la138", emptyBg.identifiedId());
        assertEquals(2.8, cs.fwhmPercent662(), 0.05);
        assertEquals(16.0, cs.decayTimeNs(), 0.1);
        assertEquals("cs137", cs.identifiedId());
        assertTrue(ruined.deliquescedRuined());
        assertEquals("", ruined.identifiedId());
    }

    @Test
    void sddRequiresPeltierMinus30CAndIntactDriftRingsFor125EvXrf() {
        var cold = ModernSpectrometerSimulator.evaluateSdd(new SddInput(true, true, XrfTarget.COPPER_CU));
        var warm = ModernSpectrometerSimulator.evaluateSdd(new SddInput(false, true, XrfTarget.COPPER_CU));
        var badRing = ModernSpectrometerSimulator.evaluateSdd(new SddInput(true, false, XrfTarget.COPPER_CU));

        assertTrue(cold.resolvedCleanly());
        assertEquals(125.0, cold.fwhmEvAt59KeV(), 1.0);
        assertEquals("copper_cu", cold.identifiedElement());
        assertFalse(warm.resolvedCleanly());
        assertTrue(warm.fwhmEvAt59KeV() > 400.0);
        assertFalse(badRing.resolvedCleanly());
        assertEquals("sdd_drift_ring_fault", badRing.statusCode());
    }

    @Test
    void tldGlowCurveOslLaserReadoutAndAnnealingFailuresWorkAccurately() {
        var tld = BadgeState.fresh(DosimeterKind.TLD_LIF).expose(85.0);
        var osl = BadgeState.fresh(DosimeterKind.OSL_AL2O3).expose(85.0);
        var rTld = PassiveDosimetrySimulator.readBadge(tld);
        var rOsl = PassiveDosimetrySimulator.readBadge(osl);
        assertTrue(rTld.validReadout() && Math.abs(rTld.reportedDoseMicroSv() - 85.0) < 0.1);
        assertTrue(rOsl.validReadout() && Math.abs(rOsl.reportedDoseMicroSv() - 85.0) < 0.1);
        // TLD Glow Curve peaks around bin 18 (~210 C), while OSL decays monotonically from bin 0!
        assertTrue(rTld.curve32()[18] > rTld.curve32()[2] * 5.0, "TLD Glow Curve must peak near 210 C");
        assertTrue(rOsl.curve32()[0] > rOsl.curve32()[16] * 3.0, "OSL laser curve must decay monotonically");

        // Incomplete anneal at 200 C leaves phantom residual background!
        var badAnneal = PassiveDosimetrySimulator.annealBadge(tld, 200.0);
        assertFalse(badAnneal.cleanZero());
        var biasRead = PassiveDosimetrySimulator.readBadge(badAnneal.nextBadge());
        assertFalse(biasRead.validReadout());
        assertTrue(biasRead.phantomResidualMicroSv() > 20.0);

        // Proper 350 C anneal zeroes cleanly
        var goodAnneal = PassiveDosimetrySimulator.annealBadge(tld, 350.0);
        assertTrue(goodAnneal.cleanZero());
        assertEquals(0.0, goodAnneal.nextBadge().residualBackgroundMicroSv(), 1e-6);

        // Overheating at 460 C permanently destroys luminescence centers!
        var ruined = PassiveDosimetrySimulator.annealBadge(tld, 460.0);
        assertTrue(ruined.nextBadge().thermalCenterDamaged());
        assertFalse(PassiveDosimetrySimulator.readBadge(ruined.nextBadge()).validReadout());
    }

    @Test
    void mwpcWireTensionShortAndTripleGemMicroHoleSparkAndHighRateWork() {
        var gemOk = BeamTracker2DSimulator.evaluate(new TrackerInput(TrackerKind.TRIPLE_GEM, 390.0, true, 0.05, -0.05, 1200.0));
        var gemSpark = BeamTracker2DSimulator.evaluate(new TrackerInput(TrackerKind.TRIPLE_GEM, 480.0, true, 0.0, 0.0, 1200.0));
        var mwpcShort = BeamTracker2DSimulator.evaluate(new TrackerInput(TrackerKind.MWPC_MULTIWIRE, 2100.0, false, 0.0, 0.0, 50.0));
        var mwpcSat = BeamTracker2DSimulator.evaluate(new TrackerInput(TrackerKind.MWPC_MULTIWIRE, 2100.0, true, 0.0, 0.0, 1200.0));
        var offAxis = BeamTracker2DSimulator.evaluate(new TrackerInput(TrackerKind.TRIPLE_GEM, 390.0, true, 0.7, 0.0, 200.0));

        assertTrue(gemOk.beamCentered() && !gemOk.sparkOrShortFault() && !gemOk.highRateSaturated());
        assertTrue(gemOk.spatialResolutionMm() < 0.1);
        assertTrue(gemSpark.sparkOrShortFault() && "gem_microhole_spark_burn".equals(gemSpark.statusCode()));
        assertTrue(mwpcShort.sparkOrShortFault() && "mwpc_wire_tension_short".equals(mwpcShort.statusCode()));
        assertTrue(mwpcSat.highRateSaturated(), "MWPC must suffer space-charge saturation at MHz rates where GEM excels");
        assertFalse(offAxis.beamCentered());
        assertTrue(offAxis.centroidX() > 0.45);
    }
}
