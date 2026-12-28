package com.nucleolab.physics.engfrontier;

import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator.*;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.*;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class EngFrontierPhysicsTest {
    @Test
    void medicalCyclotronStripperFoilVsSeptumAndCoolingSafety() {
        var f18 = MedicalCyclotronSimulator.evaluate(new CyclotronInput(
                IsotopeTarget.F18_FDG, true, true, true, 80, true));
        var septum = MedicalCyclotronSimulator.evaluate(new CyclotronInput(
                IsotopeTarget.F18_FDG, false, true, true, 80, true));
        var dry = MedicalCyclotronSimulator.evaluate(new CyclotronInput(
                IsotopeTarget.F18_FDG, true, false, true, 80, true));
        var unshielded = MedicalCyclotronSimulator.evaluate(new CyclotronInput(
                IsotopeTarget.AC225_ALPHA, true, true, false, 70, true));

        assertTrue(f18.batchReady());
        assertEquals("clinical_batch_ready", f18.statusCode());
        assertTrue(f18.extractionEfficiencyPct() > 99.0);
        assertTrue(f18.producedActivityGBq() > septum.producedActivityGBq());
        assertTrue(f18.vaultExteriorUSvH() < 2.0);
        assertFalse(dry.batchReady());
        assertEquals("window_burnout", dry.statusCode());
        assertEquals(0.0, dry.producedActivityGBq());
        assertFalse(unshielded.batchReady());
        assertEquals("vault_unshielded", unshielded.statusCode());
        assertTrue(unshielded.vaultExteriorUSvH() > 100.0);
    }

    @Test
    void msrChemistryEnrichedLi7RedoxSpargingAndPa233Holdup() {
        var opt = MsrChemistrySimulator.evaluate(new MsrChemInput(
                true, RedoxMode.BALANCED_BE, true, true, true));
        var natLi = MsrChemistrySimulator.evaluate(new MsrChemInput(
                false, RedoxMode.BALANCED_BE, true, true, true));
        var ox = MsrChemistrySimulator.evaluate(new MsrChemInput(
                true, RedoxMode.OXIDIZING, true, true, true));
        var noSparge = MsrChemistrySimulator.evaluate(new MsrChemInput(
                true, RedoxMode.BALANCED_BE, false, true, true));

        assertTrue(opt.chemistryOptimal());
        assertEquals("flibe_loop_optimal", opt.statusCode());
        assertTrue(opt.thBreedingRatio() > 1.05);
        assertTrue(opt.xe135PoisonPcm() < 250.0);
        assertTrue(noSparge.xe135PoisonPcm() > 2500.0);
        assertTrue(natLi.tritiumRateCiPerDay() > opt.tritiumRateCiPerDay() * 50.0);
        assertTrue(ox.corrosionUmPerYear() > opt.corrosionUmPerYear() * 20.0);
        assertFalse(opt.xeTrace20()[8] > 0.25);
        assertTrue(noSparge.xeTrace20()[8] > 0.50);
    }

    @Test
    void divertorRadiativeDetachmentAndRmpElmSuppression() {
        var attached = DivertorHeatFluxSimulator.evaluate(new DivertorInput(
                ImpurityGas.NONE, false, true, true, true));
        var detachedNoRmp = DivertorHeatFluxSimulator.evaluate(new DivertorInput(
                ImpurityGas.NITROGEN_N2, false, true, true, true));
        var detachedRmp = DivertorHeatFluxSimulator.evaluate(new DivertorInput(
                ImpurityGas.NEON_NE, true, true, true, true));
        var nonTungsten = DivertorHeatFluxSimulator.evaluate(new DivertorInput(
                ImpurityGas.NEON_NE, true, true, false, true));

        assertTrue(attached.steadyHeatFluxMWm2() > 15.0);
        assertFalse(attached.detachedSafe());
        assertTrue(detachedNoRmp.steadyHeatFluxMWm2() < 5.0);
        assertFalse(detachedNoRmp.elmSuppressed());
        assertTrue(detachedNoRmp.peakElmFluxMWm2() > 30.0);
        assertTrue(detachedRmp.detachedSafe());
        assertTrue(detachedRmp.elmSuppressed());
        assertEquals("detached_elm_free", detachedRmp.statusCode());
        assertTrue(detachedRmp.surfaceTempC() < 1200.0);
        assertFalse(nonTungsten.detachedSafe());
        assertEquals("armor_erosion", nonTungsten.statusCode());
    }
}
