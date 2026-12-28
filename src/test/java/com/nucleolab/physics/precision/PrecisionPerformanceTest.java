package com.nucleolab.physics.precision;

import com.nucleolab.physics.precision.MuonG2Simulator.*;
import com.nucleolab.physics.precision.NeutronOpticsSimulator.*;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class PrecisionPerformanceTest {
    @Test
    void precisionFrontierSimulatorsRunSubMillisecond() {
        var nIn = new OpticsInput(SampleTarget.SUPERCONDUCTOR_SPIN, 20, true, true, true);
        var uIn = new UcnInput(MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU, 150, true, true, true);
        var gIn = new G2Input(3094, true, true, true);

        for (int i = 0; i < 400; i++) {
            NeutronOpticsSimulator.evaluate(nIn);
            UltracoldNeutronSimulator.evaluate(uIn);
            MuonG2Simulator.evaluate(gIn);
        }

        long t0 = System.nanoTime();
        double sink = 0;
        int iters = 2000;
        for (int i = 0; i < iters; i++) {
            sink += NeutronOpticsSimulator.evaluate(nIn).deBroglieAngstrom();
            sink += UltracoldNeutronSimulator.evaluate(uIn).measuredTauSeconds();
            sink += MuonG2Simulator.evaluate(gIn).measuredAMuTimes1e6();
        }
        double avgMs = (System.nanoTime() - t0) / 1_000_000.0 / iters;
        System.out.printf("PrecisionPerformanceTest: SANS + UCN Bottle + Muon g-2 avg = %.6f ms (sink=%.1f)%n", avgMs, sink);
        assertTrue(avgMs < 1.0, "Expected < 1.0 ms/tick, got " + avgMs);
    }
}
