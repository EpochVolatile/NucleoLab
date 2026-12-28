package com.nucleolab.physics.ic;

import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.HpgeDetectorSimulator;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.BonnerSphereSize;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronInput;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronSpectrumType;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimInput;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure-Java verification of Neutron Detection (Bonner Spheres, Fission Chamber gamma rejection,
 * CLYC PSD, Gold-197 Activation -> HPGe Au-198 411.8 keV) and NIM Modular Nuclear Electronics.
 */
class NeutronAndNimPhysicsTest {

    @Test
    void bonnerSpheresFissionChamberClycPsdAndGoldFoilActivationWorkPhysically() {
        // 1. Bonner Sphere moderation: bare He-3 peaks on thermal, 5" PE peaks on 2 MeV fission, 12" PE peaks on 14.1 MeV D-T!
        double bareFission = NeutronDetectorSimulator.bonnerResponse(BonnerSphereSize.BARE_0IN, NeutronSpectrumType.FISSION_2MEV);
        double pe5Fission = NeutronDetectorSimulator.bonnerResponse(BonnerSphereSize.PE_5IN, NeutronSpectrumType.FISSION_2MEV);
        double pe5Fusion = NeutronDetectorSimulator.bonnerResponse(BonnerSphereSize.PE_5IN, NeutronSpectrumType.FUSION_DT_14MEV);
        double pe12Fusion = NeutronDetectorSimulator.bonnerResponse(BonnerSphereSize.PE_12IN, NeutronSpectrumType.FUSION_DT_14MEV);
        assertTrue(pe5Fission > bareFission * 30.0, "5\" PE Bonner must boost 2 MeV fission response >30x over bare He-3");
        assertTrue(pe12Fusion > pe5Fusion * 2.0, "12\" PE Bonner must outperform 5\" PE on 14.1 MeV D-T fusion neutrons");

        // 2. Extreme reactor-core gamma saturates He-3, while U-235 Fission Chamber maintains >10^6:1 gamma rejection!
        var he3Saturated = NeutronDetectorSimulator.evaluate(new NeutronInput(
                DetectorArchetype.HE3_PROPORTIONAL, false, 6.0, BonnerSphereSize.PE_5IN,
                NeutronSpectrumType.FISSION_2MEV, 5000.0, 25_000.0, 0));
        var fissionOk = NeutronDetectorSimulator.evaluate(new NeutronInput(
                DetectorArchetype.FISSION_CHAMBER, false, 1.0, BonnerSphereSize.PE_5IN,
                NeutronSpectrumType.FISSION_2MEV, 5000.0, 25_000.0, 0));
        assertTrue(he3Saturated.gammaSaturated() && !he3Saturated.measurementValid());
        assertFalse(fissionOk.gammaSaturated());
        assertTrue(fissionOk.measurementValid() && fissionOk.gammaRejectionRatio() >= 1.0e6);

        // 3. CLYC dual-mode PSD cleanly separates neutron (0.64) and gamma (0.18) peaks with FOM > 2.2
        var clyc = NeutronDetectorSimulator.evaluate(new NeutronInput(
                DetectorArchetype.CLYC_PSD, false, 1.0, BonnerSphereSize.PE_5IN,
                NeutronSpectrumType.FISSION_2MEV, 1200.0, 150.0, 0));
        assertTrue(clyc.measurementValid() && clyc.psdFigureOfMerit() > 2.2);
        assertTrue(clyc.psdHistogram32()[5] > 5.0 && clyc.psdHistogram32()[20] > 5.0,
                "CLYC PSD histogram must show distinct gamma (~bin 5) and neutron (~bin 20) peaks");

        // 4. Gold-197 foil activation reconstructs incident flux & HPGe resolves Au-198 411.8 keV line!
        var foil = NeutronDetectorSimulator.evaluate(new NeutronInput(
                DetectorArchetype.ACTIVATION_FOIL, false, 1.0, BonnerSphereSize.BARE_0IN,
                NeutronSpectrumType.THERMAL_0025EV, 2000.0, 50_000.0, 70.0));
        assertTrue(foil.measurementValid() && foil.inducedAu198Bq() > 500.0);
        assertEquals(2000.0, foil.reconstructedFluxNcm2s(), 1.0);
        var hpgeAu = HpgeDetectorSimulator.simulate(77.4, true, true, Map.of("au198", 10000.0));
        assertEquals("au198", hpgeAu.identifiedNuclideId(), "77 K HPGe must identify activated Au-198 (411.8 keV)");
    }

    @Test
    void nimShapingTimeNoiseVsPileupPetCoincidenceAndCosmicVetoWorkPhysically() {
        // 1. Shaping amplifier noise minimum near ~2.5-3.0 us; pile-up climbs steeply with tau at high count rate
        double noiseShort = NimElectronicsSimulator.electronicNoiseKeV(0.5);
        double noiseOpt = NimElectronicsSimulator.electronicNoiseKeV(3.0);
        double noiseLong = NimElectronicsSimulator.electronicNoiseKeV(12.0);
        assertTrue(noiseOpt < noiseShort && noiseOpt < noiseLong, "Noise curve must exhibit optimal corner tau");

        double pileFast = NimElectronicsSimulator.pileupLossPercent(40_000.0, 1.0);
        double pileSlow = NimElectronicsSimulator.pileupLossPercent(40_000.0, 10.0);
        assertTrue(pileSlow > pileFast * 3.0, "Long shaping time at 40k cps must suffer severe pile-up");

        // 2. HV overcurrent trip protects detector when setpoint exceeds breakdown
        var tripped = NimElectronicsSimulator.evaluate(new NimInput(
                NimMode.SHAPING_SINGLE, true, true, false, 1600.0, 1200.0, 2.5, 6.0, 5000.0,
                DetectorArchetype.NAI_TL, null, false));
        assertTrue(tripped.hvTripActive() && !tripped.optimalSetup());

        // 3. PET 511 keV Back-to-Back Coincidence: fast 40 ns LYSO(Ce) vastly beats slow 1000 ns CsI(Tl) in True/Random ratio!
        var petLyso = NimElectronicsSimulator.evaluate(new NimInput(
                NimMode.PET_COINCIDENCE, true, true, true, 900.0, 1400.0, 2.0, 4.0, 45_000.0,
                DetectorArchetype.LYSO_CE, DetectorArchetype.LYSO_CE, true));
        var petCsi = NimElectronicsSimulator.evaluate(new NimInput(
                NimMode.PET_COINCIDENCE, true, true, true, 900.0, 1400.0, 2.0, 4.0, 45_000.0,
                DetectorArchetype.CSI_TL, DetectorArchetype.CSI_TL, true));
        assertTrue(petLyso.optimalSetup() && petLyso.petSignalToRandomRatio() > petCsi.petSignalToRandomRatio() * 20.0,
                "Fast LYSO PET True/Random (" + petLyso.petSignalToRandomRatio() + ") must dwarf slow CsI (" + petCsi.petSignalToRandomRatio() + ")");

        // 4. Cosmic-Ray Muon Anti-Coincidence Veto: Plastic paddle atop HPGe suppresses >85% cosmic background!
        var veto = NimElectronicsSimulator.evaluate(new NimInput(
                NimMode.COSMIC_VETO, true, true, true, 900.0, 1400.0, 3.0, 20.0, 1500.0,
                DetectorArchetype.HPGE_SEMICONDUCTOR, DetectorArchetype.PLASTIC_SCINTILLATOR, false));
        assertTrue(veto.optimalSetup() && veto.cosmicBackgroundSuppressionPercent() >= 85.0);
    }
}
