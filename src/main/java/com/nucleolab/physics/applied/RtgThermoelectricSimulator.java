package com.nucleolab.physics.applied;

/**
 * Pure-Java Interplanetary MMRTG & Deep-Ocean Stirling Thermal-Vacuum Test Bay Kernel (14.0.0, WP-107):
 * Contrasts real radioisotope power fuels (Pu-238 Voyager/Perseverance, Am-241 ESA, Sr-90 lighthouse, Po-210 Lunokhod)
 * and Thermoelectric Seebeck (6.3%) vs Free-Piston Stirling (26%) power conversion over 0..50 mission years!
 */
public final class RtgThermoelectricSimulator {
    private RtgThermoelectricSimulator() {}

    public enum RtgIsotope {
        PU238_SPACE("pu238", 87.7, 2000.0, false),    // Voyager / Curiosity / Perseverance GPHS-MMRTG (pure alpha!)
        AM241_ESA("am241", 432.2, 850.0, false),      // ESA multi-century deep-space option
        SR90_LIGHTHOUSE("sr90", 28.91, 1400.0, true), // Heavy β- bremsstrahlung shielding -> terrestrial only!
        PO210_SHORT("po210", 0.379, 2600.0, false);   // 138.4 d ultra-high power density -> short lunar mission!

        public final String id;
        public final double halfLifeYears;
        public final double initialThermalWatts;
        public final boolean heavyBremsstrahlung;

        RtgIsotope(String id, double halfLifeYears, double initialThermalWatts, boolean heavyBremsstrahlung) {
            this.id = id;
            this.halfLifeYears = halfLifeYears;
            this.initialThermalWatts = initialThermalWatts;
            this.heavyBremsstrahlung = heavyBremsstrahlung;
        }
    }

    public enum ConverterType {
        THERMOELECTRIC_SEEBECK("thermoelectric", 0.063), // Zero moving parts -> 47+ yr Voyager reliability!
        FREE_PISTON_STIRLING("stirling", 0.260);         // 4x less Pu-238 needed (ASRG / KRUSTY!)

        public final String id;
        public final double efficiency;

        ConverterType(String id, double efficiency) {
            this.id = id;
            this.efficiency = efficiency;
        }
    }

    public record RtgBayInput(
            RtgIsotope isotope,
            ConverterType converter,
            boolean thermalVac77KOn, // 10^-6 mbar vacuum & 77 K deep-space cold shroud
            int missionYear,         // 0 .. 50 years
            boolean hasFuelLoaded,
            boolean monumental1to1
    ) {}

    public record RtgBayResult(
            double thermalWattsAtYear,
            double electricWattsAtYear,
            double specificShieldPenaltyKg,
            double[] powerCurve25,   // 25 points spanning 0..48 years (2 yr/bin)
            boolean deepSpaceQualified,
            String statusKey
    ) {}

    public static RtgBayResult evaluate(RtgBayInput in) {
        double[] curve = new double[25];
        double mult = in.monumental1to1() ? 1.12 : 1.0;
        for (int i = 0; i < 25; i++) {
            double yr = i * 2.0;
            double pTh = in.isotope().initialThermalWatts * Math.pow(0.5, yr / in.isotope().halfLifeYears);
            curve[i] = pTh * in.converter().efficiency * mult;
        }
        if (!in.hasFuelLoaded()) {
            return new RtgBayResult(0.0, 0.0, 0.0, curve, false, "app14_rtg_load_isotope_source");
        }
        if (!in.thermalVac77KOn()) {
            return new RtgBayResult(0.0, 0.0, 0.0, curve, false, "app14_rtg_enable_77k_thermal_vacuum");
        }
        double yr = Math.clamp(in.missionYear(), 0, 50);
        double pTh = in.isotope().initialThermalWatts * Math.pow(0.5, yr / in.isotope().halfLifeYears);
        double pEl = pTh * in.converter().efficiency * mult;
        double shieldKg = in.isotope().heavyBremsstrahlung ? 420.0 : 4.5;
        if (in.isotope() == RtgIsotope.SR90_LIGHTHOUSE) {
            return new RtgBayResult(pTh, pEl, shieldKg, curve, false, "app14_rtg_sr90_bremsstrahlung_too_heavy_for_space");
        }
        if (in.isotope() == RtgIsotope.PO210_SHORT && yr >= 2.0) {
            return new RtgBayResult(pTh, pEl, shieldKg, curve, false, "app14_rtg_po210_138d_decayed_short_mission_only");
        }
        boolean ok = pEl >= 45.0;
        String key = in.converter() == ConverterType.FREE_PISTON_STIRLING
                ? "app14_rtg_stirling_26pct_high_efficiency_qualified"
                : "app14_rtg_voyager_mmrtg_deep_space_qualified";
        return new RtgBayResult(pTh, pEl, shieldKg, curve, ok, key);
    }
}
