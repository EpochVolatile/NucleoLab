package com.nucleolab.physics.oncology;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;

/** Water-equivalent depth-dose and a two-compartment capture demonstration.
 * Legacy instrumentation and clinical reports share these same curves. */
public final class BeamModels {
    private BeamModels() {}

    public static BraggResult evaluateBraggPeak(BraggInput in) {
        requireFinite(in.tumorDepthCm(), in.beamEnergyMeVPerU());
        double[] curve = new double[30];
        double tumor = Math.max(4.0, Math.min(24.0, in.tumorDepthCm()));
        if (in.modality() == BeamModality.XRAY_6MV) {
            for (int cm = 0; cm < 30; cm++) {
                double d = cm + 0.5;
                // Buildup peaking at 1.5 cm then exponential attenuation (high entrance & non-zero exit dose!)
                double buildup = 1.0 - Math.exp(-d / 0.55);
                curve[cm] = 100.0 * buildup * Math.exp(-0.045 * Math.max(0.0, d - 1.5));
            }
            double ent = curve[1];
            double tum = curve[Math.min(29, (int) Math.round(tumor))];
            double exit = curve[Math.min(29, (int) Math.round(tumor) + 4)];
            return new BraggResult(curve, ent, tum, exit, 1.5, tum / Math.max(1.0, ent),
                    false, "xray_high_entrance_and_exit_dose");
        }

        // Proton (70-220 MeV -> 4-30 cm range) or Carbon-12 (150-400 MeV/u -> 4-27 cm range)
        double rangeCm = in.modality() == BeamModality.PROTON_BRAGG
                ? Math.max(3.0, Math.min(28.0, 0.0022 * Math.pow(Math.max(50.0, in.beamEnergyMeVPerU()), 1.77)))
                : Math.max(3.0, Math.min(28.0, 0.00058 * Math.pow(Math.max(100.0, in.beamEnergyMeVPerU()), 1.78)));
        double sigma = in.sobpModulatorOn() ? 1.8 : 0.75;
        for (int cm = 0; cm < 30; cm++) {
            double d = cm + 0.5;
            if (d <= rangeCm + 1.5) {
                double plateau = 24.0 + 10.0 * (d / Math.max(1.0, rangeCm));
                double peak = 76.0 * Math.exp(-0.5 * Math.pow((d - rangeCm) / sigma, 2.0));
                double over = Math.max(0.0, d - (rangeCm + 0.35));
                double cutoff = over > 0.0 ? Math.exp(-Math.pow(over / 0.55, 2.0)) : 1.0;
                curve[cm] = Math.min(100.0, (plateau + peak) * cutoff);
            } else {
                // Zero exit dose for protons; tiny ~4% fragmentation tail for Carbon-12!
                curve[cm] = in.modality() == BeamModality.CARBON12_BRAGG ? 4.5 * Math.exp(-(d - rangeCm) * 0.2) : 0.0;
            }
        }
        double ent = curve[1];
        int tumIdx = Math.max(0, Math.min(29, (int) Math.round(tumor - 0.5)));
        double tum = Math.max(curve[tumIdx], tumIdx + 1 < 30 ? curve[tumIdx + 1] : 0.0);
        double exit = curve[Math.min(29, tumIdx + 4)];
        boolean onTarget = Math.abs(rangeCm - tumor) <= 1.8 && tum >= 78.0;
        double ratio = tum / Math.max(1.0, ent);
        String status = !onTarget ? "bragg_peak_depth_mismatch_tune_energy"
                : in.modality() == BeamModality.CARBON12_BRAGG ? "carbon12_high_rbe_bragg_locked"
                : "proton_bragg_peak_zero_exit_locked";
        return new BraggResult(curve, ent, tum, exit, rangeCm, ratio, onTarget, status);
    }

    public static BnctResult evaluateBnct(BnctInput in) {
        requireFinite(in.tumorBoronPpm());
        if (!in.bpaBoronDrugInfused() || in.tumorBoronPpm() < 20.0) {
            return new BnctResult(4.5, 4.2, 1.07, false, "bnct_missing_b10_tumor_uptake");
        }
        if (!in.epithermalBeamFilterOn()) {
            // Unfiltered fast neutrons damage healthy entrance tissue via proton recoil!
            return new BnctResult(36.0, 26.0, 1.38, false, "bnct_fast_neutron_healthy_overdose");
        }
        double tumorDose = 12.0 + in.tumorBoronPpm() * 0.95; // 10B(n,alpha)7Li 2.31 MeV single-cell range (<9 um)
        double healthyDose = 8.2; // 3.5:1 tumor-to-blood BPA ratio keeps healthy dose low!
        double ratio = tumorDose / healthyDose;
        boolean ok = ratio >= 3.5;
        return new BnctResult(tumorDose, healthyDose, ratio, ok,
                ok ? "bnct_10b_cellular_kill_qualified" : "bnct_low_boron_concentration");
    }
}
