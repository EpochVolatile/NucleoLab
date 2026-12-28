package com.nucleolab.physics.fusion;

/** Product energies are in MeV. Lawson scales and the residual side channel are game parameters. */
public enum FusionFuel {
    DT(3.5, 14.1, 16, 5.2, 14.1 / 17.6),
    D_HE3(3.6, 14.7, 60, 72, .003);

    public final double alphaMeV;
    public final double partnerMeV;
    public final double optimumKeV;
    public final double minimumTriple;
    public final double neutronFraction;

    FusionFuel(double alpha, double partner, double optimum, double minimum, double fraction) {
        alphaMeV = alpha;
        partnerMeV = partner;
        optimumKeV = optimum;
        minimumTriple = minimum;
        neutronFraction = fraction;
    }

    public double chargedFraction() { return 1 - neutronFraction; }
}
