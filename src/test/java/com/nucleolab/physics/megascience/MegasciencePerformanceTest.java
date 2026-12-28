package com.nucleolab.physics.megascience;

import com.nucleolab.physics.megascience.CosmicAndRibSimulator.*;
import com.nucleolab.physics.megascience.DeepUndergroundSimulator.*;
import com.nucleolab.physics.megascience.OnionColliderSimulator.*;
import com.nucleolab.physics.megascience.SpallationSourceSimulator.*;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Warm-JVM deterministic benchmark stepping ALL FIVE 8.0.0 Non-Fusion Megascience Facilities concurrently. */
class MegasciencePerformanceTest {
    @Test
    void allFiveMegascienceFacilitiesWarmTickAndExactReplay() {
        for (int i = 0; i < 2000; i++) stepAll(i);
        int n = 3000;
        long[] timesNs = new long[n];
        double sumA = 0.0;
        for (int i = 0; i < n; i++) {
            long t0 = System.nanoTime();
            sumA += stepAll(i);
            timesNs[i] = System.nanoTime() - t0;
        }
        double sumB = 0.0;
        for (int i = 0; i < n; i++) sumB += stepAll(i);
        assertEquals(sumA, sumB, 0.0);

        Arrays.sort(timesNs);
        double meanMs = Arrays.stream(timesNs).average().orElse(0.0) / 1e6;
        System.out.printf("MegasciencePerformanceTest (ALL 5 Megascience Facilities, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, meanMs, timesNs[n / 2] / 1e6, timesNs[(int) (n * 0.95)] / 1e6, timesNs[(int) (n * 0.99)] / 1e6, timesNs[n - 1] / 1e6);
        assertTrue(meanMs < 2.0);
    }

    private static double stepAll(int i) {
        double s = 0.0;
        s += SpallationSourceSimulator.evaluate(new SpallationInput(1.6, 500, true, true, 20.0)).neutronsPerProton();
        s += SynchrotronLightSimulator.evaluate(new LightSourceInput(3.5, InsertionDevice.values()[i % 3], true, 12.0, true)).brillianceLog10();
        s += OnionColliderSimulator.evaluate(new OnionConfig(true, true, true, true, true, true, PhysicsChannel.values()[i % 3])).reconstructedMassGeV();
        s += DeepUndergroundSimulator.evaluateJuno(new JunoInput(700.0, 53.0, 3.5, true, true)).survivalProbabilityPee();
        s += DeepUndergroundSimulator.evaluatePandaX(new PandaXInput(2400.0, true, true, true)).log10S2OverS1();
        s += CosmicAndRibSimulator.evaluateLhaaso(new LhaasoInput(16, true, 300.0, true)).protonRejectionFactor();
        s += CosmicAndRibSimulator.evaluateRib(new RibInput(RibTargetMode.DOUBLY_MAGIC_SN132, 4.99, true)).requiredBrhoTm();
        return s;
    }
}
