package com.nucleolab.physics.precision;

/**
 * Pure-Java Cold-Neutron Scattering & Supermirror Optics Kernel (SANS / Bragg Diffractometer):
 *  - Exact thermal/cold neutron de Broglie wavelength: lambda = h / sqrt(2 m_n k_B T)
 *    * 300 K Thermal -> ~1.78 Angstrom (crystal lattice spacing!)
 *    * 20 K Cold Liquid-H2 -> ~6.90 Angstrom (proteins, polymers, battery SEI nanostructures!)
 *  - Ni-58/Ti Supermirror Guide (m = 4 vs plain Ni m = 1): 4x wider critical reflection angle -> 16x solid-angle flux gain!
 *  - Demonstrates WHY neutrons see light Hydrogen/Lithium nuclei & magnetic spins cleanly where X-rays are blind!
 */
public final class NeutronOpticsSimulator {
    private NeutronOpticsSimulator() {}

    public enum SampleTarget {
        HYDROGEN_ENZYME("enzyme_h", 6.2, true),       // Needs Cold 20 K neutrons (~6.9 A) to locate H-bonds non-destructively!
        LI_ION_BATTERY("li_battery", 2.1, false),     // Thermal/Cold neutrons penetrate Al casing & image Li-6/Li-7 transport!
        SUPERCONDUCTOR_SPIN("mag_spin", 4.5, true);   // Polarized neutron spin-echo resolves Cooper-pair / flux-vortex magnetism!

        public final String id;
        public final double featureSizeAngstrom;
        public final boolean needsColdNeutrons;

        SampleTarget(String id, double featureSizeAngstrom, boolean needsColdNeutrons) {
            this.id = id;
            this.featureSizeAngstrom = featureSizeAngstrom;
            this.needsColdNeutrons = needsColdNeutrons;
        }
    }

    public record OpticsInput(
            SampleTarget sample,
            int moderatorTempK,        // 300 K (Thermal) vs 20 K (Cold Liquid-H2)
            boolean ni58SupermirrorM4, // m=4 Ni-58/Ti supermirror guide vs uncoated m=1 tube
            boolean spinPolarizerOn,   // He-3 / supermirror spin polarizer for magnetic vortex contrast
            boolean monumentalOneToOne
    ) {}

    public record OpticsResult(
            double deBroglieAngstrom,
            double criticalAngleMrad,
            double guideFluxGain,
            double hydrogenContrastRatio,
            boolean braggPeakResolved,
            boolean spinContrastLocked,
            double[] diffractionRing24,
            String statusCode
    ) {}

    public static OpticsResult evaluate(OpticsInput in) {
        int tempK = Math.clamp(in.moderatorTempK(), 15, 400);
        // Exact thermal de Broglie wavelength: lambda(A) = 30.81 / sqrt(T_K)
        double lambdaA = 30.81 / Math.sqrt(tempK);
        // Ni-58 critical reflection angle: theta_c(mrad) = 1.73 * m * lambda(A)
        int m = in.ni58SupermirrorM4() ? 4 : 1;
        double thetaMrad = 1.73 * m * lambdaA;
        double fluxGain = (m * m) * (in.monumentalOneToOne() ? 1.5 : 1.0);

        boolean coldEnough = !in.sample().needsColdNeutrons || tempK <= 35;
        boolean spinOk = in.sample() != SampleTarget.SUPERCONDUCTOR_SPIN || in.spinPolarizerOn();
        boolean resolved = in.ni58SupermirrorM4() && coldEnough && spinOk;
        double hContrast = resolved ? (in.sample() == SampleTarget.HYDROGEN_ENZYME ? 48.0 : 32.0) : 3.2;

        double[] pattern = new double[24];
        double qPeak = Math.clamp(0.28 + 0.55 / Math.max(1.0, in.sample().featureSizeAngstrom * 0.25), 0.25, 0.80);
        for (int i = 0; i < 24; i++) {
            double q = i / 23.0;
            double bg = 0.08 * Math.exp(-q * 2.2);
            double peak1 = (resolved ? 0.90 : 0.20) * Math.exp(-Math.pow((q - qPeak) / (resolved ? 0.055 : 0.14), 2));
            double peak2 = (resolved ? 0.45 : 0.08) * Math.exp(-Math.pow((q - Math.min(0.92, qPeak * 1.45)) / 0.06, 2));
            pattern[i] = Math.clamp(bg + peak1 + peak2, 0.03, 1.0);
        }

        String status;
        if (!in.ni58SupermirrorM4()) {
            status = "p17_sans_install_ni58_m4_supermirror";
        } else if (!coldEnough) {
            status = "p17_sans_cool_moderator_to_20k_cold";
        } else if (!spinOk) {
            status = "p17_sans_enable_spin_polarizer_for_magnetism";
        } else {
            status = switch (in.sample()) {
                case HYDROGEN_ENZYME -> "p17_sans_enzyme_hydrogen_bonds_resolved";
                case LI_ION_BATTERY -> "p17_sans_lithium_battery_operando_imaged";
                case SUPERCONDUCTOR_SPIN -> "p17_sans_magnetic_vortex_lattice_locked";
            };
        }

        return new OpticsResult(lambdaA, thetaMrad, fluxGain, hContrast, resolved, spinOk && resolved, pattern, status);
    }
}
