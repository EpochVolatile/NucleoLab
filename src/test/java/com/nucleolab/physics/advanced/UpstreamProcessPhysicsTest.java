package com.nucleolab.physics.advanced;

import com.nucleolab.physics.advanced.UpstreamProcessSimulator.SiliconGrowthMethod;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UpstreamProcessPhysicsTest {

    @Test
    void zoneRefiningRequiresEightPassesPlusTailCropToReach12NHpge() {
        var pass3 = UpstreamProcessSimulator.evaluateZoneRefining(3, true);
        var noCrop = UpstreamProcessSimulator.evaluateZoneRefining(9, false);
        var pass9Crop = UpstreamProcessSimulator.evaluateZoneRefining(9, true);

        assertFalse(pass3.hpgeGrade12N());
        assertFalse(noCrop.hpgeGrade12N(), "Must crop impure segregated ingot tail!");
        assertTrue(pass9Crop.hpgeGrade12N());
        assertTrue(pass9Crop.headImpurityCm3() <= 1.2e10);
        assertTrue(pass9Crop.purityNines() >= 11.8);
        assertTrue(pass9Crop.ingotProfile24()[23] > pass9Crop.ingotProfile24()[0] + 4.0,
                "Zone refining must sweep impurities strongly to the ingot tail");
    }

    @Test
    void czVsFzSiliconForkPmtCathodePoisoningSipmDcrAndMetrologyWork() {
        var cz = UpstreamProcessSimulator.evaluateSiliconGrowth(SiliconGrowthMethod.CZ_QUARTZ_CRUCIBLE);
        var fz = UpstreamProcessSimulator.evaluateSiliconGrowth(SiliconGrowthMethod.FZ_CRUCIBLE_FREE);
        assertFalse(cz.suitableForPinAndSdd());
        assertTrue(fz.suitableForPinAndSdd());
        assertTrue(fz.resistivityOhmCm() > cz.resistivityOhmCm() * 500.0);

        // PMT 10-stage gain vs vacuum-leak alkali photocathode poisoning
        var pmtOk = UpstreamProcessSimulator.evaluatePmtFab(10, true, false);
        var pmtPoison = UpstreamProcessSimulator.evaluatePmtFab(10, true, true);
        assertTrue(pmtOk.pass() && pmtOk.gain() > 1e6);
        assertTrue(pmtPoison.cathodePoisoned() && !pmtPoison.pass());

        // SiPM overvoltage & temperature DCR trade-off
        var sipmOk = UpstreamProcessSimulator.evaluateSipmFab(3.0, 20.0, true);
        var sipmHot = UpstreamProcessSimulator.evaluateSipmFab(3.0, 52.0, true);
        var sipmHighOv = UpstreamProcessSimulator.evaluateSipmFab(6.5, 20.0, true);
        assertTrue(sipmOk.pass());
        assertTrue(sipmHot.darkCountRateKhz() > sipmOk.darkCountRateKhz() * 12.0,
                "SiPM DCR must double roughly every +8 C");
        assertFalse(sipmHighOv.pass(), "Excess overvoltage must trigger optical crosstalk fault");

        // C-V Full Depletion Knee V_fd (FZ depletes ~105 V; CZ needs >1000 V!)
        var cvFz = UpstreamProcessSimulator.evaluateCvCurve(fz.resistivityOhmCm(), 300.0, 200.0);
        var cvCz = UpstreamProcessSimulator.evaluateCvCurve(cz.resistivityOhmCm(), 300.0, 200.0);
        assertTrue(cvFz.fullyDepletedAtTestV() && cvFz.fullDepletionVoltageV() < 150.0);
        assertFalse(cvCz.fullyDepletedAtTestV(), "Low-resistivity CZ silicon cannot deplete at 200 V");
        // Verify 1/C^2 saturates flat past V_fd!
        assertEquals(cvFz.invC2Curve32()[31], cvFz.invC2Curve32()[30], 1e-9);

        // 4-point probe & Helium Mass-Spectrometer leak check
        assertTrue(UpstreamProcessSimulator.evaluateFourPoint(fz.resistivityOhmCm()).highResistivityFz());
        assertFalse(UpstreamProcessSimulator.evaluateFourPoint(cz.resistivityOhmCm()).highResistivityFz());
        assertTrue(UpstreamProcessSimulator.evaluateHeLeak(true, true).uhvPass());
        assertFalse(UpstreamProcessSimulator.evaluateHeLeak(false, true).uhvPass());
    }
}
