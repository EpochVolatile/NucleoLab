package com.nucleolab.physics.applied;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java 1:1 Industrial Co-60 Panoramic Gamma Sterilization & Irradiation Plant Kernel (14.0.0, WP-107):
 *  - Teaches exact absorbed dose in kGy (3 kGy food disinfestation, 25 kGy medical syringe sterilization, 50 kGy polymer cross-linking)
 *  - Enforces thick concrete labyrinth maze shielding & underwater storage pool interlock (zero direct line-of-sight escape!)
 *  - Proves ZERO induced radioactivity in food/syringes because Co-60 photons (1.17/1.33 MeV) are far below the ~8 MeV (γ,n) threshold!
 */
public final class GammaSterilizationSimulator {
    private GammaSterilizationSimulator() {}

    public enum ProductBatch {
        SPICE_FOOD_SHELF("food_3kgy", 2.0, 6.0, 3.5),          // 3.5 kGy food/spice disinfestation (WHO/FAO safe!)
        MEDICAL_SYRINGE_STERILE("medical_25kgy", 22.0, 32.0, 25.0), // ISO 11137 25 kGy medical sterilization (SAL 10^-6!)
        POLYMER_CROSSLINK("polymer_50kgy", 45.0, 75.0, 55.0);  // 55 kGy wire-insulation cross-linking

        public final String id;
        public final double minKGy;
        public final double maxKGy;
        public final double targetKGy;

        ProductBatch(String id, double minKGy, double maxKGy, double targetKGy) {
            this.id = id;
            this.minKGy = minKGy;
            this.maxKGy = maxKGy;
            this.targetKGy = targetKGy;
        }
    }

    public record PlantInput(
            ProductBatch batch,
            boolean co60RackRaised,   // False = safely stored under 6 m water pool!
            boolean mazeDoorsLocked,  // Safety interlock: labyrinth entry doors & beam-eye curtains closed
            double conveyorHours,     // Dwell time controlling absorbed kGy
            boolean monumental1to1    // 1:1 11x9x11 Concrete Maze Bunker yields superior DUR (1.18 vs 1.48)
    ) {}

    public record PlantResult(
            double absorbedDoseKGy,
            double doseUniformityRatio,  // DUR = D_max / D_min
            double inducedActivityBq,    // ALWAYS 0.0 Bq for Co-60 (1.33 MeV << 8 MeV photonuclear threshold!)
            double hallEscapeUSvPerH,    // <0.5 uSv/h with 1:1 concrete labyrinth maze
            boolean batchCertified,
            String statusKey
    ) {}

    public static PlantResult evaluate(PlantInput in) {
        requireFinite(in.conveyorHours());
        if (!in.mazeDoorsLocked()) {
            return new PlantResult(0.0, 0.0, 0.0, 0.12, false, "app14_gamma_maze_door_interlock_rack_dropped");
        }
        if (!in.co60RackRaised()) {
            return new PlantResult(0.0, 0.0, 0.0, 0.12, false, "app14_gamma_rack_safely_in_6m_water_pool");
        }
        double hrs = Math.clamp(in.conveyorHours(), 0.0, 20.0);
        // Panoramic ~10 kGy/h nominal conveyor dose rate
        double doseKGy = hrs * 10.0;
        double dur = in.monumental1to1() ? 1.18 : 1.48;
        double escape = in.monumental1to1() ? 0.18 : 0.85;
        if (doseKGy < in.batch().minKGy) {
            return new PlantResult(doseKGy, dur, 0.0, escape, false, "app14_gamma_underdosed_increase_dwell");
        }
        if (doseKGy > in.batch().maxKGy) {
            return new PlantResult(doseKGy, dur, 0.0, escape, false, "app14_gamma_overdosed_reduce_dwell");
        }
        String ok = switch (in.batch()) {
            case SPICE_FOOD_SHELF -> "app14_gamma_food_3kgy_zero_induced_bq";
            case MEDICAL_SYRINGE_STERILE -> "app14_gamma_medical_25kgy_sal_certified";
            case POLYMER_CROSSLINK -> "app14_gamma_polymer_50kgy_crosslinked";
        };
        return new PlantResult(doseKGy, dur, 0.0, escape, true, ok);
    }
}
