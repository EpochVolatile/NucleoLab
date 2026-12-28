package com.nucleolab.physics.reactor;

/** A fixed, binary mass ledger for one classroom batch. No individual stages or machine settings. */
public final class CentrifugeCascadeModel {
    public static final double NATURAL = .0072;
    public static final double PRODUCT = .045;
    public static final double TAILS = .0025;
    public static final Batch BATCH = split(1);

    private CentrifugeCascadeModel() {}

    public record Stream(double mass, double fraction235) {
        public double uranium235() { return mass * fraction235; }
        public double uranium238() { return mass - uranium235(); }
    }

    /** Each of the two output items represents a whole stream, with a different mass. */
    public record Batch(Stream feed, Stream enriched, Stream depleted) {}

    public static Batch split(double mass) {
        if (!Double.isFinite(mass) || mass < 0) throw new IllegalArgumentException("Invalid batch mass");
        double enriched = mass * ((NATURAL - TAILS) / (PRODUCT - TAILS));
        return new Batch(new Stream(mass, NATURAL), new Stream(enriched, PRODUCT), new Stream(mass - enriched, TAILS));
    }
}
