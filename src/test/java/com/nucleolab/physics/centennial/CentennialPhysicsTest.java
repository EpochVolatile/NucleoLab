package com.nucleolab.physics.centennial;

import com.nucleolab.physics.centennial.MuographyTomographySimulator.*;
import com.nucleolab.physics.centennial.TritiumFuelCycleSimulator.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CentennialPhysicsTest {
    @Test
    void nuclideRegistryReaches64CoreNuclidesWithLi6AndHe4() {
        assertTrue(NuclideRegistry.core().size() >= 64);
        assertTrue(NuclideRegistry.require("li6").stable());
        assertTrue(NuclideRegistry.require("he4").stable());
        assertTrue(MonumentalKind.values().length >= 21);
        assertTrue(NuclearQuizBank.QUESTIONS.size() >= 80);
    }

    @Test
    void muographyRequiresTripleCoincidenceAndFiveSigmaExposureForKhufuVoid() {
        var noCoinc = MuographyTomographySimulator.evaluate(new MuographyInput(ScanTarget.KHUFU_PYRAMID_VOID, false, 30, true));
        assertFalse(noCoinc.anomalyImaged());
        var tooShort = MuographyTomographySimulator.evaluate(new MuographyInput(ScanTarget.KHUFU_PYRAMID_VOID, true, 1, false));
        assertFalse(tooShort.anomalyImaged());
        var bigVoid = MuographyTomographySimulator.evaluate(new MuographyInput(ScanTarget.KHUFU_PYRAMID_VOID, true, 30, true));
        assertTrue(bigVoid.anomalyImaged() && bigVoid.discoverySigma() >= 5.0 && bigVoid.voidFluxExcessPct() > 25.0);
        assertEquals(100, bigVoid.tomogram10x10().length);

        var corium = MuographyTomographySimulator.evaluate(new MuographyInput(ScanTarget.REACTOR_CORIUM_INSPECT, true, 30, true));
        assertTrue(corium.anomalyImaged() && corium.voidFluxExcessPct() < -20.0, "Dense UO2 corium casts a muon shadow!");
    }

    @Test
    void tritiumFuelCycleRequiresEnrichedLi6PdAgMembrane24KColumnAndZrCoGetter() {
        var natLi = TritiumFuelCycleSimulator.evaluate(new FuelPlantInput(7, true, 24.0, true, true, true));
        assertFalse(natLi.fuelCycleClosed());
        assertTrue(natLi.tritiumBreedingRatio() < 1.0, "Natural 7.5% Li-6 cannot sustain TBR >= 1.05!");

        var noPd = TritiumFuelCycleSimulator.evaluate(new FuelPlantInput(80, false, 24.0, true, true, true));
        assertFalse(noPd.fuelCycleClosed());

        var warm = TritiumFuelCycleSimulator.evaluate(new FuelPlantInput(80, true, 77.0, true, true, true));
        assertFalse(warm.fuelCycleClosed(), "77 K is too warm to condense H2/D2/T2 — needs ~24 K!");

        var ok = TritiumFuelCycleSimulator.evaluate(new FuelPlantInput(80, true, 24.0, true, true, true));
        assertTrue(ok.fuelCycleClosed() && ok.tritiumBreedingRatio() > 1.15 && ok.dtPurityPct() > 99.5);
        assertEquals(6, ok.isotopologue6().length);
    }
}
