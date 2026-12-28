package com.nucleolab.physics;

/** Reject undefined sensor inputs before a comparison or clamp can report a successful run. */
public final class Quantities {
    private Quantities() {}

    public static void requireFinite(double... values) {
        for (double value : values)
            if (!Double.isFinite(value)) throw new IllegalArgumentException("Non-finite measurement");
    }

    public static double nonnegative(double value) {
        if (value < 0 || !Double.isFinite(value)) throw new IllegalArgumentException("Invalid magnitude");
        return value;
    }
}
