package com.nucleolab.physics.advancedeng;

import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator.*;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import com.nucleolab.physics.advancedeng.FuelCascadePurexSimulator.*;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdvancedEngPhysicsTest {
    @Test
    void nuclideRegistryReaches50CoreNuclidesWithValidNi56Pu240Sm149() {
        assertTrue(NuclideRegistry.core().size() >= 50);
        assertEquals("co56", NuclideRegistry.require("ni56").branches().get(0).daughterId());
        assertEquals("fe56", NuclideRegistry.require("co56").branches().get(0).daughterId());
        assertEquals("u236", NuclideRegistry.require("pu240").branches().get(0).daughterId());
        assertTrue(NuclideRegistry.require("sm149").stable());
    }

    @Test
    void uf6CascadeConservesMassAndPurexRecoversMoxAndRepositorySafe() {
        var c = FuelCascadePurexSimulator.evaluateCascade(new CascadeInput(10.0, 0.045, 0.0025, true));
        assertTrue(c.cascadeBalanced());
        // Exact mass & U-235 conservation: F*0.00711 == P*0.045 + W*0.0025
        assertEquals(c.feedMassKg(), 10.0 + c.tailsMassKg(), 1e-9);
        assertEquals(c.feedMassKg() * 0.00711, 10.0 * 0.045 + c.tailsMassKg() * 0.0025, 1e-9);
        assertTrue(c.swuRequired() > 60.0 && c.swuRequired() < 90.0);

        assertFalse(FuelCascadePurexSimulator.evaluatePurex(new PurexInput(true, false, 3.5, true)).moxFuelRecovered());
        var px = FuelCascadePurexSimulator.evaluatePurex(new PurexInput(true, true, 3.5, true));
        assertTrue(px.moxFuelRecovered() && px.plutoniumRecoveryPct() > 99.0);

        assertFalse(FuelCascadePurexSimulator.evaluateRepository(new RepositoryInput(50, true, true, true)).longTermSafe());
        var repo = FuelCascadePurexSimulator.evaluateRepository(new RepositoryInput(500, true, true, true));
        assertTrue(repo.longTermSafe() && repo.peakDose100kyrMSvPerYear() < 0.01);
    }

    @Test
    void containmentParPreventsHydrogenExplosionAndCoreLoadingFlattensFq() {
        var noPar = ContainmentSafetySimulator.evaluateContainment(new ContainmentInput(true, false, true, true, true));
        assertFalse(noPar.passiveSafeContained());
        assertTrue(noPar.hydrogenVolumePct() > 10.0);

        var safe = ContainmentSafetySimulator.evaluateContainment(new ContainmentInput(true, true, true, true, true));
        assertTrue(safe.passiveSafeContained() && safe.hydrogenVolumePct() < 4.0 && safe.thyroidI131BlockingPct() > 95.0);

        var hot = ContainmentSafetySimulator.evaluateCoreLoading(CoreLoadingPattern.ALL_HIGH_CENTER, true);
        var flat = ContainmentSafetySimulator.evaluateCoreLoading(CoreLoadingPattern.LOW_LEAKAGE_GD_POISON, true);
        assertFalse(hot.flattenedSafe());
        assertTrue(flat.flattenedSafe() && flat.radialPeakingFq() < 1.30);
    }

    @Test
    void materialsPieDifferentiatesCarbonSteel316SSAndOdsSiCAtHighDpa() {
        assertFalse(MaterialsPieSimulator.evaluate(new PieInput(NuclearAlloy.CARBON_STEEL, 40.0, 620.0)).survivedExposure());
        assertFalse(MaterialsPieSimulator.evaluate(new PieInput(NuclearAlloy.STAINLESS_316, 80.0, 750.0)).survivedExposure());
        assertFalse(MaterialsPieSimulator.evaluate(new PieInput(NuclearAlloy.ZIRCALOY_4, 10.0, 1300.0)).survivedExposure());
        assertTrue(MaterialsPieSimulator.evaluate(new PieInput(NuclearAlloy.ODS_STEEL, 100.0, 750.0)).survivedExposure());
        assertTrue(MaterialsPieSimulator.evaluate(new PieInput(NuclearAlloy.SIC_COMPOSITE, 110.0, 950.0)).survivedExposure());
    }

    @Test
    void forensicsDatingAstroSeeAndDualBeamNdtPhysicsHold() {
        var failFor = ForensicsAndInterdisciplinarySimulator.evaluateForensics(
                ForensicCase.REACTOR_GRADE_PU, ForensicCase.REACTOR_GRADE_PU, true, true, false);
        assertFalse(failFor.caseSolved());
        var okFor = ForensicsAndInterdisciplinarySimulator.evaluateForensics(
                ForensicCase.REACTOR_GRADE_PU, ForensicCase.REACTOR_GRADE_PU, true, true, true);
        assertTrue(okFor.caseSolved() && okFor.neutronMultiplicityCps() > 500.0);

        var c14 = ForensicsAndInterdisciplinarySimulator.evaluateDating(DatingClock.C14_ARCHAEOLOGY, true);
        assertTrue(c14.validClock() && c14.calculatedAgeYears() > 3500.0 && c14.calculatedAgeYears() < 4200.0);
        var uPb = ForensicsAndInterdisciplinarySimulator.evaluateDating(DatingClock.U238_PB206_ZIRCON, true);
        assertTrue(uPb.validClock() && uPb.calculatedAgeYears() > 4.4e9 && uPb.calculatedAgeYears() < 4.55e9);

        assertEquals("ni56", ForensicsAndInterdisciplinarySimulator.evaluateAstrophysics(StellarProcess.SUPERNOVA_NI56).signatureNuclide());

        var comm = ForensicsAndInterdisciplinarySimulator.evaluateAerospaceSee(new SeeInput(45.0, false));
        var tmr = ForensicsAndInterdisciplinarySimulator.evaluateAerospaceSee(new SeeInput(45.0, true));
        assertTrue(comm.latchupSelFault() && !comm.missionSurvived());
        assertTrue(!tmr.latchupSelFault() && tmr.missionSurvived());

        assertFalse(ForensicsAndInterdisciplinarySimulator.evaluateNdt(NdtBeamType.X_GAMMA_RAY, NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL).defectResolved());
        assertTrue(ForensicsAndInterdisciplinarySimulator.evaluateNdt(NdtBeamType.THERMAL_NEUTRON, NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL).defectResolved());
        assertTrue(ForensicsAndInterdisciplinarySimulator.evaluateNdt(NdtBeamType.X_GAMMA_RAY, NdtTargetDefect.STEEL_WELD_CRACK).defectResolved());
    }
}
