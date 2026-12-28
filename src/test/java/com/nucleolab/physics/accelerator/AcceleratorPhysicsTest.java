package com.nucleolab.physics.accelerator;

import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator.*;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.*;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AcceleratorPhysicsTest {
    @Test
    void fourNewMedicalCoreNuclidesConserveZa() {
        assertTrue(NuclideRegistry.core().size() >= 44);
        assertEquals("hf177", NuclideRegistry.require("lu177").branches().get(0).daughterId());
        assertEquals("zn68", NuclideRegistry.require("ga68").branches().get(0).daughterId());
        assertEquals("b11", NuclideRegistry.require("c11").branches().get(0).daughterId());
        assertEquals("bi207", NuclideRegistry.require("at211").branches().get(0).daughterId());
        assertEquals("po211", NuclideRegistry.require("at211").branches().get(1).daughterId());
    }

    @Test
    void acceleratorLadderModelsTandemLinacIsochronousSynchrotronAndLwfa() {
        var tArc = AcceleratorLadderSimulator.evaluateTandem(new TandemInput(8.0, 4, true, false));
        var tOk = AcceleratorLadderSimulator.evaluateTandem(new TandemInput(8.0, 4, true, true));
        assertTrue(tArc.hvBreakdownArc() && !tArc.beamExtracted());
        assertTrue(tOk.beamExtracted() && Math.abs(tOk.outputEnergyMeV() - 40.0) < 1e-6);

        var lQuench = AcceleratorLadderSimulator.evaluateLinac(new LinacInput(12, 25.0, false, true, true));
        var lOk = AcceleratorLadderSimulator.evaluateLinac(new LinacInput(12, 25.0, true, true, true));
        assertTrue(lQuench.rfQuenchTripped());
        assertTrue(lOk.beamExtracted() && lOk.outputEnergyMeV() > 200.0 && lOk.dtlDriftTubeSpacingCm() > 15.0);

        var cycSlip = AcceleratorLadderSimulator.evaluateIsochronousCyclotron(new IsochronousCyclotronInput(120.0, 1.5, false, true));
        var cycOk = AcceleratorLadderSimulator.evaluateIsochronousCyclotron(new IsochronousCyclotronInput(120.0, 1.5, true, true));
        assertFalse(cycSlip.beamExtracted());
        assertTrue(cycOk.beamExtracted() && cycOk.edgeFieldTesla() > 1.5 * 1.1);

        var synRes = AcceleratorLadderSimulator.evaluateSynchrotron(new SynchrotronInput(12.0, 16.0, true, 4.5, true, true));
        var synOk = AcceleratorLadderSimulator.evaluateSynchrotron(new SynchrotronInput(12.0, 16.0, true, 4.23, true, true));
        assertTrue(synRes.resonanceLossTrip() && synRes.beamDumpTriggered());
        assertTrue(synOk.storedCleanly() && synOk.requiredDipoleFieldTesla() > 2.0);

        var lwfa = AcceleratorLadderSimulator.evaluateLwfa(new LwfaInput(200.0, 4.0, 10.0));
        assertTrue(lwfa.plasmaAccelLocked() && lwfa.ratioVsSrfBreakdown() > 2000.0);
    }

    @Test
    void isotopeProductionHotCellAndRadiotherapyBehavePhysically() {
        var burn = IsotopeProductionSimulator.evaluateIrradiation(new TargetIrradiationInput(
                TargetRecipe.F18_O18, 18.0, 60.0, false, false));
        var f18Ok = IsotopeProductionSimulator.evaluateIrradiation(new TargetIrradiationInput(
                TargetRecipe.F18_O18, 18.0, 60.0, true, false));
        var luOk = IsotopeProductionSimulator.evaluateIrradiation(new TargetIrradiationInput(
                TargetRecipe.LU177_YB, 0.0, 0.0, true, true));
        assertTrue(burn.windowBurnThroughFault());
        assertTrue(f18Ok.irradiationSuccess() && f18Ok.producedActivityMBq() > 400.0);
        assertTrue(luOk.irradiationSuccess());

        var hcLeak = IsotopeProductionSimulator.evaluateHotCell(new HotCellInput("f18", 500.0, false, true, true, true));
        var hcOk = IsotopeProductionSimulator.evaluateHotCell(new HotCellInput("f18", 500.0, true, true, true, true));
        assertTrue(hcLeak.aerosolContainmentFault());
        assertTrue(hcOk.clinicalReleaseApproved() && hcOk.radiochemicalPurityPct() >= 95.0);

        var xray = RadiotherapySimulator.evaluateBraggPeak(new BraggInput(BeamModality.XRAY_6MV, 15.0, 6.0, false));
        var proton = RadiotherapySimulator.evaluateBraggPeak(new BraggInput(BeamModality.PROTON_BRAGG, 15.0, 147.0, false));
        assertTrue(proton.planOptimal());
        assertTrue(proton.exitDoseBehindTumorPct() < 1.0 && xray.exitDoseBehindTumorPct() > 35.0,
                "Proton Bragg Peak must have ~0 exit dose behind tumor unlike 6 MV X-rays!");
        assertTrue(proton.therapeuticRatio() > xray.therapeuticRatio() * 2.5);

        var bnctFast = RadiotherapySimulator.evaluateBnct(new BnctInput(false, true, 40.0));
        var bnctOk = RadiotherapySimulator.evaluateBnct(new BnctInput(true, true, 40.0));
        assertFalse(bnctFast.bnctQualified());
        assertTrue(bnctOk.bnctQualified() && bnctOk.therapeuticRatio() > 4.0);
    }
}
