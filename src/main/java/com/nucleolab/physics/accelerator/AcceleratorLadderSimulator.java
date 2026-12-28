package com.nucleolab.physics.accelerator;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Realistic Accelerator Engineering Ladder & Beam-Optics Kernel:
 *  1. Tandem Van de Graaff Electrostatic Accelerator (negative ion -> MV terminal -> Carbon Stripper Foil -> (1+q)*V).
 *  2. Superconducting RF Linear Accelerator (LINAC: Ion Source -> RFQ -> DTL -> 2 K Liquid-He Nb SRF cavities).
 *  3. Isochronous Spiral-Sector Cyclotron (solving relativistic gamma = 1 + E/mc^2 phase slip via radial B(r)).
 *  4. Synchrotron Storage Ring (synchronous B(t)-f_RF(t) ramp + FODO Betatron Tune Qx/Qy resonance -> BLM Beam Dump!).
 *  5. Laser Wakefield Plasma Accelerator (LWFA, GeV/m wakefield vs 25 MV/m SRF RF breakdown limit).
 */
public final class AcceleratorLadderSimulator {
    public static final double PROTON_MASS_MEV = 938.272;

    private AcceleratorLadderSimulator() {}

    public record TandemInput(
            double terminalVoltageMV,
            int strippedChargeStateQ,
            boolean stripperFoilInstalled,
            boolean sf6InsulatingGasOk
    ) {}

    public record TandemResult(
            double outputEnergyMeV,
            boolean hvBreakdownArc,
            boolean beamExtracted,
            String statusCode
    ) {}

    public record LinacInput(
            int srfCavityCount,
            double gradientMvPerM,
            boolean liquidHe2KActive,
            boolean rfPhaseSynchronized,
            boolean superconductingNbMode
    ) {}

    public record LinacResult(
            double outputEnergyMeV,
            double relativisticBeta,
            double dtlDriftTubeSpacingCm,
            boolean rfQuenchTripped,
            boolean beamExtracted,
            String statusCode
    ) {}

    public record IsochronousCyclotronInput(
            double targetEnergyMeV,
            double centralFieldTesla,
            boolean isochronousRadialB,
            boolean spiralSectorFocusing
    ) {}

    public record IsochronousCyclotronResult(
            double achievedEnergyMeV,
            double lorentzGamma,
            double edgeFieldTesla,
            double phaseSlipDegrees,
            boolean beamExtracted,
            String statusCode
    ) {}

    public record SynchrotronInput(
            double targetEnergyGeV,
            double ringRadiusMeters,
            boolean syncRampLocked,
            double betatronTuneQ,       // Integer/half-integer (e.g. 4.0, 4.5) triggers resonance loss!
            boolean sextupoleChromaticityOn,
            boolean beamDumpArmed
    ) {}

    public record SynchrotronResult(
            double achievedEnergyGeV,
            double requiredDipoleFieldTesla,
            double beamLossFraction,
            boolean resonanceLossTrip,
            boolean beamDumpTriggered,
            boolean storedCleanly,
            String statusCode
    ) {}

    public record LwfaInput(
            double laserPowerTW,
            double plasmaDensity1e18Cm3,
            double channelLengthMm
    ) {}

    public record LwfaResult(
            double wakefieldGradientGeVPerM,
            double outputElectronEnergyGeV,
            double ratioVsSrfBreakdown,
            boolean plasmaAccelLocked,
            String statusCode
    ) {}

    public static TandemResult evaluateTandem(TandemInput in) {
        requireFinite(in.terminalVoltageMV());
        double v = Math.max(0.5, Math.min(18.0, in.terminalVoltageMV()));
        int q = Math.max(1, Math.min(8, in.strippedChargeStateQ()));
        boolean arc = !in.sf6InsulatingGasOk() && v > 3.0;
        if (arc) return new TandemResult(0.0, true, false, "tandem_hv_arc_need_sf6");
        if (!in.stripperFoilInstalled()) {
            // Without stripper foil, negative ions cannot be re-accelerated from +V terminal!
            return new TandemResult(v * 0.2, false, false, "tandem_missing_carbon_stripper_foil");
        }
        double eOut = (1.0 + q) * v;
        return new TandemResult(eOut, false, true, "tandem_stripped_beam_ready");
    }

    public static LinacResult evaluateLinac(LinacInput in) {
        requireFinite(in.gradientMvPerM());
        int cavities = Math.max(1, Math.min(40, in.srfCavityCount()));
        double grad = Math.max(2.0, Math.min(45.0, in.gradientMvPerM()));
        if (in.superconductingNbMode() && !in.liquidHe2KActive()) {
            return new LinacResult(0.0, 0.0, 0.0, true, false, "linac_srf_2k_cryo_quench");
        }
        if (in.superconductingNbMode() && grad > 35.0) {
            return new LinacResult(0.0, 0.0, 0.0, true, false, "linac_srf_surface_field_quench");
        }
        if (!in.superconductingNbMode() && grad > 15.0) {
            return new LinacResult(0.0, 0.0, 0.0, true, false, "linac_copper_rf_thermal_breakdown");
        }
        if (!in.rfPhaseSynchronized()) {
            return new LinacResult(2.0, 0.065, 3.0, false, false, "linac_rf_phase_unsynchronized");
        }
        // Effective acceleration per 1 m cavity with transit-time factor ~0.82
        double eMeV = 3.0 + cavities * grad * 0.82;
        double gamma = 1.0 + eMeV / PROTON_MASS_MEV;
        double beta = Math.sqrt(Math.max(0.0, 1.0 - 1.0 / (gamma * gamma)));
        // At 324 MHz DTL/LINAC, lambda = 92.5 cm -> drift tube pitch beta * lambda / 2
        double dtlPitchCm = beta * 92.5 * 0.5;
        return new LinacResult(eMeV, beta, dtlPitchCm, false, true,
                in.superconductingNbMode() ? "linac_2k_srf_cw_locked" : "linac_copper_pulsed_locked");
    }

    public static IsochronousCyclotronResult evaluateIsochronousCyclotron(IsochronousCyclotronInput in) {
        requireFinite(in.targetEnergyMeV(), in.centralFieldTesla());
        double target = Math.max(10.0, Math.min(250.0, in.targetEnergyMeV()));
        double b0 = Math.max(0.8, Math.min(3.0, in.centralFieldTesla()));
        double gamma = 1.0 + target / PROTON_MASS_MEV;
        if (!in.isochronousRadialB() && target > 28.0) {
            // Classical uniform-B cyclotron slips past 90 deg RF phase because relativistic mass grows by gamma!
            double slip = Math.min(180.0, (gamma - 1.0) * 1950.0);
            return new IsochronousCyclotronResult(25.0, 1.0266, b0, slip, false,
                    "cyclotron_relativistic_phase_slip_use_isochronous");
        }
        if (in.isochronousRadialB() && !in.spiralSectorFocusing()) {
            // Rising radial B(r) alone defocuses axially (n < 0) without spiral-sector AVF flutter!
            return new IsochronousCyclotronResult(target * 0.35, gamma, b0 * gamma, 18.0, false,
                    "cyclotron_vertical_defocus_need_spiral_sectors");
        }
        double bEdge = in.isochronousRadialB() ? b0 * gamma : b0;
        double slip = in.isochronousRadialB() ? 4.0 : (gamma - 1.0) * 1950.0;
        return new IsochronousCyclotronResult(target, gamma, bEdge, slip, true,
                "isochronous_avf_cyclotron_locked");
    }

    public static SynchrotronResult evaluateSynchrotron(SynchrotronInput in) {
        requireFinite(in.targetEnergyGeV(), in.ringRadiusMeters(), in.betatronTuneQ());
        double eGeV = Math.max(0.5, Math.min(100.0, in.targetEnergyGeV()));
        double rho = Math.max(4.0, Math.min(80.0, in.ringRadiusMeters()));
        double pGeVc = Math.sqrt(eGeV * eGeV + 2.0 * eGeV * (PROTON_MASS_MEV / 1000.0));
        double bTesla = pGeVc / (0.29979 * rho);

        if (!in.syncRampLocked()) {
            return new SynchrotronResult(0.0, bTesla, 0.95, true, in.beamDumpArmed(), false,
                    "synchrotron_dipole_rf_ramp_desync");
        }
        // Check proximity to integer or half-integer FODO betatron resonance (2*Q near integer)
        double frac2Q = Math.abs((2.0 * in.betatronTuneQ()) - Math.round(2.0 * in.betatronTuneQ()));
        boolean resonant = frac2Q < 0.10;
        if (resonant) {
            return new SynchrotronResult(0.0, bTesla, 0.92, true, in.beamDumpArmed(), false,
                    in.beamDumpArmed() ? "synchrotron_tune_resonance_beam_dump_abort"
                            : "synchrotron_tune_resonance_wall_quench");
        }
        if (bTesla > 10.5) {
            return new SynchrotronResult(0.0, bTesla, 0.80, true, in.beamDumpArmed(), false,
                    "synchrotron_dipole_field_exceeds_magnet_limit");
        }
        double loss = in.sextupoleChromaticityOn() ? 0.008 : 0.14;
        boolean ok = in.sextupoleChromaticityOn() && in.beamDumpArmed();
        String status = !in.sextupoleChromaticityOn() ? "synchrotron_chromaticity_loss_enable_sextupoles"
                : !in.beamDumpArmed() ? "synchrotron_arm_beam_dump_interlock"
                : "synchrotron_fodo_ring_stored";
        return new SynchrotronResult(eGeV, bTesla, loss, false, false, ok, status);
    }

    public static LwfaResult evaluateLwfa(LwfaInput in) {
        requireFinite(in.laserPowerTW(), in.plasmaDensity1e18Cm3(), in.channelLengthMm());
        double power = Math.max(10.0, Math.min(1000.0, in.laserPowerTW()));
        double n18 = Math.max(0.5, Math.min(20.0, in.plasmaDensity1e18Cm3()));
        double lenMm = Math.max(1.0, Math.min(50.0, in.channelLengthMm()));
        // Tajima-Dawson wave-breaking electric field E0 ~ 96 * sqrt(n_e[10^18 cm^-3]) GeV/m
        double gradGeVm = 0.65 * 96.0 * Math.sqrt(n18) * Math.min(1.5, Math.sqrt(power / 100.0));
        double eGeV = Math.min(8.0, gradGeVm * (lenMm / 1000.0));
        double ratio = (gradGeVm * 1000.0) / 25.0; // vs 25 MV/m Nb SRF
        boolean ok = power >= 50.0 && eGeV >= 0.25;
        return new LwfaResult(gradGeVm, eGeV, ratio, ok,
                ok ? "lwfa_plasma_wakefield_locked" : "lwfa_raise_petawatt_laser");
    }
}
