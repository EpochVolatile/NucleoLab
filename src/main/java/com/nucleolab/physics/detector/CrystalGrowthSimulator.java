package com.nucleolab.physics.detector;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java process model for organic polymerization, liquid scintillation cocktail prep,
 * Bridgman-Stockbarger crucible-lowering growth (NaI(Tl), CsI(Tl)),
 * and Czochralski high-temperature crystal pulling (LYSO(Ce), BGO).
 */
public final class CrystalGrowthSimulator {
    private CrystalGrowthSimulator() {}

    public record GrowthOutcome(
            DetectorArchetype archetype,
            double crystalQuality,
            double dopantEfficiency,
            double dopantPpm,
            boolean cracked,
            boolean oxygenQuenched,
            boolean annealed,
            DetectorFault primaryFault
    ) {
        public boolean opticalGrade() {
            return !cracked && !oxygenQuenched && crystalQuality >= 0.72 && dopantEfficiency >= 0.72;
        }
    }

    /**
     * Symmetric rise-and-concentration-quenching curve peaking at 1.0 when dopantPpm == optimalPpm.
     * Both severe under-doping (too few luminescent centers) and over-doping (concentration quenching)
     * sharply suppress light yield.
     */
    public static double dopantEfficiency(double dopantPpm, double optimalPpm) {
        requireFinite(dopantPpm, optimalPpm);
        if (optimalPpm <= 0.0) return 1.0;
        if (dopantPpm <= 0.0) return 0.08;
        double x = dopantPpm / optimalPpm;
        double num = 2.0 * Math.pow(x, 1.2);
        double den = 1.0 + Math.pow(x, 2.4);
        return Math.max(0.08, Math.min(1.0, num / den));
    }

    /** Organic plastic scintillator (EJ-200 / BC-408): styrene + primary/secondary fluors + deoxygenation + annealing. */
    public static GrowthOutcome growOrganicPlastic(boolean inertDeoxygenated, double cureTempC, boolean annealed) {
        requireFinite(cureTempC);
        double tempPenalty = 0.0;
        boolean cracked = false;
        if (cureTempC < 60.0 || cureTempC > 125.0) {
            cracked = true;
            tempPenalty = 0.55;
        } else if (cureTempC < 70.0 || cureTempC > 100.0) {
            tempPenalty = 0.16;
        } else {
            tempPenalty = Math.abs(cureTempC - 82.0) * 0.004;
        }
        boolean quenched = !inertDeoxygenated;
        double quality = 1.0 - tempPenalty - (annealed ? 0.0 : 0.16) - (quenched ? 0.45 : 0.0);
        quality = clamp(quality, 0.12, 1.0);
        DetectorFault fault = cracked ? DetectorFault.CRYSTAL_CRACKED
                : quenched ? DetectorFault.OXYGEN_QUENCHED
                : !annealed ? DetectorFault.UNANNEALED_STRESS
                : DetectorFault.READY;
        return new GrowthOutcome(DetectorArchetype.PLASTIC_SCINTILLATOR, quality, 1.0, 0.0,
                cracked, quenched, annealed, fault);
    }

    /** Liquid Scintillation Counting (LSC) cocktail vial: solvent + PPO/POPOP fluors purged with N2/Ar. */
    public static GrowthOutcome prepareLiquidScintillator(boolean inertDeoxygenated) {
        boolean quenched = !inertDeoxygenated;
        double quality = quenched ? 0.42 : 0.98;
        return new GrowthOutcome(DetectorArchetype.LIQUID_SCINTILLATOR, quality, 1.0, 0.0,
                false, quenched, true, quenched ? DetectorFault.OXYGEN_QUENCHED : DetectorFault.READY);
    }

    /**
     * Bridgman-Stockbarger crucible lowering for alkali-halide crystals: NaI(Tl) and CsI(Tl).
     * Optimal window: inert Ar/N2 atmosphere, gradient 12-22 K/cm, lowering 1.0-3.0 mm/h, Tl ~ 1000 ppm.
     */
    public static GrowthOutcome growBridgman(DetectorArchetype archetype, double tempGradientKPerCm,
                                             double loweringMmPerHour, double dopantPpm,
                                             boolean inertAtmosphere, boolean annealed) {
        requireFinite(tempGradientKPerCm, loweringMmPerHour, dopantPpm);
        if (archetype != DetectorArchetype.NAI_TL && archetype != DetectorArchetype.CSI_TL) {
            throw new IllegalArgumentException("Bridgman route applies to NaI(Tl) or CsI(Tl), got " + archetype.id);
        }
        double gradDev = distanceFromWindow(tempGradientKPerCm, 12.0, 22.0);
        double speedDev = distanceFromWindow(loweringMmPerHour, 1.0, 3.0);
        boolean cracked = !inertAtmosphere || gradDev > 6.0 || speedDev > 2.2 || loweringMmPerHour <= 0.1;
        double quality = 1.0 - 0.045 * gradDev - 0.12 * speedDev - (annealed ? 0.0 : 0.18);
        if (!inertAtmosphere) quality -= 0.45;
        if (cracked) quality = Math.min(quality, 0.28);
        quality = clamp(quality, 0.10, 1.0);

        double dopEff = dopantEfficiency(dopantPpm, archetype.optimalDopantPpm);
        DetectorFault fault = cracked ? DetectorFault.CRYSTAL_CRACKED
                : dopEff < 0.72 ? DetectorFault.DOPANT_MISMATCH
                : !annealed ? DetectorFault.UNANNEALED_STRESS
                : DetectorFault.READY;
        return new GrowthOutcome(archetype, quality, dopEff, dopantPpm, cracked, false, annealed, fault);
    }

    /**
     * Czochralski high-temperature crystal pulling for rare-earth silicates (LYSO(Ce), ~2020 C)
     * and dense bismuth germanate (BGO, ~1050 C). Demands tight thermal gradient, pull speed and rotation control.
     */
    public static GrowthOutcome growCzochralski(DetectorArchetype archetype, double meltTempC,
                                                double tempGradientKPerCm, double pullSpeedMmPerHour,
                                                double rotationRpm, double dopantPpm,
                                                boolean inertAtmosphere, boolean annealed) {
        requireFinite(meltTempC, tempGradientKPerCm, pullSpeedMmPerHour, rotationRpm, dopantPpm);
        if (archetype != DetectorArchetype.LYSO_CE && archetype != DetectorArchetype.BGO) {
            throw new IllegalArgumentException("Czochralski route applies to LYSO(Ce) or BGO, got " + archetype.id);
        }
        double targetMeltMin = archetype == DetectorArchetype.LYSO_CE ? 1960.0 : 1020.0;
        double targetMeltMax = archetype == DetectorArchetype.LYSO_CE ? 2060.0 : 1090.0;
        double targetGradMin = archetype == DetectorArchetype.LYSO_CE ? 25.0 : 18.0;
        double targetGradMax = archetype == DetectorArchetype.LYSO_CE ? 35.0 : 28.0;
        double targetPullMin = archetype == DetectorArchetype.LYSO_CE ? 0.8 : 1.0;
        double targetPullMax = archetype == DetectorArchetype.LYSO_CE ? 2.0 : 2.5;

        double meltDev = distanceFromWindow(meltTempC, targetMeltMin, targetMeltMax);
        double gradDev = distanceFromWindow(tempGradientKPerCm, targetGradMin, targetGradMax);
        double pullDev = distanceFromWindow(pullSpeedMmPerHour, targetPullMin, targetPullMax);
        double rpmDev = distanceFromWindow(rotationRpm, 10.0, 25.0);

        boolean cracked = !inertAtmosphere || meltDev > 80.0 || gradDev > 6.5 || pullDev > 1.5
                || rpmDev > 15.0 || pullSpeedMmPerHour <= 0.1;
        double quality = 1.0 - 0.004 * meltDev - 0.055 * gradDev - 0.18 * pullDev - 0.015 * rpmDev
                - (annealed ? 0.0 : 0.20);
        if (!inertAtmosphere) quality -= 0.40;
        if (cracked) quality = Math.min(quality, 0.25);
        quality = clamp(quality, 0.08, 1.0);

        double dopEff = dopantEfficiency(dopantPpm, archetype.optimalDopantPpm);
        DetectorFault fault = cracked ? DetectorFault.CRYSTAL_CRACKED
                : dopEff < 0.72 ? DetectorFault.DOPANT_MISMATCH
                : !annealed ? DetectorFault.UNANNEALED_STRESS
                : DetectorFault.READY;
        return new GrowthOutcome(archetype, quality, dopEff, dopantPpm, cracked, false, annealed, fault);
    }

    private static double distanceFromWindow(double value, double min, double max) {
        if (value < min) return min - value;
        if (value > max) return value - max;
        return 0.0;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
