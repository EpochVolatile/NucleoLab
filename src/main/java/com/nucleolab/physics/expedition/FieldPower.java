package com.nucleolab.physics.expedition;

import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.climate.Dispatch;

/**
 * Energy available to an autonomous recorder. One FE is a game unit.
 * Generation is sampled at the beginning of each elapsed world tick.
 * No downstream loads, surveys or external exports are invented while absent.
 */
public final class FieldPower {
    private FieldPower() {}

    public static final int CAPACITY = Dispatch.STORAGE;
    public static final double RECORDER = .02;
    public static final int DAY = 24_000;
    public static final int HORIZON = 100 * DAY;
    public static final int READING = 24;
    public static final int SPACING = 12;
    public static final int RUN = 1_200;
    private static final double EPSILON = 1e-9;

    public record Balance(double stored, long active, double generation) {
        public int whole() { return FieldPower.whole(stored); }
    }

    public static int whole(double stored) {
        if (!Double.isFinite(stored)) throw new IllegalArgumentException("energy");
        return Math.clamp((int) StrictMath.floor(stored + EPSILON), 0, CAPACITY);
    }

    /** A declining sequence of known game FE rates. Null means no generator. */
    private record Yield(double first, double slope) {
        double sum(long ticks) {
            if (ticks <= 0 || first == 0) return 0;
            if (ticks == 1) return first;
            return first * StrictMath.expm1(-slope * ticks) / StrictMath.expm1(-slope);
        }
        long peak(double cost, long ticks) {
            if (cost == 0 || ticks == 0) return ticks;
            if (first <= cost) return 0;
            return Math.min(ticks, (long) StrictMath.ceil(StrictMath.log(first / cost) / slope));
        }
    }

    public static Balance advance(Isotope cell, double activity, double stored, boolean drawer,
                                  boolean recorder, long ticks) {
        int capacity = drawer ? CAPACITY : 0;
        if (ticks < 0 || !(activity >= 0 && activity <= 1) || !(stored >= 0 && stored <= capacity))
            throw new IllegalArgumentException("invalid field interval");
        var rate = cell == null ? new Yield(0, 1) :
                new Yield(cell.fe(activity), StrictMath.log(2) / (20 * cell.gameSeconds()));
        double generated = rate.sum(ticks);
        if (!recorder) return new Balance(Math.min(capacity, stored + generated), 0, generated);

        // The surplus changes sign at most once. Clip the battery at that
        // internal maximum, even if the end of the interval is a deficit.
        long peak = rate.peak(RECORDER, ticks);
        double spilled = Math.max(0, stored + rate.sum(peak) - peak * RECORDER - capacity);
        double end = stored + generated - ticks * RECORDER - spilled;
        if (end >= -EPSILON) return new Balance(Math.clamp(end, 0, capacity), ticks, generated);
        // A brownout consumes the last partial tick. Once the generator can no
        // longer sustain the logger it cannot recover without a new supply.
        long lo = peak, hi = ticks;
        while (hi - lo > 1) {
            long mid = lo + (hi - lo) / 2;
            if (stored + rate.sum(mid) - mid * RECORDER - spilled >= -EPSILON) lo = mid;
            else hi = mid;
        }
        return new Balance(0, lo, generated);
    }

    /** Time assuming the recorder is the only consumer. HORIZON denotes a lower bound. */
    public static int lifetime(Isotope source, double activity, double stored, boolean drawer) {
        return (int) advance(source, activity, stored, drawer, true, HORIZON).active();
    }

    public static boolean separated(int x1, int z1, int x2, int z2) {
        double dx = (double)x1 - x2, dz = (double)z1 - z2;
        return dx * dx + dz * dz >= SPACING * SPACING;
    }

    public static int signal(double stored) {
        return Math.ceilDiv(15 * whole(stored), CAPACITY);
    }
}
