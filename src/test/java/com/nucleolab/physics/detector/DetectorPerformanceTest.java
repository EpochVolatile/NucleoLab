package com.nucleolab.physics.detector;

import com.nucleolab.physics.advanced.BeamTracker2DSimulator;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerInput;
import com.nucleolab.physics.advanced.BeamTracker2DSimulator.TrackerKind;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztElectrode;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.CztInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.LaBr3Input;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.SddInput;
import com.nucleolab.physics.advanced.ModernSpectrometerSimulator.XrfTarget;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.BadgeState;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.DosimeterKind;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator;
import com.nucleolab.physics.advanced.UpstreamProcessSimulator.SiliconGrowthMethod;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasTubeSpec;
import com.nucleolab.physics.detector.GasDetectorSimulator.TestBenchInput;
import com.nucleolab.physics.detector.GasDetectorSimulator.WiringScheme;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.EnvironmentMode;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.ReadoutFrontend;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.SemiconductorChipSpec;
import com.nucleolab.physics.ic.NeutronDetectorSimulator;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.BonnerSphereSize;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronInput;
import com.nucleolab.physics.ic.NeutronDetectorSimulator.NeutronSpectrumType;
import com.nucleolab.physics.ic.NimElectronicsSimulator;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimInput;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.ChannelState;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.PidState;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Warm-JVM performance and bit-for-bit deterministic-replay benchmark covering ALL 22/22 live
 * detectors PLUS Upstream Purification/Metrology, Modular NIM Electronics, RPS 2-of-3, and Auto-CRDM PID!
 */
class DetectorPerformanceTest {
    private static final int WARMUP = 2_000;
    private static final int TIMED = 3_000;

    @Test
    void allTwentyTwoLiveDetectorsUpstreamNimAndIcBenchmarkAndExactReplay() {
        var gasInputs = new TestBenchInput[]{
                new TestBenchInput(GasTubeSpec.ideal(DetectorArchetype.IONIZATION_CHAMBER),
                        WiringScheme.ELECTROMETER_DC, false, true, 180.0, 15_000.0, 450.0, false, false),
                new TestBenchInput(GasTubeSpec.ideal(DetectorArchetype.PROPORTIONAL_COUNTER),
                        WiringScheme.SCHEME_B_CATHODE_NEG_HV, false, true, 620.0, 1_200.0, 35.0, true, true),
                new TestBenchInput(GasTubeSpec.ideal(DetectorArchetype.GEIGER_MULLER),
                        WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 1050.0, 15_000.0, 450.0, false, true)
        };
        var scintProbes = new OpticalChainModel.AssemblyInput[]{
                OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI),
                OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.LIQUID_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI),
                OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY),
                OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI),
                OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.BGO, PhotodetectorType.PMT_BIALKALI),
                OpticalChainModel.AssemblyInput.ideal(DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY)
        };
        var semiInputs = new SemiconductorDetectorSimulator.TestBenchInput[]{
                new SemiconductorDetectorSimulator.TestBenchInput(
                        SemiconductorChipSpec.ideal(DetectorArchetype.SBD_SILICON), 60.0,
                        ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "am241"),
                new SemiconductorDetectorSimulator.TestBenchInput(
                        SemiconductorChipSpec.ideal(DetectorArchetype.SI_PIN), 160.0,
                        ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K, "fe55"),
                new SemiconductorDetectorSimulator.TestBenchInput(
                        SemiconductorChipSpec.ideal(DetectorArchetype.CVD_DIAMOND), 250.0,
                        ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_TEMP_450K, "am241")
        };
        var neutronInputs = new NeutronInput[]{
                new NeutronInput(DetectorArchetype.HE3_PROPORTIONAL, false, 6, BonnerSphereSize.PE_5IN,
                        NeutronSpectrumType.FISSION_2MEV, 4_500.0, 180.0, 0),
                new NeutronInput(DetectorArchetype.FISSION_CHAMBER, false, 4, BonnerSphereSize.PE_5IN,
                        NeutronSpectrumType.FISSION_2MEV, 5_000.0, 25_000.0, 0),
                new NeutronInput(DetectorArchetype.CLYC_PSD, false, 1, BonnerSphereSize.PE_5IN,
                        NeutronSpectrumType.FISSION_2MEV, 4_500.0, 180.0, 0),
                new NeutronInput(DetectorArchetype.ACTIVATION_FOIL, false, 1, BonnerSphereSize.BARE_0IN,
                        NeutronSpectrumType.THERMAL_0025EV, 2_000.0, 15.0, 120)
        };
        var nimInputs = new NimInput[]{
                new NimInput(NimMode.SHAPING_SINGLE, true, true, false, 900, 1400, 3.0, 6, 2_000,
                        DetectorArchetype.NAI_TL, null, false),
                new NimInput(NimMode.PET_COINCIDENCE, true, true, true, 900, 1400, 2.0, 4, 45_000,
                        DetectorArchetype.LYSO_CE, DetectorArchetype.LYSO_CE, true),
                new NimInput(NimMode.COSMIC_VETO, true, true, true, 900, 4000, 3.0, 20, 2_000,
                        DetectorArchetype.HPGE_SEMICONDUCTOR, DetectorArchetype.PLASTIC_SCINTILLATOR, false)
        };
        var cal = new McaCalibration(true, 8.0, 0.0, 1.0, 6.8);
        var sources = ListOfSamples.SAMPLES;
        var tldBadge = BadgeState.fresh(DosimeterKind.TLD_LIF).expose(85.0);

        double checksum = 0.0;
        for (int i = 0; i < WARMUP; i++) {
            checksum += runAllTwentyTwo(gasInputs, scintProbes, semiInputs, neutronInputs, nimInputs,
                    cal, sources[i % sources.length], tldBadge);
        }
        assertTrue(checksum > 0.0);

        long[] nanos = new long[TIMED];
        double runA = 0.0;
        for (int i = 0; i < TIMED; i++) {
            long t0 = System.nanoTime();
            runA += runAllTwentyTwo(gasInputs, scintProbes, semiInputs, neutronInputs, nimInputs,
                    cal, sources[i % sources.length], tldBadge);
            nanos[i] = System.nanoTime() - t0;
        }

        double runB = 0.0;
        for (int i = 0; i < TIMED; i++) {
            runB += runAllTwentyTwo(gasInputs, scintProbes, semiInputs, neutronInputs, nimInputs,
                    cal, sources[i % sources.length], tldBadge);
        }
        assertEquals(runA, runB, 0.0, "All-22 detector + Upstream + NIM + I&C physics kernel must replay bit-for-bit deterministically");

        Arrays.sort(nanos);
        double meanMs = Arrays.stream(nanos).average().orElse(0.0) / 1e6;
        double p50Ms = nanos[TIMED / 2] / 1e6;
        double p95Ms = nanos[(int) (TIMED * 0.95)] / 1e6;
        double p99Ms = nanos[(int) (TIMED * 0.99)] / 1e6;
        double maxMs = nanos[TIMED - 1] / 1e6;
        System.out.printf(Locale.ROOT,
                "DetectorPerformanceTest (22/22 Detectors + Upstream + NIM + I&C, n=%d): mean=%.6f ms, P50=%.4f ms, P95=%.4f ms, P99=%.4f ms, max=%.4f ms%n",
                TIMED, meanMs, p50Ms, p95Ms, p99Ms, maxMs);
        assertTrue(meanMs < 4.5, "22-detector + Upstream + NIM + I&C step must stay well under 4.5 ms, got " + meanMs);
    }

    private static double runAllTwentyTwo(TestBenchInput[] gasInputs, OpticalChainModel.AssemblyInput[] scintProbes,
                                          SemiconductorDetectorSimulator.TestBenchInput[] semiInputs,
                                          NeutronInput[] neutronInputs, NimInput[] nimInputs,
                                          McaCalibration cal, Map<String, Double> src, BadgeState badge) {
        double sum = 0.0;
        for (var g : gasInputs) {
            var res = GasDetectorSimulator.evaluate(g);
            sum += res.observedCountRateCps() + res.darkCurrentFemtoAmps();
        }
        for (var p : scintProbes) {
            var spec = GammaSpectrumSimulator.simulate(p, cal, src, true);
            sum += spec.counts()[82] + spec.measuredFwhm662();
        }
        for (var s : semiInputs) {
            var res = SemiconductorDetectorSimulator.evaluate(s);
            sum += res.leakageCurrentNanoAmps() + res.chargeCollectionEfficiency() + res.spectrum64()[32];
        }
        var hpge = HpgeDetectorSimulator.simulate(HpgeDetectorSimulator.LN2_TEMP_K, true, true, src);
        sum += hpge.fwhmKeVAt186() + hpge.doubletZoom120()[57] + hpge.doubletZoom120()[62];
        for (var n : neutronInputs) {
            var res = NeutronDetectorSimulator.evaluate(n);
            sum += res.trueNeutronCps() + res.psdFigureOfMerit() + res.inducedAu198Bq();
        }
        // 5 new 5.1.0 live detectors (CZT, LaBr3, SDD, TLD/OSL, Triple-GEM) + Upstream Metrology
        var czt = ModernSpectrometerSimulator.evaluateCzt(new CztInput(CztElectrode.FRISCH_GRID_PIXEL, true, 800, "cs137"));
        var labr = ModernSpectrometerSimulator.evaluateLaBr3(new LaBr3Input(true, 0.0, false, "cs137"));
        var sdd = ModernSpectrometerSimulator.evaluateSdd(new SddInput(true, true, XrfTarget.COPPER_CU));
        var dos = PassiveDosimetrySimulator.readBadge(badge);
        var gem = BeamTracker2DSimulator.evaluate(new TrackerInput(TrackerKind.TRIPLE_GEM, 390, true, 0.05, 0.0, 1200));
        var zone = UpstreamProcessSimulator.evaluateZoneRefining(9, true);
        var cv = UpstreamProcessSimulator.evaluateCvCurve(12_000, 300, 200);
        var fz = UpstreamProcessSimulator.evaluateSiliconGrowth(SiliconGrowthMethod.FZ_CRUCIBLE_FREE);
        sum += czt.fwhmPercent662() + labr.fwhmPercent662() + sdd.fwhmEvAt59KeV()
                + dos.reportedDoseMicroSv() + gem.spatialResolutionMm()
                + zone.purityNines() + cv.fullDepletionVoltageV() + fz.resistivityOhmCm();
        for (var nim : nimInputs) {
            var res = NimElectronicsSimulator.evaluate(nim);
            sum += res.electronicNoiseKeV() + res.petSignalToRandomRatio() + res.cosmicBackgroundSuppressionPercent();
        }
        var rps = NuclearIcControllerSimulator.evaluateRps2of3(
                ChannelState.TRIPPED, ChannelState.HEALTHY, ChannelState.FAULTED_BYPASSED);
        var pid = NuclearIcControllerSimulator.stepAutoCrdmPid(PidState.initial(0.35), 160.0, 148.0, 1.001, 0.5);
        var nis = NuclearIcControllerSimulator.evaluateExCoreNis(148.0, true, DetectorArchetype.FISSION_CHAMBER);
        sum += rps.trippedCount() + pid.nextRodInsertion() + nis.logDecade();
        return sum;
    }

    private static final class ListOfSamples {
        @SuppressWarnings("unchecked")
        static final Map<String, Double>[] SAMPLES = new Map[]{
                Map.of("cs137", 10000.0),
                Map.of("co60", 10000.0),
                Map.of("u235", 10000.0),
                Map.of("ra226", 10000.0),
                Map.of("au198", 10000.0),
                Map.of("la138", 10000.0)
        };
    }
}
