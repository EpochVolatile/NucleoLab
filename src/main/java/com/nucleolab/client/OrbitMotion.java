package com.nucleolab.client;

/** Each effect has its own period. A common six-minute reset jumps the crystal by 154 degrees. */
final class OrbitMotion {
    private OrbitMotion() {}
    static double time(long tick, float partial) { return tick + (double)partial; }
    static float crystal(double time) { return (float)((time % 140) * Math.PI / 70); }
    static double sky(double time) { return (time * .015) % (2 * Math.PI); }
}
