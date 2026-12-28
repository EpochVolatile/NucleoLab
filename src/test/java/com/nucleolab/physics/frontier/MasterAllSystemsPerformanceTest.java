package com.nucleolab.physics.frontier;

import com.nucleolab.physics.frontier.AdsTransmutationSimulator.AdsInput;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Warm-JVM Master Benchmark for 10.0.0 Space NTR, Kilopower, ADS & Monumental Scanners (n = 3,000, exact replay). */
class MasterAllSystemsPerformanceTest {
    @Test
    void tenZeroFrontierKernelsWarmTickAndExactReplay() {
        for (int i = 0; i < 2000; i++) step(i);
        int n = 3000;
        long[] ns = new long[n];
        double[] hashes = new double[n];
        for (int i = 0; i < n; i++) {
            long t0 = System.nanoTime();
            hashes[i] = step(i);
            ns[i] = System.nanoTime() - t0;
        }
        for (int i = 0; i < n; i++) assertEquals(hashes[i], step(i), "Replay mismatch at " + i);
        Arrays.sort(ns);
        double mean = Arrays.stream(ns).average().orElse(0) / 1e6;
        double p50 = ns[n / 2] / 1e6;
        double p95 = ns[(int) (n * 0.95)] / 1e6;
        double p99 = ns[(int) (n * 0.99)] / 1e6;
        double max = ns[n - 1] / 1e6;
        System.out.printf("MasterAllSystemsPerformanceTest (10.0.0 Frontier/Space/ADS/Monumental, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, mean, p50, p95, p99, max);
        assertTrue(mean < 1.0 && p95 < 2.0);
    }

    private static double step(int i) {
        var ntr = SpaceNuclearSimulator.evaluateNtr(new NtrInput(PropellantGas.LIQUID_HYDROGEN, 2680 + (i % 40), 900, true, true));
        var kp = SpaceNuclearSimulator.evaluateKilopower(new KilopowerInput(80, 18.0, 820, true, true));
        var ads = AdsTransmutationSimulator.evaluate(new AdsInput(5.0 + (i % 3), 0.97, true, true, false));
        var mon = MonumentalStructureModel.evaluate(MonumentalKind.values()[i % MonumentalKind.values().length], 96, 6);
        var q = NuclearQuizBank.grade(i, NuclearQuizBank.byIndex(i).correctIndex(), i % 5, 3);
        return ntr.specificImpulseSec() + kp.electricOutputKw() + ads.thermalPowerMW() + mon.precisionBonusMultiplier() + q.xpAwarded();
    }
}
