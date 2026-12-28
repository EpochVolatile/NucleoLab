package com.nucleolab.physics.cosmos;

/**
 * Pure-Java Solar Core pp-Chain, CNO Catalytic Cycle & Borexino Neutrino Spectroscopy Kernel (Nature 2020):
 *  - Demonstrates Quantum Tunneling Gamow Peak (~6 keV at 15.7 MK vs ~1,000 keV classical Coulomb barrier!).
 *  - Compares temperature-scaling power laws:
 *      * pp-Chain: epsilon_pp ~ T^4  -> produces 99.1% of our Sun's power at 15.7 MK (pp, Be-7 862 keV monoenergetic, B-8 neutrinos!)
 *      * CNO Cycle: epsilon_CNO ~ T^17 -> ~0.9% in the Sun (confirmed by Borexino 2020!), dominates massive stars (>1.3 M_sun at >= 18 MK)!
 */
public final class SolarCoreFusionSimulator {
    private SolarCoreFusionSimulator() {}

    public record SolarInput(
            int coreTempMK,          // 15 MK (Our Sun: pp-dominated!) vs 24 MK (Massive O/B Star: CNO-dominated!)
            boolean ultraPureScint,  // Borexino 10^-18 g/g U/Th radiopure liquid scintillator!
            boolean carbonCatalyst,  // C-12 / N-14 / O-16 metallic catalysts enabling the CNO cycle!
            boolean monumentalOneToOne
    ) {}

    public record SolarResult(
            double ppPowerFractionPct,
            double cnoPowerFractionPct,
            double gamowPeakKeV,
            double be7NeutrinoFluxScale, // 862 keV sharp monoenergetic Be-7 electron-capture neutrino line!
            boolean ppChainVerified,
            boolean cnoCycleVerified,
            double[] gamowAndFlux24,     // Shows Gamow quantum tunneling overlap + Be-7 / CNO neutrino spectral bands!
            String statusCode
    ) {}

    public static SolarResult evaluate(SolarInput in) {
        int tMK = Math.clamp(in.coreTempMK(), 8, 35);
        double relT = tMK / 15.7;
        // Exact stellar scaling: pp ~ T^4, CNO ~ T^17; normalized so at 15.7 MK with C-12 catalyst CNO is ~0.95%!
        double ppRate = Math.pow(relT, 4.0);
        double cnoRate = in.carbonCatalyst() ? 0.0096 * Math.pow(relT, 17.0) : 0.0;
        double tot = Math.max(1e-9, ppRate + cnoRate);
        double ppPct = (ppRate / tot) * 100.0;
        double cnoPct = (cnoRate / tot) * 100.0;

        // Gamow peak energy E_G (keV) for p-p scales as T^(2/3): ~5.9 keV at 15.7 MK
        double gamowKeV = 5.9 * Math.pow(relT, 2.0 / 3.0);
        double be7Flux = in.ultraPureScint() ? 4.99 * Math.pow(relT, 10.0) : 0.0;

        boolean ppOk = in.ultraPureScint() && tMK >= 13 && ppPct >= 50.0;
        boolean cnoOk = in.ultraPureScint() && in.carbonCatalyst() && tMK >= 15;

        double[] spec = new double[24];
        for (int i = 0; i < 24; i++) {
            double x = i / 23.0;
            if (!in.ultraPureScint()) {
                spec[i] = 0.72 * Math.exp(-x * 1.4) + 0.15; // U/Th/Bi-210 radioactive background drowning solar neutrinos!
            } else {
                // pp low-energy continuum (x<0.3) + sharp Be-7 862 keV Compton edge (x~0.52) + CNO shoulder (x~0.75)!
                double ppBump = (ppPct / 100.0) * 0.90 * Math.exp(-Math.pow((x - 0.18) / 0.14, 2));
                double be7Line = 0.76 * Math.exp(-Math.pow((x - 0.52) / 0.06, 2));
                double cnoBump = Math.min(0.95, 0.35 + (cnoPct / 100.0) * 0.65)
                        * (in.carbonCatalyst() ? 1.0 : 0.0) * Math.exp(-Math.pow((x - 0.78) / 0.10, 2));
                spec[i] = Math.clamp(ppBump + be7Line + cnoBump + 0.03, 0.03, 1.0);
            }
        }

        String status;
        if (!in.ultraPureScint()) {
            status = "c18_solar_purify_scintillator_1e18_bg";
        } else if (tMK < 13) {
            status = "c18_solar_core_too_cold_raise_15mk";
        } else if (!in.carbonCatalyst()) {
            status = "c18_solar_pp_only_add_cno_catalyst";
        } else if (cnoPct > 50.0) {
            status = "c18_solar_massive_star_cno_t17_dominant";
        } else {
            status = "c18_solar_borexino_be7_and_cno_verified";
        }

        return new SolarResult(ppPct, cnoPct, gamowKeV, be7Flux, ppOk, cnoOk, spec, status);
    }
}
