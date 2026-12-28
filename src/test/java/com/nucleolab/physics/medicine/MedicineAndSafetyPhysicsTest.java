package com.nucleolab.physics.medicine;

import com.nucleolab.physics.medicine.EmergencyDrillSimulator.DrillGrade;
import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator.*;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MedicineAndSafetyPhysicsTest {
    @Test
    void nuclideRegistryReaches55CoreNuclidesWithAc225Gd155Be10() {
        assertTrue(NuclideRegistry.core().size() >= 55);
        assertEquals("fr221", NuclideRegistry.require("ac225").branches().get(0).daughterId());
        assertTrue(NuclideRegistry.require("gd155").stable());
        assertEquals("b10", NuclideRegistry.require("be10").branches().get(0).daughterId());
        assertTrue(NuclideRegistry.require("b10").stable());
    }

    @Test
    void petCtTofOutperformsBgoAndHasOver150xHigherSensitivityThanSpect() {
        var wrongTracer = PetSpectTomographSimulator.evaluate(new ScanInput(
                ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, false, true, true, true, 4.5, false));
        assertFalse(wrongTracer.diagnosticQualified());
        assertEquals("med11_pet_needs_511kev_positron_not_tc99m", wrongTracer.statusKey());

        var noCt = PetSpectTomographSimulator.evaluate(new ScanInput(
                ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, true, false, false, true, 4.5, false));
        assertFalse(noCt.diagnosticQualified());

        var lysoTof = PetSpectTomographSimulator.evaluate(new ScanInput(
                ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, true, false, true, true, 4.5, true));
        var bgoNoTof = PetSpectTomographSimulator.evaluate(new ScanInput(
                ImagingModality.TOF_PET_CT, PetCrystal.BGO_NON_TOF, true, false, true, true, 12.0, false));
        var spect = PetSpectTomographSimulator.evaluate(new ScanInput(
                ImagingModality.SPECT_GAMMA_CAMERA, PetCrystal.LYSO_CE_TOF, false, true, true, true, 4.5, false));
        var spectNoColl = PetSpectTomographSimulator.evaluate(new ScanInput(
                ImagingModality.SPECT_GAMMA_CAMERA, PetCrystal.LYSO_CE_TOF, false, true, true, false, 4.5, false));

        assertTrue(lysoTof.diagnosticQualified());
        assertTrue(bgoNoTof.diagnosticQualified());
        assertTrue(spect.diagnosticQualified());
        assertFalse(spectNoColl.diagnosticQualified());
        assertTrue(lysoTof.tofSnrGain() > 2.5 && lysoTof.tumorContrastRatio() > bgoNoTof.tumorContrastRatio());
        assertTrue(lysoTof.sensitivityPct() / spect.sensitivityPct() > 150.0,
                "PET electronic collimation must exceed SPECT mechanical collimator sensitivity by >150x");
        assertEquals(64, lysoTof.slice8x8().length);
    }

    @Test
    void u238DopplerBroadeningYieldsNegativeFeedbackAndXe135DropsInFastSpectrum() {
        var cold = NeutronCrossSectionSimulator.evaluate(new CrossSectionInput(TargetIsotope.U238_CAPTURE, 300.0, 6.674));
        var hot = NeutronCrossSectionSimulator.evaluate(new CrossSectionInput(TargetIsotope.U238_CAPTURE, 1200.0, 6.674));
        assertFalse(cold.dopplerFeedbackProven());
        assertTrue(hot.dopplerFeedbackProven());
        assertTrue(hot.broadenedPeakBarns() < cold.coldPeakBarns(), "Hot Doppler peak flattens as width widens");
        assertTrue(hot.effectiveResonanceIntegralBarns() > cold.effectiveResonanceIntegralBarns(),
                "Effective resonance absorption integral increases with sqrt(T)");
        assertTrue(hot.dopplerReactivityPcm() < -1500.0, "Instant negative Doppler reactivity feedback");

        double xeThermal = NeutronCrossSectionSimulator.sigmaBarns(TargetIsotope.XE135_POISON, 0.0253, 600.0);
        double xeFast = NeutronCrossSectionSimulator.sigmaBarns(TargetIsotope.XE135_POISON, 2_000_000.0, 600.0);
        assertTrue(xeThermal > 1_000_000.0 && xeFast < 1.0, "Xe-135 thermal cross-section drops >10^6x in fast spectrum");

        double c12Thermal = NeutronCrossSectionSimulator.sigmaBarns(TargetIsotope.C12_MODERATOR, 0.0253, 300.0);
        assertTrue(c12Thermal < 0.01, "C-12 capture must remain tiny");
    }

    @Test
    void emergencyDrillSimulatorGradesAllSixScenariosAndIssuesSroLicense() {
        assertEquals(6, EmergencyDrillSimulator.SCENARIOS.size());
        int mask = 0;
        for (int i = 0; i < 6; i++) {
            var sc = EmergencyDrillSimulator.byIndex(i);
            DrillGrade wrong = EmergencyDrillSimulator.evaluateAction(i, (sc.correctActionIndex() + 1) % 4, mask);
            assertFalse(wrong.correct());
            assertEquals(0, wrong.xpAwarded());
            DrillGrade right = EmergencyDrillSimulator.evaluateAction(i, sc.correctActionIndex(), mask);
            assertTrue(right.correct() && right.xpAwarded() == 60);
            mask = right.scenariosPassedMask();
            assertEquals(i + 1 >= 4, right.sroLicensed());
        }
        assertEquals(0b111111, mask);
    }
}
