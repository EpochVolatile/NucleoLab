package com.nucleolab.physics.fusion;

/** Triple product is expressed in 10^20 keV s / m^3. Beta ratio is the fraction of the teaching limit. */
public record TokamakState(double temperatureKeV, double density1e20m3, double confinementTimeS,
                           double tripleProduct, double fusionPowerMW, double inputPowerMW, double gainQ,
                           double betaRatio, double plasmaGlow, boolean ignited, boolean disruptionLatched,
                           String statusCode) {
    public static final TokamakState COLD = new TokamakState(0, 0, 0, 0, 0, 0, 0, 0, 0, false, false, "idle");

    public static TokamakState cold() { return COLD; }
    public boolean breakeven() { return !disruptionLatched && gainQ >= 1; }
}
