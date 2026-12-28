package com.nucleolab.physics.particle;

/** Rest energies in MeV. The remaining values select recognizable teaching tracks. */
public enum ParticleSpecies {
    ALPHA(2, 3727.37941, 5.0, 2.45, 0.001, 0.63),
    ELECTRON(-1, 0.51099895, 0.50, 0.91, 0.038, 1.95),
    POSITRON(1, 0.51099895, 0.50, 0.91, 0.038, 1.95),
    COSMIC_MUON(-1, 105.658376, 3000, 1.17, 0.00045, 3.0),
    PROTON(1, 938.272089, 6.0, 1.7, 0.005, 1.2);

    public final int q;
    public final double massMeV;
    public final double kineticEnergyMeV;
    public final double width;
    public final double jitter;
    public final double range;

    ParticleSpecies(int charge, double mass, double energy, double width, double jitter, double range) {
        this.q = charge;
        this.massMeV = mass;
        this.kineticEnergyMeV = energy;
        this.width = width;
        this.jitter = jitter;
        this.range = range;
    }

    public int charge(long seed) {
        return this == COSMIC_MUON && (seed & 1L) != 0 ? 1 : q;
    }

    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
}
