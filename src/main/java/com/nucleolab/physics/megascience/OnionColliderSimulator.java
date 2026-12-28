package com.nucleolab.physics.megascience;

/**
 * Pure-Java 1:1 Modular 6-Layer Onion Collider Spectrometer Kernel (BEPC-II / LHC ATLAS-CMS / CEPC):
 *  Layer 1: Silicon Vertex Pixel / SDD   Layer 2: MWPC / Triple-GEM Tracker
 *  Layer 3: Crystal ECAL (LYSO / BGO)    Layer 4: Hadron Calorimeter (HCAL)
 *  Layer 5: 4 T Superconducting Solenoid Layer 6: Outer Muon Spectrometer
 * Missing any layer degrades the exact physics channel that depends on it!
 */
public final class OnionColliderSimulator {
    private OnionColliderSimulator() {}

    public enum PhysicsChannel {
        HIGGS_DIPHOTON("H → γγ (125.1 GeV)", 125.1),
        Z_DIMUON("Z⁰ → μ⁺μ⁻ (91.2 GeV)", 91.19),
        TOP_JETS_MET("t t̄ → jets + l + ν (172.7 GeV)", 172.7);

        public final String label;
        public final double invariantMassGeV;

        PhysicsChannel(String label, double invariantMassGeV) {
            this.label = label;
            this.invariantMassGeV = invariantMassGeV;
        }
    }

    public record OnionConfig(
            boolean hasSiliconVertex,
            boolean hasGasTracker,
            boolean hasCrystalEcal,
            boolean hasHcal,
            boolean hasSolenoid4T,
            boolean hasMuonChambers,
            PhysicsChannel channel
    ) {}

    public record OnionResult(
            int installedLayers,
            double reconstructedMassGeV,
            double massResolutionPct,
            boolean eventReconstructed,
            String statusCode
    ) {}

    public static OnionResult evaluate(OnionConfig c) {
        int layers = (c.hasSiliconVertex() ? 1 : 0) + (c.hasGasTracker() ? 1 : 0)
                + (c.hasCrystalEcal() ? 1 : 0) + (c.hasHcal() ? 1 : 0)
                + (c.hasSolenoid4T() ? 1 : 0) + (c.hasMuonChambers() ? 1 : 0);
        if (!c.hasSolenoid4T()) {
            return new OnionResult(layers, 0.0, 99.0, false, "onion_missing_4t_solenoid_no_momentum");
        }
        if (c.channel() == PhysicsChannel.HIGGS_DIPHOTON && !c.hasCrystalEcal()) {
            return new OnionResult(layers, 0.0, 99.0, false, "onion_missing_crystal_ecal_blind_to_photons");
        }
        if (c.channel() == PhysicsChannel.Z_DIMUON && (!c.hasMuonChambers() || !c.hasGasTracker())) {
            return new OnionResult(layers, 0.0, 99.0, false, "onion_missing_muon_or_tracker_for_z0");
        }
        if (c.channel() == PhysicsChannel.TOP_JETS_MET && (!c.hasHcal() || !c.hasSiliconVertex())) {
            return new OnionResult(layers, 0.0, 99.0, false, "onion_missing_hcal_or_btag_vertex");
        }
        boolean fullSix = layers == 6;
        double resPct = fullSix ? 1.2 : (2.4 + (6 - layers) * 1.8);
        return new OnionResult(layers, c.channel().invariantMassGeV, resPct, true,
                fullSix ? "onion_all_6_layers_heremetically_reconstructed" : "onion_partial_channel_reconstructed");
    }
}
