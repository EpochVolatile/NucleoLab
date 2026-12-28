package com.nucleolab.physics.quantum;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java 1957 Chien-Shiung Wu (吴健雄) Cobalt-60 Parity Violation Cryostat Kernel (13.0.0, WP-100 — Lee & Yang 1957 Nobel):
 * Cools Co-60 (J = 5) in a CMN crystal via adiabatic demagnetization down to 10 mK (0.01 K) inside a polarizing solenoid:
 *   I(θ) = 1 + A * (v/c) * P * cos(θ), where A = -1 for Co-60 (5+ -> 4+ Gamow-Teller β- decay)!
 * Proves that β- electrons emit preferentially OPPOSITE to the nuclear spin vector J:
 * reversing magnetic field polarity (B ↑ -> B ↓) cleanly reverses the top/bottom beta counter asymmetry while
 * the isotropic 1173 / 1332 keV gamma rays stay symmetric — proving Nature violates mirror parity in the weak force!
 */
public final class WuParitySimulator {
    private WuParitySimulator() {}

    public record WuInput(
            boolean hasCo60Source,
            double temperatureKelvin, // 0.01 K (10 mK) adiabatic demag vs 4.2 K or 77 K (unpolarized!)
            int fieldPolarity,        // +1 = B Up (+z), -1 = B Down (-z), 0 = Field Off
            boolean monumental1to1
    ) {}

    public record WuResult(
            double nuclearPolarizationP,    // [0..0.85] Brillouin polarization P ≈ tanh(μB / kT)
            double betaCountAlongSpin,      // Normalized count rate along +z detector
            double betaCountOppositeSpin,   // Normalized count rate along -z detector
            double gammaSymmetryRatio,      // ~1.00 isotropic thermometer confirming parity is conserved in EM!
            double measuredAsymmetryPct,    // (Down - Up)/(Down + Up) * 100%, flips sign with B!
            boolean parityViolationProven,
            String statusKey
    ) {}

    public static WuResult evaluate(WuInput in) {
        requireFinite(in.temperatureKelvin());
        if (!in.hasCo60Source()) {
            return new WuResult(0.0, 0.0, 0.0, 1.0, 0.0, false, "q13_wu_load_co60_source");
        }
        double tK = Math.clamp(in.temperatureKelvin(), 0.005, 300.0);
        if (in.fieldPolarity() == 0) {
            return new WuResult(0.0, 1000.0, 1000.0, 1.0, 0.0, false, "q13_wu_enable_polarizing_solenoid");
        }
        // Nuclear magnetic polarization P ≈ tanh(0.0085 / T_K) -> ~0.69 at 10 mK, ~0.002 at 4.2 K!
        double pol = Math.tanh(0.0085 / tK) * (in.monumental1to1() ? 1.08 : 1.0);
        pol = Math.min(0.88, pol);
        if (tK > 0.08) {
            return new WuResult(pol, 1000.0, 1000.0, 1.0, 0.0, false, "q13_wu_cool_to_10mk_adiabatic_demag");
        }
        double vOverC = 0.65; // Co-60 β- electrons (E_max = 318 keV -> v/c ≈ 0.65)
        int sign = in.fieldPolarity() > 0 ? 1 : -1;
        // A = -1: electrons prefer direction OPPOSITE to spin J!
        double rateUp = 1000.0 * (1.0 - sign * vOverC * pol);
        double rateDown = 1000.0 * (1.0 + sign * vOverC * pol);
        double asymPct = ((rateDown - rateUp) / (rateDown + rateUp)) * 100.0;
        String key = sign > 0 ? "q13_wu_parity_violated_b_up_betas_down" : "q13_wu_parity_violated_b_down_betas_up";
        return new WuResult(pol, rateUp, rateDown, 1.00, asymPct, true, key);
    }
}
