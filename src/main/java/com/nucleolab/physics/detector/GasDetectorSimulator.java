package com.nucleolab.physics.detector;

import static com.nucleolab.physics.Quantities.requireFinite;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java physics kernel for the three Gas-Filled Radiation Detectors:
 *  1. Ionization Chamber (Guard Ring fA dark-current suppression, unity-gain saturation plateau, DC electrometer readout, zero dead-time saturation)
 *  2. Proportional Counter (P-10 90% Ar / 10% CH4, centered 10-50 um tungsten anode wire, controlled gas multiplication 10^2-10^4, alpha/beta pulse-height discrimination)
 *  3. Geiger-Müller Tube (Halogen long-life vs Organic limited-life quench gas, Townsend avalanche uniform pulses, HV plateau length/slope, dead-time count-rate loss)
 *
 * Supports authentic Wiring Schemes (Electrometer DC with Guard Ring, Scheme A Anode +HV with blocking capacitor,
 * Scheme B Cathode -HV with near-ground anode readout) and all 6 fabrication/wiring failure mechanisms.
 */
public final class GasDetectorSimulator {
    private GasDetectorSimulator() {}

    public enum GasFillType {
        DRY_AIR_ARGON("dry_air_argon", false, false, false),
        P10_AR_CH4("p10_ar_ch4", true, false, false),
        AR_HALOGEN("ar_halogen", false, true, false),
        AR_ORGANIC("ar_organic", false, true, true);

        public final String id;
        public final boolean proportionalCapable;
        public final boolean quenchedForGm;
        public final boolean finiteQuenchLife;

        GasFillType(String id, boolean proportionalCapable, boolean quenchedForGm, boolean finiteQuenchLife) {
            this.id = id;
            this.proportionalCapable = proportionalCapable;
            this.quenchedForGm = quenchedForGm;
            this.finiteQuenchLife = finiteQuenchLife;
        }

        public static GasFillType byId(String id) {
            for (var g : values()) if (g.id.equals(id)) return g;
            return DRY_AIR_ARGON;
        }
    }

    public enum WiringScheme {
        ELECTROMETER_DC("electrometer_dc"),
        SCHEME_A_ANODE_POS_HV("scheme_a_anode_pos"),
        SCHEME_B_CATHODE_NEG_HV("scheme_b_cathode_neg");

        public final String id;

        WiringScheme(String id) {
            this.id = id;
        }

        public static WiringScheme byId(String id) {
            for (var w : values()) if (w.id.equals(id)) return w;
            return SCHEME_A_ANODE_POS_HV;
        }
    }

    public enum GasOperatingRegion {
        RECOMBINATION("recombination"),
        IONIZATION_SATURATION("ionization_saturation"),
        PROPORTIONAL("proportional"),
        LIMITED_PROPORTIONAL("limited_proportional"),
        GEIGER_MULLER("geiger_muller"),
        CONTINUOUS_DISCHARGE("continuous_discharge");

        public final String id;

        GasOperatingRegion(String id) {
            this.id = id;
        }
    }

    public enum GasFault {
        READY("ready"),
        ELECTRODE_BURR("electrode_burr"),
        ANODE_ECCENTRIC("anode_eccentric"),
        MISSING_GUARD_RING("missing_guard_ring"),
        INSULATION_CREEPAGE("insulation_creepage"),
        NO_VACUUM_BAKEOUT("no_vacuum_bakeout"),
        SEAL_LEAK("seal_leak"),
        WRONG_GAS_MIX("wrong_gas_mix"),
        NO_QUENCH_GAS("no_quench_gas"),
        WRONG_WIRING("wrong_wiring"),
        MISSING_COUPLING_CAP("missing_coupling_cap"),
        UNGROUNDED_SHIELD("ungrounded_shield"),
        HV_OUT_OF_REGION("hv_out_of_region"),
        CONTINUOUS_BREAKDOWN("continuous_breakdown"),
        QUENCH_DEPLETED("quench_depleted");

        public final String id;

        GasFault(String id) {
            this.id = id;
        }
    }

    public record GasTubeSpec(
            DetectorArchetype archetype,
            boolean electrodesPolished,    // false => burrs / sharp tips -> micro-discharge & dark current
            double anodeCentering,         // 1.0 = perfectly concentric; <0.75 => eccentric gain dispersion
            boolean guardRingInstalled,    // mandatory for metrology ionization chamber fA dark current
            boolean ceramicInsulatorClean, // false => surface creepage leakage current
            boolean vacuumBakedOut,        // 250-350 C high-vacuum bakeout desorbing H2O & O2
            boolean leakCheckPassed,       // vacuum hold / pressure leak test
            GasFillType gasFill,
            double p10MethanePercent,      // optimal 10.0% CH4 in 90% Ar for proportional counter
            double quenchLifeRemaining     // 1.0..0.0 (organic degrades with total counts; halogen stays 1.0)
    ) {
        public static GasTubeSpec ideal(DetectorArchetype arch) {
            if (arch == DetectorArchetype.IONIZATION_CHAMBER) {
                return new GasTubeSpec(arch, true, 1.0, true, true, true, true,
                        GasFillType.DRY_AIR_ARGON, 0.0, 1.0);
            }
            if (arch == DetectorArchetype.PROPORTIONAL_COUNTER) {
                return new GasTubeSpec(arch, true, 1.0, false, true, true, true,
                        GasFillType.P10_AR_CH4, 10.0, 1.0);
            }
            return new GasTubeSpec(arch, true, 1.0, false, true, true, true,
                    GasFillType.AR_HALOGEN, 0.0, 1.0);
        }
    }

    public record TestBenchInput(
            GasTubeSpec tube,
            WiringScheme wiring,
            boolean couplingCapacitorConnected,
            boolean shieldGrounded,
            double appliedVoltageV,
            double trueRateCps,
            double trueDoseRateMicroSvPerH,
            boolean hasAlphaSource,
            boolean hasBetaSource
    ) {}

    public record GasMeasurement(
            GasOperatingRegion region,
            double gasMultiplicationGain,
            double darkCurrentFemtoAmps,
            double signalCurrentPicoAmps,
            double observedCountRateCps,
            double deadTimeMicroSeconds,
            double deadTimeLossPercent,
            double proportionalFwhmPercent,
            double plateauStartV,
            double plateauEndV,
            double plateauSlopePercentPer100V,
            boolean alphaBetaSeparated,
            boolean breakdownDamaged,
            boolean calibrationReady,
            GasFault primaryFault,
            List<GasFault> faults
    ) {}

    /**
     * Classifies the physical Townsend gas-multiplication regime vs applied voltage (0-1500 V),
     * shifting breakdown threshold downward when electrode burrs, eccentricity, or poor vacuum exist.
     */
    public static GasOperatingRegion regionAt(double voltageV, double breakdownThresholdV) {
        if (voltageV < 45.0) return GasOperatingRegion.RECOMBINATION;
        if (voltageV < 340.0) return GasOperatingRegion.IONIZATION_SATURATION;
        if (voltageV < 760.0) return GasOperatingRegion.PROPORTIONAL;
        if (voltageV < 920.0) return GasOperatingRegion.LIMITED_PROPORTIONAL;
        if (voltageV < breakdownThresholdV) return GasOperatingRegion.GEIGER_MULLER;
        return GasOperatingRegion.CONTINUOUS_DISCHARGE;
    }

    /** Gas multiplication factor M(V) spanning 10^0 (ion chamber) -> 10^4 (proportional) -> 10^8 (G-M avalanche). */
    public static double gasMultiplicationAt(double voltageV, double breakdownThresholdV) {
        if (voltageV <= 45.0) return Math.max(0.05, voltageV / 45.0);
        if (voltageV <= 340.0) return 1.0;
        if (voltageV <= 760.0) {
            double t = (voltageV - 340.0) / 420.0;
            return Math.pow(10.0, 4.0 * t); // 1 -> 10^4 linear log-gain in proportional region
        }
        if (voltageV <= 920.0) {
            double t = (voltageV - 760.0) / 160.0;
            return Math.pow(10.0, 4.0 + 3.5 * t); // limited proportional transition
        }
        if (voltageV < breakdownThresholdV) {
            return 1.0e8; // uniform Geiger-Müller Townsend avalanche saturation
        }
        return 1.0e10; // continuous uncontrolled glow discharge
    }

    /** Non-paralyzable dead-time count rate model m = n / (1 + n * tau). */
    public static double deadTimeObservedRate(double trueCps, double deadTimeMicroSeconds) {
        requireFinite(trueCps, deadTimeMicroSeconds);
        if (trueCps <= 0.0) return 0.0;
        if (deadTimeMicroSeconds <= 0.0) return trueCps;
        double tauSec = deadTimeMicroSeconds * 1e-6;
        return trueCps / (1.0 + trueCps * tauSec);
    }

    /**
     * Generates a 60-point log10(pulse amplitude / count rate) curve across 0..1500 V (25 V/step)
     * for live rendering on the Gas Detector Wiring & Plateau Test Bench.
     */
    public static double[] samplePlateauCurve(TestBenchInput in) {
        double[] pts = new double[60];
        for (int i = 0; i < pts.length; i++) {
            double v = i * 25.0;
            var probeIn = new TestBenchInput(in.tube(), in.wiring(), in.couplingCapacitorConnected(),
                    in.shieldGrounded(), v, Math.max(500.0, in.trueRateCps()),
                    Math.max(10.0, in.trueDoseRateMicroSvPerH()), in.hasAlphaSource(), in.hasBetaSource());
            var m = evaluate(probeIn);
            if (in.tube().archetype() == DetectorArchetype.GEIGER_MULLER) {
                // Classic G-M count-rate plateau vs voltage (0 below knee, flat plateau, steep breakdown rise)
                if (v < m.plateauStartV() - 60.0) {
                    pts[i] = 0.0;
                } else if (v < m.plateauStartV()) {
                    double t = (v - (m.plateauStartV() - 60.0)) / 60.0;
                    pts[i] = t * t * 0.62;
                } else if (v <= m.plateauEndV()) {
                    double dv100 = (v - m.plateauStartV()) / 100.0;
                    pts[i] = Math.min(0.95, 0.62 * (1.0 + (m.plateauSlopePercentPer100V() / 100.0) * dv100));
                } else {
                    double excess = (v - m.plateauEndV()) / 80.0;
                    pts[i] = Math.min(1.0, 0.68 + 0.35 * excess * excess);
                }
            } else {
                // Classic Knoll log10(charge collected) six-region curve (normalized 0..1 across 10^-1..10^10)
                double gain = gasMultiplicationAt(v, breakdownVoltage(in.tube()));
                pts[i] = Math.max(0.0, Math.min(1.0, (Math.log10(Math.max(0.1, gain)) + 1.0) / 11.0));
            }
        }
        return pts;
    }

    public static double breakdownVoltage(GasTubeSpec t) {
        double v = 1280.0;
        if (!t.electrodesPolished()) v -= 240.0;
        if (t.anodeCentering() < 0.85) v -= (0.85 - t.anodeCentering()) * 420.0;
        if (!t.vacuumBakedOut()) v -= 110.0;
        if (!t.leakCheckPassed()) v -= 180.0;
        if (t.archetype() == DetectorArchetype.GEIGER_MULLER && !t.gasFill().quenchedForGm) v = 940.0;
        if (t.gasFill().finiteQuenchLife && t.quenchLifeRemaining() < 0.15) v -= 240.0;
        return Math.max(780.0, v);
    }

    public static GasMeasurement evaluate(TestBenchInput in) {
        requireFinite(in.appliedVoltageV(), in.trueRateCps(), in.trueDoseRateMicroSvPerH(),
                in.tube().anodeCentering(), in.tube().p10MethanePercent(), in.tube().quenchLifeRemaining());
        var t = in.tube();
        var arch = t.archetype();
        var faults = new ArrayList<GasFault>();

        double vBreak = breakdownVoltage(t);
        var region = regionAt(in.appliedVoltageV(), vBreak);
        double gain = gasMultiplicationAt(in.appliedVoltageV(), vBreak);

        // 1. Hardware & vacuum/gas fabrication checks
        if (!t.electrodesPolished()) faults.add(GasFault.ELECTRODE_BURR);
        if (arch != DetectorArchetype.IONIZATION_CHAMBER && t.anodeCentering() < 0.85) {
            faults.add(GasFault.ANODE_ECCENTRIC);
        }
        if (arch == DetectorArchetype.IONIZATION_CHAMBER && !t.guardRingInstalled()) {
            faults.add(GasFault.MISSING_GUARD_RING);
        }
        if (!t.ceramicInsulatorClean()) faults.add(GasFault.INSULATION_CREEPAGE);
        if (arch != DetectorArchetype.IONIZATION_CHAMBER && !t.vacuumBakedOut()) {
            faults.add(GasFault.NO_VACUUM_BAKEOUT);
        }
        if (!t.leakCheckPassed()) faults.add(GasFault.SEAL_LEAK);

        // Gas fill validation per detector archetype
        if (arch == DetectorArchetype.PROPORTIONAL_COUNTER) {
            if (!t.gasFill().proportionalCapable || Math.abs(t.p10MethanePercent() - 10.0) > 2.5) {
                faults.add(GasFault.WRONG_GAS_MIX);
            }
        } else if (arch == DetectorArchetype.GEIGER_MULLER) {
            if (!t.gasFill().quenchedForGm) {
                faults.add(GasFault.NO_QUENCH_GAS);
            } else if (t.gasFill().finiteQuenchLife && t.quenchLifeRemaining() < 0.15) {
                faults.add(GasFault.QUENCH_DEPLETED);
            }
        }

        // 2. Authentic Wiring Scheme validation
        if (!in.shieldGrounded()) faults.add(GasFault.UNGROUNDED_SHIELD);
        if (arch == DetectorArchetype.IONIZATION_CHAMBER) {
            if (in.wiring() != WiringScheme.ELECTROMETER_DC) faults.add(GasFault.WRONG_WIRING);
            // Ion chamber outputs DC current directly to electrometer — blocking capacitor breaks DC readout!
            if (in.couplingCapacitorConnected()) faults.add(GasFault.WRONG_WIRING);
        } else {
            if (in.wiring() == WiringScheme.ELECTROMETER_DC) faults.add(GasFault.WRONG_WIRING);
            if (in.wiring() == WiringScheme.SCHEME_A_ANODE_POS_HV && !in.couplingCapacitorConnected()) {
                faults.add(GasFault.MISSING_COUPLING_CAP);
            }
        }

        // 3. Operating voltage regime validation
        boolean breakdown = region == GasOperatingRegion.CONTINUOUS_DISCHARGE;
        if (breakdown) {
            faults.add(GasFault.CONTINUOUS_BREAKDOWN);
        } else {
            boolean rightRegion = switch (arch.id) {
                case "ionization_chamber" -> region == GasOperatingRegion.IONIZATION_SATURATION;
                case "proportional_counter" -> region == GasOperatingRegion.PROPORTIONAL;
                default -> region == GasOperatingRegion.GEIGER_MULLER;
            };
            if (!rightRegion) faults.add(GasFault.HV_OUT_OF_REGION);
        }

        // 4. Femtoampere dark leakage current (critical metrology metric for Ionization Chamber!)
        double darkFa = 4.5; // clean Guard Ring + Al2O3/PTFE insulator baseline (~4.5 fA)
        if (!t.guardRingInstalled() && arch == DetectorArchetype.IONIZATION_CHAMBER) darkFa += 820.0;
        if (!t.ceramicInsulatorClean()) darkFa += 640.0;
        if (!t.electrodesPolished()) darkFa += 260.0;
        if (!t.vacuumBakedOut()) darkFa += 95.0;
        if (!in.shieldGrounded()) darkFa += 180.0;
        darkFa *= (0.4 + 0.6 * (in.appliedVoltageV() / 300.0));

        // 5. Signal current (Ionization Chamber DC electrometer, zero dead-time saturation!)
        double dcFactor = (in.wiring() == WiringScheme.ELECTROMETER_DC && !in.couplingCapacitorConnected()) ? 1.0 : 0.0;
        double collectionEff = region == GasOperatingRegion.RECOMBINATION
                ? Math.max(0.05, in.appliedVoltageV() / 45.0) : 1.0;
        if (!t.leakCheckPassed()) collectionEff *= 0.35;
        double signalPa = arch == DetectorArchetype.IONIZATION_CHAMBER
                ? Math.max(0,in.trueDoseRateMicroSvPerH()) * 0.42 * collectionEff * dcFactor
                : 0.0;

        // 6. Dead-time & count-rate modeling (G-M ~180 us, Proportional ~2 us, Ion Chamber 0 us!)
        double deadTimeUs = switch (arch.id) {
            case "ionization_chamber" -> 0.0;
            case "proportional_counter" -> 2.0;
            default -> t.gasFill() == GasFillType.AR_ORGANIC ? 240.0 : 160.0;
        };
        double pulseSignalFactor = (arch != DetectorArchetype.IONIZATION_CHAMBER
                && in.wiring() != WiringScheme.ELECTROMETER_DC
                && (in.wiring() != WiringScheme.SCHEME_A_ANODE_POS_HV || in.couplingCapacitorConnected())
                && !breakdown) ? 1.0 : 0.0;
        if (!t.vacuumBakedOut()) pulseSignalFactor *= 0.62;
        if (!t.leakCheckPassed()) pulseSignalFactor *= 0.30;
        double obsCps = pulseSignalFactor > 0.0
                ? deadTimeObservedRate(in.trueRateCps() * pulseSignalFactor, deadTimeUs)
                : 0.0;
        double dtLossPct = (in.trueRateCps() > 1.0 && pulseSignalFactor > 0.0)
                ? Math.max(0.0, (1.0 - obsCps / (in.trueRateCps() * pulseSignalFactor)) * 100.0)
                : 0.0;

        // 7. Proportional counter resolution (5.9 keV X-ray / alpha-beta pulse height separation)
        double propFwhm = 14.5;
        if (t.anodeCentering() < 1.0) propFwhm += (1.0 - t.anodeCentering()) * 65.0;
        if (!t.electrodesPolished()) propFwhm += 12.0;
        if (!t.vacuumBakedOut()) propFwhm += 14.0;
        if (Math.abs(t.p10MethanePercent() - 10.0) > 1.0) {
            propFwhm += Math.abs(t.p10MethanePercent() - 10.0) * 4.5;
        }
        if (!in.shieldGrounded()) propFwhm += 8.0;
        boolean abSeparated = arch == DetectorArchetype.PROPORTIONAL_COUNTER
                && region == GasOperatingRegion.PROPORTIONAL
                && propFwhm <= 24.0
                && !faults.contains(GasFault.WRONG_WIRING)
                && !faults.contains(GasFault.MISSING_COUPLING_CAP)
                && !faults.contains(GasFault.WRONG_GAS_MIX)
                && in.hasAlphaSource() && in.hasBetaSource();

        // 8. G-M HV Plateau characterization (start, end, slope % per 100 V)
        double platStart = 920.0;
        double platEnd = Math.max(platStart, vBreak - 40.0);
        double platSlope = 2.8; // healthy halogen G-M tube: ~2.8% / 100 V
        if (t.gasFill() == GasFillType.AR_ORGANIC) platSlope += 1.4;
        if (!t.vacuumBakedOut()) platSlope += 6.5;
        if (!t.electrodesPolished()) platSlope += 5.0;
        if (!t.leakCheckPassed()) platSlope += 9.0;
        if (!t.gasFill().quenchedForGm) platSlope = 45.0;

        boolean calReady = faults.isEmpty() && switch (arch.id) {
            case "ionization_chamber" -> darkFa < 40.0 && signalPa > 0.1;
            case "proportional_counter" -> propFwhm <= 22.0 && obsCps > 1.0;
            default -> (platEnd - platStart) >= 150.0 && platSlope <= 6.0 && obsCps > 1.0;
        };

        GasFault primary = faults.isEmpty() ? GasFault.READY : faults.get(0);
        return new GasMeasurement(region, gain, darkFa, signalPa, obsCps, deadTimeUs, dtLossPct,
                propFwhm, platStart, platEnd, platSlope, abSeparated, breakdown, calReady,
                primary, List.copyOf(faults));
    }
}
