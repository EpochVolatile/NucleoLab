package com.nucleolab.physics.applied;

/**
 * Pure-Java Indoor Radon-222 Mitigation & Lung-Dose ALARA Kernel (14.0.0, WP-107):
 * Models soil-gas Rn-222 (U-238 -> Ra-226 -> Rn-222 -> Po-218/Po-214/Po-210 α-progeny) entry into homes,
 * comparing granite vs limestone bedrock against WHO (100 Bq/m³) & US EPA (148 Bq/m³) action levels,
 * and demonstrating >90% indoor lung-dose reduction via Sub-Slab Depressurization + HRV Ventilation!
 */
public final class RadonSafetySimulator {
    private RadonSafetySimulator() {}

    public enum BedrockType {
        URANIFEROUS_GRANITE("granite", 680.0), // High Ra-226 soil emanation (~680 Bq/m³ unmitigated!)
        SHALE_BEDROCK("shale", 310.0),
        LIMESTONE_LOW("limestone", 55.0);

        public final String id;
        public final double unmitigatedBqPerM3;

        BedrockType(String id, double unmitigatedBqPerM3) {
            this.id = id;
            this.unmitigatedBqPerM3 = unmitigatedBqPerM3;
        }
    }

    public record HomeInput(
            BedrockType bedrock,
            boolean slabCracksSealed,         // Cuts soil gas ingress ~35%
            boolean subSlabDepressurization,  // Active fan under gravel slab -> cuts ingress ~82%!
            boolean hrvVentilationOn          // Heat-recovery fresh air exchange -> cuts equilibrium progeny ~55%
    ) {}

    public record HomeResult(
            double indoorRadonBqPerM3,
            double annualLungDoseMSv, // UNSCEAR conversion: ~0.025 mSv/yr per Bq/m³ (at F=0.4, 7000 h/yr)
            boolean exceedsWho100,
            boolean exceedsEpa148,
            boolean homeSafeMitigated,
            String statusKey
    ) {}

    public static HomeResult evaluate(HomeInput in) {
        double rn = in.bedrock().unmitigatedBqPerM3;
        if (in.slabCracksSealed()) rn *= 0.65;
        if (in.subSlabDepressurization()) rn *= 0.18;
        if (in.hrvVentilationOn()) rn *= 0.45;
        double mSvYr = rn * 0.025;
        boolean who = rn > 100.0;
        boolean epa = rn > 148.0;
        boolean safe = !who && (in.bedrock() != BedrockType.URANIFEROUS_GRANITE
                || (in.subSlabDepressurization() && (in.slabCracksSealed() || in.hrvVentilationOn())));
        String key;
        if (epa) key = "app14_radon_exceeds_epa_148_mitigate_now";
        else if (who) key = "app14_radon_exceeds_who_100_add_ventilation";
        else if (in.subSlabDepressurization()) key = "app14_radon_subslab_mitigated_below_who";
        else key = "app14_radon_low_background_safe";
        return new HomeResult(rn, mSvYr, who, epa, safe, key);
    }
}
