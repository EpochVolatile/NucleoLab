package com.nucleolab.physics.accelerator;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Dual-Route Medical & Industrial Isotope Production + Lead Hot Cell Radiochemistry Kernel:
 *  Route A (Reactor Neutron-Rich): Pneumatic Rabbit Port producing Mo-99, I-131, Lu-177, Co-60, Pu-238.
 *  Route B (Accelerator Charged-Particle): High-Current Target Station producing F-18, C-11, Ga-68, At-211, Ac-225
 *          with real beam heat-flux (W/cm^2) target-window burn-through interlock!
 *  Downstream: Lead-Glass Negative-Pressure HEPA Hot Cell -> chemical separation + 6.0.0 QC -> clinical vials!
 */
public final class IsotopeProductionSimulator {
    private IsotopeProductionSimulator() {}

    public enum ProductionRoute { REACTOR_NEUTRON, ACCELERATOR_BEAM }

    public enum TargetRecipe {
        MO99_FISSION("mo99", ProductionRoute.REACTOR_NEUTRON, 0.0, 400.0, "U-235(n,f)Mo-99"),
        I131_TE("i131", ProductionRoute.REACTOR_NEUTRON, 0.0, 280.0, "Te-130(n,γ)Te-131→I-131"),
        LU177_YB("lu177", ProductionRoute.REACTOR_NEUTRON, 0.0, 360.0, "Yb-176(n,γ)Yb-177→Lu-177 (n.c.a.)"),
        PU238_NP("pu238", ProductionRoute.REACTOR_NEUTRON, 0.0, 120.0, "Np-237(n,γ)Np-238→Pu-238"),
        F18_O18("f18", ProductionRoute.ACCELERATOR_BEAM, 14.0, 520.0, "O-18(p,n)F-18 [Liquid H₂¹⁸O]"),
        C11_N14("c11", ProductionRoute.ACCELERATOR_BEAM, 12.0, 440.0, "N-14(p,α)C-11 [20 min Gas Target]"),
        GA68_ZN68("ga68", ProductionRoute.ACCELERATOR_BEAM, 13.0, 390.0, "Zn-68(p,n)Ga-68 [PET Theranostic]"),
        AT211_BI209("at211", ProductionRoute.ACCELERATOR_BEAM, 28.0, 220.0, "Bi-209(α,2n)At-211 [Alpha TAT!]");

        public final String nuclideId;
        public final ProductionRoute route;
        public final double thresholdMeV;
        public final double nominalYieldMBq;
        public final String reactionLabel;

        TargetRecipe(String nuclideId, ProductionRoute route, double thresholdMeV, double nominalYieldMBq, String reactionLabel) {
            this.nuclideId = nuclideId;
            this.route = route;
            this.thresholdMeV = thresholdMeV;
            this.nominalYieldMBq = nominalYieldMBq;
            this.reactionLabel = reactionLabel;
        }
    }

    public record TargetIrradiationInput(
            TargetRecipe recipe,
            double beamEnergyMeV,
            double beamCurrentMicroA,
            boolean waterHeliumCoolingOn,
            boolean rabbitFluxAvailable
    ) {}

    public record TargetIrradiationResult(
            double targetHeatFluxWcm2,
            double producedActivityMBq,
            boolean windowBurnThroughFault,
            boolean irradiationSuccess,
            String statusCode
    ) {}

    public record HotCellInput(
            String rawNuclideId,
            double rawActivityMBq,
            boolean negativePressureHepaOn,
            boolean leadGlassShieldClosed,
            boolean chromatographyColumnLoaded,
            boolean qcCertificateVerified
    ) {}

    public record HotCellResult(
            double radiochemicalPurityPct,
            double radionuclidicPurityPct,
            double finalVialActivityMBq,
            boolean aerosolContainmentFault,
            boolean clinicalReleaseApproved,
            String statusCode
    ) {}

    public static TargetIrradiationResult evaluateIrradiation(TargetIrradiationInput in) {
        requireFinite(in.beamEnergyMeV(), in.beamCurrentMicroA());
        if (in.recipe().route == ProductionRoute.REACTOR_NEUTRON) {
            if (!in.rabbitFluxAvailable()) {
                return new TargetIrradiationResult(0.0, 0.0, false, false, "rabbit_need_neutron_flux");
            }
            if (!in.waterHeliumCoolingOn()) {
                return new TargetIrradiationResult(480.0, 0.0, true, false, "target_overheat_cooling_required");
            }
            return new TargetIrradiationResult(85.0, in.recipe().nominalYieldMBq, false, true, "reactor_rabbit_target_ready");
        }

        // ACCELERATOR_BEAM route
        double e = Math.max(1.0, Math.min(250.0, in.beamEnergyMeV()));
        double iUa = Math.max(5.0, Math.min(250.0, in.beamCurrentMicroA()));
        // Beam power on 1.0 cm^2 Havar target window: P = E[MeV] * I[uA] = Watts!
        double heatFluxWcm2 = e * iUa;
        double limit = in.waterHeliumCoolingOn() ? 2200.0 : 180.0;
        if (heatFluxWcm2 > limit) {
            return new TargetIrradiationResult(heatFluxWcm2, 0.0, true, false,
                    in.waterHeliumCoolingOn() ? "accel_target_current_too_high_burnthrough"
                            : "accel_target_window_burnthrough_no_cooling");
        }
        if (e < in.recipe().thresholdMeV) {
            return new TargetIrradiationResult(heatFluxWcm2, 0.0, false, false, "accel_beam_below_reaction_threshold");
        }
        double scale = Math.min(1.8, (iUa / 50.0) * (e / Math.max(10.0, in.recipe().thresholdMeV)));
        return new TargetIrradiationResult(heatFluxWcm2, in.recipe().nominalYieldMBq * scale, false, true,
                "accel_target_irradiated_ready");
    }

    public static HotCellResult evaluateHotCell(HotCellInput in) {
        if (!(in.rawActivityMBq() > 0) || !Double.isFinite(in.rawActivityMBq()))
            return new HotCellResult(0, 0, 0, false, false, "hotcell_invalid_activity");
        if (!in.negativePressureHepaOn()) {
            return new HotCellResult(0.0, 0.0, 0.0, true, false, "hotcell_positive_pressure_aerosol_lockout");
        }
        if (!in.leadGlassShieldClosed()) {
            return new HotCellResult(0.0, 0.0, 0.0, true, false, "hotcell_lead_shield_interlock_open");
        }
        if (!in.chromatographyColumnLoaded()) {
            return new HotCellResult(62.0, 74.0, in.rawActivityMBq * 0.4, false, false,
                    "hotcell_missing_ion_exchange_column");
        }
        double rcp = 98.4;
        double rnp = 99.7;
        double outAct = in.rawActivityMBq * 0.82; // Chemical recovery + decay during synthesis
        if (!in.qcCertificateVerified()) {
            return new HotCellResult(rcp, rnp, outAct, false, false, "hotcell_awaiting_qc_release");
        }
        return new HotCellResult(rcp, rnp, outAct, false, true, "hotcell_clinical_radiopharm_released");
    }
}
