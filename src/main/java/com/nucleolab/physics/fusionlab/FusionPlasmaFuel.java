package com.nucleolab.physics.fusionlab;

/**
 * Experimental fusion plasma fuels. Most existing magnetic confinement facilities (EAST, HL-3,
 * W7-X, KSTAR, J-TEXT, NSTX-U, KTX) run non-tritium D-D plasmas for physics studies, whereas
 * burning-plasma facilities (ITER, BEST, JET, SPARC) use D-T fuel.
 */
public enum FusionPlasmaFuel {
    DD("dd", 42.0, 95.0, 0.34, 0.38, false),
    DT("dt", 15.0, 5.2, 14.1 / 17.6, 1.0, true),
    D_HE3("d_he3", 58.0, 68.0, 0.008, 0.92, false);

    public final String id;
    public final double optimumKeV;
    public final double minimumTriple;
    public final double neutronFraction;
    public final double reactivityScale;
    public final boolean requiresTritium;

    FusionPlasmaFuel(String id, double optimumKeV, double minimumTriple, double neutronFraction,
                     double reactivityScale, boolean requiresTritium) {
        this.id = id;
        this.optimumKeV = optimumKeV;
        this.minimumTriple = minimumTriple;
        this.neutronFraction = neutronFraction;
        this.reactivityScale = reactivityScale;
        this.requiresTritium = requiresTritium;
    }

    public double chargedFraction() {
        return 1.0 - neutronFraction;
    }

    public static FusionPlasmaFuel byId(String id) {
        for (var f : values()) {
            if (f.id.equals(id)) return f;
        }
        return DT;
    }
}
