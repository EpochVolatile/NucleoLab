package com.nucleolab.physics.metrology;

import com.nucleolab.physics.metrology.ActivityStandardsSimulator.*;
import com.nucleolab.physics.metrology.DosimetryStandardsSimulator.*;
import com.nucleolab.physics.metrology.NeutronStandardsSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Warm-JVM deterministic benchmark stepping ALL 6.0.0 Ionizing Radiation Metrology Primary & Secondary Standards
 * simultaneously (FAIC, Graphite Cavity, Water Calorimeter, ISO 4037 Phantom Rail, 4pi-beta-gamma, TDCR,
 * Hospital Well Calibrator, HPGe Eu-152/TCS, MnSO4 Bath, ISO 8529 Shadow Cone & Thermal Graphite Pile).
 */
class MetrologyPerformanceTest {
    @Test
    void allMetrologyStandardsWarmTickAndExactReplay() {
        double warmupSum = 0.0;
        for (int i = 0; i < 2000; i++) warmupSum += stepAll(i);
        assertTrue(warmupSum > 0.0);

        int n = 3000;
        long[] timesNs = new long[n];
        double checksumA = 0.0;
        for (int i = 0; i < n; i++) {
            long t0 = System.nanoTime();
            checksumA += stepAll(i);
            timesNs[i] = System.nanoTime() - t0;
        }
        double checksumB = 0.0;
        for (int i = 0; i < n; i++) checksumB += stepAll(i);
        assertEquals(checksumA, checksumB, 0.0, "Metrology physics kernel must replay bit-for-bit deterministically");

        Arrays.sort(timesNs);
        double meanMs = Arrays.stream(timesNs).average().orElse(0.0) / 1e6;
        double p50 = timesNs[n / 2] / 1e6;
        double p95 = timesNs[(int) (n * 0.95)] / 1e6;
        double p99 = timesNs[(int) (n * 0.99)] / 1e6;
        double max = timesNs[n - 1] / 1e6;
        System.out.printf("MetrologyPerformanceTest (ALL 10 Primary/Secondary Standards, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, meanMs, p50, p95, p99, max);
        assertTrue(meanMs < 2.0, "Mean metrology tick must stay far below 2 ms: " + meanMs);
    }

    private static double stepAll(int i) {
        double sum = 0.0;
        var mode = PrimaryDosimetryMode.values()[i % 3];
        sum += DosimetryStandardsSimulator.evaluatePrimary(new PrimaryStandardInput(
                mode, 22.0 + (i % 5), 99.0 + (i % 4), true, true, true, true, true, 2.0)).measuredValue();
        sum += DosimetryStandardsSimulator.evaluateIsoRail(new IsoRailInput(
                IsoReferenceField.values()[i % 4], 1.5 + (i % 3) * 0.5, true, true, true)).measuredBadgeRateMsvH();
        sum += ActivityStandardsSimulator.evaluate4PiCoincidence(new Coincidence4PiInput(
                25_000.0, 0.78, 0.16, 400.0, true)).measuredActivityBq();
        sum += ActivityStandardsSimulator.evaluateTdcr(new TdcrInput(
                TdcrNuclide.values()[i % 3], 12_000.0, 0.15, true)).measuredActivityBq();
        sum += ActivityStandardsSimulator.evaluateWellCalibrator(new WellCalibratorInput(
                ClinicalNuclide.values()[i % 5], ClinicalNuclide.values()[i % 5], 370.0, true, true)).displayedActivityMBq();
        sum += ActivityStandardsSimulator.evaluateHpgeEfficiencyAndTcs(new HpgeEfficiencyInput(
                (i % 2) * 15.0, true, true, 10_000.0)).apparentActivityBq();
        sum += NeutronStandardsSimulator.evaluateManganeseBath(new ManganeseBathInput(
                NeutronStandardSource.values()[i % 3], 40.0, 50.0, true, true)).reconstructedEmissionRateS();
        sum += NeutronStandardsSimulator.evaluateShadowConeHall(new ShadowConeInput(
                NeutronStandardSource.values()[i % 3], 1.5, true, true, true)).netDirectCps();
        sum += NeutronStandardsSimulator.evaluateThermalPile(new ThermalPileInput(
                true, true, true, 50_000.0)).pureThermalFluenceCm2S();
        return sum;
    }
}
