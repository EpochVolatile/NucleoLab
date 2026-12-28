package com.nucleolab.physics.collider;

import com.nucleolab.physics.collider.DetectorEvent.Geometry;
import com.nucleolab.physics.collider.DetectorEvent.Observation;
import com.nucleolab.physics.collider.DetectorEvent.Pattern;
import com.nucleolab.physics.collider.DetectorEvent.Tag;
import com.nucleolab.physics.collider.DetectorEvent.Tower;
import com.nucleolab.physics.collider.DetectorEvent.Track;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static com.nucleolab.physics.collider.DetectorEvent.Layer.*;
import static com.nucleolab.physics.collider.DetectorEvent.Tag.*;
import static com.nucleolab.physics.collider.StandardModelParticle.*;

/** Seeded, balanced classroom samples. No assumption about relative production cross sections. */
public final class ColliderSimulator {
    public static final double HIGGS_EVENT_GEV = 125.1;
    public static final double TOP_EVENT_GEV = 172.7;

    private ColliderSimulator() {}

    public static DetectorEvent collide(EnergyTier tier, long seed) { return collide(tier, seed, 0); }

    /** Every complete pass through a tier covers every accessible species exactly once. */
    public static DetectorEvent collide(EnergyTier tier, long seed, int shot) {
        if (shot < 0) throw new IllegalArgumentException("Negative shot");
        var order = new ArrayList<>(tier.available());
        var random = new Random(seed + shot / order.size());
        Collections.shuffle(order, random);
        var target = order.remove(shot % order.size());
        // Prefer distractors with a common detector or family. Break remaining ties in shuffled order.
        order.sort(Comparator.comparingInt(p -> p.signature == target.signature ? 0 : p.family == target.family ? 1 : 2));
        var choices = new ArrayList<>(List.of(target, order.get(0), order.get(1)));
        var shape = new Random(random.nextLong() + shot);
        Collections.shuffle(choices, shape);
        return new DetectorEvent(tier, target, choices, observation(target, tier, shape));
    }

    private static Observation observation(StandardModelParticle target, EnergyTier tier, Random random) {
        int angle = random.nextInt(360);
        double e = tier.sqrtSGeV * (.34 + random.nextDouble() * .14);
        double missing = 0, mass = 0, transverse = 0;
        Tag tag = switch (target) {
            case UP -> POSITIVE_JET;
            case DOWN -> NEGATIVE_JET;
            case STRANGE -> KAON;
            case CHARM -> CHARM_VERTEX;
            case BOTTOM -> BOTTOM_VERTEX;
            case GLUON -> BROAD_JET;
            case TOP -> W_AND_B;
            case ELECTRON -> TRACK_MATCH;
            case PHOTON -> UNTRACKED;
            case MUON -> PENETRATING;
            case TAU -> SHORT_DECAY;
            case ELECTRON_NEUTRINO -> ELECTRON_TAG;
            case MUON_NEUTRINO -> MUON_TAG;
            case TAU_NEUTRINO -> TAU_TAG;
            case W_BOSON -> TRANSVERSE_EDGE;
            case Z_BOSON -> TWO_MUONS;
            case HIGGS_BOSON -> TWO_PHOTONS;
        };
        Pattern pattern = switch (tag) {
            case TRACK_MATCH, UNTRACKED -> Pattern.ELECTROMAGNETIC;
            case PENETRATING -> Pattern.MUONS;
            case SHORT_DECAY -> {
                missing = e * .65;
                yield Pattern.TAU_DECAY;
            }
            case ELECTRON_TAG, MUON_TAG, TAU_TAG -> {
                missing = e;
                yield Pattern.RECOIL;
            }
            case W_AND_B -> {
                mass = TOP_EVENT_GEV;
                e = mass / 3;
                yield Pattern.TOP_DECAY;
            }
            case TRANSVERSE_EDGE -> {
                // Back-to-back, effectively massless transverse projections of the two decay products.
                e = target.massGeV().orElseThrow() * (.38 + .12 * random.nextDouble());
                missing = e;
                transverse = Math.sqrt(2 * e * missing * (1 - Math.cos(Math.PI)));
                yield Pattern.LEPTON_MET;
            }
            case TWO_MUONS -> {
                mass = target.massGeV().orElseThrow();
                e = mass / 2;
                yield Pattern.MUONS;
            }
            case TWO_PHOTONS -> {
                e = HIGGS_EVENT_GEV / 2;
                mass = Math.sqrt(2 * e * e * (1 - Math.cos(Math.PI)));
                yield Pattern.PHOTONS;
            }
            default -> Pattern.JETS;
        };
        return new Observation(pattern, tag, angle, e, missing, mass, transverse);
    }

    /** Azimuth in radians. Only charged daughters leave curved track segments. */
    static Geometry project(Observation o) {
        var tracks = new ArrayList<Track>();
        var towers = new ArrayList<Tower>();
        double phi = Math.toRadians(o.angleDeg()), e = o.energyGeV();
        double bend = .13 + .27 / (1 + e / 10);
        for (int side = 0; side < 2; side++) {
            double a = phi + side * Math.PI;
            double curve = side == 0 ? bend : -bend;
            switch (o.pattern()) {
                case ELECTROMAGNETIC, PHOTONS -> {
                    if (o.tag() == TRACK_MATCH) tracks.add(new Track(a - curve, curve, false));
                    towers.add(new Tower(ECAL, a, e));
                }
                case MUONS -> tracks.add(new Track(a - curve, curve, true));
                case TAU_DECAY -> {
                    if (side == 0) {
                        tracks.add(new Track(a - curve, curve, false));
                        towers.add(new Tower(HCAL, a, e));
                    } else towers.add(new Tower(ECAL, a, e - o.missingEtGeV()));
                }
                case JETS -> jet(tracks, towers, a, e, o.tag() == BROAD_JET ? 7 : 4);
                case TOP_DECAY -> {
                    if (side == 0) for (int k = 0; k < 3; k++)
                        jet(tracks, towers, a + k * 2 * Math.PI / 3, e, 4);
                }
                case RECOIL -> {
                    if (side == 0) towers.add(new Tower(ECAL, a, e));
                }
                case LEPTON_MET -> {
                    if (side == 0) {
                        tracks.add(new Track(a - curve, curve, false));
                        towers.add(new Tower(ECAL, a, e));
                    }
                }
            }
        }
        return new Geometry(tracks, towers, phi + Math.PI);
    }

    private static void jet(List<Track> tracks, List<Tower> towers, double angle, double e, int count) {
        for (int i = 0; i < count; i++) {
            double offset = (i - (count - 1) / 2.0) * .115;
            double curve = i % 2 == 0 ? .14 : -.12;
            if (i != count - 1) tracks.add(new Track(angle + offset - curve, curve, false));
            double fraction = (i + 1) * 2.0 / (count * (count + 1));
            towers.add(new Tower(HCAL, angle + offset, e * fraction));
        }
    }
}
