package com.nucleolab.physics.history;

import com.nucleolab.physics.history.AmsSpectrometerSimulator.*;
import com.nucleolab.physics.history.ChicagoPileSimulator.*;
import com.nucleolab.physics.history.OkloNaturalReactorSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class HistoryPerformanceTest {
    @Test
    void historySimulatorsRunUnderOneMillisecondPerTick() {
        var okloIn = new OkloInput(1.7, true, true, true);
        var cp1In = new Cp1Input(GraphitePurity.AGOT_ULTRA_PURE, 300, false, true);
        var amsIn = new AmsInput(AmsIsotope.PU244_KILONOVA, true, 5, true, true, true);

        for (int i = 0; i < 400; i++) {
            OkloNaturalReactorSimulator.evaluate(okloIn);
            ChicagoPileSimulator.evaluate(cp1In);
            AmsSpectrometerSimulator.evaluate(amsIn);
        }

        long t0 = System.nanoTime();
        double sink = 0;
        int iters = 2000;
        for (int i = 0; i < iters; i++) {
            sink += OkloNaturalReactorSimulator.evaluate(okloIn).kEff();
            sink += ChicagoPileSimulator.evaluate(cp1In).kEff();
            sink += AmsSpectrometerSimulator.evaluate(amsIn).finalBeamEnergyMeV();
        }
        double avgMs = (System.nanoTime() - t0) / 1_000_000.0 / iters;
        System.out.printf("HistoryPerformanceTest: Oklo + CP-1 + 5 MV AMS avg = %.6f ms (sink=%.1f)%n", avgMs, sink);
        assertTrue(avgMs < 1.0, "Expected < 1.0 ms/tick, got " + avgMs);
    }
}
