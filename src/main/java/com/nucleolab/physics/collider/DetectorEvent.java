package com.nucleolab.physics.collider;

import java.util.List;
import java.util.Objects;

/** Only the observation and shuffled choices are needed by a viewer. The answer stays with the server. */
public record DetectorEvent(EnergyTier tier, StandardModelParticle target, List<StandardModelParticle> choices,
                            Observation observation) {
    public enum Pattern { ELECTROMAGNETIC, PHOTONS, MUONS, TAU_DECAY, JETS, TOP_DECAY, RECOIL, LEPTON_MET }
    public enum Tag { TRACK_MATCH, UNTRACKED, PENETRATING, SHORT_DECAY, POSITIVE_JET, NEGATIVE_JET, KAON,
        CHARM_VERTEX, BOTTOM_VERTEX, BROAD_JET, W_AND_B, ELECTRON_TAG, MUON_TAG, TAU_TAG, TRANSVERSE_EDGE, TWO_MUONS, TWO_PHOTONS }
    public enum Layer { ECAL, HCAL }

    public record Track(double phi, double bend, boolean muon) {}
    public record Tower(Layer layer, double phi, double energyGeV) {}
    public record Geometry(List<Track> tracks, List<Tower> towers, double missingPhi) {
        public Geometry {
            tracks = List.copyOf(tracks);
            towers = List.copyOf(towers);
        }
    }

    public record Observation(Pattern pattern, Tag tag, int angleDeg, double energyGeV, double missingEtGeV,
                              double invariantMassGeV, double transverseMassGeV) {
        public Geometry geometry() { return ColliderSimulator.project(this); }
    }

    public DetectorEvent {
        Objects.requireNonNull(observation);
        choices = List.copyOf(choices);
        if (choices.size() != 3 || choices.stream().distinct().count() != 3 || !choices.contains(target)
                || !choices.stream().allMatch(tier::allows)) throw new IllegalArgumentException("Invalid candidates");
    }

    public double missingEtGeV() { return observation.missingEtGeV; }
    public double invariantMassGeV() { return observation.invariantMassGeV; }
    public boolean correct(int slot) { return slot >= 0 && slot < choices.size() && choices.get(slot) == target; }
}
