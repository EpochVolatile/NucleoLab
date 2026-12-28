package com.nucleolab.physics.detector;

import static com.nucleolab.physics.Quantities.requireFinite;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java physics kernel for the three room-temperature / wide-bandgap Semiconductor Detectors:
 *  1. Gold-Silicon Surface Barrier Detector (SBD, n-Si + ultra-thin Au barrier + Guard Ring):
 *     - Target: Alpha particles (Am-241 5.486 MeV, U-238, Pu-239, Ra-226) & heavy ions
 *     - Low reverse bias (30-100 V), ultra-thin Au entrance (<60 nm), fragile to contamination/moisture
 *  2. Silicon PIN Diode Detector (p+ / high-resistivity I-layer / n+ + SiO2 passivation + Guard Ring):
 *     - Target: Low-energy X-rays (Fe-55 5.90 keV, Am-241 59.5 keV) & beta particles (Sr-90, C-14, Cs-137)
 *     - Depletion depth d ~ sqrt(rho * V_rev); requires intact SiO2 passivation & high-resistivity I-layer
 *  3. CVD Diamond Detector (5.47 eV wide bandgap, scCVD single-crystal vs pCVD polycrystalline):
 *     - Target: Accelerator beam monitoring, intense radiation fields, & high-temperature (450 K) environments
 *     - Needs NO cryogenics; ultra-low dark current even at 450 K; 10x higher radiation hardness than silicon;
 *       crystal defects / grain boundaries trap carriers and slash Charge Collection Efficiency (CCE).
 *
 * All three operate under reverse bias with an equipotential Guard Ring and feed a Charge-Sensitive
 * Preamplifier (CSPA) — explicitly distinct from DC ionization-chamber electrometers and G-M avalanche counters.
 */
public final class SemiconductorDetectorSimulator {
    public static final double SI_BANDGAP_EV = 1.12;
    public static final double SI_W_EV = 3.62;
    public static final double SI_FANO = 0.115;

    public static final double DIAMOND_BANDGAP_EV = 5.47;
    public static final double DIAMOND_W_EV = 13.1;
    public static final double DIAMOND_FANO = 0.08;

    public static final double KB_EV_PER_K = 8.617333e-5;
    public static final int IV_POINTS = 40;      // 0..390 V in 10 V steps
    public static final int SPECTRUM_BINS = 64;

    private SemiconductorDetectorSimulator() {}

    public enum ReadoutFrontend {
        CHARGE_SENSITIVE_PREAMP("cspa"),
        DC_ELECTROMETER("dc_electrometer"),
        RAW_PULSE_COUNTER("raw_counter");

        public final String id;

        ReadoutFrontend(String id) {
            this.id = id;
        }

        public static ReadoutFrontend byId(String id) {
            for (var r : values()) if (r.id.equals(id)) return r;
            return CHARGE_SENSITIVE_PREAMP;
        }
    }

    public enum EnvironmentMode {
        ROOM_295K("room_295k", 295.0, 1.0),
        HIGH_TEMP_450K("high_temp_450k", 450.0, 1.0),
        HIGH_FLUENCE_BEAM("high_fluence_beam", 310.0, 120.0);

        public final String id;
        public final double tempK;
        public final double relativeFluence;

        EnvironmentMode(String id, double tempK, double relativeFluence) {
            this.id = id;
            this.tempK = tempK;
            this.relativeFluence = relativeFluence;
        }

        public static EnvironmentMode byId(String id) {
            for (var e : values()) if (e.id.equals(id)) return e;
            return ROOM_295K;
        }
    }

    public enum SemiconductorFault {
        READY("ready"),
        SURFACE_CONTAMINATED("surface_contaminated"),
        GOLD_BARRIER_TOO_THICK("gold_barrier_too_thick"),
        PASSIVATION_DAMAGED("passivation_damaged"),
        LOW_RESISTIVITY_I_LAYER("low_resistivity_i_layer"),
        CVD_CRYSTAL_DEFECTS("cvd_crystal_defects"),
        MISSING_GUARD_RING("missing_guard_ring"),
        INSULATION_CREEPAGE("insulation_creepage"),
        SEAL_LEAK("seal_leak"),
        WRONG_PREAMP("wrong_preamp"),
        UNGROUNDED_SHIELD("ungrounded_shield"),
        BIAS_TOO_LOW("bias_too_low"),
        BIAS_BREAKDOWN("bias_breakdown"),
        THERMAL_LEAKAGE_COLLAPSE("thermal_leakage_collapse"),
        RADIATION_DAMAGE("radiation_damage"),
        SOURCE_OUT_OF_DOMAIN("source_out_of_domain");

        public final String id;

        SemiconductorFault(String id) {
            this.id = id;
        }
    }

    public record SemiconductorChipSpec(
            DetectorArchetype archetype,
            boolean surfaceClean,            // SBD: fingerprints/oil/moisture ruin barrier immediately
            double goldThicknessNm,          // SBD: ideal 20-45 nm; >65 nm blocks/straggles alpha!
            double resistivityKOhmCm,        // PIN: high-resistivity I-layer (ideal >= 8 kOhm*cm; < 2 = low-res)
            boolean passivationIntact,       // PIN/Diamond: SiO2 surface passivation intact
            boolean cvdSingleCrystal,        // Diamond: scCVD (CCE ~98%) vs pCVD polycrystalline (traps)
            double cvdDefectDensity,         // Diamond: 0.0 (pure) .. 1.0 (heavy traps)
            boolean guardRingInstalled,      // Universal semiconductor guard ring
            boolean ceramicFeedthroughOk,    // Alumina ceramic HV feedthrough
            boolean hermeticSealed           // Sealed package passed leak check
    ) {
        public static SemiconductorChipSpec ideal(DetectorArchetype arch) {
            if (arch == DetectorArchetype.SBD_SILICON) {
                return new SemiconductorChipSpec(arch, true, 30.0, 2.0, true, false, 0.0, true, true, true);
            }
            if (arch == DetectorArchetype.SI_PIN) {
                return new SemiconductorChipSpec(arch, true, 0.0, 12.0, true, false, 0.0, true, true, true);
            }
            return new SemiconductorChipSpec(DetectorArchetype.CVD_DIAMOND, true, 40.0, 1.0e9, true, true, 0.05, true, true, true);
        }
    }

    public record TestBenchInput(
            SemiconductorChipSpec chip,
            double reverseBiasV,
            ReadoutFrontend readout,
            boolean guardRingConnected,
            boolean shieldGrounded,
            EnvironmentMode environment,
            String sourceId
    ) {}

    public record SemiconductorResult(
            DetectorArchetype archetype,
            double bandgapEv,
            double wPairEv,
            double depletionDepthUm,
            double maxThicknessUm,
            double depletionFraction,
            double chargeCollectionEfficiency,
            double leakageCurrentNanoAmps,
            double[] ivCurveNanoAmps40,
            double fwhmKeV,
            double fwhmPercent,
            double[] spectrum64,
            double peakEnergyKeV,
            String identifiedNuclideId,
            boolean calibrationReady,
            SemiconductorFault primaryFault,
            List<SemiconductorFault> faults
    ) {}

    /** Bulk thermal dark current (nA) across bandgap Eg at temperature T (K). */
    public static double bulkThermalLeakageNanoAmps(DetectorArchetype arch, double tempK) {
        requireFinite(tempK);
        double t = Math.max(77.0, Math.min(600.0, tempK));
        if (arch == DetectorArchetype.CVD_DIAMOND) {
            // 5.47 eV wide bandgap: thermally generated carriers are negligible even at 450 K!
            double arg = -(DIAMOND_BANDGAP_EV / (2.0 * KB_EV_PER_K)) * (1.0 / t - 1.0 / 450.0);
            return 0.004 + 0.018 * Math.pow(t / 450.0, 1.5) * Math.exp(Math.min(10.0, arg));
        }
        // Silicon (Eg = 1.12 eV): ~2 nA (PIN) / ~12 nA (SBD) at 295 K, exploding >25,000 nA at 450 K!
        double base = arch == DetectorArchetype.SBD_SILICON ? 12.0 : 1.8;
        double arg = -(SI_BANDGAP_EV / (2.0 * KB_EV_PER_K)) * (1.0 / t - 1.0 / 295.0);
        return Math.min(5.0e6, base * Math.pow(t / 295.0, 1.5) * Math.exp(Math.min(14.0, arg)));
    }

    /** Depletion layer depth (µm) as a function of reverse bias V_rev and silicon resistivity. */
    public static double depletionDepthUm(SemiconductorChipSpec chip, double reverseBiasV) {
        requireFinite(reverseBiasV, chip.goldThicknessNm(), chip.resistivityKOhmCm(), chip.cvdDefectDensity());
        double v = Math.max(0.0, reverseBiasV);
        if (chip.archetype() == DetectorArchetype.SBD_SILICON) {
            return Math.min(300.0, 22.0 * Math.sqrt(v + 0.7));
        }
        if (chip.archetype() == DetectorArchetype.SI_PIN) {
            double rho = Math.max(0.2, chip.resistivityKOhmCm());
            return Math.min(1000.0, 26.0 * Math.sqrt(rho * (v + 0.7)));
        }
        // CVD Diamond is intrinsic dielectric: electric field extends across full 500 µm wafer once biased
        return Math.min(500.0, 500.0 * Math.min(1.0, v / 100.0));
    }

    public static double maxThicknessUm(DetectorArchetype arch) {
        if (arch == DetectorArchetype.SBD_SILICON) return 300.0;
        if (arch == DetectorArchetype.SI_PIN) return 1000.0;
        return 500.0;
    }

    public static double breakdownVoltageV(SemiconductorChipSpec chip) {
        double base = switch (chip.archetype().id) {
            case "sbd_silicon" -> 150.0;
            case "si_pin" -> 360.0;
            default -> 600.0; // CVD Diamond extreme breakdown field (~10 MV/cm)
        };
        if (!chip.surfaceClean() || !chip.passivationIntact()) base *= 0.65;
        if (!chip.ceramicFeedthroughOk()) base *= 0.70;
        return base;
    }

    public static SemiconductorResult evaluate(TestBenchInput in) {
        requireFinite(in.reverseBiasV(), in.chip().goldThicknessNm(), in.chip().resistivityKOhmCm(),
                in.chip().cvdDefectDensity());
        var chip = in.chip();
        var arch = chip.archetype();
        var env = in.environment() == null ? EnvironmentMode.ROOM_295K : in.environment();
        double v = Math.max(0.0, in.reverseBiasV());
        double vBreak = breakdownVoltageV(chip);

        double eg = arch == DetectorArchetype.CVD_DIAMOND ? DIAMOND_BANDGAP_EV : SI_BANDGAP_EV;
        double wEv = arch == DetectorArchetype.CVD_DIAMOND ? DIAMOND_W_EV : SI_W_EV;
        double fano = arch == DetectorArchetype.CVD_DIAMOND ? DIAMOND_FANO : SI_FANO;

        double maxT = maxThicknessUm(arch);
        double depUm = depletionDepthUm(chip, v);
        double depFrac = Math.min(1.0, depUm / maxT);

        // Compute leakage current I(V, T) and 40-point I-V curve
        double leakNa = leakageAt(chip, v, vBreak, in.guardRingConnected(), env);
        double[] iv = new double[IV_POINTS];
        for (int i = 0; i < IV_POINTS; i++) {
            iv[i] = leakageAt(chip, i * 10.0, vBreak, in.guardRingConnected(), env);
        }

        // Charge Collection Efficiency (CCE)
        double cce = computeCce(chip, depFrac, v, env);

        var faults = new ArrayList<SemiconductorFault>();
        if (v >= vBreak) faults.add(SemiconductorFault.BIAS_BREAKDOWN);
        if (arch != DetectorArchetype.CVD_DIAMOND && env == EnvironmentMode.HIGH_TEMP_450K) {
            faults.add(SemiconductorFault.THERMAL_LEAKAGE_COLLAPSE);
        }
        if (arch != DetectorArchetype.CVD_DIAMOND && env == EnvironmentMode.HIGH_FLUENCE_BEAM) {
            faults.add(SemiconductorFault.RADIATION_DAMAGE);
        }
        if (arch == DetectorArchetype.SBD_SILICON && !chip.surfaceClean()) {
            faults.add(SemiconductorFault.SURFACE_CONTAMINATED);
        }
        if (arch == DetectorArchetype.SBD_SILICON && chip.goldThicknessNm() > 65.0) {
            faults.add(SemiconductorFault.GOLD_BARRIER_TOO_THICK);
        }
        if (arch == DetectorArchetype.SI_PIN && !chip.passivationIntact()) {
            faults.add(SemiconductorFault.PASSIVATION_DAMAGED);
        }
        if (arch == DetectorArchetype.SI_PIN && chip.resistivityKOhmCm() < 3.0) {
            faults.add(SemiconductorFault.LOW_RESISTIVITY_I_LAYER);
        }
        if (arch == DetectorArchetype.CVD_DIAMOND && (!chip.cvdSingleCrystal() || chip.cvdDefectDensity() > 0.35)) {
            faults.add(SemiconductorFault.CVD_CRYSTAL_DEFECTS);
        }
        if (!chip.guardRingInstalled() || !in.guardRingConnected()) {
            faults.add(SemiconductorFault.MISSING_GUARD_RING);
        }
        if (!chip.ceramicFeedthroughOk()) faults.add(SemiconductorFault.INSULATION_CREEPAGE);
        if (!chip.hermeticSealed()) faults.add(SemiconductorFault.SEAL_LEAK);
        if (in.readout() != ReadoutFrontend.CHARGE_SENSITIVE_PREAMP) faults.add(SemiconductorFault.WRONG_PREAMP);
        if (!in.shieldGrounded()) faults.add(SemiconductorFault.UNGROUNDED_SHIELD);

        double minBias = arch == DetectorArchetype.SBD_SILICON ? 25.0
                : arch == DetectorArchetype.SI_PIN ? 60.0 : 100.0;
        if (v < minBias) faults.add(SemiconductorFault.BIAS_TOO_LOW);

        // Determine target energy line and whether source matches this semiconductor's physical domain
        String src = in.sourceId() == null ? "" : in.sourceId();
        var match = resolveSourceDomain(arch, src, env);
        if (!src.isEmpty() && !match.inDomain()) {
            faults.add(SemiconductorFault.SOURCE_OUT_OF_DOMAIN);
        }

        // Resolution FWHM (keV): Fano + CSPA electronic noise + leakage shot noise + straggling/trapping
        double peakE = match.energyKeV() * cce;
        if (arch == DetectorArchetype.SBD_SILICON && chip.goldThicknessNm() > 45.0) {
            // Energy loss inside thick gold dead layer shifts and broadens alpha peak
            peakE = Math.max(200.0, peakE - (chip.goldThicknessNm() - 40.0) * 14.0);
        }
        double fanoKeV = 2.35482 * Math.sqrt(fano * wEv * Math.max(1.0, match.energyKeV()) * 1000.0) / 1000.0;
        double cspaKeV = arch == DetectorArchetype.SI_PIN ? 0.14 : 9.5;
        double leakNoiseKeV = (arch == DetectorArchetype.SI_PIN ? 0.045 : 0.65) * Math.sqrt(Math.max(0.0, leakNa));
        double emiKeV = in.shieldGrounded() ? 0.0 : (arch == DetectorArchetype.SI_PIN ? 1.8 : 90.0);
        double trapKeV = (1.0 - cce) * match.energyKeV() * 0.45;
        double straggleKeV = arch == DetectorArchetype.SBD_SILICON && chip.goldThicknessNm() > 45.0
                ? (chip.goldThicknessNm() - 45.0) * 3.2 : 0.0;

        double fwhmKeV = Math.sqrt(fanoKeV * fanoKeV + cspaKeV * cspaKeV + leakNoiseKeV * leakNoiseKeV
                + emiKeV * emiKeV + trapKeV * trapKeV + straggleKeV * straggleKeV);
        double fwhmPct = match.energyKeV() > 0 ? (fwhmKeV / match.energyKeV()) * 100.0 : 0.0;

        // Synthesize 64-bin live spectrum for the bench GUI
        double[] spec = new double[SPECTRUM_BINS];
        boolean usableSignal = !faults.contains(SemiconductorFault.BIAS_BREAKDOWN)
                && !faults.contains(SemiconductorFault.WRONG_PREAMP)
                && !faults.contains(SemiconductorFault.THERMAL_LEAKAGE_COLLAPSE)
                && match.inDomain() && v >= 5.0;

        if (usableSignal) {
            double maxScaleKeV = match.scaleMaxKeV();
            double sigma = Math.max(maxScaleKeV / 110.0, fwhmKeV / 2.35482);
            double height = 100.0 * cce * (in.shieldGrounded() ? 1.0 : 0.65);
            for (int i = 0; i < SPECTRUM_BINS; i++) {
                double eBin = (i + 0.5) * (maxScaleKeV / SPECTRUM_BINS);
                double z = (eBin - peakE) / sigma;
                double peakVal = height * Math.exp(-0.5 * z * z);
                double tail = (eBin < peakE && match.betaContinuum())
                        ? height * 0.55 * Math.pow(Math.max(0.0, eBin / Math.max(1.0, peakE)), 0.7)
                        : 0.0;
                double noiseFloor = Math.min(25.0, leakNa * 0.025 + (in.shieldGrounded() ? 0.8 : 12.0));
                spec[i] = peakVal + tail + noiseFloor * Math.exp(-i / 14.0);
            }
        }

        boolean calReady = faults.isEmpty() && match.inDomain() && cce >= 0.82 && leakNa <= 80.0;
        String identified = calReady ? match.id() : "";
        SemiconductorFault primary = faults.isEmpty() ? SemiconductorFault.READY : faults.get(0);

        return new SemiconductorResult(
                arch, eg, wEv, depUm, maxT, depFrac, cce, leakNa, iv,
                fwhmKeV, fwhmPct, spec, peakE, identified, calReady, primary, List.copyOf(faults)
        );
    }

    private static double leakageAt(SemiconductorChipSpec chip, double v, double vBreak,
                                    boolean guardRingConnected, EnvironmentMode env) {
        double bulk = bulkThermalLeakageNanoAmps(chip.archetype(), env.tempK) * (0.25 + 0.75 * Math.sqrt(v / 100.0 + 0.05));
        double surface = 0.0;
        if (!chip.guardRingInstalled() || !guardRingConnected) {
            surface += (chip.archetype() == DetectorArchetype.CVD_DIAMOND ? 140.0 : 220.0) * (0.3 + v / 150.0);
        }
        if (chip.archetype() == DetectorArchetype.SBD_SILICON && !chip.surfaceClean()) {
            surface += 950.0 * (0.4 + v / 80.0);
        }
        if (chip.archetype() == DetectorArchetype.SI_PIN && !chip.passivationIntact()) {
            surface += 640.0 * (0.4 + v / 120.0);
        }
        if (!chip.ceramicFeedthroughOk()) surface += 380.0 * (v / 120.0);
        if (!chip.hermeticSealed()) surface += 95.0;
        if (chip.archetype() != DetectorArchetype.CVD_DIAMOND && env == EnvironmentMode.HIGH_FLUENCE_BEAM) {
            surface += 780.0 * (0.5 + v / 150.0);
        }
        if (v >= vBreak) {
            surface += 120_000.0 * (1.0 + (v - vBreak) / 20.0);
        }
        return bulk + surface;
    }

    private static double computeCce(SemiconductorChipSpec chip, double depFrac, double v, EnvironmentMode env) {
        double cce;
        if (chip.archetype() == DetectorArchetype.CVD_DIAMOND) {
            // Single-crystal scCVD approaches 99% CCE; polycrystalline grain boundaries trap electrons/holes!
            double crystalFactor = chip.cvdSingleCrystal() ? 0.995 : 0.56;
            double trapLoss = Math.min(0.65, chip.cvdDefectDensity() * 0.85);
            double fieldFactor = Math.min(1.0, 0.2 + 0.8 * (v / 100.0));
            cce = Math.max(0.15, (crystalFactor - trapLoss) * fieldFactor);
            if (env == EnvironmentMode.HIGH_FLUENCE_BEAM) cce *= 0.97; // radiation-hard!
        } else if (chip.archetype() == DetectorArchetype.SBD_SILICON) {
            cce = 0.99 * Math.min(1.0, 0.35 + 0.65 * Math.min(1.0, v / 30.0));
            if (!chip.surfaceClean()) cce *= 0.72;
            if (chip.goldThicknessNm() > 65.0) cce *= Math.max(0.25, 1.0 - (chip.goldThicknessNm() - 60.0) / 140.0);
            if (env == EnvironmentMode.HIGH_FLUENCE_BEAM) cce *= 0.44;
        } else {
            // Silicon PIN: scales directly with depletion fraction of the intrinsic I-layer
            cce = 0.985 * Math.max(0.25, Math.min(1.0, depFrac / 0.70));
            if (!chip.passivationIntact()) cce *= 0.80;
            if (env == EnvironmentMode.HIGH_FLUENCE_BEAM) cce *= 0.48;
        }
        return Math.max(0.05, Math.min(0.995, cce));
    }

    private record DomainMatch(boolean inDomain, String id, double energyKeV, double scaleMaxKeV, boolean betaContinuum) {}

    private static DomainMatch resolveSourceDomain(DetectorArchetype arch, String src, EnvironmentMode env) {
        if (arch == DetectorArchetype.SBD_SILICON) {
            return switch (src) {
                case "am241" -> new DomainMatch(true, "am241", 5485.6, 7000.0, false);
                case "pu239" -> new DomainMatch(true, "pu239", 5157.0, 7000.0, false);
                case "pu238" -> new DomainMatch(true, "pu238", 5499.0, 7000.0, false);
                case "ra226" -> new DomainMatch(true, "ra226", 4784.0, 7000.0, false);
                case "u238" -> new DomainMatch(true, "u238", 4198.0, 7000.0, false);
                case "u235" -> new DomainMatch(true, "u235", 4396.0, 7000.0, false);
                case "th232" -> new DomainMatch(true, "th232", 4012.0, 7000.0, false);
                default -> new DomainMatch(false, "", 5485.6, 7000.0, false);
            };
        }
        if (arch == DetectorArchetype.SI_PIN) {
            return switch (src) {
                case "fe55" -> new DomainMatch(true, "fe55", 5.899, 12.0, false);
                case "am241" -> new DomainMatch(true, "am241", 59.54, 100.0, false);
                case "sr90" -> new DomainMatch(true, "sr90", 195.7, 600.0, true);
                case "cs137" -> new DomainMatch(true, "cs137", 174.3, 600.0, true);
                case "c14" -> new DomainMatch(true, "c14", 49.5, 200.0, true);
                case "pb210" -> new DomainMatch(true, "pb210", 46.54, 100.0, false);
                default -> new DomainMatch(false, "", 5.899, 12.0, false);
            };
        }
        // CVD Diamond: alpha spectroscopy (Am-241/Pu-239) AND accelerator beam / high-flux monitoring!
        if (env == EnvironmentMode.HIGH_FLUENCE_BEAM && src.isEmpty()) {
            return new DomainMatch(true, "beam_monitor", 5485.6, 7000.0, false);
        }
        return switch (src) {
            case "am241" -> new DomainMatch(true, "am241", 5485.6, 7000.0, false);
            case "pu239" -> new DomainMatch(true, "pu239", 5157.0, 7000.0, false);
            case "u238" -> new DomainMatch(true, "u238", 4198.0, 7000.0, false);
            case "co60" -> new DomainMatch(true, "co60", 1332.5, 2000.0, false);
            case "cs137" -> new DomainMatch(true, "cs137", 661.7, 2000.0, false);
            default -> new DomainMatch(false, "", 5485.6, 7000.0, false);
        };
    }
}
