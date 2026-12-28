package com.nucleolab.physics.cosmos;

import com.nucleolab.physics.cosmos.AntimatterFactorySimulator.*;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator.*;
import com.nucleolab.physics.cosmos.SolarCoreFusionSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class CosmosPerformanceTest {
    @Test
    void cosmosAntimatterSimulatorsRunSubMillisecond() {
        var aIn = new AntimatterInput(ExperimentMode.ALPHA_G_GRAVITY_DROP, true, true, true, true);
        var kIn = new KilonovaInput(CosmicEvent.GW170817_KILONOVA, true, true, true, true);
        var sIn = new SolarInput(16, true, true, true);

        for (int i = 0; i < 400; i++) {
            AntimatterFactorySimulator.evaluate(aIn);
            KilonovaMultimessengerSimulator.evaluate(kIn);
            SolarCoreFusionSimulator.evaluate(sIn);
        }

        long t0 = System.nanoTime();
        double sink = 0;
        int iters = 2000;
        for (int i = 0; i < iters; i++) {
            sink += AntimatterFactorySimulator.evaluate(aIn).measuredGravityOverG();
            sink += KilonovaMultimessengerSimulator.evaluate(kIn).snrSigma();
            sink += SolarCoreFusionSimulator.evaluate(sIn).gamowPeakKeV();
        }
        double avgMs = (System.nanoTime() - t0) / 1_000_000.0 / iters;
        System.out.printf("CosmosPerformanceTest: ALPHA-g + LIGO Kilonova + Solar Core avg = %.6f ms (sink=%.1f)%n", avgMs, sink);
        assertTrue(avgMs < 1.0, "Expected < 1.0 ms/tick, got " + avgMs);
    }
}
