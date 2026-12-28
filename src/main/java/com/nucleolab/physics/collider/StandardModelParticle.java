package com.nucleolab.physics.collider;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

import static com.nucleolab.physics.collider.StandardModelParticle.Family.*;
import static com.nucleolab.physics.collider.StandardModelParticle.Signature.*;

/** PDG 2024 central values in GeV. The mass convention and historical milestones are listed in docs/PHYSICS.md. */
public enum StandardModelParticle {
    UP("u", QUARK, "0.00216", 2, 1968, JET),
    DOWN("d", QUARK, "0.00470", -1, 1968, JET),
    CHARM("c", QUARK, "1.2730", 2, 1974, JET),
    STRANGE("s", QUARK, "0.0935", -1, 1964, JET),
    TOP("t", QUARK, "172.57", 2, 1995, JET),
    BOTTOM("b", QUARK, "4.183", -1, 1977, JET),
    ELECTRON("e", LEPTON, "0.00051099895000", -3, 1897, ECAL),
    MUON("μ", LEPTON, "0.1056583755", -3, 1937, TRACK),
    TAU("τ", LEPTON, "1.77693", -3, 1975, TRACK),
    ELECTRON_NEUTRINO("νe", LEPTON, "", 0, 1956, MISSING),
    MUON_NEUTRINO("νμ", LEPTON, "", 0, 1962, MISSING),
    TAU_NEUTRINO("ντ", LEPTON, "", 0, 2000, MISSING),
    PHOTON("γ", GAUGE, "0", 0, 1905, ECAL),
    GLUON("g", GAUGE, "0", 0, 1979, JET),
    W_BOSON("W", GAUGE, "80.3692", 3, 1983, RESONANCE),
    Z_BOSON("Z", GAUGE, "91.1880", 0, 1983, RESONANCE),
    HIGGS_BOSON("H", SCALAR, "125.20", 0, 2012, RESONANCE);

    public enum Family { QUARK, LEPTON, GAUGE, SCALAR }
    public enum Signature { TRACK, ECAL, JET, MISSING, RESONANCE }

    public static final List<StandardModelParticle> ALL = List.of(values());
    public static final List<String> IDS = Arrays.stream(values()).map(StandardModelParticle::id).toList();
    public final String symbol;
    public final Family family;
    public final int chargeThirds;
    public final int discoveryYear;
    public final Signature signature;
    private final String id;
    private final OptionalDouble mass;
    private final String massText;

    StandardModelParticle(String symbol, Family family, String gev, int thirds, int year, Signature signature) {
        id = name().toLowerCase(Locale.ROOT);
        this.symbol = symbol;
        this.family = family;
        chargeThirds = thirds;
        discoveryYear = year;
        this.signature = signature;
        // A flavour neutrino is a superposition. It has no single tabulated rest mass.
        mass = gev.isEmpty() ? OptionalDouble.empty() : OptionalDouble.of(Double.parseDouble(gev));
        massText = gev.isEmpty() ? "" : mass.getAsDouble() >= 1
                ? gev + " GeV" : new java.math.BigDecimal(gev).movePointRight(3).toPlainString() + " MeV";
    }

    public String id() { return id; }
    public OptionalDouble massGeV() { return mass; }
    public String massText() { return massText; }
    public boolean neutrino() { return signature == MISSING; }
    public double spin() { return family == SCALAR ? 0 : family == GAUGE ? 1 : .5; }
    public String chargeText() {
        if (this == W_BOSON) return "±1";
        return switch (chargeThirds) {
            case -3 -> "−1";
            case -1 -> "−1/3";
            case 2 -> "+2/3";
            default -> "0";
        };
    }
}
