package com.nucleolab.physics.advancedeng;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Nuclear Materials Irradiation Damage (dpa) & PIE Hot Cell Kernel (WP-70):
 * Evaluates Carbon Steel (RPV), 316SS (LWR/Fast internals), Zircaloy-4 (cladding),
 * ODS Ferritic-Martensitic Steel, and SiC/SiC Composite across 0-150 dpa neutron exposure:
 *  - DBTT Embrittlement Shift (Delta T_DBTT [K])
 *  - Void Swelling (%)
 *  - (n,alpha) Transmutation Helium Embrittlement (appm He)
 */
public final class MaterialsPieSimulator {
    private MaterialsPieSimulator() {}

    public enum NuclearAlloy {
        CARBON_STEEL("Carbon Steel (RPV)", 3.0, 22.0, 0.08, 4.0),
        STAINLESS_316("316L Austenitic SS", 45.0, 1.4, 0.28, 12.0),
        ZIRCALOY_4("Zircaloy-4 Cladding", 25.0, 2.2, 0.05, 3.0),
        ODS_STEEL("ODS Nano-Oxide Steel", 120.0, 0.35, 0.015, 6.0),
        SIC_COMPOSITE("SiC/SiC Ceramic Matrix", 140.0, 0.12, 0.008, 2.5);

        public final String label;
        public final double maxSafeDpa;
        public final double dbttShiftPerSqrtDpa;
        public final double voidSwellingPctPerDpa;
        public final double heAppmPerDpa;

        NuclearAlloy(String label, double maxSafeDpa, double dbttShiftPerSqrtDpa,
                     double voidSwellingPctPerDpa, double heAppmPerDpa) {
            this.label = label;
            this.maxSafeDpa = maxSafeDpa;
            this.dbttShiftPerSqrtDpa = dbttShiftPerSqrtDpa;
            this.voidSwellingPctPerDpa = voidSwellingPctPerDpa;
            this.heAppmPerDpa = heAppmPerDpa;
        }
    }

    public record PieInput(NuclearAlloy alloy, double doseDpa, double temperatureK) {}

    public record PieResult(
            double deltaDbttK,
            double voidSwellingPct,
            double heliumAppm,
            boolean survivedExposure,
            String statusCode
    ) {}

    public static PieResult evaluate(PieInput in) {
        requireFinite(in.doseDpa(), in.temperatureK());
        double dpa = Math.max(0.0, Math.min(200.0, in.doseDpa()));
        double tempK = Math.max(300.0, Math.min(1500.0, in.temperatureK()));
        var a = in.alloy();
        double deltaDbtt = a.dbttShiftPerSqrtDpa * Math.sqrt(dpa);
        // Peak void swelling occurs in ~650-850 K vacancy mobility window!
        double swellWindow = (tempK >= 600.0 && tempK <= 900.0) ? 1.0 : 0.35;
        double swelling = Math.max(0.0, (dpa - 5.0) * a.voidSwellingPctPerDpa * swellWindow);
        double heAppm = dpa * a.heAppmPerDpa;

        if (a == NuclearAlloy.ZIRCALOY_4 && tempK > 1150.0) {
            return new PieResult(deltaDbtt, swelling, heAppm, false, "pie9_zircaloy_steam_oxidation_h2_burst");
        }
        if (deltaDbtt > 95.0) {
            return new PieResult(deltaDbtt, swelling, heAppm, false, "pie9_dbtt_brittle_fracture_failed");
        }
        if (swelling > 10.0) {
            return new PieResult(deltaDbtt, swelling, heAppm, false, "pie9_severe_void_swelling_failed");
        }
        boolean survived = dpa <= a.maxSafeDpa;
        String status = !survived ? "pie9_exceeded_alloy_dpa_limit"
                : (a == NuclearAlloy.ODS_STEEL || a == NuclearAlloy.SIC_COMPOSITE) && dpa >= 80.0
                ? "pie9_gen4_fusion_alloy_survived_high_dpa"
                : "pie9_material_integrity_qualified";
        return new PieResult(deltaDbtt, swelling, heAppm, survived, status);
    }
}
