package com.nucleolab.physics.advanced;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java physics kernel for Wearable Passive Personal Dosimetry (TLD & OSL):
 *  - TLD-100 (LiF:Mg,Ti): Thermoluminescence heated 50..350 C -> Randall-Wilkins 1st-order
 *    Glow Curve peaking at ~210 C (dosimetric Peak 5).
 *  - OSL (Al2O3:C): Optically Stimulated Luminescence under green 532 nm LED/laser stimulation ->
 *    clean exponential CW-OSL decay curve, re-readable without heating!
 *  - Authentic Thermal Annealing Failure Physics:
 *      * Proper 300-400 C anneal empties deep traps -> residual zeroed cleanly for reuse.
 *      * Incomplete anneal (<250 C) leaves trapped charge -> phantom residual background bias!
 *      * Overheating (>420 C) permanently degrades luminescence centers -> badge ruined!
 */
public final class PassiveDosimetrySimulator {
    private PassiveDosimetrySimulator() {}

    public enum DosimeterKind {
        TLD_LIF("tld_lif"),
        OSL_AL2O3("osl_al2o3");
        public final String id;
        DosimeterKind(String id) { this.id = id; }
    }

    public record BadgeState(
            DosimeterKind kind,
            double accumulatedMicroSv,
            double residualBackgroundMicroSv,
            boolean thermalCenterDamaged,
            int reuseCycles
    ) {
        public BadgeState {
            if (accumulatedMicroSv < 0 || residualBackgroundMicroSv < 0
                    || !Double.isFinite(accumulatedMicroSv + residualBackgroundMicroSv))
                throw new IllegalArgumentException("Badge dose");
        }

        public static BadgeState fresh(DosimeterKind kind) {
            return new BadgeState(kind, 0.0, 0.0, false, 0);
        }

        public BadgeState expose(double deltaMicroSv) {
            if (thermalCenterDamaged || deltaMicroSv <= 0.0) return this;
            return new BadgeState(kind, accumulatedMicroSv + deltaMicroSv, residualBackgroundMicroSv, false, reuseCycles);
        }
    }

    public record ReadoutResult(
            double reportedDoseMicroSv,
            double trueDoseMicroSv,
            double phantomResidualMicroSv,
            double[] curve32, // TLD Glow Curve (50..350 C) or OSL laser decay (0..30 s)
            boolean validReadout,
            String statusCode
    ) {}

    public record AnnealResult(
            BadgeState nextBadge,
            boolean cleanZero,
            String statusCode
    ) {}

    public static ReadoutResult readBadge(BadgeState badge) {
        double[] curve = new double[32];
        if (badge.thermalCenterDamaged()) {
            return new ReadoutResult(0.0, badge.accumulatedMicroSv(), 0.0, curve, false, "dosimeter_overheated_ruined");
        }
        double total = badge.accumulatedMicroSv() + badge.residualBackgroundMicroSv();
        double amp = Math.max(2.0, Math.min(200.0, total * 0.85));
        if (badge.kind() == DosimeterKind.TLD_LIF) {
            // Randall-Wilkins TLD-100 Glow Curve: minor Peak 4 (~180 C, bin 14) + main Peak 5 (~210 C, bin 18)
            for (int i = 0; i < 32; i++) {
                double p4 = 0.25 * amp * Math.exp(-0.5 * Math.pow((i - 13.5) / 2.0, 2));
                double p5 = amp * Math.exp(-0.5 * Math.pow((i - 18.0) / 2.2, 2));
                curve[i] = p4 + p5 + 0.8;
            }
        } else {
            // Al2O3:C CW-OSL green-laser stimulation exponential decay curve
            for (int i = 0; i < 32; i++) {
                curve[i] = amp * (0.78 * Math.exp(-i / 4.2) + 0.22 * Math.exp(-i / 14.0)) + 0.6;
            }
        }
        boolean hasResidualBias = badge.residualBackgroundMicroSv() > 5.0;
        String status = hasResidualBias ? "dosimeter_incomplete_anneal_bias"
                : badge.accumulatedMicroSv() < 0.5 ? "dosimeter_zero_background"
                : "dosimeter_readout_valid";
        return new ReadoutResult(total, badge.accumulatedMicroSv(), badge.residualBackgroundMicroSv(),
                curve, !hasResidualBias, status);
    }

    /** Anneals a worn TLD/OSL badge in the annealing oven at tempC (150..500 C). */
    public static AnnealResult annealBadge(BadgeState badge, double ovenTempC) {
        requireFinite(ovenTempC, badge.accumulatedMicroSv(), badge.residualBackgroundMicroSv());
        if (badge.thermalCenterDamaged() || ovenTempC > 420.0) {
            return new AnnealResult(new BadgeState(badge.kind(), 0.0, 0.0, true, badge.reuseCycles()),
                    false, "anneal_overheated_centers_destroyed");
        }
        if (ovenTempC < 260.0) {
            // Incomplete annealing traps 35% of old signal as phantom residual background!
            double leftover = Math.max(12.0, (badge.accumulatedMicroSv() + badge.residualBackgroundMicroSv()) * 0.35);
            return new AnnealResult(new BadgeState(badge.kind(), 0.0, leftover, false, badge.reuseCycles() + 1),
                    false, "anneal_incomplete_residual_traps");
        }
        // Optimal 260..420 C annealing cleanly empties traps for reuse
        return new AnnealResult(new BadgeState(badge.kind(), 0.0, 0.0, false, badge.reuseCycles() + 1),
                true, "anneal_clean_zeroed");
    }
}
