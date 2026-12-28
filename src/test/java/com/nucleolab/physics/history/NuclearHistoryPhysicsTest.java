package com.nucleolab.physics.history;

import com.nucleolab.physics.history.AmsSpectrometerSimulator.*;
import com.nucleolab.physics.history.ChicagoPileSimulator.*;
import com.nucleolab.physics.history.OkloNaturalReactorSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class NuclearHistoryPhysicsTest {
    @Test
    void oklo1_7GaReaches3PercentU235AndGeyserCyclesWhilePresentDayCannot() {
        double now = OkloNaturalReactorSimulator.naturalU235PercentAtAgeGa(0.0);
        double okloEra = OkloNaturalReactorSimulator.naturalU235PercentAtAgeGa(1.7);
        double okloEarly = OkloNaturalReactorSimulator.naturalU235PercentAtAgeGa(1.85);
        assertEquals(0.7204, now, 0.005);
        assertTrue(okloEra > 2.85 && okloEra < 2.95, "Expected ~2.89% U-235 at 1.7 Ga, got " + okloEra);
        assertTrue(okloEarly > 3.2, "Expected >3.2% U-235 at 1.85 Ga, got " + okloEarly);

        var present = OkloNaturalReactorSimulator.evaluate(new OkloInput(0.0, true, true, true));
        assertFalse(present.naturalCriticalityAchieved(), "Present 0.72% U-235 cannot go critical in light water!");
        assertTrue(present.kEff() < 0.85);

        var boiledDry = OkloNaturalReactorSimulator.evaluate(new OkloInput(1.7, false, true, true));
        assertFalse(boiledDry.naturalCriticalityAchieved(), "Boiling off groundwater must shut Oklo down!");

        var gabon = OkloNaturalReactorSimulator.evaluate(new OkloInput(1.7, true, true, true));
        assertTrue(gabon.naturalCriticalityAchieved() && gabon.geyserSelfRegulated() && gabon.clayContainmentVerified());
        assertTrue(gabon.nd142NaturalFractionPercent() < 10.0, "Fission Nd-142 deficit must prove natural fission");
        assertTrue(gabon.fissionProductMigrationMeters() < 10.0, "Clay matrix must retain waste < 10 m");
    }

    @Test
    void cp1NeedsAgotUltraPureGraphiteAndTripsInstantlyOnScramAxeRope() {
        var impure = ChicagoPileSimulator.evaluate(new Cp1Input(GraphitePurity.BORON_CONTAMINATED, 320, false, true));
        assertFalse(impure.selfSustainingCritical(), "Boron-impure graphite must stay subcritical!");

        var inserted = ChicagoPileSimulator.evaluate(new Cp1Input(GraphitePurity.AGOT_ULTRA_PURE, 40, false, true));
        assertFalse(inserted.selfSustainingCritical(), "Inserted cadmium rod must hold CP-1 subcritical");

        var fermi = ChicagoPileSimulator.evaluate(new Cp1Input(GraphitePurity.AGOT_ULTRA_PURE, 300, false, true));
        assertTrue(fermi.selfSustainingCritical() && fermi.delayedNeutronSafe(), "AGOT pure graphite + rod out must go safely critical!");
        assertTrue(fermi.kEff() > 1.0 && fermi.kEff() < 1.015);
        assertTrue(fermi.reactorPeriodSeconds() > 5.0);

        var scram = ChicagoPileSimulator.evaluate(new Cp1Input(GraphitePurity.AGOT_ULTRA_PURE, 300, true, true));
        assertTrue(scram.scramTripped() && !scram.selfSustainingCritical());
        assertTrue(scram.kEff() < 0.97);
    }

    @Test
    void ams5MvRequiresNegativeIonStripperAndBraggFor1e15Rejection() {
        var posSwamped = AmsSpectrometerSimulator.evaluate(new AmsInput(AmsIsotope.C14_RADIOCARBON, false, 5, true, true, true));
        assertFalse(posSwamped.atomicIsobarKilled() || posSwamped.ultratraceLocked());

        var lowV = AmsSpectrometerSimulator.evaluate(new AmsInput(AmsIsotope.AL26_SOLAR_CLOCK, true, 2, true, true, true));
        assertFalse(lowV.molecularIsobarShattered() || lowV.ultratraceLocked());

        var pu244 = AmsSpectrometerSimulator.evaluate(new AmsInput(AmsIsotope.PU244_KILONOVA, true, 5, true, true, true));
        assertTrue(pu244.ultratraceLocked());
        assertEquals(25.0, pu244.finalBeamEnergyMeV(), 0.01); // 5 MV * (1 + q=4) = 25 MeV
        assertTrue(pu244.isobarRejectionLog10() >= 15.0);
        assertTrue(pu244.decayCountSpeedupFactor() >= 1_000_000.0);
    }
}
