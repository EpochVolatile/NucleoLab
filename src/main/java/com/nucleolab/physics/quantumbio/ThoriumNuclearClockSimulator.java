package com.nucleolab.physics.quantumbio;

/**
 * Pure-Java Thorium-229 (8.3557 eV, 148.38 nm) VUV Solid-State Nuclear Optical Clock Simulator (21.0.0):
 *  - Modeled on the landmark 2024 PTB / TU Wien / JILA VUV frequency-comb laser excitation of 229mTh in CaF2:
 *    * Unique across all ~3,300 known nuclides: 229Th possesses a nuclear isomer excited state at only 8.3557 eV
 *      (lambda = 148.3821 nm vacuum ultraviolet — 100,000x lower than typical MeV nuclear gamma transitions!).
 *    * Direct VUV frequency-comb interrogation of 10^14 doped 229Th nuclei inside transparent CaF2 crystal yields:
 *        - Fractional clock stability approaching 10^-19 (losing < 1 second over 300 billion years!)
 *        - 100x stronger shielding against stray electromagnetic blackbody perturbations than atomic electron shells
 *        - Sensitivity to 1-millimeter gravitational redshift & potential drifts in fine-structure constant alpha!
 *    * Requires: 148.38 nm VUV Frequency Comb + UHV Vacuum Chamber (air O2 absorbs 148 nm VUV immediately!)
 *      + CaF2 Wide-Bandgap Crystal Host (12 eV bandgap transparent at 8.36 eV) + Cryo Thermal Lock (150 K)!
 */
public final class ThoriumNuclearClockSimulator {
    private ThoriumNuclearClockSimulator() {}

    public static final double ISOMER_ENERGY_EV = 8.355733;
    public static final double LASER_WAVELENGTH_NM = 148.3821;

    public enum ClockReference {
        CESIUM_MICROWAVE("cesium_microwave", 15.8),   // 9.19 GHz SI second (~10^-16)
        STRONTIUM_OPTICAL("strontium_optical", 18.2), // 429 THz atomic lattice (~10^-18)
        THORIUM229_NUCLEAR("thorium229_nuclear", 19.3); // 2,020 THz nuclear isomer (~10^-19.3!)

        public final String id;
        public final double stabilityNegLog10;

        ClockReference(String id, double stabilityNegLog10) {
            this.id = id;
            this.stabilityNegLog10 = stabilityNegLog10;
        }
    }

    public record ClockInput(
            ClockReference reference,
            boolean vuvComb148nmOn,
            boolean uhvChamberOn,
            boolean caf2CrystalHost,
            boolean cryoLock150K,
            boolean monumentalScale
    ) {}

    public record ClockResult(
            double transitionEnergyEv,
            double wavelengthNm,
            double stabilityNegLog10,
            double gravityHeightMm,
            boolean nuclearLockAchieved,
            String statusCode,
            double[] combResonance20
    ) {}

    public static ClockResult evaluate(ClockInput in) {
        boolean isNuclear = in.reference() == ClockReference.THORIUM229_NUCLEAR;
        double stab = in.reference().stabilityNegLog10;
        if (isNuclear) {
            if (!in.uhvChamberOn()) stab = 11.0;        // Air oxygen absorbs 148.38 nm VUV in 1 mm!
            else if (!in.caf2CrystalHost()) stab = 12.5; // Glass/quartz opaque below 160 nm!
            else if (!in.vuvComb148nmOn()) stab = 13.0;  // Must bridge 2,020 THz optical frequency comb!
            else if (!in.cryoLock150K()) stab = 17.4;    // Thermal crystal phonon broadening!
            else if (in.monumentalScale()) stab = 19.6;  // Full cavity-enhanced VUV comb -> 10^-19.6!
        }

        // Gravitational redshift sensitivity: df/f = g * dh / c^2 -> 1e-16/m = 1e-19/mm!
        double heightMm = Math.clamp(Math.pow(10.0, 19.0 - stab), 0.25, 10_000.0);

        // 20-bin VUV frequency-comb nuclear quadrupole quintet resonance trace centered at bin 10 (148.3821 nm)
        double[] trace = new double[20];
        boolean sharp = isNuclear && in.vuvComb148nmOn() && in.uhvChamberOn() && in.caf2CrystalHost();
        for (int i = 0; i < 20; i++) {
            double d = i - 10.0;
            if (!isNuclear) {
                // Atomic optical/microwave broader reference line
                trace[i] = Math.clamp(0.10 + 0.72 * Math.exp(-0.22 * d * d), 0.05, 1.0);
            } else if (!sharp) {
                trace[i] = 0.08 + 0.04 * (i % 2);
            } else {
                // Iconic 5-line nuclear electric-quadrupole splitting in CaF2 (sharper with cryo 150 K!)
                double w = in.cryoLock150K() ? 0.55 : 1.45;
                double q = Math.exp(-Math.pow((d) / w, 2.0)) * 0.94
                        + Math.exp(-Math.pow((d - 3.0) / w, 2.0)) * 0.65
                        + Math.exp(-Math.pow((d + 3.0) / w, 2.0)) * 0.65
                        + Math.exp(-Math.pow((d - 6.0) / w, 2.0)) * 0.42
                        + Math.exp(-Math.pow((d + 6.0) / w, 2.0)) * 0.42;
                trace[i] = Math.clamp(0.05 + q, 0.05, 1.0);
            }
        }

        boolean locked = isNuclear && in.vuvComb148nmOn() && in.uhvChamberOn()
                && in.caf2CrystalHost() && in.cryoLock150K() && stab >= 19.0;
        String status;
        if (!isNuclear) status = "atomic_clock_baseline";
        else if (!in.uhvChamberOn()) status = "air_absorbs_148nm_vuv";
        else if (!in.caf2CrystalHost()) status = "opaque_host_need_caf2";
        else if (!in.vuvComb148nmOn()) status = "enable_148nm_vuv_comb";
        else if (!in.cryoLock150K()) status = "phonon_broadening_cool_150k";
        else status = "th229_nuclear_clock_locked";

        return new ClockResult(ISOMER_ENERGY_EV, LASER_WAVELENGTH_NM, stab, heightMm, locked, status, trace);
    }
}
