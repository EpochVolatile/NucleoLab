package com.nucleolab.physics.climate;

/**
 * Islandable teaching microgrid, in integer FE and world ticks.
 * Limits and one-way storage loss are play parameters, not electrical ratings.
 */
public final class Dispatch {
    private Dispatch() {}

    public static final int PERIOD = 10, STORAGE = 24_000, SLOTS = 4, TRUNK = 96, BRANCHES = 16;
    public static final int BUS = 1_200, LINK = 2 * BUS, CHARGE = 360, DISCHARGE = 480;
    public enum Priority { ESSENTIAL, NORMAL, SURPLUS }

    public static int testRate(int setting) {
        return switch (setting) { case 1 -> 4; case 2 -> 12; case 3 -> 36; case 4 -> 96; default -> 0; };
    }
    public static int reserve(int percent, int capacity) {
        return (int) (Math.max(0L, capacity) * Math.clamp(percent, 0, 100) / 100);
    }
    public static int backupSeconds(int stored, int criticalPerTick) {
        return criticalPerTick <= 0 ? -1 : (int) (Math.max(0, stored) / (20L * criticalPerTick));
    }

    /** Conversion carries tenths of a unit. Arbitrarily small transfers cannot erase the loss. */
    public record Charge(int input, int saved, int dissipated, int carry) {}
    public static Charge charge(int supply, int room, int carry) {
        int n = Math.clamp(supply, 0, Math.clamp(room, 0, CHARGE));
        int scaled = n * 9 + Math.clamp(carry, 0, 9);
        return new Charge(n, scaled / 10, n - scaled / 10, scaled % 10);
    }

    public record Payment(int line, int battery) {
        public int total() { return line + battery; }
    }

    /** Mutable only for a single dispatch interval. A quote is free. Settle only the
     * energy that the destination really accepted, even if its simulation changed. */
    public static final class Window {
        private int line, bank, left = BUS, drawn;
        private final int floor;
        public Window(int line, int stored, int protectedCharge) {
            this.line = Math.clamp(line, 0, LINK);
            bank = Math.clamp(stored, 0, STORAGE * SLOTS);
            floor = Math.clamp(protectedCharge, 0, STORAGE * SLOTS);
        }
        public int discharge() { return drawn; }
        public int budget() { return left; }
        public int quote(Priority p, int demand) {
            int available = switch (p) {
                case ESSENTIAL -> bank;
                case NORMAL -> Math.max(0, bank - floor);
                case SURPLUS -> 0;
            };
            return Math.clamp(demand, 0, Math.min(left, line + Math.min(DISCHARGE - drawn, available)));
        }
        public Payment settle(Priority p, int accepted) {
            if (accepted < 0 || accepted > quote(p, accepted)) throw new IllegalArgumentException("Invalid settlement");
            int grid = Math.min(accepted, line), cell = accepted - grid;
            line -= grid;
            bank -= cell;
            drawn += cell;
            left -= accepted;
            return new Payment(grid, cell);
        }
        public Charge topUp(int free, int carry) {
            return charge(drawn > 0 ? 0 : Math.min(left, line), free, carry);
        }
    }
}
