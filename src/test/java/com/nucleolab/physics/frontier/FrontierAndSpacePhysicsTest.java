package com.nucleolab.physics.frontier;

import com.nucleolab.physics.frontier.AdsTransmutationSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.*;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.radiation.DoseBreakdown;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FrontierAndSpacePhysicsTest {
    @Test
    void nuclideRegistryReaches52CoreNuclidesWithCm244AndKr85() {
        assertTrue(NuclideRegistry.core().size() >= 52);
        assertEquals("pu240", NuclideRegistry.require("cm244").branches().get(0).daughterId());
        assertEquals("rb85", NuclideRegistry.require("kr85").branches().get(0).daughterId());
        assertTrue(NuclideRegistry.require("rb85").stable());
    }

    @Test
    void leadBoratedExosuitAttenuatesGammaAndNeutronsWhileKeepingLabSuitIntact() {
        var raw = new DoseBreakdown(100, 100, 100, 100);
        var lab = raw.withAdvancedArmor(4, 0);
        assertEquals(raw.withProtectiveClothing(4), lab);
        var exo = raw.withAdvancedArmor(0, 4);
        assertEquals(0.0, exo.alpha(), 1e-9);
        assertEquals(0.0, exo.beta(), 1e-9);
        assertEquals(15.0, exo.gamma(), 1e-9);
        assertEquals(25.0, exo.neutron(), 1e-9);
    }

    @Test
    void nervaHydrogenIspBeatsHeavyPropellantsAndKilopowerNeedsRadiatorInVacuum() {
        var lh2 = SpaceNuclearSimulator.evaluateNtr(new NtrInput(PropellantGas.LIQUID_HYDROGEN, 2700, 900, true, true));
        var ch4 = SpaceNuclearSimulator.evaluateNtr(new NtrInput(PropellantGas.METHANE, 2700, 900, true, true));
        var h2o = SpaceNuclearSimulator.evaluateNtr(new NtrInput(PropellantGas.WATER_STEAM, 2700, 900, true, true));
        assertTrue(lh2.highIspQualified() && lh2.specificImpulseSec() > 880.0 && lh2.marsTransitDays() < 130.0);
        assertFalse(ch4.highIspQualified());
        assertTrue(lh2.specificImpulseSec() > 2.5 * ch4.specificImpulseSec());
        assertTrue(ch4.specificImpulseSec() > h2o.specificImpulseSec());
        assertFalse(SpaceNuclearSimulator.evaluateNtr(new NtrInput(PropellantGas.LIQUID_HYDROGEN, 3100, 900, true, true)).highIspQualified());

        var folded = SpaceNuclearSimulator.evaluateKilopower(new KilopowerInput(80, 18.0, 820, false, true));
        var deployed = SpaceNuclearSimulator.evaluateKilopower(new KilopowerInput(80, 18.0, 820, true, true));
        assertFalse(folded.lunarNightSustained());
        assertTrue(deployed.lunarNightSustained() && deployed.electricOutputKw() > 20.0);
    }

    @Test
    void adsSubcriticalCoreInstantZeroOnBeamTripAndCompressesWasteHorizon() {
        var trip = AdsTransmutationSimulator.evaluate(new AdsInput(5.0, 0.97, true, true, true));
        assertEquals(0.0, trip.thermalPowerMW(), 1e-9);
        assertFalse(trip.transmutationQualified());

        var unsafe = AdsTransmutationSimulator.evaluate(new AdsInput(5.0, 0.995, true, true, false));
        assertFalse(unsafe.transmutationQualified());

        var run = AdsTransmutationSimulator.evaluate(new AdsInput(5.0, 0.97, true, true, false));
        assertTrue(run.transmutationQualified());
        assertEquals(1.0 / 0.03, run.multiplicationFactorM(), 1e-6);
        assertTrue(run.thermalPowerMW() > 200.0 && run.wasteToxicityHorizonYears() < 400.0);
    }

    @Test
    void monumentalModelsAnd30QuestionQuizBankAreValid() {
        assertTrue(MonumentalKind.values().length >= 15);
        for (var kind : MonumentalKind.values()) {
            var full = MonumentalStructureModel.evaluate(kind, 120, kind.requiredSubsystems);
            var tiny = MonumentalStructureModel.evaluate(kind, 4, 1);
            assertTrue(full.fullOneToOneScale() && full.precisionBonusMultiplier() > tiny.precisionBonusMultiplier(),
                    "Monumental evaluation mismatch for " + kind.id);
        }

        assertTrue(NuclearQuizBank.QUESTIONS.size() >= 50);
        for (int i = 0; i < NuclearQuizBank.QUESTIONS.size(); i++) {
            var q = NuclearQuizBank.byIndex(i);
            assertTrue(q.correctIndex() >= 0 && q.correctIndex() < 4);
            var pass = NuclearQuizBank.grade(i, q.correctIndex(), 2, 2);
            assertTrue(pass.correct() && pass.nextStreak() == 3 && pass.xpAwarded() >= 25 && pass.examPassed());
            var fail = NuclearQuizBank.grade(i, (q.correctIndex() + 1) % 4, 4, 1);
            assertFalse(fail.correct());
            assertEquals(0, fail.nextStreak());
            assertEquals(0, fail.xpAwarded());
        }
    }
}
