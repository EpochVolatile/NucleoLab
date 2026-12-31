package com.nucleolab.physics.engineering;

/** Teaching economy, not industrial limits. One work unit fits a small block or
 * one panel of a purchased assembly. The controller spends whole FE only. */
public final class SiteWork {
    private SiteWork() {}

    public static final int BUFFER = 64000;
    public static final int UNIT_FE = 32;
    public static final int CALIBRATION_FE = 160;

    /** An aborted job is never experience. A safe withdrawal is not an accident.
     * A master needs different jobs and experience at the journeyman tier. */
    public record Service(int projects, int points, int skilled, int safeRun, int drills) {
        public static final Service FIRST = new Service(0, 0, 0, 0, 0);

        public int grade() {
            if (points >= 12 && skilled >= 2 && safeRun >= 3) return 3;
            if (points >= 4 && projects >= 2 && safeRun >= 2) return 2;
            return 1;
        }

        public Service accept(int tier) {
            if (tier < 0 || tier > grade()) throw new IllegalArgumentException("Wrong project tier");
            return new Service(credit(projects, 1), credit(points, 1 + tier),
                    credit(skilled, tier >= 2 ? 1 : 0), credit(safeRun, 1), drills);
        }

        public Service incident() {
            return new Service(projects, points, skilled, 0, drills);
        }

        /** A paid repair may clear a post-incident restriction. It cannot mint XP,
         * research credits, skilled projects or drill awards. */
        public Service safeRepair() {
            return safeRun>=3?this:new Service(projects,points,skilled,safeRun+1,drills);
        }

        public Service safeDrill() {
            return new Service(projects, points, skilled, credit(safeRun, 1), credit(drills, 1));
        }

        private static int credit(int value, int delta) {
            return Math.clamp((long) value + delta, 0, Integer.MAX_VALUE);
        }
    }

    public enum Shift { CLEAR, LIGHT, RECOVERED, MEDICAL, SHELTER }

    public static Shift shift(int stage, boolean convalescent, boolean danger) {
        if (danger) return Shift.SHELTER;
        if (stage >= 2) return Shift.MEDICAL;
        if (stage == 1) return Shift.LIGHT;
        return convalescent ? Shift.RECOVERED : Shift.CLEAR;
    }

    /** Work is metered in ticks per volley and panels per volley. A trickle of
     * power still makes progress. A medical or shelter stop spends nothing. */
    public record Pace(int interval, int panels) {}
    public static Pace support(Pace base,boolean overdue,boolean optics,boolean qualified){
        if(base.panels()==0)return base;
        int interval=Math.max(1,base.interval()-(optics?1:0));
        int panels=base.panels()+(optics?1:0)+(qualified?1:0);
        return new Pace(overdue?interval*2:interval,overdue?Math.max(1,panels/2):panels);
    }
    public static Pace pace(int grade, int storedFE, Shift shift) {
        if (grade < 1 || grade > 3) throw new IllegalArgumentException("Worker level");
        if (shift == Shift.MEDICAL || shift == Shift.SHELTER || storedFE < UNIT_FE)
            return new Pace(0, 0);
        int band = storedFE >= 12000 ? 3 : storedFE >= 1200 ? 2 : 1;
        int panels = grade * band;
        // At starter power a new recruit still places a single paid panel.
        // Shorten the wait without changing the training or energy bill.
        int ticks = grade == 1 && band == 1 ? 7 : 11 - grade - 2 * band;
        if (shift == Shift.LIGHT) ticks *= 2;
        if (shift == Shift.RECOVERED) panels += band;
        return new Pace(ticks, Math.min(storedFE / UNIT_FE, panels));
    }
}
