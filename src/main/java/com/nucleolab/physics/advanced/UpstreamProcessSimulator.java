package com.nucleolab.physics.advanced;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java physics kernel for Upstream Detector Material Purification, Optoelectronics & Precision Metrology:
 *  1. 12N HPGe Zone Refining (Pfann segregation sweeps: 6N -> 12N, <= 10^10 cm^-3 impurities after >=8 passes + tail crop).
 *  2. Silicon Growth Fork: Quartz-crucible Czochralski (CZ -> oxygen ~10^18 cm^-3, ~15 Ohm*cm -> SBD only)
 *     vs Crucible-Free Float-Zone (FZ -> ~12,000 Ohm*cm intrinsic silicon required for PIN & SDD!).
 *  3. Optoelectronic Fabrication:
 *      - Vacuum PMT (10-stage dynode gain G = delta^10; vacuum leak poisons alkali photocathode!)
 *      - SiPM SPAD Array (overvoltage boosts PDE, but raises optical crosstalk & DCR doubling every +8 C!)
 *  4. Precision Metrology QA:
 *      - C-V Capacitance-Voltage Curve (1/C^2 vs V -> sharp knee at exact full-depletion voltage V_fd!)
 *      - 4-Point Silicon Resistivity Sorter (rho = 4.532 * t * V / I)
 *      - Helium Mass-Spectrometer Leak Detector (<= 1e-9 mbar*L/s UHV pass vs >1e-5 fail).
 */
public final class UpstreamProcessSimulator {
    private UpstreamProcessSimulator() {}

    public enum SiliconGrowthMethod {
        CZ_QUARTZ_CRUCIBLE("cz_quartz"),
        FZ_CRUCIBLE_FREE("fz_float_zone");
        public final String id;
        SiliconGrowthMethod(String id) { this.id = id; }
    }

    public record ZoneRefiningResult(
            int passes,
            boolean tailCropped,
            double headImpurityCm3, // 1e16 (6N) -> <= 1e10 (12N)
            double purityNines,     // 6.0 .. 12.2
            double[] ingotProfile24, // Log10 impurity from head (0) to tail (23)
            boolean hpgeGrade12N,
            String statusCode
    ) {}

    public record SiliconPullResult(
            SiliconGrowthMethod method,
            double oxygenCm3,
            double resistivityOhmCm,
            boolean suitableForPinAndSdd,
            String statusCode
    ) {}

    public record PmtFabResult(
            int dynodeStages,
            double gain,
            boolean cathodePoisoned,
            boolean pass,
            String statusCode
    ) {}

    public record SipmFabResult(
            double overvoltageV,
            double tempC,
            double pdePercent,
            double darkCountRateKhz,
            double crosstalkPercent,
            boolean pass,
            String statusCode
    ) {}

    public record CvCurveResult(
            double fullDepletionVoltageV,
            double minCapacitancePf,
            double[] invC2Curve32, // 1/C^2(V) rising linearly to V_fd then saturating flat!
            boolean fullyDepletedAtTestV,
            String statusCode
    ) {}

    public record FourPointResult(
            double measuredResistivityOhmCm,
            boolean highResistivityFz,
            String classification
    ) {}

    public record HeLeakResult(
            double leakRateMbarLs,
            double log10LeakRate,
            boolean uhvPass,
            String statusCode
    ) {}

    /** Multi-pass Pfann zone refining of 6N Germanium (k_eff = 0.08). */
    public static ZoneRefiningResult evaluateZoneRefining(int passes, boolean tailCropped) {
        int p = Math.max(0, Math.min(12, passes));
        double[] profile = new double[24];
        // Each sweep pushes impurities exponentially toward ingot tail via k_eff = 0.16 per pass factor
        double headLog = Math.max(9.6, 16.0 - p * 0.78);
        for (int i = 0; i < 24; i++) {
            double frac = i / 23.0;
            // Steep impurity pile-up in the final 20% tail zone
            double tailPile = Math.pow(frac, 3.0) * (p * 0.95);
            profile[i] = Math.min(17.5, headLog + tailPile);
        }
        double effectiveHead = tailCropped ? Math.pow(10.0, headLog) : Math.pow(10.0, profile[22]);
        double nines = Math.max(6.0, Math.min(12.4, 22.0 - Math.log10(effectiveHead)));
        boolean ok12N = p >= 8 && tailCropped && effectiveHead <= 1.2e10;
        String status = p < 8 ? "zone_need_more_passes"
                : !tailCropped ? "zone_crop_impure_tail"
                : "zone_12n_hpge_ready";
        return new ZoneRefiningResult(p, tailCropped, effectiveHead, nines, profile, ok12N, status);
    }

    /** Compares Quartz-Crucible CZ Silicon vs Crucible-Free Float-Zone FZ Silicon. */
    public static SiliconPullResult evaluateSiliconGrowth(SiliconGrowthMethod method) {
        if (method == SiliconGrowthMethod.FZ_CRUCIBLE_FREE) {
            return new SiliconPullResult(method, 1.0e15, 12_000.0, true, "fz_high_resistivity_pin_ready");
        }
        return new SiliconPullResult(method, 1.2e18, 15.0, false, "cz_oxygen_limited_sbd_only");
    }

    /** Vacuum 10-stage PMT fabrication (alkali bialkali cathode poisons instantly if UHV leaks!). */
    public static PmtFabResult evaluatePmtFab(int dynodeStages, boolean uhvExhausted, boolean vacuumLeak) {
        int stages = Math.max(1, Math.min(12, dynodeStages));
        boolean poisoned = vacuumLeak || !uhvExhausted;
        double gain = poisoned ? 10.0 : Math.pow(4.0, stages); // 4^10 = 1.05e6 gain!
        boolean pass = !poisoned && stages >= 10;
        String status = vacuumLeak ? "pmt_cathode_poisoned_leak"
                : !uhvExhausted ? "pmt_need_uhv_exhaust"
                : stages < 10 ? "pmt_low_dynode_gain" : "pmt_1e6_gain_ready";
        return new PmtFabResult(stages, gain, poisoned, pass, status);
    }

    /** SiPM SPAD Microcell Array: overvoltage + temperature trade-off (PDE vs DCR & optical crosstalk). */
    public static SipmFabResult evaluateSipmFab(double overvoltageV, double tempC, boolean quenchResistorsIntact) {
        requireFinite(overvoltageV, tempC);
        double ov = Math.max(0.5, Math.min(8.0, overvoltageV));
        double pde = quenchResistorsIntact ? Math.min(52.0, 14.0 * ov) : 5.0;
        double dcrKhz = 45.0 * Math.pow(2.0, (tempC - 20.0) / 8.0) * (0.4 + 0.35 * ov);
        double xtalk = Math.min(60.0, 1.2 * ov * ov);
        boolean pass = quenchResistorsIntact && ov >= 2.0 && ov <= 4.5 && xtalk <= 26.0 && dcrKhz <= 350.0;
        String status = !quenchResistorsIntact ? "sipm_missing_quench_resistor"
                : ov > 4.5 ? "sipm_excess_crosstalk_afterpulse"
                : dcrKhz > 350.0 ? "sipm_high_temp_dcr"
                : ov < 2.0 ? "sipm_low_pde_raise_ov" : "sipm_spad_optimal";
        return new SipmFabResult(ov, tempC, pde, dcrKhz, xtalk, pass, status);
    }

    /**
     * C-V Capacitance-Voltage curve (1/C^2 vs reverse bias V):
     * Rises linearly with V until full depletion V_fd, then flattens cleanly at geometric capacitance!
     */
    public static CvCurveResult evaluateCvCurve(double resistivityOhmCm, double waferThicknessUm, double maxSweepV) {
        requireFinite(resistivityOhmCm, waferThicknessUm, maxSweepV);
        double rho = Math.max(5.0, resistivityOhmCm);
        double clampedThicknessUm = Math.max(50.0, waferThicknessUm);
        double dCm = clampedThicknessUm * 1e-4;
        // Realistic n-Si scaling: V_fd ~ d^2 / (2 * mu * eps * rho) -> ~105 V for 300 um @ 12k Ohm*cm!
        double vfd = Math.min(1200.0, (dCm * dCm) * 1.4e9 / rho);
        double cMinPf = 10.5 / (clampedThicknessUm / 300.0);
        double[] invC2 = new double[32];
        double satInvC2 = 1.0 / (cMinPf * cMinPf);
        for (int i = 0; i < 32; i++) {
            double v = (i / 31.0) * Math.max(50.0, maxSweepV);
            double frac = Math.min(1.0, (v + 1.5) / Math.max(5.0, vfd));
            invC2[i] = satInvC2 * frac;
        }
        boolean depleted = maxSweepV >= vfd;
        String status = depleted ? "cv_full_depletion_knee_found" : "cv_undepleted_raise_bias_or_rho";
        return new CvCurveResult(vfd, cMinPf, invC2, depleted, status);
    }

    /** 4-Point Silicon Resistivity Sorter: distinguishes CZ (<100 Ohm*cm) from FZ (>2000 Ohm*cm). */
    public static FourPointResult evaluateFourPoint(double sampleResistivityOhmCm) {
        return evaluateFourPoint(sampleResistivityOhmCm, false);
    }

    public static FourPointResult evaluateFourPoint(double sampleResistivityOhmCm, boolean germanium) {
        requireFinite(sampleResistivityOhmCm);
        if (germanium) return new FourPointResult(sampleResistivityOhmCm, false, "hpge_grade");
        boolean fz = sampleResistivityOhmCm >= 2_000.0;
        return new FourPointResult(sampleResistivityOhmCm, fz, fz ? "fz_pin_grade" : "cz_sbd_grade");
    }

    /** Helium Mass-Spectrometer Vacuum Leak Detector (UHV pass <= 1e-9 mbar*L/s). */
    public static HeLeakResult evaluateHeLeak(boolean sealIntact, boolean ceramicClean) {
        double rate = !sealIntact ? 4.5e-5 : !ceramicClean ? 8.0e-8 : 2.5e-10;
        boolean pass = rate <= 1.0e-9;
        String status = pass ? "he_leak_uhv_pass"
                : !sealIntact ? "he_leak_gross_breach" : "he_leak_micro_outgas";
        return new HeLeakResult(rate, Math.log10(rate), pass, status);
    }
}
