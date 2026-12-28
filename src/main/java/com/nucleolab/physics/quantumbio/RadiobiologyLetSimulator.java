package com.nucleolab.physics.quantumbio;

/**
 * Pure-Java Radiobiology Linear-Quadratic (LQ) DNA Damage, LET, RBE & Oxygen Effect (OER) Simulator (21.0.0):
 *  - Quantifies how different ionizing radiations interact with living cells (foundation of ALARA & Hadron Therapy):
 *    * Linear-Quadratic cell survival law: S(D) = exp(-(alpha * D + beta * D^2))
 *      - Low-LET Gamma / 6 MV X-rays (LET = 0.3 keV/um): sparse ionizations -> mostly repairable SSBs,
 *        pronounced curved shoulder (alpha/beta ~ 10 Gy tumor, ~3 Gy healthy tissue), RBE = 1.0, high OER = 2.9
 *        (hypoxic solid tumor cores become nearly 3x harder to kill with X-rays!).
 *      - High-LET Carbon-12 Bragg Peak (LET = 85 keV/um): dense clustered double-strand breaks (DSBs),
 *        nearly straight exponential survival curve, RBE ~ 3.1, low OER ~ 1.35 (crushes hypoxic tumors!).
 *      - Alpha Particle (LET = 140 keV/um, e.g., Ra-223 / Ac-225): extreme local DSB clustering, RBE ~ 4.2, OER ~ 1.15!
 *    * Clinical Fractionation (e.g., 2 Gy x 15 fractions vs single acute 30 Gy):
 *      gives normal tissues (low alpha/beta = 3 Gy) 24 h between fractions to repair sublethal damage,
 *      dramatically widening the therapeutic window!
 */
public final class RadiobiologyLetSimulator {
    private RadiobiologyLetSimulator() {}

    public enum RadiationBeam {
        GAMMA_XRAY("gamma_xray", 0.3, 1.0, 2.9, 0.28, 0.032),
        PROTON_BRAGG("proton_bragg", 12.0, 1.15, 2.5, 0.35, 0.030),
        CARBON12_ION("carbon12_ion", 85.0, 3.1, 1.35, 0.92, 0.025),
        ALPHA_225AC("alpha_225ac", 140.0, 4.2, 1.15, 1.25, 0.015);

        public final String id;
        public final double letKeVPerUm;
        public final double rbe;
        public final double oer;
        public final double alphaTumor;
        public final double betaTumor;

        RadiationBeam(String id, double letKeVPerUm, double rbe, double oer, double alphaTumor, double betaTumor) {
            this.id = id;
            this.letKeVPerUm = letKeVPerUm;
            this.rbe = rbe;
            this.oer = oer;
            this.alphaTumor = alphaTumor;
            this.betaTumor = betaTumor;
        }
    }

    public record BioInput(
            RadiationBeam beam,
            boolean hypoxicTumorCore,
            boolean fractionated2Gy,
            boolean repairWait24h,
            boolean monumentalScale
    ) {}

    public record BioResult(
            double letKeVPerUm,
            double rbe,
            double effectiveOer,
            double tumorSurvivalLog10,
            double healthySurvivalPct,
            boolean therapeuticWindowPassed,
            String statusCode,
            double[] survivalCurve20
    ) {}

    public static BioResult evaluate(BioInput in) {
        var b = in.beam();
        double oerFactor = in.hypoxicTumorCore() ? b.oer : 1.0;
        double totalDoseGy = 10.0;
        int fractions = in.fractionated2Gy() ? 5 : 1; // 5 x 2 Gy vs 1 x 10 Gy acute
        double dPerFrac = totalDoseGy / fractions;

        // Effective tumor alpha/beta divided by OER in hypoxic core (low-LET X-rays lose huge potency!)
        double aT = b.alphaTumor / oerFactor;
        double bT = b.betaTumor / (oerFactor * oerFactor);
        double repairMult = (in.fractionated2Gy() && in.repairWait24h()) ? 1.0 : fractions; // Without 24h wait, sublethal damage adds up!
        double tumorExponent = fractions * (aT * dPerFrac + bT * dPerFrac * dPerFrac * (repairMult / fractions));
        if (in.monumentalScale()) tumorExponent *= 1.08;
        double tumorLog10 = -tumorExponent / Math.log(10.0);

        // Healthy tissue receives 30% exit/entrance dose for charged Bragg beams vs 70% for X-rays!
        double healthyDoseFrac = (b == RadiationBeam.GAMMA_XRAY) ? 0.70 : 0.25;
        double dH = dPerFrac * healthyDoseFrac;
        // Normal tissue has low alpha/beta (~3 Gy -> strong quadratic repair benefit from fractionation!)
        double aH = 0.14;
        double bH = 0.048;
        double healthyExp = fractions * (aH * dH + bH * dH * dH * (in.repairWait24h() ? 1.0 : fractions));
        double healthyPct = Math.clamp(Math.exp(-healthyExp) * 100.0, 0.1, 100.0);

        // 20-point log10 survival curve from 0 to 10 Gy (normalized 0..1 where 1.0 = 100% survival, 0.05 = 10^-5 kill!)
        double[] curve = new double[20];
        for (int i = 0; i < 20; i++) {
            double d = (i + 1) * 0.5;
            double expVal = aT * d + bT * d * d;
            double logS = -expVal / Math.log(10.0);
            curve[i] = Math.clamp(1.0 + logS / 5.0, 0.04, 1.0);
        }

        boolean goodKill = tumorLog10 <= -2.0; // >= 99% tumor sterilization
        boolean healthySafe = healthyPct >= 55.0;
        boolean ok = goodKill && healthySafe;

        String status;
        if (in.hypoxicTumorCore() && !goodKill) status = "hypoxic_tumor_radioresistant";
        else if (!healthySafe) status = "normal_tissue_toxicity";
        else if (b == RadiationBeam.CARBON12_ION || b == RadiationBeam.ALPHA_225AC) status = "high_let_hypoxia_conquered";
        else status = "fractionated_window_optimal";

        return new BioResult(b.letKeVPerUm, b.rbe, b.oer, tumorLog10, healthyPct, ok, status, curve);
    }
}
