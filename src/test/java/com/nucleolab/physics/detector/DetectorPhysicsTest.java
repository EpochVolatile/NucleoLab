package com.nucleolab.physics.detector;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DetectorPhysicsTest {

    @Test
    void unifiedAtlasHasTwentyTwoDetectorsAcrossFiveFamilies() {
        assertEquals(22, DetectorArchetype.CATALOG.size());
        assertEquals(7, DetectorArchetype.SCINTILLATORS.size());
        assertEquals(6, DetectorArchetype.SEMICONDUCTORS.size());
        assertEquals(4, DetectorArchetype.NEUTRON_DETECTORS.size());
        assertEquals(22, DetectorArchetype.liveCount()); // ALL 22/22 detectors LIVE!
        assertTrue(DetectorArchetype.HPGE_SEMICONDUCTOR.live);
        assertTrue(DetectorArchetype.HPGE_SEMICONDUCTOR.requiresCryo77K);
        assertTrue(DetectorArchetype.LYSO_CE.selfBackgroundLu176);
        assertTrue(DetectorArchetype.NAI_TL.hygroscopicity >= 0.99);
    }

    @Test
    void crystalGrowthModelsOxygenQuenchingThermalCrackingAndDopantQuenching() {
        // Plastic: deoxygenated + annealed succeeds; no inert purge causes oxygen quenching
        var goodPlastic = CrystalGrowthSimulator.growOrganicPlastic(true, 82.0, true);
        var quenchedPlastic = CrystalGrowthSimulator.growOrganicPlastic(false, 82.0, true);
        assertTrue(goodPlastic.opticalGrade());
        assertFalse(quenchedPlastic.opticalGrade());
        assertTrue(quenchedPlastic.oxygenQuenched());
        assertEquals(DetectorFault.OXYGEN_QUENCHED, quenchedPlastic.primaryFault());

        // Bridgman NaI(Tl): ideal window vs bad gradient crack vs bad ppm Tl doping
        var goodNai = CrystalGrowthSimulator.growBridgman(DetectorArchetype.NAI_TL, 16.0, 2.0, 1000.0, true, true);
        var crackedNai = CrystalGrowthSimulator.growBridgman(DetectorArchetype.NAI_TL, 38.0, 2.0, 1000.0, true, true);
        var underDoped = CrystalGrowthSimulator.growBridgman(DetectorArchetype.NAI_TL, 16.0, 2.0, 80.0, true, true);
        var overDoped = CrystalGrowthSimulator.growBridgman(DetectorArchetype.NAI_TL, 16.0, 2.0, 6000.0, true, true);
        assertTrue(goodNai.opticalGrade());
        assertTrue(crackedNai.cracked());
        assertEquals(DetectorFault.CRYSTAL_CRACKED, crackedNai.primaryFault());
        assertTrue(underDoped.dopantEfficiency() < 0.30);
        assertEquals(DetectorFault.DOPANT_MISMATCH, underDoped.primaryFault());
        assertTrue(overDoped.dopantEfficiency() < 0.40, "Concentration quenching must suppress excess doping");
        assertEquals(DetectorFault.DOPANT_MISMATCH, overDoped.primaryFault());

        // Czochralski LYSO(Ce): strict melt/gradient/pull/rpm/Ce window
        var goodLyso = CrystalGrowthSimulator.growCzochralski(DetectorArchetype.LYSO_CE, 2010.0, 30.0, 1.4, 18.0, 1500.0, true, true);
        var badPullLyso = CrystalGrowthSimulator.growCzochralski(DetectorArchetype.LYSO_CE, 2010.0, 30.0, 5.5, 18.0, 1500.0, true, true);
        assertTrue(goodLyso.opticalGrade());
        assertTrue(badPullLyso.cracked());
    }

    @Test
    void opticalChainCapturesSpectralMatchingCouplingLossDeliquescenceLightFloodAndHvDrift() {
        // NaI(Tl) + Bialkali PMT ~ 6.4 - 7.5% FWHM @ 662 keV
        var goodNai = OpticalChainModel.evaluate(OpticalChainModel.AssemblyInput.ideal(
                DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI));
        assertTrue(goodNai.usableForSpectroscopy());
        assertTrue(goodNai.fwhmPercentAt662KeV() > 5.8 && goodNai.fwhmPercentAt662KeV() < 7.8,
                "NaI(Tl)+PMT FWHM was " + goodNai.fwhmPercentAt662KeV());

        // CsI(Tl) (550 nm) matches SiPM far better than 415 nm bialkali PMT
        var csiSipm = OpticalChainModel.evaluate(OpticalChainModel.AssemblyInput.ideal(
                DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY));
        var csiPmt = OpticalChainModel.evaluate(OpticalChainModel.AssemblyInput.ideal(
                DetectorArchetype.CSI_TL, PhotodetectorType.PMT_BIALKALI));
        assertTrue(csiSipm.photoelectronsAt662KeV() > csiPmt.photoelectronsAt662KeV() * 2.5);
        assertTrue(csiSipm.fwhmPercentAt662KeV() < csiPmt.fwhmPercentAt662KeV());

        // Missing optical silicone grease causes >55% TIR photon loss & much worse FWHM
        var uncoupledNai = OpticalChainModel.evaluate(new OpticalChainModel.AssemblyInput(
                DetectorArchetype.NAI_TL, 1.0, 1.0, false, false, true, true, true,
                false, true, 0.0, true, PhotodetectorType.PMT_BIALKALI, 0.0, 0.0, 15));
        assertTrue(uncoupledNai.photonCollectionEfficiency() < goodNai.photonCollectionEfficiency() * 0.45);
        assertTrue(uncoupledNai.fwhmPercentAt662KeV() > goodNai.fwhmPercentAt662KeV() + 4.0);
        assertTrue(uncoupledNai.faults().contains(DetectorFault.MISSING_OPTICAL_COUPLING));

        // Unsealed NaI(Tl) rapidly deliquesces in rain and ruins permanently; sealed survives
        double mUnsealed = OpticalChainModel.advanceMoisture(DetectorArchetype.NAI_TL, false, 0.0, true, 20.0);
        double mSealed = OpticalChainModel.advanceMoisture(DetectorArchetype.NAI_TL, true, 0.0, true, 120.0);
        double mLyso = OpticalChainModel.advanceMoisture(DetectorArchetype.LYSO_CE, false, 0.0, true, 120.0);
        assertTrue(mUnsealed >= 0.85, "Unsealed NaI in rain should ruin quickly, moisture=" + mUnsealed);
        assertEquals(0.0, mSealed, 1e-12);
        assertEquals(0.0, mLyso, 1e-12);

        var ruinedNai = OpticalChainModel.evaluate(new OpticalChainModel.AssemblyInput(
                DetectorArchetype.NAI_TL, 1.0, 1.0, false, false, true, true, true,
                true, false, mUnsealed, true, PhotodetectorType.PMT_BIALKALI, 0.0, 0.0, 15));
        assertTrue(ruinedNai.deliquescedRuined());
        assertFalse(ruinedNai.usableForSpectroscopy());

        // Missing light-tight housing in light floods detector
        var flooded = OpticalChainModel.evaluate(new OpticalChainModel.AssemblyInput(
                DetectorArchetype.NAI_TL, 1.0, 1.0, false, false, true, true, true,
                true, true, 0.0, false, PhotodetectorType.PMT_BIALKALI, 0.0, 0.0, 12));
        assertTrue(flooded.ambientFlooded());
        assertFalse(flooded.usableForSpectroscopy());

        // PMT HV sensitivity (V^7) dwarfs SiPM bias sensitivity
        double pmtGainShift = PhotodetectorType.PMT_BIALKALI.gainForVoltageOffset(0.03) - 1.0;
        double sipmGainShift = PhotodetectorType.SIPM_ARRAY.gainForVoltageOffset(0.03) - 1.0;
        assertTrue(pmtGainShift > 0.20, "3% HV drift on 10-stage PMT shifts gain >20%: " + pmtGainShift);
        assertTrue(sipmGainShift < 0.02);
    }

    @Test
    void gammaSpectroscopyCalibrationPlasticComptonLysoSelfBgAndLscBetaWorkEndToEnd() {
        // Exact Compton edge & backscatter for Cs-137 (661.657 keV)
        assertEquals(477.3, GammaSpectrumSimulator.comptonEdgeKeV(661.657), 0.5);
        assertEquals(184.3, GammaSpectrumSimulator.backscatterKeV(661.657), 0.5);

        // High-Z photoelectric fraction ordering at 662 keV
        double pePlastic = OpticalChainModel.photoelectricFraction(DetectorArchetype.PLASTIC_SCINTILLATOR, 661.657);
        double peNai = OpticalChainModel.photoelectricFraction(DetectorArchetype.NAI_TL, 661.657);
        double peCsi = OpticalChainModel.photoelectricFraction(DetectorArchetype.CSI_TL, 661.657);
        double peLyso = OpticalChainModel.photoelectricFraction(DetectorArchetype.LYSO_CE, 661.657);
        double peBgo = OpticalChainModel.photoelectricFraction(DetectorArchetype.BGO, 661.657);
        assertTrue(peBgo > peLyso && peLyso > peCsi && peCsi > peNai && peNai > pePlastic * 50.0);

        // Plastic scintillator on Cs-137 has Compton continuum/edge but NO photopeaks
        var plastic = OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI);
        var plasticSpec = GammaSpectrumSimulator.simulate(plastic, McaCalibration.uncalibrated(), Map.of("cs137", 10000.0), true);
        assertTrue(plasticSpec.peaks().isEmpty());
        assertEquals(477.3, plasticSpec.comptonEdgeKeV(), 0.5);

        // NaI(Tl): uncalibrated cannot identify; calibrate with Cs-137 + Co-60 -> identifies unknown nuclides!
        var nai = OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI);
        var csUncal = GammaSpectrumSimulator.simulate(nai, McaCalibration.uncalibrated(), Map.of("cs137", 10000.0), true);
        var coUncal = GammaSpectrumSimulator.simulate(nai, McaCalibration.uncalibrated(), Map.of("co60", 10000.0), true);
        assertEquals("", csUncal.identifiedNuclideId(), "Uncalibrated MCA must not identify isotopes");
        assertFalse(csUncal.peaks().isEmpty());
        assertTrue(coUncal.peaks().size() >= 2, "Co-60 must show both 1173 and 1332 keV peaks");

        int csCh = csUncal.strongestPeakChannel();
        int coHighCh = coUncal.peaks().stream().mapToInt(GammaSpectrumSimulator.DetectedPeak::channel).max().orElse(-1);
        var cal = McaCalibration.calibrateTwoPoint(csCh + 0.5, coHighCh + 0.5, 1.0, csUncal.measuredFwhm662());
        assertTrue(cal.calibrated());

        assertEquals("cs137", GammaSpectrumSimulator.simulate(nai, cal, Map.of("cs137", 10000.0), true).identifiedNuclideId());
        assertEquals("co60", GammaSpectrumSimulator.simulate(nai, cal, Map.of("co60", 10000.0), true).identifiedNuclideId());
        assertEquals("k40", GammaSpectrumSimulator.simulate(nai, cal, Map.of("k40", 10000.0), true).identifiedNuclideId());
        assertEquals("na22", GammaSpectrumSimulator.simulate(nai, cal, Map.of("na22", 10000.0), true).identifiedNuclideId());
        assertEquals("i131", GammaSpectrumSimulator.simulate(nai, cal, Map.of("i131", 10000.0), true).identifiedNuclideId());
        assertEquals("u235_or_ra226", GammaSpectrumSimulator.simulate(nai, cal, Map.of("u235", 10000.0), true).identifiedNuclideId(),
                "Scintillators honestly cannot split U-235 185.7 keV vs Ra-226 186.2 keV");

        // HV drift after calibration breaks isotope ID
        var driftedNai = new OpticalChainModel.AssemblyInput(
                DetectorArchetype.NAI_TL, 1.0, 1.0, false, false, true, true, true,
                true, true, 0.0, true, PhotodetectorType.PMT_BIALKALI, 0.025, 0.0, 15);
        var driftedSpec = GammaSpectrumSimulator.simulate(driftedNai, cal, Map.of("cs137", 10000.0), true);
        assertTrue(driftedSpec.hvDrifted());
        assertEquals("", driftedSpec.identifiedNuclideId());

        // LYSO(Ce) shows authentic natural Lu-176 self-background even with empty chamber!
        var lyso = OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY);
        var lysoEmpty = GammaSpectrumSimulator.simulate(lyso, cal, Map.of(), true);
        assertTrue(lysoEmpty.hasIntrinsicLu176());
        assertTrue(lysoEmpty.peaks().size() >= 2, "LYSO empty chamber must reveal 202/307 keV Lu-176 self-background");

        // Liquid Scintillation Counting (LSC) distinguishes H-3 (18.6 keV) and C-14 (156 keV)
        var lsc = OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.LIQUID_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI);
        var h3Spec = GammaSpectrumSimulator.simulate(lsc, McaCalibration.uncalibrated(), Map.of("h3", 10000.0), true);
        var c14Spec = GammaSpectrumSimulator.simulate(lsc, McaCalibration.uncalibrated(), Map.of("c14", 10000.0), true);
        assertTrue(h3Spec.lscMode());
        assertEquals("h3", h3Spec.identifiedNuclideId());
        assertEquals("c14", c14Spec.identifiedNuclideId());
        assertTrue(c14Spec.comptonEdgeKeV() > h3Spec.comptonEdgeKeV() * 5.0);
    }
}
