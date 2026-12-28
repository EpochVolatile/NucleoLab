package com.nucleolab.physics.quantumbio;

import com.nucleolab.physics.quantumbio.NuclearMriSimulator.*;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator.*;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class QuantumBioPerformanceTest {
    @Test
    void benchmarkAllThreeQuantumBioSimulators() {
        int n = 3_000;
        long t0 = System.nanoTime();
        double checksum = 0.0;
        for (int i = 0; i < n; i++) {
            var m = NuclearMriSimulator.evaluate(new MriInput(
                    PulseSequence.values()[i % 3], (i & 1) == 0 ? 3.0 : 7.0, true, true, true, true));
            var b = RadiobiologyLetSimulator.evaluate(new BioInput(
                    RadiationBeam.values()[i % 4], (i & 2) == 0, true, true, true));
            var c = ThoriumNuclearClockSimulator.evaluate(new ClockInput(
                    ClockReference.values()[i % 3], true, true, true, (i & 1) == 0, true));
            checksum += m.larmorFreqMHz() + b.healthySurvivalPct() + c.stabilityNegLog10();
        }
        double meanMs = (System.nanoTime() - t0) / 1e6 / n;
        System.out.printf("QuantumBioPerformanceTest (n=%d): mean=%.6f ms, checksum=%.2f%n", n, meanMs, checksum);
        assertTrue(checksum > 0.0);
        assertTrue(meanMs < 1.0, "Mean simulator tick exceeded 1 ms: " + meanMs);
    }
}
