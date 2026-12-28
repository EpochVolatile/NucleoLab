package com.nucleolab.physics.applied;

import com.nucleolab.physics.applied.GammaSterilizationSimulator.*;
import com.nucleolab.physics.applied.RadonSafetySimulator.*;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppliedNuclearPhysicsTest {
    @Test
    void nuclideRegistryReaches62CoreNuclidesWithPo210AndIr192() {
        assertTrue(NuclideRegistry.core().size() >= 62);
        assertEquals("pb206", NuclideRegistry.require("po210").branches().get(0).daughterId());
        assertEquals("pt192", NuclideRegistry.require("ir192").branches().get(0).daughterId());
        assertEquals("os192", NuclideRegistry.require("ir192").branches().get(1).daughterId());
        assertTrue(MonumentalKind.values().length >= 19);
        assertTrue(NuclearQuizBank.QUESTIONS.size() >= 70);
    }

    @Test
    void gammaSterilizationEnforcesMazeInterlockAndZeroInducedActivity() {
        var openDoor = GammaSterilizationSimulator.evaluate(new PlantInput(ProductBatch.MEDICAL_SYRINGE_STERILE, true, false, 2.5, true));
        assertFalse(openDoor.batchCertified());
        assertEquals(0.0, openDoor.absorbedDoseKGy(), 1e-9);

        var food = GammaSterilizationSimulator.evaluate(new PlantInput(ProductBatch.SPICE_FOOD_SHELF, true, true, 0.35, true));
        assertTrue(food.batchCertified());
        assertEquals(0.0, food.inducedActivityBq(), 1e-9, "Co-60 1.33 MeV gammas induce ZERO radioactivity!");

        var med = GammaSterilizationSimulator.evaluate(new PlantInput(ProductBatch.MEDICAL_SYRINGE_STERILE, true, true, 2.5, true));
        assertTrue(med.batchCertified() && med.absorbedDoseKGy() == 25.0 && med.doseUniformityRatio() < 1.25);
        assertEquals(0.0, med.inducedActivityBq(), 1e-9);
    }

    @Test
    void radonSubSlabMitigationSlashesGraniteBasementDoseBelowWhoLimit() {
        var raw = RadonSafetySimulator.evaluate(new HomeInput(BedrockType.URANIFEROUS_GRANITE, false, false, false));
        assertTrue(raw.exceedsEpa148() && raw.exceedsWho100() && !raw.homeSafeMitigated());
        assertTrue(raw.indoorRadonBqPerM3() > 600.0 && raw.annualLungDoseMSv() > 15.0);

        var fixed = RadonSafetySimulator.evaluate(new HomeInput(BedrockType.URANIFEROUS_GRANITE, true, true, true));
        assertFalse(fixed.exceedsWho100());
        assertTrue(fixed.homeSafeMitigated() && fixed.indoorRadonBqPerM3() < 40.0);
        assertTrue(fixed.annualLungDoseMSv() < 1.0);
    }

    @Test
    void rtgBayDistinguishesPu238VoyagerStirlingEfficiencyAndSr90Bremsstrahlung() {
        var sr90 = RtgThermoelectricSimulator.evaluate(new RtgBayInput(
                RtgIsotope.SR90_LIGHTHOUSE, ConverterType.THERMOELECTRIC_SEEBECK, true, 10, true, true));
        assertFalse(sr90.deepSpaceQualified());
        assertTrue(sr90.specificShieldPenaltyKg() > 300.0);

        var po210Old = RtgThermoelectricSimulator.evaluate(new RtgBayInput(
                RtgIsotope.PO210_SHORT, ConverterType.THERMOELECTRIC_SEEBECK, true, 5, true, true));
        assertFalse(po210Old.deepSpaceQualified());

        var voyager = RtgThermoelectricSimulator.evaluate(new RtgBayInput(
                RtgIsotope.PU238_SPACE, ConverterType.THERMOELECTRIC_SEEBECK, true, 45, true, true));
        var stirling = RtgThermoelectricSimulator.evaluate(new RtgBayInput(
                RtgIsotope.PU238_SPACE, ConverterType.FREE_PISTON_STIRLING, true, 10, true, true));
        assertTrue(voyager.deepSpaceQualified() && voyager.electricWattsAtYear() > 80.0);
        assertTrue(stirling.deepSpaceQualified() && stirling.electricWattsAtYear() > 400.0);
        assertEquals(25, voyager.powerCurve25().length);
    }
}
