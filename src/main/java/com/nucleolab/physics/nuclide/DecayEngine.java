package com.nucleolab.physics.nuclide;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Expected populations, including daughters born and decaying within one update.
 * Uniformization keeps every coefficient nonnegative. Scaling and squaring makes
 * a long absence logarithmic in elapsed time, with no virtual tick loop.
 */
public final class DecayEngine {
    private DecayEngine() {}

    public static Map<String, Double> step(Map<String, Double> inventory, double dtSeconds) {
        if (!Double.isFinite(dtSeconds) || dtSeconds < 0) throw new IllegalArgumentException("Elapsed time");
        var active = new TreeSet<String>();
        for (var entry : inventory.entrySet()) {
            amount(entry.getValue());
            NuclideRegistry.require(entry.getKey());
            if (entry.getValue() > 0) active.add(entry.getKey());
        }
        List<String> ids = new ArrayList<>(active);
        double fastest = 0;
        for (int i = 0; i < ids.size(); i++) {
            var spec = NuclideRegistry.require(ids.get(i));
            fastest = Math.max(fastest, spec.decayConstant());
            for (var branch : spec.branches()) {
                if (active.add(branch.daughterId())) ids.add(branch.daughterId());
            }
        }
        if (fastest == 0 || dtSeconds == 0) return Map.copyOf(inventory);

        int size = ids.size();
        double[][] jumps = new double[size][size];
        for (int i = 0; i < size; i++) {
            var spec = NuclideRegistry.require(ids.get(i));
            double probability = spec.decayConstant() / fastest;
            jumps[i][i] = 1 - probability;
            for (var branch : spec.branches()) {
                jumps[i][ids.indexOf(branch.daughterId())] += probability * branch.branchingRatio();
            }
        }

        double time = fastest * dtSeconds;
        int squares = 0;
        while (time > 1) {
            time *= 0.5;
            squares++;
        }
        double[][] transfer = poissonMixture(jumps, time);
        for (int i = 0; i < squares; i++) {
            transfer = multiply(transfer, transfer);
            normalize(transfer);
        }

        Map<String, Double> updated = new LinkedHashMap<>();
        for (int j = 0; j < size; j++) {
            double population = 0;
            for (int i = 0; i < size; i++) {
                population += inventory.getOrDefault(ids.get(i), 0.0) * transfer[i][j];
            }
            if (population > 0) updated.put(ids.get(j), amount(population));
        }
        return Collections.unmodifiableMap(updated);
    }

    private static double[][] poissonMixture(double[][] jumps, double time) {
        int size = jumps.length;
        double[][] sum = new double[size][size];
        double[][] power = new double[size][size];
        double weight = StrictMath.exp(-time);
        for (int i = 0; i < size; i++) {
            sum[i][i] = weight;
            power[i][i] = 1;
        }
        for (int k = 1; weight > 1e-19; k++) {
            weight *= time / k;
            power = multiply(power, jumps);
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) sum[i][j] += weight * power[i][j];
            }
        }
        normalize(sum);
        return sum;
    }

    private static double[][] multiply(double[][] left, double[][] right) {
        int n = left.length;
        var product = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) {
                if (left[i][k] == 0) continue;
                for (int j = 0; j < n; j++) product[i][j] += left[i][k] * right[k][j];
            }
        }
        return product;
    }

    // Each simulated branch leaves exactly one residual nucleus. Bound rounding drift after squaring.
    private static void normalize(double[][] matrix) {
        for (double[] row : matrix) {
            double sum = 0;
            for (double value : row) sum += value;
            for (int j = 0; j < row.length; j++) row[j] /= sum;
        }
    }

    /** Decays per simulated second. Do not interpret scaled classroom populations as measured activity. */
    public static double activityBq(String id, double population) {
        return rate(NuclideRegistry.require(id).decayConstant() * amount(population));
    }

    public static double activityBq(Map<String, Double> inventory) {
        double total = 0;
        for (var id : new TreeSet<>(inventory.keySet())) total += activityBq(id, inventory.get(id));
        return rate(total);
    }

    /** Emitted particles or photons per simulated second, with both branch and line weights. */
    public static Map<RadiationType, Double> instantaneousSourceStrength(Map<String, Double> inventory) {
        var rates = new EnumMap<RadiationType, Double>(RadiationType.class);
        for (var type : RadiationType.values()) rates.put(type, 0.0);
        for (var id : new TreeSet<>(inventory.keySet())) {
            double activity = activityBq(id, inventory.get(id));
            for (var branch : NuclideRegistry.require(id).branches()) {
                for (var line : branch.emissions()) {
                    rates.merge(line.type(), activity * branch.branchingRatio() * line.intensityPerDecay(), Double::sum);
                }
            }
        }
        rates.values().forEach(DecayEngine::rate);
        return Collections.unmodifiableMap(rates);
    }

    private static double rate(double value) {
        if (value < 0 || !Double.isFinite(value)) throw new IllegalArgumentException("Unrepresentable decay rate");
        return value;
    }

    private static double amount(double value) {
        if (value < 0 || !Double.isFinite(value)) throw new IllegalArgumentException("Invalid population " + value);
        return value;
    }
}
