package com.nucleolab.physics.medicine;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Clinical PET/CT & SPECT Nuclear Medicine Tomograph Physics Kernel (11.0.0, WP-86):
 *  - Mode 0 (TOF PET/CT): 511 keV back-to-back positron annihilation electronic coincidence Lines-of-Response (LOR),
 *    LYSO(Ce) 220 ps Time-of-Flight spatial localization (Δx = c·Δt/2 = 3.3 cm) vs slow BGO (300 ns, no TOF),
 *    CT Hounsfield μ-map attenuation correction, and real 8×8 reconstructed axial tumor slice heatmap!
 *  - Mode 1 (SPECT): 140.5 keV Tc-99m single-photon gamma camera with mechanical lead parallel-hole collimator
 *    demonstrating >150× sensitivity penalty (~0.015% vs PET ~3.2%) and collimator-off image washout!
 */
public final class PetSpectTomographSimulator {
    private PetSpectTomographSimulator() {}

    public enum ImagingModality {
        TOF_PET_CT("tof_pet_ct"),
        SPECT_GAMMA_CAMERA("spect_gamma_camera");

        public final String id;
        ImagingModality(String id) { this.id = id; }
    }

    public enum PetCrystal {
        LYSO_CE_TOF("lyso_tof", 220.0, 4.5),     // 220 ps CTR -> 3.3 cm TOF localization, 4.5 ns narrow window
        BGO_NON_TOF("bgo_non_tof", 2500.0, 12.0); // Slow 300 ns decay -> no TOF gain, wider random window

        public final String id;
        public final double ctrPs;
        public final double defaultWindowNs;
        PetCrystal(String id, double ctrPs, double defaultWindowNs) {
            this.id = id;
            this.ctrPs = ctrPs;
            this.defaultWindowNs = defaultWindowNs;
        }
    }

    public record ScanInput(
            ImagingModality modality,
            PetCrystal petCrystal,
            boolean hasPositronTracer,   // F-18 FDG / Ga-68 / C-11 (511 keV annihilation pairs)
            boolean hasSinglePhotonTracer, // Tc-99m / Lu-177 (140.5 / 208 keV single gamma)
            boolean ctAttenuationMapOn,  // CT Hounsfield μ-map corrects deep-tissue attenuation
            boolean collimatorOrCoincidenceOn, // PET electronic coincidence window OR SPECT lead collimator
            double coincidenceWindowNs,  // 4.5 ns optimal vs >20 ns random-flooded
            boolean monumental1to1Ring
    ) {}

    public record ScanResult(
            double sensitivityPct,
            double spatialResolutionMm,
            double tofLocalizationCm,
            double tofSnrGain,
            double randomFractionPct,
            double tumorContrastRatio,
            double[] slice8x8, // 64 normalized pixels [0..1] for live GUI 2D axial tomograph reconstruction
            boolean diagnosticQualified,
            String statusKey
    ) {}

    public static ScanResult evaluate(ScanInput in) {
        requireFinite(in.coincidenceWindowNs());
        double[] slice = new double[64];
        if (in.modality() == ImagingModality.TOF_PET_CT) {
            if (!in.hasPositronTracer()) {
                fillNoise(slice, 0.08);
                return new ScanResult(0.0, 0.0, 0.0, 1.0, 0.0, 1.0, slice, false,
                        in.hasSinglePhotonTracer() ? "med11_pet_needs_511kev_positron_not_tc99m" : "med11_load_fdg_f18_positron_vial");
            }
            if (!in.collimatorOrCoincidenceOn()) {
                fillNoise(slice, 0.42);
                return new ScanResult(0.15, 45.0, 40.0, 1.0, 92.0, 1.05, slice, false, "med11_pet_coincidence_window_off_blurred");
            }
            double sens = (in.petCrystal() == PetCrystal.LYSO_CE_TOF ? 3.2 : 2.6) * (in.monumental1to1Ring() ? 1.45 : 1.0);
            double win = Math.clamp(in.coincidenceWindowNs(), 1.0, 60.0);
            double randFrac = Math.min(85.0, 3.5 * (win / 4.5));
            // Δx = c * Δt / 2  (c = 0.02998 cm/ps)
            double dxCm = 0.5 * 0.0299792458 * in.petCrystal().ctrPs;
            double bodyDiameterCm = 35.0;
            double tofGain = in.petCrystal() == PetCrystal.LYSO_CE_TOF
                    ? Math.sqrt(bodyDiameterCm / Math.max(2.0, dxCm))
                    : 1.0;
            double fwhmMm = (in.petCrystal() == PetCrystal.LYSO_CE_TOF ? 3.8 : 5.4) / (in.monumental1to1Ring() ? 1.15 : 1.0);
            double ctPenalty = in.ctAttenuationMapOn() ? 1.0 : 0.42;
            double randPenalty = Math.max(0.2, 1.0 - randFrac / 100.0);
            double contrast = 1.0 + 9.5 * tofGain * ctPenalty * randPenalty * (in.monumental1to1Ring() ? 1.2 : 1.0);

            reconstructSlice(slice, true, in.ctAttenuationMapOn(), fwhmMm, randFrac / 100.0, contrast);
            if (!in.ctAttenuationMapOn()) {
                return new ScanResult(sens, fwhmMm, dxCm, tofGain, randFrac, contrast, slice, false, "med11_enable_ct_attenuation_mu_map");
            }
            if (win > 18.0) {
                return new ScanResult(sens, fwhmMm, dxCm, tofGain, randFrac, contrast, slice, false, "med11_coincidence_window_too_wide_randoms");
            }
            boolean lysoTof = in.petCrystal() == PetCrystal.LYSO_CE_TOF;
            return new ScanResult(sens, fwhmMm, dxCm, tofGain, randFrac, contrast, slice, true,
                    lysoTof ? "med11_tof_pet_ct_lyso_diagnostic_locked" : "med11_bgo_pet_ct_no_tof_qualified");
        } else {
            // SPECT Gamma Camera (140.5 keV Tc-99m single photon + lead parallel-hole collimator)
            if (!in.hasSinglePhotonTracer()) {
                fillNoise(slice, 0.07);
                return new ScanResult(0.0, 0.0, 0.0, 1.0, 0.0, 1.0, slice, false, "med11_load_tc99m_single_photon_vial");
            }
            if (!in.collimatorOrCoincidenceOn()) {
                fillNoise(slice, 0.55);
                return new ScanResult(0.95, 80.0, 0.0, 1.0, 0.0, 1.02, slice, false, "med11_spect_missing_lead_collimator_washout");
            }
            // Mechanical lead septa discard >99.98% of emitted gamma photons -> ~0.015% sensitivity!
            double sens = 0.015 * (in.monumental1to1Ring() ? 1.25 : 1.0);
            double fwhmMm = 9.2;
            double contrast = 4.6 * (in.ctAttenuationMapOn() ? 1.25 : 0.85);
            reconstructSlice(slice, false, in.ctAttenuationMapOn(), fwhmMm, 0.14, contrast);
            return new ScanResult(sens, fwhmMm, 0.0, 1.0, 0.0, contrast, slice, true, "med11_spect_collimated_diagnostic_ok");
        }
    }

    private static void fillNoise(double[] slice, double level) {
        for (int i = 0; i < 64; i++) {
            slice[i] = Math.clamp(level + 0.05 * Math.sin(i * 1.7), 0.0, 1.0);
        }
    }

    private static void reconstructSlice(double[] slice, boolean pet, boolean ctCorr,
                                         double fwhmMm, double noise, double contrast) {
        // Two hot foci: deep liver/lung lesion at (2.5, 3.0) + brain/heart SUV uptake at (5.2, 4.5)
        double sigma = Math.max(0.65, fwhmMm / 4.2);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                double dxBody = (x - 3.5) / 3.4;
                double dyBody = (y - 3.5) / 2.9;
                double bodyR2 = dxBody * dxBody + dyBody * dyBody;
                double base = bodyR2 <= 1.0 ? (ctCorr ? 0.22 : (0.12 + 0.18 * bodyR2)) : 0.02;
                double d1 = (x - 2.4) * (x - 2.4) + (y - 2.8) * (y - 2.8);
                double d2 = (x - 5.2) * (x - 5.2) + (y - 4.7) * (y - 4.7);
                double hot1 = Math.exp(-d1 / (2.0 * sigma * sigma));
                double hot2 = 0.72 * Math.exp(-d2 / (2.0 * sigma * sigma));
                double scale = Math.min(1.0, contrast / (pet ? 12.0 : 8.0));
                double v = base + scale * (hot1 + hot2) + noise * (0.25 + 0.15 * Math.sin(x * 3.1 + y * 5.7));
                slice[y * 8 + x] = Math.clamp(v, 0.0, 1.0);
            }
        }
    }
}
