package com.nucleolab.physics.engfrontier;

/**
 * Pure-Java 18 MeV Negative-Ion (H-) Medical Cyclotron Radioisotope Production Simulator (19.0.0):
 *  - Models real hospital self-shielded H- cyclotrons (IBA Cyclone 18/9, GE PETtrace):
 *    * Carbon stripper foil (H- -> H+ + 2e-) yields ~99.5% extraction efficiency with minimal internal activation
 *      (vs traditional H+ electrostatic deflector septum loss ~25%).
 *    * Saturation build-up law: A(t) = I_uA * Y_sat * (1 - exp(-ln(2) * t / t_half)).
 *    * Three real clinical targets:
 *        - F18_FDG: 18O(p,n)18F liquid [18O]H2O target (t1/2 = 109.77 min, 511 keV PET)
 *        - GA68_SOLID: 68Zn(p,n)68Ga solid target (t1/2 = 67.71 min, PSMA/NET PET)
 *        - AC225_ALPHA: 226Ra(p,2n)225Ac targeted alpha therapy (t1/2 = 9.92 d, 4-alpha cascade)
 *    * High-pressure He + chilled water Havar foil cooling limit & self-shielded borated concrete vault ALARA dose (< 2 uSv/h).
 */
public final class MedicalCyclotronSimulator {
    private MedicalCyclotronSimulator() {}

    public enum IsotopeTarget {
        F18_FDG("f18_fdg", 109.77, 180.0, 120.0),      // MBq/uA sat yield ~180 MBq/uA at 18 MeV -> ~14 GBq at 80 uA
        GA68_SOLID("ga68_solid", 67.71, 210.0, 100.0),
        AC225_ALPHA("ac225_alpha", 9.92*1440, 18.0, 90.0); // 9.92 d = 14285 min; lower cross-section but ultra-potent alpha doses

        public final String id;
        public final double halfLifeMin;
        public final double saturationYieldMBqPerUa;
        public final double maxSafeCurrentUa;

        IsotopeTarget(String id, double halfLifeMin, double saturationYieldMBqPerUa, double maxSafeCurrentUa) {
            this.id = id;
            this.halfLifeMin = halfLifeMin;
            this.saturationYieldMBqPerUa = saturationYieldMBqPerUa;
            this.maxSafeCurrentUa = maxSafeCurrentUa;
        }
    }

    public record CyclotronInput(
            IsotopeTarget target,
            boolean stripperFoilMode,
            boolean targetCoolingOn,
            boolean vaultShieldClosed,
            int beamCurrentUa,
            boolean monumentalScale
    ) {}

    public record CyclotronResult(
            double extractionEfficiencyPct,
            double producedActivityGBq,
            double saturationFraction,
            double foilTempC,
            double vaultExteriorUSvH,
            boolean batchReady,
            String statusCode,
            double[] buildupCurve20
    ) {}

    public static double remaining(double initialMBq,double halfLifeMinutes,long ticks) {
        if(!(halfLifeMinutes>0 && initialMBq>0) || !Double.isFinite(halfLifeMinutes) || !Double.isFinite(initialMBq))return 0;
        return initialMBq*Math.pow(.5,Math.max(0,ticks)/(1200.0*halfLifeMinutes));
    }

    public static CyclotronResult evaluate(CyclotronInput in) {
        int current = Math.clamp(in.beamCurrentUa(), 10, 150);
        double eff = in.stripperFoilMode() ? 99.5 : 72.0;
        double scaleBoost = in.monumentalScale() ? 1.15 : 1.0;

        double baseHeat = current * (in.stripperFoilMode() ? 2.4 : 3.2);
        double foilTemp = in.targetCoolingOn() ? (42.0 + baseHeat * 1.15) : (180.0 + baseHeat * 5.8);
        boolean windowBurnout = !in.targetCoolingOn() || foilTemp > 420.0 || current > in.target().maxSafeCurrentUa * 1.25;

        double rawDose = current * (in.stripperFoilMode() ? 4.8 : 8.5);
        double outerDose = in.vaultShieldClosed() ? (0.35 + rawDose * (in.monumentalScale() ? 0.0018 : 0.0028)) : rawDose;

        // Irradiation window: 60 min clinical run (or 480 min batch for Ac-225)
        double irradMin = in.target() == IsotopeTarget.AC225_ALPHA ? 480.0 : 60.0;
        double lambda = Math.log(2.0) / in.target().halfLifeMin;
        double satFrac = 1.0 - Math.exp(-lambda * irradMin);
        double deliveredUa = current * (eff / 100.0);
        double activityGBq = windowBurnout
                ? 0.0
                : (deliveredUa * in.target().saturationYieldMBqPerUa * satFrac * scaleBoost) / 1000.0;

        double[] curve = new double[20];
        for (int i = 0; i < 20; i++) {
            double t = irradMin * (i + 1) / 20.0;
            double frac = 1.0 - Math.exp(-lambda * t);
            double norm = satFrac > 1e-9 ? frac / satFrac : 0.0;
            curve[i] = windowBurnout ? Math.max(0.05, norm * 0.25) : Math.clamp(norm, 0.04, 1.0);
        }

        boolean alaraSafe = outerDose < 2.5;
        boolean ready = !windowBurnout && alaraSafe && in.stripperFoilMode() && activityGBq > 0.01;
        String status;
        if (!in.targetCoolingOn() || windowBurnout) status = "window_burnout";
        else if (!in.vaultShieldClosed() || !alaraSafe) status = "vault_unshielded";
        else if (!in.stripperFoilMode()) status = "septum_loss";
        else status = "clinical_batch_ready";

        return new CyclotronResult(eff, activityGBq, satFrac, foilTemp, outerDose, ready, status, curve);
    }
}
