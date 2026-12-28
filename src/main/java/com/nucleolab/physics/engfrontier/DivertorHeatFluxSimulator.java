package com.nucleolab.physics.engfrontier;

/**
 * Pure-Java Tokamak Tungsten Monoblock Divertor Heat-Flux & ELM Control Simulator (19.0.0):
 *  - Based on ITER / EAST / SPARC scrape-off-layer (SOL) divertor plasma engineering:
 *    * Unmitigated attached plasma exhaust delivers ~18-22 MW/m^2 steady-state heat flux onto the strike point
 *      (above ITER's 10 MW/m^2 CuCrZr/W monoblock continuous engineering limit!).
 *    * Radiative Plasma Detachment (Nitrogen / Neon impurity gas puffing in the divertor leg) radiates ~80% of power
 *      isotropically as UV photons before the strike point, slashing peak steady load to ~3.4 MW/m^2.
 *    * Type-I Edge-Localized Modes (ELMs) deliver millisecond bursts up to ~48 MW/m^2 that crack/melt tungsten;
 *      Resonant Magnetic Perturbation (RMP) coils suppress Type-I ELMs below 6.5 MW/m^2!
 *    * Active high-pressure hypervapotron water cooling keeps W-184 surface temperature below recrystallization (~1350 C)
 *      and far below tungsten's 3422 C melting point.
 */
public final class DivertorHeatFluxSimulator {
    private DivertorHeatFluxSimulator() {}

    public enum ImpurityGas {
        NONE("none", 0.0, 1.00),
        NITROGEN_N2("nitrogen_n2", 0.78, 0.21),
        NEON_NE("neon_ne", 0.82, 0.18);

        public final String id;
        public final double radiatedFraction;
        public final double targetFluxMultiplier;

        ImpurityGas(String id, double radiatedFraction, double targetFluxMultiplier) {
            this.id = id;
            this.radiatedFraction = radiatedFraction;
            this.targetFluxMultiplier = targetFluxMultiplier;
        }
    }

    public record DivertorInput(
            ImpurityGas gas,
            boolean rmpCoilsOn,
            boolean waterCoolingOn,
            boolean tungstenMonoblock,
            boolean monumentalScale
    ) {}

    public record DivertorResult(
            double steadyHeatFluxMWm2,
            double peakElmFluxMWm2,
            double surfaceTempC,
            double radiatedFractionPct,
            boolean detachedSafe,
            boolean elmSuppressed,
            String statusCode,
            double[] strikeProfile20
    ) {}

    public static DivertorResult evaluate(DivertorInput in) {
        double rawSteady = in.monumentalScale() ? 18.5 : 20.0;
        double steady = rawSteady * in.gas().targetFluxMultiplier;
        double radPct = in.gas().radiatedFraction * 100.0;

        double elmBurst = in.rmpCoilsOn() ? (steady * 1.45) : (steady + 32.0);
        double maxTempLimit = in.tungstenMonoblock() ? 1450.0 : 820.0; // Carbon/steel armor fails far earlier!

        double thermalRes = in.waterCoolingOn() ? 118.0 : 390.0;
        double surfTemp = 120.0 + steady * thermalRes + (in.rmpCoilsOn() ? 0.0 : 680.0);
        if (!in.tungstenMonoblock()) surfTemp += 220.0;

        // 20-bin radial heat flux profile across the divertor target plate (strike point centered at bin 9)
        double[] profile = new double[20];
        double scalePeak = 25.0; // normalize to 25 MW/m^2 full scale
        for (int i = 0; i < 20; i++) {
            double d = (i - 9.0) / (in.gas() == ImpurityGas.NONE ? 2.2 : 4.2);
            double local = steady * Math.exp(-0.5 * d * d) + (in.rmpCoilsOn() ? 0.0 : 6.0 * Math.exp(-d * d));
            profile[i] = Math.clamp(local / scalePeak, 0.04, 1.0);
        }

        boolean detached = in.gas() != ImpurityGas.NONE && steady < 8.0 && in.waterCoolingOn();
        boolean elmOk = in.rmpCoilsOn() && elmBurst < 10.0;
        boolean armorSafe = in.tungstenMonoblock() && surfTemp < maxTempLimit;

        String status;
        if (!in.waterCoolingOn()) status = "cooling_burnout";
        else if (!in.tungstenMonoblock()) status = "armor_erosion";
        else if (!detached) status = "attached_overload";
        else if (!elmOk) status = "type1_elm_damage";
        else status = "detached_elm_free";

        return new DivertorResult(steady, elmBurst, surfTemp, radPct,
                detached && armorSafe, elmOk && armorSafe, status, profile);
    }
}
