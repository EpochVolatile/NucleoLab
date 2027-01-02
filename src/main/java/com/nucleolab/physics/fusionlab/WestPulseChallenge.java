package com.nucleolab.physics.fusionlab;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pure-Java physics & telemetry model for the WEST-inspired 60-second fusion control challenge:
 * "Know When to Stop / 破纪录的那次停机".
 *
 * Inspired by CEA WEST's 2026-12-10 deuterium plasma record (2,322 s), where operators deliberately
 * terminated the discharge as active plasma-facing cooling approached its operational limit.
 * Plots sustained pulse duration & cooling margin alongside honest fusion vs. wall-plug net power,
 * demonstrating visually why long steady confinement does not equal net electricity generation.
 */
public final class WestPulseChallenge {
    public static final double DURATION_S = 60.0;
    public static final double WEST_RECORD_S = 2322.0;
    public static final double WEST_SCALE = WEST_RECORD_S / DURATION_S;
    public static final double WARN_AMBER_PCT = 35.0;
    public static final double WARN_RED_PCT = 18.0;
    public static final double MIN_HEAT_MW = 1.5;
    public static final double MAX_HEAT_MW = 7.0;
    public static final double STEADY_MIN_HEAT_MW = 1.8;
    public static final double DEFAULT_HEAT_MW = 2.5;

    public enum Outcome { IDLE, RUNNING, ACTIVE_STOP, PROTECTION_TRIP }
    public enum Grade { NONE, B, A, S, TRIPPED }

    public record Sample(
            int second,
            double steadySeconds,
            double coolingMarginPct,
            double divertorTempC,
            double fusionPowerMW,
            double wallPlugMW,
            double netPowerMW,
            boolean amberWarn,
            boolean redWarn
    ) {}

    private WestPulseChallenge() {}

    public static double westEquivalentSeconds(double steadySeconds) {
        return Math.max(0.0, steadySeconds) * WEST_SCALE;
    }

    public static final class Session {
        private Outcome outcome = Outcome.IDLE;
        private Grade grade = Grade.NONE;
        private double elapsedS;
        private double steadyS;
        private double preservedS;
        private double bestS;
        private double heatingMW = DEFAULT_HEAT_MW;
        private double coolingMarginPct = 100.0;
        private double divertorTempC = 80.0;
        private double fusionPowerMW;
        private double wallPlugMW;
        private double netPowerMW;
        private double driftFactor = 1.0;
        private int amberWarnSec = -1;
        private int redWarnSec = -1;
        private int lastSampledSec = -1;
        private final List<Sample> history = new ArrayList<>();

        public Outcome outcome() { return outcome; }
        public Grade grade() { return grade; }
        public double elapsedSeconds() { return elapsedS; }
        public double steadySeconds() { return steadyS; }
        public double preservedSeconds() { return preservedS; }
        public double bestSeconds() { return bestS; }
        public double heatingMW() { return heatingMW; }
        public double coolingMarginPct() { return coolingMarginPct; }
        public double divertorTempC() { return divertorTempC; }
        public double fusionPowerMW() { return fusionPowerMW; }
        public double wallPlugMW() { return wallPlugMW; }
        public double netPowerMW() { return netPowerMW; }
        public int amberWarnSecond() { return amberWarnSec; }
        public int redWarnSecond() { return redWarnSec; }
        public List<Sample> history() { return Collections.unmodifiableList(history); }

        public void start(long seed) {
            this.outcome = Outcome.RUNNING;
            this.grade = Grade.NONE;
            this.elapsedS = 0.0;
            this.steadyS = 0.0;
            this.preservedS = 0.0;
            this.heatingMW = DEFAULT_HEAT_MW;
            this.coolingMarginPct = 100.0;
            this.divertorTempC = 80.0;
            this.amberWarnSec = -1;
            this.redWarnSec = -1;
            this.lastSampledSec = -1;
            this.history.clear();
            // Subtle deterministic thermal drift variation (+/-10%) so operators must monitor live gauges.
            int bucket = (int) Math.floorMod(seed * 1103515245L + 12345L, 21L);
            this.driftFactor = 0.90 + bucket * 0.01;
            recomputePower();
            recordSample(0);
        }

        public void adjustHeating(double deltaMW) {
            if (outcome != Outcome.RUNNING) return;
            heatingMW = Math.clamp(Math.round((heatingMW + deltaMW) * 2.0) / 2.0, MIN_HEAT_MW, MAX_HEAT_MW);
            recomputePower();
        }

        public void step(double dt) {
            if (outcome != Outcome.RUNNING || dt <= 0.0) return;
            double remaining = dt;
            while (remaining > 1e-6 && outcome == Outcome.RUNNING) {
                double slice = Math.min(remaining, 0.25);
                remaining -= slice;
                elapsedS = Math.min(DURATION_S, elapsedS + slice);

                boolean steady = heatingMW >= STEADY_MIN_HEAT_MW;
                if (steady) {
                    steadyS = Math.min(DURATION_S, steadyS + slice);
                }

                // Active water-cooled tungsten PFC heat load + long-pulse thermal inertia drift
                double heatLoad = (0.38 + (heatingMW - MIN_HEAT_MW) * 0.42);
                double thermalDrift = elapsedS < 18.0 ? 0.15
                        : elapsedS < 34.0 ? 0.55
                        : elapsedS < 46.0 ? 1.05
                        : 1.85;
                double drainPerSec = (heatLoad + thermalDrift) * driftFactor;
                if (!steady) {
                    // Dropping below steady RF threshold lowers heat load slightly but stalls steady-pulse time
                    drainPerSec = Math.max(0.10, drainPerSec - 0.55);
                }
                coolingMarginPct = Math.max(0.0, coolingMarginPct - drainPerSec * slice);
                divertorTempC = 80.0 + (100.0 - coolingMarginPct) * 1.80;
                recomputePower();

                int sec = (int) Math.floor(elapsedS + 1e-6);
                if (coolingMarginPct <= WARN_AMBER_PCT && amberWarnSec < 0) amberWarnSec = sec;
                if (coolingMarginPct <= WARN_RED_PCT && redWarnSec < 0) redWarnSec = sec;

                if (coolingMarginPct <= 0.0) {
                    coolingMarginPct = 0.0;
                    divertorTempC = 260.0;
                    outcome = Outcome.PROTECTION_TRIP;
                    grade = Grade.TRIPPED;
                    preservedS = 0.0;
                    recordSample(Math.max(sec, lastSampledSec + 1));
                    return;
                }

                if (sec > lastSampledSec) {
                    recordSample(sec);
                }

                if (elapsedS >= DURATION_S - 1e-6) {
                    activeStop();
                    return;
                }
            }
        }

        /** Deliberate operator-initiated controlled shutdown: preserves achieved steady pulse time! */
        public boolean activeStop() {
            if (outcome != Outcome.RUNNING) return false;
            outcome = Outcome.ACTIVE_STOP;
            preservedS = steadyS;
            if (preservedS > bestS) bestS = preservedS;
            if ((preservedS >= 38.0 && coolingMarginPct >= 3.0 && coolingMarginPct <= 24.0) || preservedS >= 48.0) {
                grade = Grade.S;
            } else if (preservedS >= 26.0) {
                grade = Grade.A;
            } else if (preservedS >= 12.0) {
                grade = Grade.B;
            } else {
                grade = Grade.NONE;
            }
            int sec = Math.max(lastSampledSec, (int) Math.round(elapsedS));
            if (sec > lastSampledSec || history.isEmpty()) {
                recordSample(sec);
            } else {
                history.set(history.size() - 1, buildSample(sec));
            }
            return true;
        }

        private void recomputePower() {
            if (outcome == Outcome.IDLE) {
                fusionPowerMW = 0.0;
                wallPlugMW = 0.0;
                netPowerMW = 0.0;
                return;
            }
            // Honest deuterium long-pulse power balance: steady RF heating + cryo/pumps >> D-D fusion output
            double norm = Math.max(0.0, (heatingMW - 1.2) / (MAX_HEAT_MW - 1.2));
            fusionPowerMW = Math.round((0.08 + 2.75 * norm * norm) * 100.0) / 100.0;
            wallPlugMW = Math.round((14.0 + heatingMW * 2.45 + (100.0 - coolingMarginPct) * 0.06) * 100.0) / 100.0;
            netPowerMW = Math.round((fusionPowerMW * 0.35 - wallPlugMW) * 100.0) / 100.0;
        }

        private Sample buildSample(int sec) {
            return new Sample(sec, steadyS, coolingMarginPct, divertorTempC,
                    fusionPowerMW, wallPlugMW, netPowerMW,
                    coolingMarginPct <= WARN_AMBER_PCT, coolingMarginPct <= WARN_RED_PCT);
        }

        private void recordSample(int sec) {
            lastSampledSec = sec;
            history.add(buildSample(sec));
        }
    }
}
