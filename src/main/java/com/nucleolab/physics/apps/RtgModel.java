package com.nucleolab.physics.apps;

import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.radiation.DoseBreakdown;

/** Model heat units per tick. Output and external channels refer to a sealed game cartridge. */
public final class RtgModel {
    public static final double EFFICIENCY = 0.065;
    public record Output(double heat, double fePerTick, DoseBreakdown external) {}

    private RtgModel() {}

    public static Output output(String id, double remaining) {
        if (!(remaining >= 0 && remaining <= 1)) throw new IllegalArgumentException("Invalid core fraction");
        double rated = switch (id) {
            case "pu238" -> 12;
            case "sr90" -> 8;
            default -> throw new IllegalArgumentException("Unsupported RTG core");
        };
        double heat = rated * remaining / EFFICIENCY;
        // The Pu alpha particles stop in the capsule. Sr/Y betas also produce bremsstrahlung.
        var field = id.equals("pu238") ? new DoseBreakdown(0, 0, 0.04 * remaining, 0)
                : new DoseBreakdown(0, 1.6 * remaining, 3 * remaining, 0);
        return new Output(heat, heat * EFFICIENCY, field);
    }

    public static Output atTime(String id, double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("Invalid core age");
        return output(id, StrictMath.exp(-NuclideRegistry.require(id).decayConstant() * seconds));
    }
}
