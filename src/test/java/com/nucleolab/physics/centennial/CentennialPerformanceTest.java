package com.nucleolab.physics.centennial;

import com.nucleolab.physics.centennial.MuographyTomographySimulator.*;
import com.nucleolab.physics.centennial.TritiumFuelCycleSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Warm-JVM Benchmark for 15.0.0 Centennial Muography & 24 K Tritium Fuel-Cycle Kernels (n = 3,000, exact replay). */
class CentennialPerformanceTest {
    @Test
    void benchmarkCentennialCapstoneKernels() {
        final int warmup = 2000, timed = 3000;
        for (int i = 0; i < warmup; i++) step(i);

        long[] nanos = new long[timed];
        double[] hashes = new double[timed];
        for (int i = 0; i < timed; i++) {
            long t0 = System.nanoTime();
            hashes[i] = step(i);
            nanos[i] = System.nanoTime() - t0;
        }
        for (int i = 0; i < timed; i++) {
            assertEquals(hashes[i], step(i), 0.0, "Non-deterministic centennial kernel replay at step " + i);
        }
        Arrays.sort(nanos);
        double meanMs = Arrays.stream(nanos).average().orElse(0.0) / 1e6;
        double p50 = nanos[(int) (timed * 0.50)] / 1e6;
        double p95 = nanos[(int) (timed * 0.95)] / 1e6;
        double p99 = nanos[(int) (timed * 0.99)] / 1e6;
        double max = nanos[timed - 1] / 1e6;
        System.out.printf("CentennialPerformanceTest (15.0.0 Muography + 24K Tritium, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                timed, meanMs, p50, p95, p99, max);
        assertTrue(meanMs < 2.0, "Centennial kernels must stay far under 50 ms tick budget");
    }

    private static double step(int i) {
        var m = MuographyTomographySimulator.evaluate(new MuographyInput(
                ScanTarget.values()[i % 3], true, 10 + (i % 40), (i & 1) == 0));
        var t = TritiumFuelCycleSimulator.evaluate(new FuelPlantInput(
                60 + (i % 30), true, 24.0, true, true, (i & 1) == 0));
        return m.discoverySigma() + m.tomogram10x10()[44] + t.tritiumBreedingRatio() + t.dtPurityPct();
    }
}
