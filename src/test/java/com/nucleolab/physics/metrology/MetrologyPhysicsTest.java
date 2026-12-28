package com.nucleolab.physics.metrology;

import com.nucleolab.physics.metrology.ActivityStandardsSimulator.*;
import com.nucleolab.physics.metrology.CalibrationCertificateModel.*;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.*;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MetrologyPhysicsTest {
    @Test
    void longGammaBenchFollowsEncoderBeyondFourMetres() {
        var atFour=DosimetryStandardsSimulator.evaluateIsoRail(
                new IsoRailInput(IsoReferenceField.CS137_GAMMA,4,true,true,true));
        var atSeven=DosimetryStandardsSimulator.evaluateIsoRail(
                new IsoRailInput(IsoReferenceField.CS137_GAMMA,7,true,true,true));
        assertEquals(atFour.airKermaRateMgyH()*16/49,atSeven.airKermaRateMgyH(),1e-10);
        assertEquals(atFour.measuredBadgeRateMsvH()*16/49,atSeven.measuredBadgeRateMsvH(),1e-10);
    }

    @Test
    void newMetrologyCoreNuclidesConserveZaAndHaveRealLines() {
        assertTrue(NuclideRegistry.core().size() >= 40);
        assertEquals("fe56", NuclideRegistry.require("mn56").branches().get(0).daughterId());
        assertEquals("cm248", NuclideRegistry.require("cf252").branches().get(0).daughterId());
        assertEquals("sm152", NuclideRegistry.require("eu152").branches().get(0).daughterId());
        assertEquals("gd152", NuclideRegistry.require("eu152").branches().get(1).daughterId());
    }

    @Test
    void dosimetryPrimaryStandardsAndIsoWaterPhantomBehavePhysically() {
        var faicOk = DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                PrimaryDosimetryMode.FREE_AIR_CHAMBER, 26.0, 96.0, true, true, true, true, true, 2.0));
        var faicNoKtp = DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                PrimaryDosimetryMode.FREE_AIR_CHAMBER, 26.0, 96.0, false, true, true, true, true, 2.0));
        var faicNoCpe = DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                PrimaryDosimetryMode.FREE_AIR_CHAMBER, 20.0, 101.325, true, true, true, false, true, 2.0));
        assertTrue(faicOk.primaryQualified());
        assertFalse(faicNoKtp.primaryQualified());
        assertTrue(faicNoKtp.relativeErrorPercent() > 5.0, "Skipping kTP at 26 C / 96 kPa must bias air kerma");
        assertFalse(faicNoCpe.primaryQualified());
        assertEquals("faic_cpe_broken_plate_loss", faicNoCpe.statusCode());

        var cavOk = DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                PrimaryDosimetryMode.GRAPHITE_CAVITY, 22.0, 100.2, true, true, true, true, true, 2.0));
        assertTrue(cavOk.primaryQualified());

        var calOk = DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                PrimaryDosimetryMode.WATER_CALORIMETER, 20.0, 101.325, true, true, true, true, true, 2.0));
        var calO2 = DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                PrimaryDosimetryMode.WATER_CALORIMETER, 20.0, 101.325, true, true, true, true, false, 2.0));
        assertTrue(calOk.primaryQualified());
        assertEquals(2000.0 / 4184.0, calOk.deltaTempMilliKelvin(), 1e-3);
        assertFalse(calO2.primaryQualified());
        assertEquals("water_calorimeter_o2_heat_defect", calO2.statusCode());

        var railPhantom = DosimetryStandardsSimulator.evaluateIsoRail(new IsoRailInput(
                IsoReferenceField.N120_XRAY, 2.0, true, true, true));
        var railAir = DosimetryStandardsSimulator.evaluateIsoRail(new IsoRailInput(
                IsoReferenceField.N120_XRAY, 2.0, false, true, true));
        assertTrue(railPhantom.isoQualified());
        assertFalse(railAir.isoQualified());
        assertTrue(railAir.measuredBadgeRateMsvH() < railPhantom.measuredBadgeRateMsvH() * 0.78,
                "Free-in-air Hp(10) calibration must under-read by missing phantom backscatter!");
    }

    @Test
    void activityAbsolute4PiCoincidenceTdcrWellAndHpgeTcsBehavePhysically() {
        var cLowEff = ActivityStandardsSimulator.evaluate4PiCoincidence(new Coincidence4PiInput(
                25_000.0, 0.55, 0.08, 400.0, true));
        var cHighEff = ActivityStandardsSimulator.evaluate4PiCoincidence(new Coincidence4PiInput(
                25_000.0, 0.92, 0.25, 400.0, true));
        var cUncorr = ActivityStandardsSimulator.evaluate4PiCoincidence(new Coincidence4PiInput(
                80_000.0, 0.85, 0.20, 1200.0, false));
        assertTrue(cLowEff.primaryQualified() && cHighEff.primaryQualified());
        assertEquals(25_000.0, cLowEff.measuredActivityBq(), 1.0);
        assertEquals(25_000.0, cHighEff.measuredActivityBq(), 1.0);
        assertFalse(cUncorr.primaryQualified());

        var tdcrOk = ActivityStandardsSimulator.evaluateTdcr(new TdcrInput(TdcrNuclide.H3, 12_000.0, 0.15, true));
        var tdcrBad = ActivityStandardsSimulator.evaluateTdcr(new TdcrInput(TdcrNuclide.H3, 12_000.0, 0.15, false));
        assertTrue(tdcrOk.qualified());
        assertEquals(12_000.0, tdcrOk.measuredActivityBq(), 5.0);
        assertFalse(tdcrBad.qualified());

        var wellOk = ActivityStandardsSimulator.evaluateWellCalibrator(new WellCalibratorInput(
                ClinicalNuclide.F18, ClinicalNuclide.F18, 370.0, true, true));
        var wellWrongDial = ActivityStandardsSimulator.evaluateWellCalibrator(new WellCalibratorInput(
                ClinicalNuclide.F18, ClinicalNuclide.TC99M, 370.0, true, true));
        var wellVial = ActivityStandardsSimulator.evaluateWellCalibrator(new WellCalibratorInput(
                ClinicalNuclide.TC99M, ClinicalNuclide.TC99M, 370.0, false, false));
        assertTrue(wellOk.clinicalPass());
        assertFalse(wellWrongDial.clinicalPass());
        assertTrue(wellWrongDial.relativeErrorPercent() > 250.0);
        assertFalse(wellVial.clinicalPass());

        var tcsRaw = ActivityStandardsSimulator.evaluateHpgeEfficiencyAndTcs(new HpgeEfficiencyInput(
                0.0, true, false, 10_000.0));
        var tcsFixed = ActivityStandardsSimulator.evaluateHpgeEfficiencyAndTcs(new HpgeEfficiencyInput(
                0.0, true, true, 10_000.0));
        assertFalse(tcsRaw.activityQualified());
        assertTrue(tcsRaw.co60TcsLossFraction() > 0.10 && tcsRaw.sumPeak2505Counts() > 100.0);
        assertTrue(tcsFixed.activityQualified());
        assertEquals(10_000.0, tcsFixed.apparentActivityBq(), 1.0);
    }

    @Test
    void neutronManganeseBathShadowConeAndCadmiumRatioBehavePhysically() {
        var bathOk = NeutronStandardsSimulator.evaluateManganeseBath(new ManganeseBathInput(
                NeutronStandardSource.CF252, 40.0, 50.0, true, true));
        var bathNoCorr = NeutronStandardsSimulator.evaluateManganeseBath(new ManganeseBathInput(
                NeutronStandardSource.AM_BE, 40.0, 50.0, true, false));
        assertTrue(bathOk.primaryQualified());
        assertEquals(NeutronStandardSource.CF252.nominalEmissionPerSec, bathOk.reconstructedEmissionRateS(), 100.0);
        assertFalse(bathNoCorr.primaryQualified());

        var coneSub = NeutronStandardsSimulator.evaluateShadowConeHall(new ShadowConeInput(
                NeutronStandardSource.CF252, 1.5, true, true, true));
        var coneRaw = NeutronStandardsSimulator.evaluateShadowConeHall(new ShadowConeInput(
                NeutronStandardSource.CF252, 1.5, true, false, false));
        var coneConcrete = NeutronStandardsSimulator.evaluateShadowConeHall(new ShadowConeInput(
                NeutronStandardSource.CF252, 1.5, false, true, true));
        assertTrue(coneSub.iso8529Qualified());
        assertFalse(coneRaw.iso8529Qualified());
        assertTrue(coneRaw.netDirectCps() > coneSub.netDirectCps() * 1.25);
        assertFalse(coneConcrete.iso8529Qualified());

        var pileOk = NeutronStandardsSimulator.evaluateThermalPile(new ThermalPileInput(true, false, true, 50_000.0));
        var pileBare = NeutronStandardsSimulator.evaluateThermalPile(new ThermalPileInput(true, false, false, 50_000.0));
        assertTrue(pileOk.thermalQualified());
        assertTrue(pileOk.cadmiumRatioRCd() > 10.0);
        assertFalse(pileBare.thermalQualified());

        var gum = CalibrationCertificateModel.gumBudget(10_000, 1.2);
        assertEquals(1.0, gum.typeAPercent(), 1e-6);
        assertEquals(2.0 * Math.hypot(1.0, 1.2), gum.expandedU95Percent(), 1e-6);
        assertTrue(CalibrationCertificateModel.isExpired(0, 80_000, 0.0));
        assertTrue(CalibrationCertificateModel.isExpired(0, 1000, 6.0));
        assertFalse(CalibrationCertificateModel.isExpired(0, 1000, 1.0));
    }
}
