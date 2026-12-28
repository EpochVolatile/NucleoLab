package com.nucleolab.physics.ic;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.detector.DetectorArchetype;

/**
 * Pure-Java physics kernel for the four Neutron Detection Technologies:
 *  1. He-3 / BF3 Thermal Neutron Proportional Tubes + Bonner Polyethylene Moderator Spheres (0" / 2" / 5" / 10" / 12"):
 *     - Neutrons carry zero charge and must convert via He-3(n,p)H-3 (sigma_th = 5330 b, Q = 0.764 MeV)
 *       or B-10(n,alpha)Li-7 (sigma_th = 3840 b).
 *     - Bare tube responds strictly to thermal neutrons (0.025 eV); 5" PE peaks for ~2 MeV fission neutrons;
 *       10-12" PE peaks for 14.1 MeV D-T fusion neutrons!
 *  2. U-235 Lined Fission Ionization Chamber:
 *     - ~165 MeV fission fragments produce pulses >100x larger than gamma pile-up, achieving >10^6:1 gamma rejection
 *       inside intense fission reactor cores (Ex-Core Intermediate/Power Range NIS).
 *  3. CLYC (Cs2LiYCl6:Ce) Dual-Mode Neutron/Gamma Scintillator with Pulse Shape Discrimination (PSD):
 *     - Fast core-valence luminescence (~50 ns, PSD ratio ~0.18) for gamma vs slow Li-6(n,alpha)H-3 self-trapped
 *       exciton tail (~1000 ns, PSD ratio ~0.64) for neutrons -> Figure of Merit FOM > 2.5 cleanly splits both!
 *  4. Au-197 Gold Activation Foil (Au-197(n,gamma)Au-198, sigma_th = 98.65 b, T_1/2 = 2.694 d, 411.8 keV gamma):
 *     - Passive fluence integrator producing real Au-198 activity A = N * sigma * Phi * (1 - exp(-lambda * t))
 *       counted in a 77 K HPGe spectrometer to reconstruct true absolute neutron flux Phi.
 */
public final class NeutronDetectorSimulator {
    public static final int PSD_BINS = 32;
    public static final double AU197_SIGMA_BARNS = 98.65;
    public static final double AU198_GAMMA_KEV = 411.802;

    private NeutronDetectorSimulator() {}

    public enum NeutronSpectrumType {
        THERMAL_0025EV("thermal", 0.025e-6),
        FISSION_2MEV("fission_2mev", 2.0),
        FUSION_DT_14MEV("fusion_14mev", 14.1);

        public final String id;
        public final double meanEnergyMeV;

        NeutronSpectrumType(String id, double meanEnergyMeV) {
            this.id = id;
            this.meanEnergyMeV = meanEnergyMeV;
        }

        public static NeutronSpectrumType byId(String id) {
            for (var s : values()) if (s.id.equals(id)) return s;
            return FISSION_2MEV;
        }
    }

    public enum BonnerSphereSize {
        BARE_0IN("bare_0in", 0),
        PE_2IN("pe_2in", 2),
        PE_5IN("pe_5in", 5),
        PE_10IN("pe_10in", 10),
        PE_12IN("pe_12in", 12);

        public final String id;
        public final int inches;

        BonnerSphereSize(String id, int inches) {
            this.id = id;
            this.inches = inches;
        }
    }

    public record NeutronInput(
            DetectorArchetype detector,
            boolean bf3InsteadOfHe3,
            double fillPressureAtm,          // 1..10 atm (higher He-3 pressure boosts efficiency)
            BonnerSphereSize bonnerSphere,
            NeutronSpectrumType spectrum,
            double neutronFluxNcm2s,         // Incident neutron flux (n / cm^2 / s)
            double backgroundGammaMicroSvH,  // Coincident gamma background field (uSv/h)
            double irradiationSeconds        // For Gold-197 activation foil integration
    ) {}

    public record NeutronMeasurement(
            DetectorArchetype detector,
            double thermalModerationEfficiency,
            double trueNeutronCps,
            double gammaFalseCps,
            double gammaRejectionRatio,
            double psdFigureOfMerit,         // >1.5 cleanly separates neutrons from gammas in CLYC
            double[] psdHistogram32,         // 0..1 tail-to-total charge ratio distribution (gamma peak ~0.18, n peak ~0.64)
            double inducedAu198Bq,           // Gold-198 induced activity for HPGe 411.8 keV readout
            double reconstructedFluxNcm2s,
            boolean gammaSaturated,
            boolean measurementValid,
            String statusCode
    ) {}

    /** Bonner Sphere response matrix: relative detection efficiency R(sphere, neutron energy). */
    public static double bonnerResponse(BonnerSphereSize sphere, NeutronSpectrumType spectrum) {
        return switch (spectrum) {
            case THERMAL_0025EV -> switch (sphere) {
                case BARE_0IN -> 0.92;
                case PE_2IN -> 0.45;
                case PE_5IN -> 0.14;
                case PE_10IN -> 0.03;
                case PE_12IN -> 0.015;
            };
            case FISSION_2MEV -> switch (sphere) {
                case BARE_0IN -> 0.015;
                case PE_2IN -> 0.24;
                case PE_5IN -> 0.86;   // Classic 5-inch Bonner peak for ~2 MeV fission neutrons!
                case PE_10IN -> 0.44;
                case PE_12IN -> 0.26;
            };
            case FUSION_DT_14MEV -> switch (sphere) {
                case BARE_0IN -> 0.004;
                case PE_2IN -> 0.06;
                case PE_5IN -> 0.34;
                case PE_10IN -> 0.78;
                case PE_12IN -> 0.88;  // Thick 10-12 inch polyethylene required to slow 14.1 MeV D-T neutrons!
            };
        };
    }

    public static NeutronMeasurement evaluate(NeutronInput in) {
        requireFinite(in.fillPressureAtm(), in.neutronFluxNcm2s(), in.backgroundGammaMicroSvH(),
                in.irradiationSeconds());
        var det = in.detector();
        double flux = Math.max(0.0, in.neutronFluxNcm2s());
        double gamma = Math.max(0.0, in.backgroundGammaMicroSvH());
        double[] psdHist = new double[PSD_BINS];

        if (det == DetectorArchetype.HE3_PROPORTIONAL) {
            double resp = bonnerResponse(in.bonnerSphere(), in.spectrum());
            double pFactor = Math.min(1.0, Math.max(0.15, in.fillPressureAtm() / 6.0));
            double gasScale = in.bf3InsteadOfHe3() ? 0.52 : 1.0; // He-3 has ~1.4x cross-section & higher safe pressure than BF3
            double nCps = flux * resp * pFactor * gasScale * 0.42;
            // He-3/BF3 withstand moderate gamma (<5,000 uSv/h) via pulse-height discrimination, but saturate in extreme reactor core gamma!
            boolean gSat = gamma > 8_000.0;
            double gFalse = gSat ? gamma * 1.4 : gamma * 0.0012;
            double rej = gFalse > 0 ? Math.max(1.0, (gamma * 25.0) / gFalse) : 1.0e5;
            boolean ok = flux > 0.1 && resp >= 0.20 && !gSat;
            String code = gSat ? "gamma_pileup_use_fission_chamber"
                    : resp < 0.20 ? "needs_bonner_moderator"
                    : flux <= 0.1 ? "no_neutron_field" : "ready";
            return new NeutronMeasurement(det, resp, nCps, gFalse, rej, 0.0, psdHist, 0.0,
                    resp > 0.01 ? nCps / (resp * pFactor * gasScale * 0.42) : 0.0, gSat, ok, code);
        }

        if (det == DetectorArchetype.FISSION_CHAMBER) {
            // U-235 coated fission chamber: lower sensitivity than He-3, but >10^6:1 gamma rejection even at 100,000 uSv/h!
            double resp = in.spectrum() == NeutronSpectrumType.THERMAL_0025EV ? 0.85
                    : Math.max(0.18, bonnerResponse(in.bonnerSphere(), in.spectrum()) * 0.80);
            double nCps = flux * resp * 0.065;
            double gFalse = gamma * 1.0e-5; // 165 MeV fission fragments tower far above MeV gamma pile-up!
            double rej = 1.5e6;
            boolean ok = flux > 0.5;
            return new NeutronMeasurement(det, resp, nCps, gFalse, rej, 0.0, psdHist, 0.0,
                    resp > 0 ? nCps / (resp * 0.065) : 0.0, false, ok, ok ? "ready" : "no_neutron_field");
        }

        if (det == DetectorArchetype.CLYC_PSD) {
            // Dual-mode neutron + gamma scintillator using Pulse Shape Discrimination (Q_tail / Q_total)
            double resp = in.spectrum() == NeutronSpectrumType.THERMAL_0025EV ? 0.78
                    : Math.max(0.28, bonnerResponse(in.bonnerSphere(), in.spectrum()) * 0.72);
            double nCps = flux * resp * 0.25;
            double gCps = gamma * 1.8;
            // FOM drops gently at extreme gamma pile-up, stays >2.4 in normal fields
            double fom = Math.max(0.8, 2.85 - Math.min(1.6, gamma / 15_000.0));
            double sigmaG = 0.045;
            double sigmaN = 0.055 * (2.85 / fom);
            for (int i = 0; i < PSD_BINS; i++) {
                double ratio = (i + 0.5) / PSD_BINS;
                double zg = (ratio - 0.18) / sigmaG;
                double zn = (ratio - 0.64) / sigmaN;
                psdHist[i] = Math.min(100.0, Math.sqrt(gCps + 1.0) * 6.0 * Math.exp(-0.5 * zg * zg)
                        + Math.sqrt(nCps + 1.0) * 8.0 * Math.exp(-0.5 * zn * zn));
            }
            boolean gSat = fom < 1.3;
            boolean ok = flux > 0.1 && !gSat;
            return new NeutronMeasurement(det, resp, nCps, gCps, fom * 1200.0, fom, psdHist, 0.0,
                    resp > 0 ? nCps / (resp * 0.25) : 0.0, gSat, ok,
                    gSat ? "psd_gamma_overlap" : ok ? "ready" : "no_neutron_field");
        }

        // Gold-197 Activation Foil: A(t) = N * sigma * Phi_eff * (1 - exp(-lambda * t_irr))
        double resp = in.spectrum() == NeutronSpectrumType.THERMAL_0025EV ? 1.0
                : Math.max(0.15, bonnerResponse(in.bonnerSphere(), in.spectrum()));
        double effFlux = flux * resp;
        double tIrr = Math.max(0.0, in.irradiationSeconds());
        // Game-scaled Au-198 decay constant (T_1/2 = 70 s in NuclideRegistry)
        double lambda = Math.log(2.0) / 70.0;
        double satFactor = 1.0 - Math.exp(-lambda * tIrr);
        double inducedBq = effFlux * (AU197_SIGMA_BARNS / 100.0) * 0.85 * satFactor;
        double reconFlux = (satFactor > 1e-4 && resp > 0) ? inducedBq / ((AU197_SIGMA_BARNS / 100.0) * 0.85 * satFactor * resp) : 0.0;
        boolean ok = inducedBq >= 1.0;
        // A passive foil has no prompt rejection channel. Zero denotes no electronic readout.
        return new NeutronMeasurement(DetectorArchetype.ACTIVATION_FOIL, resp, 0.0, 0.0, 0.0,
                0.0, psdHist, inducedBq, reconFlux, false, ok,
                ok ? "activated_count_in_hpge" : "irradiate_in_neutron_field");
    }
}
