package com.nucleolab.physics.megascience;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Synchrotron Radiation Light Source & XFEL Kernel (SSRF Shanghai / HEPS Beijing / LCLS XFEL):
 *  - Multi-GeV electron storage ring + Periodic Halbach Undulator (coherent sharp harmonics, K ~ 1.2)
 *    vs Wiggler (broad continuum, K ~ 8) + Si(111) Double-Crystal Bragg Monochromator!
 */
public final class SynchrotronLightSimulator {
    public static final double SI111_D_ANGSTROM = 3.1356;

    private SynchrotronLightSimulator() {}

    public enum InsertionDevice { UNDULATOR, WIGGLER, XFEL_SASE }

    public record LightSourceInput(
            double electronEnergyGeV,
            InsertionDevice device,
            boolean undulatorArrayInstalled,
            double braggAngleDeg,
            boolean monochromatorAligned
    ) {}

    public record LightSourceResult(
            double photonEnergyKeV,
            double brillianceLog10,
            double deflectionParamK,
            boolean crystalStructureResolved,
            String statusCode
    ) {}

    /** Accelerated classroom fill. 300 mA at injection, e-folding time 1200 seconds. */
    public static double storedCurrentMa(long ticks) {
        return 300*Math.exp(-Math.max(0L,ticks)/24000.0);
    }

    public static LightSourceResult evaluate(LightSourceInput in) {
        requireFinite(in.electronEnergyGeV(), in.braggAngleDeg());
        if (!in.undulatorArrayInstalled()) {
            return new LightSourceResult(0, 12.0, 0, false, "ssrf_missing_undulator_array");
        }
        double eGeV = Math.max(1.5, Math.min(12.0, in.electronEnergyGeV()));
        double thetaRad = Math.toRadians(Math.max(4.0, Math.min(60.0, in.braggAngleDeg())));
        // Bragg law: E [keV] = 12.3984 / (2 * d_Si111 * sin(theta))
        double eKeV = 12.3984 / (2.0 * SI111_D_ANGSTROM * Math.sin(thetaRad));
        double k = switch (in.device()) {
            case UNDULATOR -> 1.25;
            case WIGGLER -> 8.2;
            case XFEL_SASE -> 2.1;
        };
        double logBrilliance = switch (in.device()) {
            case UNDULATOR -> 19.5 + 0.6 * Math.log10(eGeV);
            case WIGGLER -> 16.4 + 0.4 * Math.log10(eGeV);
            case XFEL_SASE -> 32.8 + 0.3 * Math.log10(eGeV);
        };
        if (!in.monochromatorAligned()) {
            return new LightSourceResult(eKeV, logBrilliance - 4.0, k, false, "ssrf_si111_monochromator_misaligned");
        }
        boolean ok = eGeV >= 3.0 && in.device() != InsertionDevice.WIGGLER;
        String status = in.device() == InsertionDevice.WIGGLER ? "ssrf_wiggler_broad_continuum_switch_undulator"
                : in.device() == InsertionDevice.XFEL_SASE ? "xfel_sase_femtosecond_coherent_locked"
                : "ssrf_heps_undulator_bragg_locked";
        return new LightSourceResult(eKeV, logBrilliance, k, ok, status);
    }
}
