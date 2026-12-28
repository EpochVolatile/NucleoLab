package com.nucleolab.physics.collider;

import java.util.List;

/** One selected channel per particle. Pair thresholds, single resonances and visible tags differ. */
public enum EnergyTier {
    LOW(.1, 40), LIGHT(2, 80), FLAVOUR(15, 160), ELECTROWEAK(100, 320), HIGGS(250, 500), TOP(500, 800);

    public static final List<EnergyTier> ALL = List.of(values());
    public final double sqrtSGeV;
    public final int costFe;
    private final List<StandardModelParticle> available;

    EnergyTier(double centerOfMass, int cost) {
        sqrtSGeV = centerOfMass;
        costFe = cost;
        available = StandardModelParticle.ALL.stream().filter(this::allows).toList();
    }

    public List<StandardModelParticle> available() { return available; }

    public boolean allows(StandardModelParticle particle) {
        double m = particle.massGeV().orElse(0);
        double threshold = switch (particle) {
            case W_BOSON, Z_BOSON, HIGGS_BOSON -> m;
            case UP, DOWN, STRANGE, GLUON -> Math.max(2, 2 * m);
            // The exercise identifies neutrino flavour using a supplied charged-lepton tag.
            case ELECTRON_NEUTRINO -> 2 * StandardModelParticle.ELECTRON.massGeV().orElseThrow();
            case MUON_NEUTRINO -> 2 * StandardModelParticle.MUON.massGeV().orElseThrow();
            case TAU_NEUTRINO -> 2 * StandardModelParticle.TAU.massGeV().orElseThrow();
            default -> 2 * m;
        };
        return sqrtSGeV >= threshold;
    }
}
