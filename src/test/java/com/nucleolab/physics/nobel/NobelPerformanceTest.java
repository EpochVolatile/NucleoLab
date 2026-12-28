package com.nucleolab.physics.nobel;

import com.nucleolab.physics.nobel.BubbleChamberSimulator.*;
import com.nucleolab.physics.nobel.MossbauerGravitySimulator.*;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NobelPerformanceTest {
    @Test
    void benchmarkAllNobelPhysicsKernels() {
        int warmup = 1500, n = 3000;
        double checksum = 0;
        for (int i = 0; i < warmup; i++) checksum += step(i);

        long[] ns = new long[n];
        double[] replay = new double[n];
        for (int i = 0; i < n; i++) {
            long t0 = System.nanoTime();
            replay[i] = step(i);
            ns[i] = System.nanoTime() - t0;
        }
        for (int i = 0; i < n; i++) assertEquals(replay[i], step(i), 0.0);
        Arrays.sort(ns);
        double meanMs = Arrays.stream(ns).average().orElse(0) / 1e6;
        double p50 = ns[(int) (n * 0.50)] / 1e6;
        double p95 = ns[(int) (n * 0.95)] / 1e6;
        double p99 = ns[(int) (n * 0.99)] / 1e6;
        double max = ns[n - 1] / 1e6;
        System.out.printf("NobelPerformanceTest (12.0.0 Bubble + Super-K/SNO + Mossbauer GR, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, meanMs, p50, p95, p99, max);
        assertTrue(checksum != 0 && p95 < 5.0);
    }

    private static double step(int i) {
        var b = BubbleChamberSimulator.evaluate(new ChamberInput(
                BubbleEventKind.values()[i % 3], 27.0, true, 2.5, true, true));
        var s = SolarNeutrinoSimulator.evaluate(new NeutrinoObsInput(
                (i & 1) == 0 ? ObservatoryMode.SUPER_KAMIOKANDE_H2O : ObservatoryMode.SNO_HEAVY_WATER_D2O,
                RingChannel.values()[i % 4], true, true, true, 180.0, true));
        var m = MossbauerGravitySimulator.evaluate(new MossbauerInput(
                true, true, 22.5, 0.736, (i & 2) == 0, true));
        return b.gyroradiusMeters() + s.pmtRing12x12()[i % 144] + m.spectrum24()[i % 24];
    }
}
