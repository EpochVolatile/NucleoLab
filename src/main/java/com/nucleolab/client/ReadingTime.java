package com.nucleolab.client;

/** The native toast's clock starts after its slide-in. Charge only visible time. */
final class ReadingTime {
    private long previous, displayed;
    private boolean paused;
    long update(long elapsed, boolean hidden) {
        if (!hidden && !paused) displayed += Math.max(0, elapsed - previous);
        previous = elapsed;
        paused = hidden;
        return displayed;
    }
}
