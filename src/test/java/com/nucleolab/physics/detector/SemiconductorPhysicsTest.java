package com.nucleolab.physics.detector;

import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.EnvironmentMode;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.ReadoutFrontend;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.SemiconductorChipSpec;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.SemiconductorFault;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.TestBenchInput;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure-Java verification of the room-temperature & wide-bandgap Semiconductor Detector physics kernel:
 * Gold-Silicon Surface Barrier (SBD), Silicon PIN Diode, and CVD Diamond Detector.
 */
class SemiconductorPhysicsTest {

    @Test
    void goldSiliconSurfaceBarrierResolvesAm241AlphaAndFailsOnContaminationOrThickGold() {
        var ideal = SemiconductorChipSpec.ideal(DetectorArchetype.SBD_SILICON);
        var ok = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                ideal, 60.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "am241"));
        assertTrue(ok.calibrationReady(), "Ideal SBD @ 60 V CSPA must calibrate on Am-241");
        assertEquals("am241", ok.identifiedNuclideId());
        assertTrue(ok.fwhmPercent() < 1.0, "SBD alpha FWHM% should be < 1%, got " + ok.fwhmPercent());
        assertTrue(ok.leakageCurrentNanoAmps() < 30.0);

        // High-energy gamma (Co-60) is out of domain for thin SBD silicon
        var gammaTry = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                ideal, 60.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "co60"));
        assertFalse(gammaTry.calibrationReady());
        assertTrue(gammaTry.faults().contains(SemiconductorFault.SOURCE_OUT_OF_DOMAIN));

        // Surface contamination / touch causes leakage explosion
        var dirty = new SemiconductorChipSpec(DetectorArchetype.SBD_SILICON, false, 30.0, 2.0, true, false, 0.0, true, true, true);
        var dirtyRes = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                dirty, 60.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "am241"));
        assertFalse(dirtyRes.calibrationReady());
        assertTrue(dirtyRes.faults().contains(SemiconductorFault.SURFACE_CONTAMINATED));
        assertTrue(dirtyRes.leakageCurrentNanoAmps() > ok.leakageCurrentNanoAmps() * 30.0);

        // Over-thick gold barrier (>65 nm) blocks / straggles alpha particles and drops peak energy
        var thickAu = new SemiconductorChipSpec(DetectorArchetype.SBD_SILICON, true, 110.0, 2.0, true, false, 0.0, true, true, true);
        var thickRes = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                thickAu, 60.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "am241"));
        assertTrue(thickRes.faults().contains(SemiconductorFault.GOLD_BARRIER_TOO_THICK));
        assertTrue(thickRes.peakEnergyKeV() < ok.peakEnergyKeV() - 800.0);

        // Wrong readout frontend (DC Electrometer instead of CSPA) or floating Guard Ring fails
        var wrongAmp = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                ideal, 60.0, ReadoutFrontend.DC_ELECTROMETER, true, true, EnvironmentMode.ROOM_295K, "am241"));
        assertTrue(wrongAmp.faults().contains(SemiconductorFault.WRONG_PREAMP));
        var noGuard = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                ideal, 60.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, false, true, EnvironmentMode.ROOM_295K, "am241"));
        assertTrue(noGuard.faults().contains(SemiconductorFault.MISSING_GUARD_RING));
        assertTrue(noGuard.leakageCurrentNanoAmps() > ok.leakageCurrentNanoAmps() * 8.0);
    }

    @Test
    void siliconPinDepletionScalesWithResistivityAndFailsOnPassivationDamage() {
        var idealPin = SemiconductorChipSpec.ideal(DetectorArchetype.SI_PIN);
        double dLow = SemiconductorDetectorSimulator.depletionDepthUm(idealPin, 20.0);
        double dHigh = SemiconductorDetectorSimulator.depletionDepthUm(idealPin, 160.0);
        assertTrue(dHigh > dLow * 2.0, "PIN depletion depth must grow with sqrt(V)");

        var okXray = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                idealPin, 160.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "fe55"));
        assertTrue(okXray.calibrationReady(), "Ideal PIN @ 160 V must resolve Fe-55 5.9 keV X-ray");
        assertEquals("fe55", okXray.identifiedNuclideId());
        assertTrue(okXray.fwhmKeV() < 0.45, "PIN 5.9 keV X-ray FWHM should be crisp, got " + okXray.fwhmKeV());

        // Damaged SiO2 passivation spikes surface leakage and ruins resolution
        var badPass = new SemiconductorChipSpec(DetectorArchetype.SI_PIN, true, 0.0, 12.0, false, false, 0.0, true, true, true);
        var badPassRes = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                badPass, 160.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "fe55"));
        assertFalse(badPassRes.calibrationReady());
        assertTrue(badPassRes.faults().contains(SemiconductorFault.PASSIVATION_DAMAGED));
        assertTrue(badPassRes.leakageCurrentNanoAmps() > 500.0);

        // Low-resistivity silicon fails full depletion
        var lowRho = new SemiconductorChipSpec(DetectorArchetype.SI_PIN, true, 0.0, 0.8, true, false, 0.0, true, true, true);
        var lowRhoRes = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                lowRho, 160.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "fe55"));
        assertTrue(lowRhoRes.faults().contains(SemiconductorFault.LOW_RESISTIVITY_I_LAYER));
        assertTrue(lowRhoRes.depletionDepthUm() < okXray.depletionDepthUm() * 0.45);
    }

    @Test
    void cvdDiamondOutperformsSiliconAt450KAndHighFluenceWhilePolyDefectsSlashCce() {
        var scDiamond = SemiconductorChipSpec.ideal(DetectorArchetype.CVD_DIAMOND);
        var siPin = SemiconductorChipSpec.ideal(DetectorArchetype.SI_PIN);

        // 1. At 450 K high temperature: wide 5.47 eV diamond stays <0.1 nA & ready; Silicon collapses!
        var diaHot = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                scDiamond, 250.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_TEMP_450K, "am241"));
        var siHot = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                siPin, 160.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_TEMP_450K, "fe55"));
        assertTrue(diaHot.calibrationReady(), "scCVD Diamond must stay operational at 450 K with zero cryogenics!");
        assertTrue(diaHot.leakageCurrentNanoAmps() < 0.1, "Diamond 450 K dark current: " + diaHot.leakageCurrentNanoAmps());
        assertFalse(siHot.calibrationReady());
        assertTrue(siHot.faults().contains(SemiconductorFault.THERMAL_LEAKAGE_COLLAPSE));
        assertTrue(siHot.leakageCurrentNanoAmps() > 5_000.0
                && siHot.leakageCurrentNanoAmps() > diaHot.leakageCurrentNanoAmps() * 100_000.0,
                "Silicon 450 K Boltzmann leakage should exceed 5 uA and dwarf diamond by >10^5x, got "
                        + siHot.leakageCurrentNanoAmps());

        // 2. Under 120x high-fluence accelerator beam: Diamond remains radiation-hard (>90% CCE); Silicon degrades!
        var diaBeam = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                scDiamond, 250.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_FLUENCE_BEAM, "am241"));
        var siBeam = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                siPin, 160.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_FLUENCE_BEAM, "fe55"));
        assertTrue(diaBeam.calibrationReady() && diaBeam.chargeCollectionEfficiency() > 0.90);
        assertFalse(siBeam.calibrationReady());
        assertTrue(siBeam.faults().contains(SemiconductorFault.RADIATION_DAMAGE));
        assertTrue(siBeam.chargeCollectionEfficiency() < 0.55);

        // 3. Polycrystalline CVD defects trap carriers and slash CCE below 55%
        var polyDiamond = new SemiconductorChipSpec(DetectorArchetype.CVD_DIAMOND, true, 40.0, 1.0e9,
                true, false, 0.45, true, true, true);
        var polyRes = SemiconductorDetectorSimulator.evaluate(new TestBenchInput(
                polyDiamond, 250.0, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "am241"));
        assertFalse(polyRes.calibrationReady());
        assertTrue(polyRes.faults().contains(SemiconductorFault.CVD_CRYSTAL_DEFECTS));
        assertTrue(polyRes.chargeCollectionEfficiency() < 0.55, "Polycrystalline traps CCE=" + polyRes.chargeCollectionEfficiency());
    }
}
