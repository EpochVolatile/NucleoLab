package com.nucleolab.physics.quantum;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java 7-Tesla Cryogenic Penning Trap Mass Spectrometer Kernel (13.0.0, WP-100 — Dehmelt/Paul 1989 Nobel, ISOLTRAP & BASE):
 * Confines single exotic ions via axial B-field + hyperbolic electrostatic quadrupole (V0), measuring cyclotron
 * frequency f_c = q*B / (2π*m) to 10^-9 precision to weigh nuclear mass defect Δm = B/c², Li-11 2-neutron halo,
 * doubly-magic Sn-132 shell closure, and Proton vs Antiproton CPT charge-to-mass symmetry!
 */
public final class PenningTrapSimulator {
    private PenningTrapSimulator() {}

    public enum TrappedIon {
        LI11_HALO("li11_halo", 11.04372, 1, 3.12),       // 2-neutron halo radius 3.12 fm (~Pb-208 size!)
        SN132_DOUBLY_MAGIC("sn132_magic", 131.93906, 10, 4.71), // Z=50, N=82 doubly magic binding jump
        ANTIPROTON_CPT("antiproton_cpt", 1.007276, 1, 0.84);    // BASE @ CERN p vs p-bar CPT symmetry

        public final String id;
        public final double atomicMassU;
        public final int chargeQ;
        public final double rmsRadiusFm;

        TrappedIon(String id, double atomicMassU, int chargeQ, double rmsRadiusFm) {
            this.id = id;
            this.atomicMassU = atomicMassU;
            this.chargeQ = chargeQ;
            this.rmsRadiusFm = rmsRadiusFm;
        }
    }

    public record TrapInput(
            TrappedIon ion,
            double magneticFieldT,   // 7.0 T superconducting solenoid
            boolean quadrupoleV0On,  // Hyperbolic electrostatic axial confinement
            boolean uhvCryoVacuumOn, // <10^-11 mbar prevents charge exchange
            double rfDetuneHz,       // 0.0 Hz = exact cyclotron resonance dip!
            boolean monumental1to1
    ) {}

    public record TrapResult(
            double cyclotronFreqMHz,
            double relativePrecisionPpb,
            double tofDipFraction,
            boolean massDefectMeasured,
            String statusKey
    ) {}

    public static TrapResult evaluate(TrapInput in) {
        requireFinite(in.magneticFieldT(), in.rfDetuneHz());
        if (!in.uhvCryoVacuumOn()) {
            return new TrapResult(0.0, 999_999.0, 0.0, false, "q13_penning_uhv_vacuum_required");
        }
        if (!in.quadrupoleV0On()) {
            return new TrapResult(0.0, 999_999.0, 0.0, false, "q13_penning_axial_quadrupole_off_ion_escaped");
        }
        double b = Math.clamp(in.magneticFieldT(), 0.0, 12.0);
        if (b < 3.0) {
            return new TrapResult(0.0, 999_999.0, 0.0, false, "q13_penning_raise_magnet_to_7t");
        }
        // CODATA 2022. The tabulated masses are in unified atomic mass units.
        double hzPerTesla = 1.602176634e-19 / (2 * Math.PI * 1.66053906892e-27);
        double fcMHz = hzPerTesla * 1e-6 * (in.ion().chargeQ / in.ion().atomicMassU) * b;
        double detune = Math.abs(in.rfDetuneHz());
        double gammaHz = in.monumental1to1() ? 1.5 : 3.5;
        double dip = 1.0 / (1.0 + Math.pow(detune / gammaHz, 2.0));
        double ppb = (in.monumental1to1() ? 0.8 : 4.5) * (1.0 + detune * 2.0);
        if (detune > 5.0) {
            return new TrapResult(fcMHz, ppb, dip, false, "q13_penning_tune_rf_to_cyclotron_resonance");
        }
        String okKey = switch (in.ion()) {
            case LI11_HALO -> "q13_penning_li11_neutron_halo_weighed";
            case SN132_DOUBLY_MAGIC -> "q13_penning_sn132_shell_closure_weighed";
            case ANTIPROTON_CPT -> "q13_penning_antiproton_cpt_symmetry_verified";
        };
        return new TrapResult(fcMHz, ppb, dip, true, okKey);
    }
}
