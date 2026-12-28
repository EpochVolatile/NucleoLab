package com.nucleolab.physics.medicine;

import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator.*;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicinePerformanceTest {
    @Test
    void benchmarkAllMedicineCrossSectionAndDrillKernels() {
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
        for (int i = 0; i < n; i++) assertEquals(replay[i], step(i), 0.0, "Bit-for-bit deterministic replay");
        Arrays.sort(ns);
        double meanMs = Arrays.stream(ns).average().orElse(0) / 1e6;
        double p50 = ns[(int) (n * 0.50)] / 1e6;
        double p95 = ns[(int) (n * 0.95)] / 1e6;
        double p99 = ns[(int) (n * 0.99)] / 1e6;
        double max = ns[n - 1] / 1e6;
        System.out.printf("MedicinePerformanceTest (11.0.0 PET/SPECT + CrossSection + Drill, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, meanMs, p50, p95, p99, max);
        assertTrue(checksum != 0 && p95 < 5.0);
    }

    private static double step(int i) {
        var pet = PetSpectTomographSimulator.evaluate(new ScanInput(
                (i & 1) == 0 ? ImagingModality.TOF_PET_CT : ImagingModality.SPECT_GAMMA_CAMERA,
                PetCrystal.LYSO_CE_TOF, true, true, true, true, 4.5, (i & 2) == 0));
        var xs = NeutronCrossSectionSimulator.evaluate(new CrossSectionInput(
                TargetIsotope.values()[i % TargetIsotope.values().length], 300.0 + (i % 10) * 100.0, 6.674));
        var dr = EmergencyDrillSimulator.evaluateAction(i % 6, EmergencyDrillSimulator.byIndex(i % 6).correctActionIndex(), 0);
        return pet.tumorContrastRatio() + pet.slice8x8()[i & 63] + xs.effectiveResonanceIntegralBarns() + dr.xpAwarded();
    }
}
