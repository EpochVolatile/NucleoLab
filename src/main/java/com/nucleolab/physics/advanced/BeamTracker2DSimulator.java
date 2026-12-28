package com.nucleolab.physics.advanced;

/**
 * Pure-Java physics kernel for 2D Micro-Pattern Gas Trackers & Beam Profilers:
 *  - MWPC (Multi-Wire Proportional Chamber): tensioned 20 um wire plane -> fails with inter-wire
 *    electrostatic short if wire tension is uneven!
 *  - Triple-GEM (Gas Electron Multiplier): 3 stacked 70 um Kapton-Cu micro-hole avalanche foils ->
 *    high-rate 2D beam profile imaging; fails with micro-hole HV spark discharge if deltaV_GEM > 450 V!
 */
public final class BeamTracker2DSimulator {
    private BeamTracker2DSimulator() {}

    public enum TrackerKind {
        MWPC_MULTIWIRE("mwpc"),
        TRIPLE_GEM("triple_gem");
        public final String id;
        TrackerKind(String id) { this.id = id; }
    }

    public record TrackerInput(
            TrackerKind kind,
            double hvPerStageV,       // MWPC anode HV (1800..2600 V) or GEM foil deltaV (300..520 V)
            boolean wireTensionUniform, // MWPC wire sag/short check
            double beamOffsetX,       // -1.0 .. +1.0 (0 = centered)
            double beamOffsetY,       // -1.0 .. +1.0 (0 = centered)
            double beamRateKhz        // 1 .. 5000 kHz (GEM handles MHz; MWPC space-charge saturates >300 kHz!)
    ) {}

    public record TrackerResult(
            double[][] heatmap8x8,
            double centroidX,
            double centroidY,
            double spatialResolutionMm,
            boolean sparkOrShortFault,
            boolean beamCentered,
            boolean highRateSaturated,
            String statusCode
    ) {}

    public static TrackerResult evaluate(TrackerInput in) {
        double[][] map = new double[8][8];
        if (in.kind() == TrackerKind.MWPC_MULTIWIRE) {
            if (!in.wireTensionUniform()) {
                return new TrackerResult(map, 0, 0, 99.0, true, false, false, "mwpc_wire_tension_short");
            }
            if (in.hvPerStageV() < 1600.0) {
                return new TrackerResult(map, 0, 0, 99.0, false, false, false, "tracker_hv_too_low");
            }
            if (in.hvPerStageV() > 2800.0) {
                return new TrackerResult(map, 0, 0, 99.0, true, false, false, "mwpc_anode_arc_discharge");
            }
        } else {
            if (in.hvPerStageV() > 450.0) {
                return new TrackerResult(map, 0, 0, 99.0, true, false, false, "gem_microhole_spark_burn");
            }
            if (in.hvPerStageV() < 300.0) {
                return new TrackerResult(map, 0, 0, 99.0, false, false, false, "tracker_hv_too_low");
            }
        }

        boolean saturated = in.kind() == TrackerKind.MWPC_MULTIWIRE && in.beamRateKhz() > 350.0;
        double sigma = (in.kind() == TrackerKind.TRIPLE_GEM ? 1.15 : 1.75) * (saturated ? 2.1 : 1.0);
        double cx = 3.5 + Math.max(-1.0, Math.min(1.0, in.beamOffsetX())) * 2.4;
        double cy = 3.5 + Math.max(-1.0, Math.min(1.0, in.beamOffsetY())) * 2.4;

        double sumW = 0.0, sumX = 0.0, sumY = 0.0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                double d2 = (c - cx) * (c - cx) + (r - cy) * (r - cy);
                double val = 100.0 * Math.exp(-d2 / (2.0 * sigma * sigma));
                map[r][c] = val;
                sumW += val;
                sumX += val * c;
                sumY += val * r;
            }
        }
        double estX = sumW > 1e-6 ? ((sumX / sumW) - 3.5) / 2.4 : 0.0;
        double estY = sumW > 1e-6 ? ((sumY / sumW) - 3.5) / 2.4 : 0.0;
        double resMm = in.kind() == TrackerKind.TRIPLE_GEM ? 0.07 : (saturated ? 1.8 : 0.65);
        boolean centered = Math.hypot(in.beamOffsetX(), in.beamOffsetY()) <= 0.25;
        String status = saturated ? "mwpc_space_charge_use_gem"
                : !centered ? "beam_off_axis_resteer"
                : in.kind() == TrackerKind.TRIPLE_GEM ? "gem_70um_2d_profile_locked" : "mwpc_2d_profile_locked";
        return new TrackerResult(map, estX, estY, resMm, false, centered, saturated, status);
    }
}
