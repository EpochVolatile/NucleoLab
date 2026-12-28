package com.nucleolab.physics.advancedeng;

import com.nucleolab.physics.advancedeng.ContainmentSafetySimulator.*;
import com.nucleolab.physics.advancedeng.ForensicsAndInterdisciplinarySimulator.*;
import com.nucleolab.physics.advancedeng.FuelCascadePurexSimulator.*;
import com.nucleolab.physics.advancedeng.MaterialsPieSimulator.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Warm-JVM benchmark & exact deterministic replay across ALL 9.0.0 kernels (n = 3,000). */
class AdvancedEngPerformanceTest {
    @Test
    void allNineZeroKernelsWarmTickAndExactReplay() {
        for (int i = 0; i < 2000; i++) step(i);
        int n = 3000;
        long[] ns = new long[n];
        double[] hashes = new double[n];
        for (int i = 0; i < n; i++) {
            long t0 = System.nanoTime();
            hashes[i] = step(i);
            ns[i] = System.nanoTime() - t0;
        }
        for (int i = 0; i < n; i++) assertEquals(hashes[i], step(i), "Deterministic replay mismatch at " + i);
        Arrays.sort(ns);
        double mean = Arrays.stream(ns).average().orElse(0) / 1e6;
        double p50 = ns[n / 2] / 1e6;
        double p95 = ns[(int) (n * 0.95)] / 1e6;
        double p99 = ns[(int) (n * 0.99)] / 1e6;
        double max = ns[n - 1] / 1e6;
        System.out.printf("AdvancedEngPerformanceTest (ALL 9.0.0 Kernels, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                n, mean, p50, p95, p99, max);
        assertTrue(mean < 1.0 && p95 < 2.0);
    }

    private static double step(int i) {
        var c = FuelCascadePurexSimulator.evaluateCascade(new CascadeInput(10.0 + (i % 5), 0.045, 0.0025, true));
        var px = FuelCascadePurexSimulator.evaluatePurex(new PurexInput(true, true, 3.5, true));
        var rp = FuelCascadePurexSimulator.evaluateRepository(new RepositoryInput(500, true, true, true));
        var cs = ContainmentSafetySimulator.evaluateContainment(new ContainmentInput(true, true, true, true, true));
        var cl = ContainmentSafetySimulator.evaluateCoreLoading(CoreLoadingPattern.LOW_LEAKAGE_GD_POISON, true);
        var pie = MaterialsPieSimulator.evaluate(new PieInput(NuclearAlloy.ODS_STEEL, 95.0, 750.0));
        var fr = ForensicsAndInterdisciplinarySimulator.evaluateForensics(ForensicCase.REACTOR_GRADE_PU, ForensicCase.REACTOR_GRADE_PU, true, true, true);
        var dt = ForensicsAndInterdisciplinarySimulator.evaluateDating(DatingClock.U238_PB206_ZIRCON, true);
        var as = ForensicsAndInterdisciplinarySimulator.evaluateAstrophysics(StellarProcess.SUPERNOVA_NI56);
        var see = ForensicsAndInterdisciplinarySimulator.evaluateAerospaceSee(new SeeInput(45.0, true));
        var ndt = ForensicsAndInterdisciplinarySimulator.evaluateNdt(NdtBeamType.THERMAL_NEUTRON, NdtTargetDefect.WATER_CHANNEL_INSIDE_STEEL);
        return c.swuRequired() + px.plutoniumRecoveryPct() + rp.peakDose100kyrMSvPerYear() + cs.hydrogenVolumePct()
                + cl.radialPeakingFq() + pie.deltaDbttK() + fr.neutronMultiplicityCps() + dt.calculatedAgeYears() * 1e-9
                + as.coreTempMK() + see.seuUpsetProbPct() + ndt.contrastPct();
    }
}
