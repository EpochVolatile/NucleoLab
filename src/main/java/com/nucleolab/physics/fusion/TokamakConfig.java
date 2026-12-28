package com.nucleolab.physics.fusion;

/** The cold magnet count is checked against the teaching ring. */
public record TokamakConfig(int coilCount, int blanketCount, boolean vacuumValid, boolean cryoCooled) {
    public static final int COILS = 13;
    public static final int BLANKETS = 19;
    public static final TokamakConfig COMPLETE = new TokamakConfig(COILS, BLANKETS, true, true);

    public boolean sealed() { return vacuumValid && coilCount >= COILS && blanketCount >= BLANKETS; }
    public boolean ready() { return sealed() && cryoCooled; }
}
