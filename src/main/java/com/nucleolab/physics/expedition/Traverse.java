package com.nucleolab.physics.expedition;

/** A playable motor response at 20 ticks per second, not a lunar dynamics model. */
public final class Traverse {
    private Traverse() {}
    public static final double TOP = .30, REVERSE = .13;
    public static final double WHEELBASE = 2.30, TRACK = 1.80, WHEEL = .818, WIDTH = .23;
    public static final double CHASSIS = 3.10, CLEARANCE = .36, HEIGHT = 1.14;
    // Mount the telemetry mast on the aft quarter, outside both forward sight lines.
    public static final double MAST = -1.22;
    public static final int TIMEOUT = 9;
    public static final int FIRST_TRIP = 16;
    public static final int CLIMB = 12;

    public record Motion(double speed, float yaw, int energy, boolean stalled) {
        public int cost(double rise) {
            return energy + (int)StrictMath.ceil(CLIMB * Math.clamp(rise, 0, 1));
        }
    }
    private static double slow(double speed, double step) {
        return Math.copySign(Math.max(0, Math.abs(speed) - step), speed);
    }
    public static Motion command(double current, int forward, int left, boolean brake, int riders, int stored) {
        if (!Double.isFinite(current) || forward < -1 || forward > 1 || left < -1 || left > 1 ||
                riders < 0 || riders > 2 || stored < 0)
            throw new IllegalArgumentException("drive command");
        double speed = Math.clamp(current, -REVERSE, TOP);
        boolean thrust = forward != 0 && !brake && riders > 0;
        if (brake || riders == 0) speed = slow(speed, .052);
        else if (!thrust) speed = slow(speed, .013);
        else if (speed * forward < 0) speed = slow(speed, .032);
        else speed = Math.clamp(speed + .012 * forward, -REVERSE, TOP);

        // Front and rear axles steer in opposite directions. Sitting still
        // cannot pivot a three-metre chassis through an obstacle.
        float yaw = riders == 0 || speed == 0 || left == 0 ? 0 : (float)(-left * speed * 16);
        int fee = thrust ? 6 + (int)StrictMath.ceil(12 * Math.abs(speed) / TOP)
                + (riders == 2 ? 2 : 0) + Math.abs(left) : 0;
        if (stored < fee) return new Motion(0,0,0,true);
        return new Motion(speed,yaw,fee,false);
    }
    /** Front and rear knuckles steer in opposite directions. */
    public static int wheelYaw(int steering, int axle) {
        return steering * axle * 14;
    }
    public static double wheelDegrees(double distance) {
        return distance * 360 / (Math.PI * WHEEL);
    }
    /** Constant-speed level travel on the drawer alone, without charging, slopes or turns. */
    public static double nominalRange(int fe,int riders) {
        int cost=command(TOP,1,0,false,Math.max(1,riders),Integer.MAX_VALUE).energy();
        return TOP*(Math.max(0,fe)/cost);
    }
    public static double kph(double speed) { return Math.abs(speed) * 20 * 3.6; }
}
