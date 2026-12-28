package com.nucleolab.physics.centennial;

/**
 * Pure-Java 1:1 Fusion Tritium Breeding & 24 K Cryogenic Isotope Distillation Plant Kernel (15.0.0, WP-114 — ITER/DEMO/CFETR Fuel Cycle):
 * Closes the D-T fusion fuel cycle:
 *  1. Li-6(n, α)T breeding blanket (940 b thermal capture!) — requires Li-6 enrichment >= 60% to reach TBR >= 1.05!
 *  2. Palladium-Silver (Pd-Ag) permeation diffuser removes He-4 fusion ash & impurities to 99.999%!
 *  3. 24 K Cryogenic Fractional Distillation Column separates H2 (20.3 K) / HD / D2 (23.7 K) / DT / T2 (25.0 K) by boiling point!
 *  4. ZrCo metal-hydride getter bed safely stores bred tritium with zero gas leak!
 */
public final class TritiumFuelCycleSimulator {
    private TritiumFuelCycleSimulator() {}

    public record FuelPlantInput(
            int li6EnrichmentPct,      // Natural Li = 7.5% (TBR ~0.88, fails!) vs Enriched 60-90% (TBR ~1.15-1.22!)
            boolean pdAgMembraneOn,    // Strips He-4 ash & N2/CO impurities
            double columnTempKelvin,   // 24.0 K cryogenic distillation (boils off H2/HD, condenses pure D-T/T2!)
            boolean zrcoGetterSafeOn,  // Solid-state ZrCo hydride storage containment
            boolean hasLi6Pebbles,
            boolean monumental1to1     // 1:1 9x13x9 Tall Cryo-Distillation Column improves separation purity!
    ) {}

    public record FuelPlantResult(
            double tritiumBreedingRatio, // Must be >= 1.05 to close D-T fuel cycle!
            double dtPurityPct,          // >= 99.0% pure D-T returned to Tokamak!
            double tritiumGramsPerDay,   // Realistic DEMO-scale ~350-450 g/day bred!
            double[] isotopologue6,      // Normalized column distribution: [H2, HD, HT, D2, DT, T2]
            boolean fuelCycleClosed,
            String statusKey
    ) {}

    public static FuelPlantResult evaluate(FuelPlantInput in) {
        double[] iso = {0.08, 0.10, 0.05, 0.34, 0.31, 0.12};
        if (!in.hasLi6Pebbles()) {
            return new FuelPlantResult(0.0, 0.0, 0.0, iso, false, "c15_tritium_load_li6_breeder_pebbles");
        }
        int enr = Math.clamp(in.li6EnrichmentPct(), 7, 95);
        // Natural 7.5% Li-6 -> TBR ~0.88; 60% Li-6 -> TBR ~1.14; 90% -> TBR ~1.22
        double tbr = 0.84 + 0.38 * Math.pow((enr - 7.0) / 88.0, 0.55) * (in.monumental1to1() ? 1.04 : 1.0);
        if (!in.zrcoGetterSafeOn()) {
            return new FuelPlantResult(tbr, 0.0, 0.0, iso, false, "c15_tritium_arm_zrco_getter_containment");
        }
        if (tbr < 1.05) {
            return new FuelPlantResult(tbr, 0.0, 0.0, iso, false, "c15_tritium_enrich_li6_for_tbr_above_105");
        }
        if (!in.pdAgMembraneOn()) {
            return new FuelPlantResult(tbr, 62.0, 0.0, iso, false, "c15_tritium_enable_pd_ag_helium_ash_membrane");
        }
        double tK = Math.clamp(in.columnTempKelvin(), 15.0, 300.0);
        if (tK < 21.0 || tK > 26.5) {
            return new FuelPlantResult(tbr, 54.0, 0.0, iso, false, "c15_tritium_hold_cryo_column_24k");
        }
        double purity = in.monumental1to1() ? 99.85 : 99.20;
        double gDay = 380.0 * tbr;
        double[] cleanIso = {0.01, 0.01, 0.02, 0.44, 0.42, 0.10};
        return new FuelPlantResult(tbr, purity, gDay, cleanIso, true, "c15_tritium_dt_fuel_cycle_closed_24k");
    }
}
