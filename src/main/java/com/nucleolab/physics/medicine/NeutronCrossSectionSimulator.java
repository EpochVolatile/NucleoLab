package com.nucleolab.physics.medicine;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Neutron Cross-Section & Breit-Wigner Doppler Broadening Lab (11.0.0, WP-86):
 * Computes authentic energy-dependent microscopic cross-sections σ(E) across 10 decades (10^-3 eV -> 14.1 MeV),
 * demonstrating 1/v absorption, the sharp U-238 6.67 eV radiative capture resonance, Doppler thermal broadening
 * (300 K -> 1200 K) that gives commercial reactors instant negative temperature feedback (α_D < 0),
 * and the giant Xe-135 (2.65e6 b) & Gd-157 (254,000 b) thermal cross-sections!
 */
public final class NeutronCrossSectionSimulator {
    private NeutronCrossSectionSimulator() {}

    public enum TargetIsotope {
        U235_FISSION("u235", 585.0, 1.25, 8.77, 0.08, 1200.0, false),
        U238_CAPTURE("u238", 2.68, 0.048, 6.674, 0.025, 22500.0, true),
        XE135_POISON("xe135", 2_650_000.0, 0.015, 0.084, 0.115, 3_100_000.0, false),
        GD157_POISON("gd157", 254_000.0, 0.020, 0.0314, 0.106, 270_000.0, false),
        B10_ABSORBER("b10", 3840.0, 0.35, -1.0, 0.0, 0.0, false),
        C12_MODERATOR("c12", 0.0035, 0.0001, -1.0, 0.0, 0.0, false);

        public final String id;
        public final double thermalBarns;
        public final double fast2MeVBarns;
        public final double mainResonanceEv;
        public final double naturalWidthEv;
        public final double peakColdBarns;
        public final boolean dopplerHero;

        TargetIsotope(String id, double thermalBarns, double fast2MeVBarns, double mainResonanceEv,
                      double naturalWidthEv, double peakColdBarns, boolean dopplerHero) {
            this.id = id;
            this.thermalBarns = thermalBarns;
            this.fast2MeVBarns = fast2MeVBarns;
            this.mainResonanceEv = mainResonanceEv;
            this.naturalWidthEv = naturalWidthEv;
            this.peakColdBarns = peakColdBarns;
            this.dopplerHero = dopplerHero;
        }
    }

    public record CrossSectionInput(
            TargetIsotope isotope,
            double fuelTempK,      // 300 K (cold) vs 1200 K (hot reactor fuel)
            double probeEnergyEv   // Selected neutron probe energy (0.0253 eV, 6.67 eV, 2e6 eV, 1.41e7 eV)
    ) {}

    public record CrossSectionResult(
            double sigmaAtProbeBarns,
            double coldPeakBarns,
            double broadenedPeakBarns,
            double effectiveResonanceIntegralBarns,
            double dopplerReactivityPcm, // Negative feedback Δρ_D (pcm) when heating 300 K -> fuelTempK
            double[] log10Curve32,       // 32 bins from 10^-3 eV to 10^7 eV at fuelTempK
            double[] log10ColdCurve32,   // 32 bins at 300 K for direct visual Doppler overlay!
            boolean dopplerFeedbackProven,
            String statusKey
    ) {}

    public static CrossSectionResult evaluate(CrossSectionInput in) {
        requireFinite(in.fuelTempK(), in.probeEnergyEv());
        double tempK = Math.clamp(in.fuelTempK(), 293.0, 2200.0);
        double probeE = Math.clamp(in.probeEnergyEv(), 1e-3, 1.5e7);
        var iso = in.isotope();
        double[] hotCurve = new double[32];
        double[] coldCurve = new double[32];
        for (int i = 0; i < 32; i++) {
            double logE = -3.0 + i * (10.0 / 31.0); // 10^-3 eV .. 10^7 eV
            double e = Math.pow(10.0, logE);
            hotCurve[i] = Math.log10(Math.max(1e-4, sigmaBarns(iso, e, tempK)));
            coldCurve[i] = Math.log10(Math.max(1e-4, sigmaBarns(iso, e, 300.0)));
        }
        double sigProbe = sigmaBarns(iso, probeE, tempK);
        double coldPeak = iso.mainResonanceEv > 0 ? sigmaBarns(iso, iso.mainResonanceEv, 300.0) : iso.thermalBarns;
        double hotPeak = iso.mainResonanceEv > 0 ? sigmaBarns(iso, iso.mainResonanceEv, tempK) : iso.thermalBarns;
        // Effective resonance integral increases with sqrt(T): I_eff(T) = I_0 * (1 + β*(sqrt(T) - sqrt(300)))
        double i0 = iso == TargetIsotope.U238_CAPTURE ? 275.0 : iso == TargetIsotope.U235_FISSION ? 275.0 : 40.0;
        double beta = iso == TargetIsotope.U238_CAPTURE ? 0.0085 : 0.0020;
        double iEff = i0 * (1.0 + beta * (Math.sqrt(tempK) - Math.sqrt(300.0)));
        // Negative Doppler reactivity feedback Δρ_D (pcm) for U-238 fuel heating (~ -2.5 pcm/K -> ~ -2250 pcm at 1200 K)
        double dopplerPcm = iso == TargetIsotope.U238_CAPTURE
                ? -2.5 * (tempK - 300.0)
                : (iso == TargetIsotope.U235_FISSION ? -0.35 * (tempK - 300.0) : 0.0);

        boolean proven = iso == TargetIsotope.U238_CAPTURE && tempK >= 1000.0 && dopplerPcm <= -1500.0;
        String status;
        if (iso == TargetIsotope.U238_CAPTURE) {
            status = proven ? "med11_u238_doppler_negative_feedback_proven"
                    : "med11_heat_u238_to_1200k_for_doppler_broadening";
        } else if (iso == TargetIsotope.XE135_POISON || iso == TargetIsotope.GD157_POISON) {
            status = "med11_giant_thermal_poison_resonance_observed";
        } else if (iso == TargetIsotope.C12_MODERATOR) {
            status = "med11_c12_ultra_low_capture_ideal_moderator";
        } else {
            status = "med11_cross_section_curve_measured";
        }
        return new CrossSectionResult(sigProbe, coldPeak, hotPeak, iEff, dopplerPcm, hotCurve, coldCurve, proven, status);
    }

    /** Authentic 1/v low-energy law + Voigt-approximated thermally Doppler-broadened Breit-Wigner resonance + fast plateau. */
    public static double sigmaBarns(TargetIsotope iso, double energyEv, double tempK) {
        requireFinite(energyEv, tempK);
        double e = Math.max(1e-5, energyEv);
        double t = Math.max(1.0, tempK);
        double oneOverV = iso.thermalBarns * Math.sqrt(0.0253 / e);
        // Transition smoothly toward fast cross-section above 10 keV
        double fastWeight = e / (e + 5_000.0);
        double base = (1.0 - fastWeight) * Math.min(oneOverV, iso.thermalBarns * 8.0) + fastWeight * iso.fast2MeVBarns;
        if (iso == TargetIsotope.C12_MODERATOR) {
            return Math.max(0.0001, base);
        }
        if (iso.mainResonanceEv > 0) {
            // Doppler width Δ = sqrt(4 * E0 * kB * T / A), kB = 8.617333e-5 eV/K
            double massA = iso == TargetIsotope.U238_CAPTURE ? 238.0
                    : iso == TargetIsotope.U235_FISSION ? 235.0
                    : iso == TargetIsotope.XE135_POISON ? 135.0 : 157.0;
            double dopplerWidth = Math.sqrt(4.0 * iso.mainResonanceEv * 8.617333e-5 * t / massA);
            double effGamma = Math.hypot(iso.naturalWidthEv, dopplerWidth);
            double coldGamma = Math.hypot(iso.naturalWidthEv,
                    Math.sqrt(4.0 * iso.mainResonanceEv * 8.617333e-5 * 300.0 / massA));
            // Area under resonance stays approximately conserved while peak lowers by coldGamma / effGamma!
            double peak = iso.peakColdBarns * (coldGamma / Math.max(1e-6, effGamma));
            double dE = e - iso.mainResonanceEv;
            double bw = peak / (1.0 + Math.pow(2.0 * dE / Math.max(1e-5, effGamma), 2.0));
            return Math.max(iso.fast2MeVBarns, base + bw);
        }
        return Math.max(iso.fast2MeVBarns, base);
    }
}
