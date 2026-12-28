package com.nucleolab.physics.megascience;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java High-Altitude Cosmic-Ray Array (LHAASO) & Radioactive Ion Beam / Superheavy Synthesis (HIAF / FRIB) Kernel:
 *  1. LHAASO EAS Array: Muon-poor PeV Galactic gamma-ray discrimination rejecting >99.95% cosmic protons.
 *  2. HIAF / FRIB Magnetic Rigidity Separator (B*rho = 3.107 * (A/Z) * beta * gamma) isolating doubly magic Sn-132
 *     and fusing Ca-48 + Pu-244 -> Flerovium Fl-289 (Z=114) / Ca-48 + Cf-249 -> Oganesson Og-294 (Z=118)!
 */
public final class CosmicAndRibSimulator {
    private CosmicAndRibSimulator() {}

    public record LhaasoInput(
            int scintillatorTileCount,
            boolean waterCherenkovMuonVetoOn,
            double showerEnergyTeV,
            boolean gammaPeVatronEvent
    ) {}

    public record LhaasoResult(
            double angularResolutionDeg,
            double muonContentFraction,
            double protonRejectionFactor,
            boolean pevatronIdentified,
            String statusCode
    ) {}

    public enum RibTargetMode {
        DOUBLY_MAGIC_SN132("sn132", 50, 132, 0.52, "U-238 Frag → Doubly Magic ¹³²Sn (Z=50,N=82)"),
        SUPERHEAVY_FL289("fl289", 114, 289, 0.12, "⁴⁸Ca + ²⁴⁴Pu → Fl-289 (Z=114 Island of Stability)"),
        SUPERHEAVY_OG294("og294", 118, 294, 0.12, "⁴⁸Ca + ²⁴⁹Cf → Og-294 (Z=118 Heaviest Element!)");

        public final String id;
        public final int z;
        public final int a;
        public final double beta;
        public final String label;

        RibTargetMode(String id, int z, int a, double beta, String label) {
            this.id = id;
            this.z = z;
            this.a = a;
            this.beta = beta;
            this.label = label;
        }
    }

    public record RibInput(
            RibTargetMode target,
            double separatorBrhoTm,
            boolean calcium48BeamLoaded
    ) {}

    public record RibResult(
            double requiredBrhoTm,
            double rigidityMismatchPct,
            boolean isotopeSeparated,
            String statusCode
    ) {}

    public static LhaasoResult evaluateLhaaso(LhaasoInput in) {
        int tiles = Math.max(1, Math.min(64, in.scintillatorTileCount()));
        if (tiles < 4) {
            return new LhaasoResult(8.0, 0.12, 1.0, false, "lhaaso_need_more_scintillator_tiles");
        }
        double angRes = Math.max(0.18, 1.6 / Math.sqrt(tiles));
        // Gamma showers are nearly pure EM (muon fraction ~0.002); hadronic proton showers produce abundant muons (~0.08)!
        double muFrac = in.gammaPeVatronEvent() ? 0.0025 : 0.085;
        double rej = in.waterCherenkovMuonVetoOn() ? 4500.0 : 12.0;
        boolean ok = in.waterCherenkovMuonVetoOn() && in.showerEnergyTeV() >= 100.0 && in.gammaPeVatronEvent();
        String status = !in.waterCherenkovMuonVetoOn() ? "lhaaso_enable_muon_veto_to_reject_protons"
                : !in.gammaPeVatronEvent() ? "lhaaso_hadronic_proton_shower_rejected"
                : "lhaaso_pevatron_gamma_source_locked";
        return new LhaasoResult(angRes, muFrac, rej, ok, status);
    }

    public static RibResult evaluateRib(RibInput in) {
        requireFinite(in.separatorBrhoTm());
        var t = in.target();
        if (t != RibTargetMode.DOUBLY_MAGIC_SN132 && !in.calcium48BeamLoaded()) {
            return new RibResult(0, 100.0, false, "hiaf_load_doubly_magic_ca48_beam");
        }
        double gamma = 1.0 / Math.sqrt(1.0 - t.beta * t.beta);
        // Relativistic magnetic rigidity B*rho = 3.107 * (A / Z) * beta * gamma [T*m]
        double reqBrho = 3.107 * ((double) t.a / t.z) * t.beta * gamma;
        double mismatchPct = Math.abs(in.separatorBrhoTm() - reqBrho) / Math.max(0.01, reqBrho) * 100.0;
        boolean ok = mismatchPct <= 4.0;
        String status = !ok ? "hiaf_tune_magnetic_rigidity_brho"
                : t == RibTargetMode.DOUBLY_MAGIC_SN132 ? "hiaf_doubly_magic_sn132_isolated"
                : t == RibTargetMode.SUPERHEAVY_FL289 ? "hiaf_flerovium_114_synthesized"
                : "hiaf_oganesson_118_synthesized";
        return new RibResult(reqBrho, mismatchPct, ok, status);
    }
}
