package com.nucleolab.physics.ic;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.detector.DetectorArchetype;

/**
 * Pure-Java physics & control kernel for Safety-Grade Nuclear Instrumentation & Control (I&C):
 *  1. Reactor Protection System (RPS) 2-out-of-3 Voting Logic:
 *     - Prevents BOTH spurious single-sensor false SCRAMs (1-of-3 -> ALARM only)
 *       AND single-point safety failures (2-of-3 -> immediate hardwired SCRAM even if ch.3 is faulted!).
 *  2. Closed-Loop Ex-Core NIS + PID Auto-CRDM Power Controller:
 *     - Smoothly modulates control rod insertion to hold a target thermal power (MWth) and k_eff = 1.000
 *       against xenon/temperature reactivity perturbations without overshoot.
 *  3. Ten-Decade Ex-Core Nuclear Instrumentation System (NIS):
 *     - Automatically hands off across Source Range (He-3/BF3, 10^0..10^4),
 *       Intermediate Range (Fission Chamber, 10^3..10^8), and Power Range (Ion Chambers, 10^7..10^10 n/cm^2s).
 *  4. Area Radiation Monitor (ARM) & Live Facility Detector Health Diagnostics:
 *     - Evaluates radiation alarms and live harsh-environment detector survival (CVD Diamond vs Silicon).
 */
public final class NuclearIcControllerSimulator {
    private NuclearIcControllerSimulator() {}

    public enum ChannelState {
        OFFLINE("offline"),
        HEALTHY("healthy"),
        TRIPPED("tripped"),
        FAULTED_BYPASSED("faulted");

        public final String id;

        ChannelState(String id) {
            this.id = id;
        }
    }

    public enum ExCoreRange {
        SOURCE_RANGE("source_range", "He-3 / BF3"),
        INTERMEDIATE_RANGE("intermediate_range", "Fission Chamber"),
        POWER_RANGE("power_range", "Ionization Chamber");

        public final String id;
        public final String instrumentLabel;

        ExCoreRange(String id, String instrumentLabel) {
            this.id = id;
            this.instrumentLabel = instrumentLabel;
        }
    }

    public record RpsVoteResult(
            ChannelState ch1,
            ChannelState ch2,
            ChannelState ch3,
            int trippedCount,
            int healthyCount,
            boolean singleChannelAlarm,
            boolean scramCommanded,
            String statusCode
    ) {}

    public record PidState(double integralError, double lastError, double rodCommand) {
        public static PidState initial(double currentRod) {
            return new PidState(0.0, 0.0, currentRod);
        }
    }

    public record PidStepResult(PidState nextState, double nextRodInsertion, double powerErrorMW) {}

    public record ExCoreNisReading(
            double neutronFluxNcm2s,
            double logDecade,
            ExCoreRange activeRange,
            boolean detectorMatchedToRange
    ) {}

    /** Evaluates safety-grade 2-out-of-3 Reactor Protection System voting logic. */
    public static RpsVoteResult evaluateRps2of3(ChannelState c1, ChannelState c2, ChannelState c3) {
        int tripped = 0;
        int healthy = 0;
        int faulted = 0;
        for (var c : new ChannelState[]{c1, c2, c3}) {
            if (c == ChannelState.TRIPPED) tripped++;
            else if (c == ChannelState.HEALTHY) healthy++;
            else if (c == ChannelState.FAULTED_BYPASSED) faulted++;
        }
        boolean scram = tripped >= 2;
        boolean alarm = tripped == 1 || faulted >= 1;
        String status;
        if (scram) status = "scram_2of3_actuated";
        else if (healthy + tripped < 2) status = "insufficient_channels";
        else if (tripped == 1) status = "alarm_1of3_no_scram";
        else if (faulted >= 1) status = "channel_fault_bypassed";
        else status = "normal_3of3_ok";
        return new RpsVoteResult(c1, c2, c3, tripped, healthy, alarm, scram, status);
    }

    /** Evaluates one RPS channel given whether a detector is mounted, fault-injected, and live process vs setpoint. */
    public static ChannelState evaluateChannel(boolean detectorMounted, boolean faultInjected,
                                               boolean manualTestTrip, double liveReading, double tripSetpoint) {
        if (!detectorMounted) return ChannelState.OFFLINE;
        if (faultInjected) return ChannelState.FAULTED_BYPASSED;
        if (manualTestTrip || liveReading >= tripSetpoint) return ChannelState.TRIPPED;
        return ChannelState.HEALTHY;
    }

    /**
     * Closed-loop PID auto-CRDM step for giant modular fission reactors with an authentic
     * Rod Withdrawal Prohibit (RWP) reactivity limiter: never withdraws rods when k_eff > 1.008
     * and actively inserts rods if k_eff > 1.014, preventing supercritical interlock trips.
     */
    public static PidStepResult stepAutoCrdmPid(PidState prev, double targetPowerMW, double currentPowerMW,
                                                double currentKeff, double dtSeconds) {
        requireFinite(targetPowerMW, currentPowerMW, currentKeff, dtSeconds, prev.integralError(),
                prev.lastError(), prev.rodCommand());
        double dt = Math.max(0.05, Math.min(2.0, dtSeconds));
        double err = targetPowerMW - currentPowerMW; // >0 means need MORE power -> lower rod insertion
        double normErr = Math.max(-1.5, Math.min(1.5, err / Math.max(50.0, targetPowerMW)));
        double integral = Math.max(-0.25, Math.min(0.25, prev.integralError() + normErr * dt * 0.015));
        double deriv = (normErr - prev.lastError()) / dt;

        // Smooth reactivity-damped PID command
        double deltaRod = -(normErr * 0.025 + integral * 0.012 + deriv * 0.015) * dt
                + (currentKeff - 1.0) * 1.2 * dt;

        // Authentic Rod Withdrawal Prohibit (RWP): never withdraw while already supercritical!
        if (currentKeff > 1.014) {
            deltaRod = Math.max(deltaRod, (currentKeff - 1.008) * 1.6 * dt);
        } else if (currentKeff > 1.006 && deltaRod < 0.0) {
            deltaRod = 0.0;
        }

        // Rate-limit physical CRDM stepping motor speed (<= 2.0% per second)
        double maxStep = 0.020 * dt;
        deltaRod = Math.max(-maxStep, Math.min(maxStep, deltaRod));
        double nextRod = Math.max(0.02, Math.min(0.95, prev.rodCommand() + deltaRod));
        return new PidStepResult(new PidState(integral, normErr, nextRod), nextRod, err);
    }

    /** Maps reactor/fusion thermal power (MWth) onto a realistic 10-decade Ex-Core neutron flux & range handoff. */
    public static ExCoreNisReading evaluateExCoreNis(double thermalPowerMW, boolean running,
                                                     DetectorArchetype mountedDetector) {
        requireFinite(thermalPowerMW);
        double flux = !running ? 15.0 : Math.max(50.0, 2.5e7 * Math.max(1e-4, thermalPowerMW));
        double logD = Math.log10(Math.max(1.0, flux));
        ExCoreRange range = logD < 4.0 ? ExCoreRange.SOURCE_RANGE
                : logD < 7.5 ? ExCoreRange.INTERMEDIATE_RANGE
                : ExCoreRange.POWER_RANGE;
        boolean matched = switch (range) {
            case SOURCE_RANGE -> mountedDetector == DetectorArchetype.HE3_PROPORTIONAL
                    || mountedDetector == DetectorArchetype.FISSION_CHAMBER;
            case INTERMEDIATE_RANGE -> mountedDetector == DetectorArchetype.FISSION_CHAMBER
                    || mountedDetector == DetectorArchetype.IONIZATION_CHAMBER;
            case POWER_RANGE -> mountedDetector == DetectorArchetype.IONIZATION_CHAMBER
                    || mountedDetector == DetectorArchetype.FISSION_CHAMBER
                    || mountedDetector == DetectorArchetype.CVD_DIAMOND;
        };
        return new ExCoreNisReading(flux, logD, range, matched);
    }

    /**
     * Evaluates whether a field-mounted detector survives live harsh radiation next to an operating
     * Fusion Tokamak/ICF/Z-Pinch, Fission Reactor, or Cyclotron beamline.
     */
    public static boolean detectorSurvivesHarshField(DetectorArchetype arch, double totalMicroSvH, double neutronMicroSvH) {
        if (arch == null) return false;
        if (arch == DetectorArchetype.CVD_DIAMOND || arch == DetectorArchetype.FISSION_CHAMBER
                || arch == DetectorArchetype.IONIZATION_CHAMBER) {
            return true; // Radiation-hard / high-flux instrumentation!
        }
        if (arch == DetectorArchetype.SBD_SILICON || arch == DetectorArchetype.SI_PIN) {
            return (totalMicroSvH + neutronMicroSvH * 3.0) < 120.0; // Silicon suffers lattice damage in intense beams!
        }
        return totalMicroSvH < 5_000.0;
    }

    /** Area Radiation Monitor redstone comparator/signal level (0..15) given total uSv/h and alarm threshold. */
    public static int armAlarmRedstoneLevel(double totalMicroSvH, double alarmThresholdMicroSvH) {
        double thr = Math.max(0.5, alarmThresholdMicroSvH);
        if (totalMicroSvH < thr * 0.25) return 0;
        if (totalMicroSvH >= thr) return 15;
        return Math.max(1, Math.min(14, (int) Math.round(14.0 * totalMicroSvH / thr)));
    }
}
