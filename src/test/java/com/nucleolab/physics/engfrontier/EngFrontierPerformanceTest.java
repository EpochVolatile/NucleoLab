package com.nucleolab.physics.engfrontier;

import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator.*;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.*;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class EngFrontierPerformanceTest {
    @Test
    void benchmarkAllThreeEngFrontierSimulators() {
        int n = 3_000;
        long t0 = System.nanoTime();
        double checksum = 0.0;
        for (int i = 0; i < n; i++) {
            var c = MedicalCyclotronSimulator.evaluate(new CyclotronInput(
                    IsotopeTarget.values()[i % 3], (i & 1) == 0, true, true, 60 + (i % 40), true));
            var m = MsrChemistrySimulator.evaluate(new MsrChemInput(
                    true, RedoxMode.values()[i % 3], (i & 2) == 0, true, true));
            var d = DivertorHeatFluxSimulator.evaluate(new DivertorInput(
                    ImpurityGas.values()[i % 3], (i & 1) == 0, true, true, true));
            checksum += c.producedActivityGBq() + m.thBreedingRatio() + d.steadyHeatFluxMWm2();
        }
        double meanMs = (System.nanoTime() - t0) / 1e6 / n;
        System.out.printf("EngFrontierPerformanceTest (n=%d): mean=%.6f ms, checksum=%.2f%n", n, meanMs, checksum);
        assertTrue(checksum > 0.0);
        assertTrue(meanMs < 1.0, "Mean simulator tick exceeded 1 ms: " + meanMs);
    }
}
