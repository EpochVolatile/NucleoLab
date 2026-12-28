package com.nucleolab.physics.quantum;

import com.nucleolab.physics.quantum.BindingEnergySimulator.ReactionChannel;
import com.nucleolab.physics.quantum.PenningTrapSimulator.*;
import com.nucleolab.physics.quantum.WuParitySimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuantumPerformanceTest {
    @Test
    void benchmarkAllQuantumPrecisionKernels() {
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
        System.out.printf("QuantumPerformanceTest (13.0.0 SEMF + Penning Trap + Wu 10mK Parity, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, meanMs, p50, p95, p99, max);
        assertTrue(checksum != 0 && p95 < 5.0);
    }

    private static double step(int i) {
        var b = BindingEnergySimulator.evaluate(ReactionChannel.values()[i % 4]);
        var p = PenningTrapSimulator.evaluate(new TrapInput(
                TrappedIon.values()[i % 3], 7.0, true, true, 0.0, true));
        var w = WuParitySimulator.evaluate(new WuInput(true, 0.01, (i & 1) == 0 ? 1 : -1, true));
        return b.baCurve32()[i & 31] + p.cyclotronFreqMHz() + w.measuredAsymmetryPct();
    }
}
