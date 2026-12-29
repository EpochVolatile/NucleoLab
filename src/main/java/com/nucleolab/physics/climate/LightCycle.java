package com.nucleolab.physics.climate;

/**
 * Discrete survival lesson. FE, light levels, game ticks and the carbon budget
 * are play values. No conversion from lumens or watts, no measured emission factor.
 */
public final class LightCycle {
    private LightCycle() {}

    public static final int LIFE = 12_000, ACCOUNT = 200;
    public static final double GRAMS = 24;
    public static final int CHECK = 10, SERVICE = 40, WIRE_LIMIT = 128, LIGHT_LIMIT = 32;
    public enum Fixture {
        STRIP(1, 12), BAY(2, 14), FLOOD(3, 15);

        public final int rate, light;
        Fixture(int rate, int light) {
            this.rate = rate;
            this.light = light;
        }
        public int pulse() { return rate * SERVICE; }
    }

    public record Burn(int left, double grams, int stage, int untilNext) {
        public int seconds() { return Math.ceilDiv(left, 20); }
    }

    public static Burn burn(int stored, long elapsed) {
        int previous = Math.clamp(stored, 0, LIFE);
        int consumed = (int) Math.clamp(elapsed, 0L, previous);
        int left = previous - consumed;
        int stage = left == 0 ? 0 : left <= 600 ? 1 : left <= 2400 ? 2 : 3;
        int boundary = stage == 3 ? 2400 : stage == 2 ? 600 : 0;
        return new Burn(left, consumed * GRAMS / LIFE, stage, Math.min(ACCOUNT, left - boundary));
    }

    public static int light(int stage) {
        return switch (stage) { case 3 -> 14; case 2 -> 10; case 1 -> 5; default -> 0; };
    }

    /** Add a paid interval only when the existing credit is almost gone.
     * Another feed walking the same loop in this tick sees a full reservation. */
    public static boolean due(long now, long paidThrough) {
        return paidThrough <= now || paidThrough - now <= CHECK;
    }
    public static long renew(long now, long paidThrough) {
        return Math.max(now, paidThrough) + SERVICE;
    }

    /** Whole pulses only. The start moves on shortage, including across restarts. */
    public static int next(int start, int count, boolean shortfall) {
        return count == 0 ? 0 : (Math.floorMod(start, count) + (shortfall ? 1 : 0)) % count;
    }
}
