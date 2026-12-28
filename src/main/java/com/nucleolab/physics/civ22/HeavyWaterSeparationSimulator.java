package com.nucleolab.physics.civ22;

/**
 * Pure-Java 1:1 Heavy-Water (D2O) Girdler-Sulfide Isotope Separation Physics Simulator (22.0.0):
 *  - Natural water contains only 0.015% (150 ppm) Deuterium (H-2 / D).
 *  - Bithermal Girdler-Sulfide (GS) H2O/H2S exchange exploits the quantum zero-point energy shift:
 *    * Cold Tower (32 C): alpha_C = 2.33 concentrates D from H2S gas into liquid HDO/D2O.
 *    * Hot Tower (130 C): alpha_H = 1.80 strips D back from water into H2S gas for continuous reflux.
 *    * Net extraction ratio alpha_C / alpha_H = 1.294/stage; final vacuum distillation finishes
 *      pre-enriched 15% D2O up to 99.75% CANDU/PHWR reactor-grade heavy water!
 *  - Also contrasts NH3/H2 catalytic exchange (alpha ~ 3.6) and historic water electrolysis (alpha ~ 6.0, high MWh/kg).
 */
public final class HeavyWaterSeparationSimulator {
    public enum IsotopeRoute {
        GIRDLER_SULFIDE("gs_h2s", 2.33, 1.80, 99.75, 1.15),
        AMMONIA_HYDROGEN("nh3_h2", 3.60, 2.25, 99.80, 0.85),
        WATER_ELECTROLYSIS("electrolysis", 6.00, 1.00, 99.90, 45.0);

        public final String id;
        public final double coldAlpha;
        public final double hotAlpha;
        public final double maxPurityPct;
        public final double energyMwhPerKg;

        IsotopeRoute(String id, double coldAlpha, double hotAlpha, double maxPurityPct, double energyMwhPerKg) {
            this.id = id;
            this.coldAlpha = coldAlpha;
            this.hotAlpha = hotAlpha;
            this.maxPurityPct = maxPurityPct;
            this.energyMwhPerKg = energyMwhPerKg;
        }
    }

    public record SeparationInput(
            IsotopeRoute route,
            boolean coldTower32C,
            boolean hotTower130C,
            boolean h2sClosedContainment,
            boolean finalVacuumDistill,
            boolean monumentalScale
    ) {}

    public record SeparationResult(
            double netAlphaRatio,
            double productPurityPct,
            double moderationRatio,
            double energyMwhPerKg,
            boolean reactorGradeD2O,
            String statusCode,
            double[] enrichmentCurve20
    ) {}

    private HeavyWaterSeparationSimulator() {}

    public static SeparationResult evaluate(SeparationInput in) {
        IsotopeRoute route = in.route() != null ? in.route() : IsotopeRoute.GIRDLER_SULFIDE;
        double[] curve = new double[20];
        if (route == IsotopeRoute.GIRDLER_SULFIDE && !in.h2sClosedContainment()) {
            for (int i = 0; i < 20; i++) curve[i] = 0.05;
            return new SeparationResult(1.0, 0.015, 71.0, 0.0, false, "h2s_interlock_trip", curve);
        }

        boolean needsBithermal = route != IsotopeRoute.WATER_ELECTROLYSIS;
        if (!in.coldTower32C() || (needsBithermal && !in.hotTower130C())) {
            for (int i = 0; i < 20; i++) curve[i] = 0.08;
            return new SeparationResult(1.0, 0.015, 71.0, route.energyMwhPerKg * 0.25, false, "no_thermal_gradient", curve);
        }

        double netAlpha = needsBithermal ? (route.coldAlpha / Math.max(0.1, route.hotAlpha)) : route.coldAlpha;
        double scaleFactor = in.monumentalScale() ? 1.0 : 0.92;
        double purity = in.finalVacuumDistill()
                ? Math.min(99.95, route.maxPurityPct * (in.monumentalScale() ? 1.0 : 0.996))
                : (route == IsotopeRoute.WATER_ELECTROLYSIS ? 42.0 : 18.5) * scaleFactor;
        boolean reactorGrade = purity >= 99.75;
        // Heavy water moderation ratio climbs dramatically only above 99% D2O (pure H2O ~71, 99.75% D2O ~5670)!
        double modRatio = purity >= 99.0
                ? 5670.0 * Math.pow(Math.max(0.0, (purity - 98.0) / 1.75), 0.85)
                : 71.0 + purity * 8.5;
        double energy = route.energyMwhPerKg * (in.monumentalScale() ? 0.90 : 1.05);

        // Classic bithermal Girdler-Sulfide axial profile: peaks cleanly at the mid-tower cold/hot draw-off tray!
        for (int i = 0; i < 20; i++) {
            double x = i / 19.0;
            double v;
            if (needsBithermal) {
                double bell = Math.exp(-Math.pow((x - 0.50) / 0.26, 2.0));
                v = 0.10 + (in.finalVacuumDistill() ? 0.88 : 0.42) * bell;
            } else {
                v = 0.08 + (in.finalVacuumDistill() ? 0.90 : 0.48) * Math.pow(x, 1.6);
            }
            curve[i] = Math.max(0.04, Math.min(1.0, v));
        }

        String status = reactorGrade ? "reactor_grade_d2o"
                : purity >= 99.0 ? "teaching_batch" : "pre_enriched_needs_distill";
        return new SeparationResult(netAlpha, purity, modRatio, energy, reactorGrade, status, curve);
    }
}
