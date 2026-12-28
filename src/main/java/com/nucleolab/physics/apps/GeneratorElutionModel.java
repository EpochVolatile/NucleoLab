package com.nucleolab.physics.apps;

import com.nucleolab.physics.nuclide.DecayEngine;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import java.util.LinkedHashMap;
import java.util.Map;

/** Expected nuclei on an ideal teaching column. Only the selected isomer is collected. */
public final class GeneratorElutionModel {
    public static final double MINIMUM_BATCH = 100;
    private GeneratorElutionModel() {}

    public record Elution(Map<String, Double> column, double collected) {
        public Elution { column = Map.copyOf(column); }
    }

    public static Map<String, Double> grow(Map<String, Double> column, double seconds) {
        return DecayEngine.step(column, seconds);
    }

    public static double firstPeakSeconds() {
        double p = NuclideRegistry.require("mo99").decayConstant();
        double d = NuclideRegistry.require("tc99m").decayConstant();
        return StrictMath.log(d / p) / (d - p);
    }

    public static Elution elute(Map<String, Double> column, double fraction) {
        if (!(fraction >= 0 && fraction <= 1)) throw new IllegalArgumentException("Collection fraction");
        var rest = new LinkedHashMap<>(column);
        double available = rest.getOrDefault("tc99m", 0.0);
        double taken = available * fraction;
        if (taken == available) rest.remove("tc99m");
        else rest.put("tc99m", available - taken);
        return new Elution(rest, taken);
    }

    public static double externalGamma(Map<String, Double> column) {
        return DecayEngine.activityBq(column) * 0.003;
    }
}
