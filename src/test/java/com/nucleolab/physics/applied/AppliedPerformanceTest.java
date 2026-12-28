package com.nucleolab.physics.applied;

import com.nucleolab.physics.applied.GammaSterilizationSimulator.*;
import com.nucleolab.physics.applied.RadonSafetySimulator.*;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Warm-JVM Benchmark for 14.0.0 Applied Nuclear Industry, Radon Safety & Deep-Space RTG Kernels (n = 3,000, exact replay). */
class AppliedPerformanceTest {
    @Test
    void benchmarkAllAppliedNuclearKernels() {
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
            assertEquals(hashes[i], step(i), 0.0, "Non-deterministic applied kernel replay at step " + i);
        }
        Arrays.sort(nanos);
        double meanMs = Arrays.stream(nanos).average().orElse(0.0) / 1e6;
        double p50 = nanos[(int) (timed * 0.50)] / 1e6;
        double p95 = nanos[(int) (timed * 0.95)] / 1e6;
        double p99 = nanos[(int) (timed * 0.99)] / 1e6;
        double max = nanos[timed - 1] / 1e6;
        System.out.printf("AppliedPerformanceTest (14.0.0 Gamma + Radon + MMRTG, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                timed, meanMs, p50, p95, p99, max);
        assertTrue(meanMs < 2.0, "Applied nuclear kernels must stay far under 50 ms tick budget");
    }

    private static double step(int i) {
        var g = GammaSterilizationSimulator.evaluate(new PlantInput(
                ProductBatch.values()[i % 3], true, true, 0.35 + (i % 5) * 1.1, (i & 1) == 0));
        var r = RadonSafetySimulator.evaluate(new HomeInput(
                BedrockType.values()[i % 3], (i & 1) == 0, (i & 2) != 0, (i & 4) != 0));
        var m = RtgThermoelectricSimulator.evaluate(new RtgBayInput(
                RtgIsotope.values()[i % 4], ConverterType.values()[i % 2], true, i % 50, true, true));
        return g.absorbedDoseKGy() + r.indoorRadonBqPerM3() + m.electricWattsAtYear() + m.powerCurve25()[12];
    }
}
