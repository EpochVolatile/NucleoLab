package com.nucleolab.physics.grand20;

import com.nucleolab.physics.grand20.DisruptionMitigationSimulator.*;
import com.nucleolab.physics.grand20.DoubleBetaDecaySimulator.*;
import com.nucleolab.physics.grand20.NuclearElectricPropulsionSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class Grand20PerformanceTest {
    @Test
    void benchmarkAllThreeGrand20Simulators() {
        int n = 3_000;
        long t0 = System.nanoTime();
        double checksum = 0.0;
        for (int i = 0; i < n; i++) {
            var bb = DoubleBetaDecaySimulator.evaluate(new DoubleBetaInput(true, (i & 1) == 0, true, true, true));
            var nep = NuclearElectricPropulsionSimulator.evaluate(new NepInput(
                    ThrusterType.values()[i % 3], i % 2 == 0 ? 900 : 450, true, true, true));
            var spi = DisruptionMitigationSimulator.evaluate(new DisruptionInput(
                    InjectionMethod.values()[i % 3], true, true, true, true));
            checksum += bb.halfLifeLimitLog10Yr() + nep.payloadFractionPct() + spi.wallForceMN();
        }
        double meanMs = (System.nanoTime() - t0) / 1e6 / n;
        System.out.printf("Grand20PerformanceTest (n=%d): mean=%.6f ms, checksum=%.2f%n", n, meanMs, checksum);
        assertTrue(checksum > 0.0);
        assertTrue(meanMs < 1.0, "Mean simulator tick exceeded 1 ms: " + meanMs);
    }
}
