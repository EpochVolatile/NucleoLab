package com.nucleolab.physics.engfrontier;

/**
 * Pure-Java Molten-Salt Thorium Chemistry, Redox & Online Xe-135 Sparging Loop Simulator (19.0.0):
 *  - Based on ORNL MSRE & SINAP TMSR-LF1 molten-salt engineering:
 *    * Carrier salt: 99.99% enriched 7LiF-BeF2 (FLiBe) avoids parasitic 6Li(n,alpha)T neutron capture & excess tritium!
 *    * Redox potential (UF4/UF3 ratio via Beryllium metal contact):
 *        - Safe operating window: 10 <= UF4/UF3 <= 100 (optimal ~45) prevents Hastelloy-N Tellurium intergranular cracking
 *          and avoids Cr leaching (oxidizing > 150) or metallic U precipitation (reducing < 5).
 *    * Continuous Helium-bubble sparging strips gaseous Xe-135 in ~40 s, reducing steady-state Xe poison reactivity
 *      from ~-2800 pcm (solid-fuel PWR) down to < -250 pcm and completely eliminating the post-shutdown Iodine Pit!
 *    * External Pa-233 (27.0 d) chemical holdup decay tank prevents Pa-233(n,gamma)Pa-234 -> U-234 parasitic loss,
 *      enabling thermal thorium breeding ratio (TBR_Th) > 1.02.
 */
public final class MsrChemistrySimulator {
    private MsrChemistrySimulator() {}

    public enum RedoxMode {
        OXIDIZING("oxidizing", 320.0),      // Te cracking + Cr leaching!
        BALANCED_BE("balanced_be", 45.0),   // Sweet spot UF4/UF3 ~ 45 via Be rod
        OVER_REDUCING("over_reducing", 2.5); // Metallic uranium precipitation!

        public final String id;
        public final double uf4ToUf3Ratio;

        RedoxMode(String id, double uf4ToUf3Ratio) {
            this.id = id;
            this.uf4ToUf3Ratio = uf4ToUf3Ratio;
        }
    }

    public record MsrChemInput(
            boolean enrichedLi7Salt,
            RedoxMode redoxMode,
            boolean heSpargingOn,
            boolean pa233HoldupOn,
            boolean monumentalScale
    ) {}

    public record MsrChemResult(
            double uf4Uf3Ratio,
            double xe135PoisonPcm,
            double corrosionUmPerYear,
            double tritiumRateCiPerDay,
            double thBreedingRatio,
            boolean chemistryOptimal,
            String statusCode,
            double[] xeTrace20
    ) {}

    public static MsrChemResult evaluate(MsrChemInput in) {
        double ratio = in.redoxMode().uf4ToUf3Ratio;
        boolean redoxSafe = ratio >= 10.0 && ratio <= 100.0;

        double corrosion;
        if (in.redoxMode() == RedoxMode.OXIDIZING) corrosion = 185.0; // Severe Te intergranular attack
        else if (in.redoxMode() == RedoxMode.OVER_REDUCING) corrosion = 42.0; // Uranium plating fouling
        else corrosion = in.monumentalScale() ? 4.2 : 5.8; // < 10 um/yr Hastelloy-N longevity

        double tritiumRate = in.enrichedLi7Salt() ? 18.0 : 2450.0; // Natural Li (7.5% 6Li) floods core with tritium!

        // Steady-state Xe-135 reactivity penalty (pcm magnitude)
        double xePcm = in.heSpargingOn()
                ? (in.monumentalScale() ? 185.0 : 230.0)
                : 2850.0; // Unsparged molten salt behaves like solid PWR iodine pit!

        // Thorium-232 -> Pa-233 -> U-233 net breeding ratio
        double br = 0.88;
        if (in.enrichedLi7Salt()) br += 0.11;
        if (in.heSpargingOn()) br += 0.04;
        if (in.pa233HoldupOn()) br += 0.07;
        if (!redoxSafe) br -= 0.12;
        if (in.monumentalScale()) br += 0.015;

        // 20-step post-shutdown Xe-135 reactivity trace (hours 1..20) via exact Bateman I-135 (6.57 h) -> Xe-135 (9.14 h):
        // Without He sparging: classic ~9-hour Iodine Pit peaking near 1.0!
        // With He sparging: stays flat & tiny (< 0.15) so reactor restarts immediately!
        double lambdaI = Math.log(2.0) / 6.57;
        double lambdaX = Math.log(2.0) / 9.14;
        double[] trace = new double[20];
        for (int i = 0; i < 20; i++) {
            double h = i + 1;
            double xePit = Math.exp(-lambdaX * h)
                    + 2.6 * (lambdaI / (lambdaI - lambdaX)) * (Math.exp(-lambdaX * h) - Math.exp(-lambdaI * h));
            double norm = Math.clamp(xePit / 1.65, 0.08, 1.0);
            trace[i] = in.heSpargingOn() ? Math.clamp(0.08 + 0.05 * Math.exp(-h / 4.0), 0.05, 0.15) : norm;
        }

        boolean optimal = in.enrichedLi7Salt() && redoxSafe && in.heSpargingOn() && in.pa233HoldupOn() && br >= 1.02;
        String status;
        if (!in.enrichedLi7Salt()) status = "li6_tritium_poison";
        else if (in.redoxMode() == RedoxMode.OXIDIZING) status = "hastelloy_te_corrosion";
        else if (in.redoxMode() == RedoxMode.OVER_REDUCING) status = "uranium_precipitation";
        else if (!in.heSpargingOn()) status = "xenon_pit_active";
        else if (!in.pa233HoldupOn()) status = "pa233_parasitic_loss";
        else status = "flibe_loop_optimal";

        return new MsrChemResult(ratio, xePcm, corrosion, tritiumRate, br, optimal, status, trace);
    }
}
