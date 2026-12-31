package com.nucleolab.physics.feedback;

/** Display shaft with a first-order response. The angle is the integral of speed,
 * not absolute time times the latest speed. One turn per second is 60 display rpm. */
public final class Drive {
    public enum Shaft {
        TURBINE(3600, 58, .12), DRUM(1, 92, .30), FAN(1, 71, .17), TOWER(1, 42, .65);
        private final double scale, response;
        Shaft(double rated, double shown, double seconds) {
            scale = shown / rated;
            response = seconds;
        }
    }

    private final Shaft shaft;
    private double then = Double.NaN, rpm, setpoint, angle;

    public Drive(Shaft shaft) { this.shaft = shaft; }
    public double rpm() { return rpm; }

    /** Input is the simulated rpm for the turbine and a drive fraction otherwise.
     * Same-timestamp shadow passes are idempotent. A long invisible interval
     * resumes at the new speed without integrating all the unseen revolutions. */
    public double sample(double ticks, double input) {
        if (!Double.isFinite(ticks)) return angle;
        double next = Double.isFinite(input) ? Math.clamp(input * shaft.scale, 0, 100) : 0;
        double dt = (ticks - then) / 20;
        if (Double.isNaN(then) || dt > 1 || dt < -.1) {
            rpm = next;
        } else if (dt > 0) {
            double change = (setpoint - rpm) * -Math.expm1(-dt / shaft.response);
            angle = (angle + 6 * (setpoint * dt - change * shaft.response)) % 360;
            rpm += change;
            if (setpoint == 0 && rpm < 1e-10) rpm = 0;
        } else if (dt < 0) return angle;
        then = ticks;
        setpoint = next;
        return angle;
    }

    /** Logarithmic game mapping, not a calibration of dose to detector counts. */
    public static double strength(double rate) {
        return Double.isFinite(rate) ? Math.min(1, Math.log1p(Math.max(0, rate)) / 6) : 0;
    }
    public static double expected(double rate) { return .008 + .59 * strength(rate); }

    /** Invert the Poisson CDF for a 50 ms listening window. One independent uniform
     * variate per tick, including consecutive windows and multiple arrivals. */
    public static int pulses(double rate, double draw) {
        if (!(draw >= 0 && draw < 1)) return 0;
        double mean = expected(rate), mass = Math.exp(-mean);
        int count = 0;
        while (draw >= mass && count < 20) {
            draw -= mass;
            mass *= mean / ++count;
        }
        return count;
    }

    /** Coarse audio load steps do not affect the energy transaction. */
    public static int load(double fe, double nominal) {
        if (!Double.isFinite(fe) || !(fe > 0) || !(nominal > 0)) return 0;
        return Math.clamp((int)Math.ceil(16 * Math.sqrt(fe / nominal)), 1, 16);
    }
    /** Identical loops can be phase-aligned. Bound the sum of their linear gains. */
    public static float loopGain(int voices) {
        return voices>0 ? 1f/voices : 0f;
    }

    public static float turbinePitch(double rpm, int step) {
        double speed = Double.isFinite(rpm) ? Math.clamp(rpm / 3600, 0, 1) : 0;
        return (float)(.62 + .53 * speed + .19 * Math.clamp(step,0,16) / 16);
    }
}
