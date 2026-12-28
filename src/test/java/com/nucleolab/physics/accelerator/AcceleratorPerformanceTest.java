package com.nucleolab.physics.accelerator;

import com.nucleolab.physics.accelerator.AcceleratorLadderSimulator.*;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.*;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Warm-JVM deterministic benchmark stepping ALL 7.0.0 Accelerator, Isotope, Hot Cell & Radiotherapy kernels. */
class AcceleratorPerformanceTest {
    @Test
    void allAcceleratorAndIsotopeKernelsWarmTickAndExactReplay() {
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
        System.out.printf("AcceleratorPerformanceTest (ALL 7.0.0 Accelerators + Isotopes + Bragg/BNCT, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, meanMs, timesNs[n / 2] / 1e6, timesNs[(int) (n * 0.95)] / 1e6, timesNs[(int) (n * 0.99)] / 1e6, timesNs[n - 1] / 1e6);
        assertTrue(meanMs < 2.0);
    }

    private static double stepAll(int i) {
        double s = 0.0;
        s += AcceleratorLadderSimulator.evaluateTandem(new TandemInput(8.0 + (i % 5), 4, true, true)).outputEnergyMeV();
        s += AcceleratorLadderSimulator.evaluateLinac(new LinacInput(12, 25.0, true, true, true)).outputEnergyMeV();
        s += AcceleratorLadderSimulator.evaluateIsochronousCyclotron(new IsochronousCyclotronInput(120.0, 1.5, true, true)).achievedEnergyMeV();
        s += AcceleratorLadderSimulator.evaluateSynchrotron(new SynchrotronInput(12.0, 16.0, true, 4.23, true, true)).achievedEnergyGeV();
        s += AcceleratorLadderSimulator.evaluateLwfa(new LwfaInput(200.0, 4.0, 10.0)).outputElectronEnergyGeV();
        s += IsotopeProductionSimulator.evaluateIrradiation(new TargetIrradiationInput(TargetRecipe.values()[i % TargetRecipe.values().length], 30.0, 45.0, true, true)).producedActivityMBq();
        s += IsotopeProductionSimulator.evaluateHotCell(new HotCellInput("f18", 400.0, true, true, true, true)).finalVialActivityMBq();
        s += RadiotherapySimulator.evaluateBraggPeak(new BraggInput(BeamModality.values()[i % 3], 15.0, 147.0, false)).therapeuticRatio();
        s += RadiotherapySimulator.evaluateBnct(new BnctInput(true, true, 40.0)).therapeuticRatio();
        return s;
    }
}
