package com.nucleolab.physics.detector;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.nuclide.DecayEngine;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.nuclide.RadiationType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-Java 256-channel Multi-Channel Analyzer (MCA) spectrum synthesizer and nuclide identifier.
 * Generates physically authentic gamma spectra (photopeaks, Klein-Nishina Compton continuum + edge,
 * backscatter peaks, pair-production single/double escape peaks, LYSO natural Lu-176 self-background)
 * as well as 4pi Liquid Scintillation Counting (LSC) low-energy beta spectra (H-3, C-14).
 */
public final class GammaSpectrumSimulator {
    public static final int BINS = 256;
    public static final double NOMINAL_MAX_KEV = 2048.0;
    public static final double NOMINAL_KEV_PER_BIN = NOMINAL_MAX_KEV / BINS;
    public static final double LSC_MAX_KEV = 256.0;
    public static final double ELECTRON_REST_KEV = 511.0;

    private GammaSpectrumSimulator() {}

    public record DetectedPeak(int channel, double calibratedKeV, double height, String tag) {}

    public record GammaSpectrum(
            double[] counts,
            double maxDisplayKeV,
            boolean lscMode,
            boolean ambientFlooded,
            boolean hvDrifted,
            boolean hasIntrinsicLu176,
            double comptonEdgeKeV,
            double measuredFwhm662,
            List<DetectedPeak> peaks,
            String identifiedNuclideId
    ) {
        public int strongestPeakChannel() {
            return peaks.isEmpty() ? -1 : peaks.get(0).channel();
        }
    }

    /** Exact kinematic Compton scattering edge energy E_C = E * (2E / (511 + 2E)) in keV. */
    public static double comptonEdgeKeV(double gammaKeV) {
        requireFinite(gammaKeV);
        if (gammaKeV <= 0) return 0;
        return gammaKeV / (1 + (ELECTRON_REST_KEV / 2) / gammaKeV);
    }

    /** Backscatter peak energy E_bs = E - E_C in keV. */
    public static double backscatterKeV(double gammaKeV) {
        return Math.max(0, gammaKeV) - comptonEdgeKeV(gammaKeV);
    }

    public static GammaSpectrum simulate(OpticalChainModel.AssemblyInput assembly,
                                         McaCalibration calibration,
                                         Map<String, Double> sampleComposition,
                                         boolean leadShielded) {
        var report = OpticalChainModel.evaluate(assembly);
        var arch = assembly.archetype();
        double[] bins = new double[BINS];

        if (report.deliquescedRuined() || assembly.photodetector() == PhotodetectorType.NONE) {
            return new GammaSpectrum(bins, arch.lowEnergyBetaLsc ? LSC_MAX_KEV : NOMINAL_MAX_KEV,
                    arch.lowEnergyBetaLsc, false, false, false, 0.0, report.fwhmPercentAt662KeV(),
                    List.of(), "");
        }

        if (report.ambientFlooded()) {
            // Bright ambient light saturates low-to-mid channels with dark/photoelectric flood noise
            for (int i = 0; i < BINS; i++) {
                double decay = Math.exp(-i / 52.0);
                bins[i] = 900.0 * decay + 180.0 + 35.0 * Math.sin(i * 0.7);
            }
            return new GammaSpectrum(bins, arch.lowEnergyBetaLsc ? LSC_MAX_KEV : NOMINAL_MAX_KEV,
                    arch.lowEnergyBetaLsc, true, false, false, 0.0, 99.9, List.of(), "");
        }

        if (arch.lowEnergyBetaLsc) {
            return simulateLsc(assembly, report, sampleComposition, leadShielded);
        }

        double gain = report.gainFactor();
        double fwhm662 = report.fwhmPercentAt662KeV();

        // 1. Environmental background (strongly suppressed inside the 3x3x3 Lead Castle)
        double bgScale = leadShielded ? 0.06 : 1.0;
        for (int i = 0; i < BINS; i++) {
            double e = (i + 0.5) * NOMINAL_KEV_PER_BIN;
            bins[i] += bgScale * (22.0 * Math.exp(-e / 360.0) + 1.8);
        }
        // Ambient K-40 1460.8 keV line outside a lead castle
        if (!leadShielded && arch.gammaPhotopeakCapable) {
            addGaussian(bins, 1460.82 * gain, 28.0 * report.photoelectricFractionAt662(), fwhm662, NOMINAL_KEV_PER_BIN);
        }

        // 2. LYSO(Ce) authentic natural Lu-176 intrinsic self-background (202 keV & 307 keV cascade)
        boolean hasLu176 = arch.selfBackgroundLu176;
        if (hasLu176) {
            addGaussian(bins, 201.8 * gain, 52.0, fwhm662, NOMINAL_KEV_PER_BIN);
            addGaussian(bins, 306.8 * gain, 68.0, fwhm662, NOMINAL_KEV_PER_BIN);
            // Continuous Lu-176 beta summing shelf up to ~596 keV
            for (int i = 2; i < BINS; i++) {
                double e = (i + 0.5) * NOMINAL_KEV_PER_BIN / gain;
                if (e > 40.0 && e < 620.0) {
                    bins[i] += 14.0 * Math.sin(Math.PI * (e - 40.0) / 580.0);
                }
            }
        }

        // 3. Sample gamma lines (including rapid secular equilibrium daughters like Cs-137 -> Ba-137m)
        var lines = extractEffectiveGammaLines(sampleComposition);
        double primaryComptonEdge = 0.0;
        double maxLineWeight = 0.0;

        for (var line : lines) {
            double eKeV = line.energyKeV();
            double weight = line.weight();
            if (weight > maxLineWeight) {
                maxLineWeight = weight;
                primaryComptonEdge = comptonEdgeKeV(eKeV);
            }
            double totalAmplitude = 620.0 * weight;
            double peFrac = OpticalChainModel.photoelectricFraction(arch, eKeV);
            double comptonFrac = 1.0 - peFrac;

            // Photopeak (nearly zero for organic plastic, prominent for NaI/CsI/LYSO/BGO)
            if (arch.gammaPhotopeakCapable && peFrac > 0.01) {
                addGaussian(bins, eKeV * gain, totalAmplitude * peFrac * 2.1, fwhm662, NOMINAL_KEV_PER_BIN);
            }

            // Compton continuum & sharp Compton edge E_C
            double ec = comptonEdgeKeV(eKeV) * gain;
            double edgeSigma = Math.max(10.0, sigmaKeV(ec, fwhm662));
            for (int i = 1; i < BINS; i++) {
                double e = (i + 0.5) * NOMINAL_KEV_PER_BIN;
                double step = 0.5 * (1.0 - erf((e - ec) / (Math.sqrt(2.0) * edgeSigma)));
                double shape = 0.42 + 0.58 * Math.min(1.0, e / Math.max(40.0, ec));
                bins[i] += totalAmplitude * comptonFrac * 0.24 * shape * step;
            }

            // Backscatter peak near E_bs = E - E_C
            if (leadShielded && eKeV >= 250.0) {
                double ebs = backscatterKeV(eKeV) * gain;
                addGaussian(bins, ebs, totalAmplitude * comptonFrac * 0.10, fwhm662 * 1.6, NOMINAL_KEV_PER_BIN);
            }

            // Pair-production Single Escape (E - 511) and Double Escape (E - 1022) for E > 1022 keV
            if (arch.gammaPhotopeakCapable && eKeV > 1022.0) {
                double pairStrength = Math.min(0.28, (eKeV - 1022.0) / 1400.0) * peFrac;
                addGaussian(bins, (eKeV - ELECTRON_REST_KEV) * gain, totalAmplitude * pairStrength * 0.55, fwhm662, NOMINAL_KEV_PER_BIN);
                addGaussian(bins, (eKeV - 2.0 * ELECTRON_REST_KEV) * gain, totalAmplitude * pairStrength * 0.35, fwhm662, NOMINAL_KEV_PER_BIN);
            }
        }

        // 4. Peak finding (only prominent photopeaks, excluding Compton shelves)
        var peaks = findPhotopeaks(bins, calibration, arch.gammaPhotopeakCapable, hasLu176, !lines.isEmpty());
        boolean hvDrifted = calibration.gainDrifted(gain) || report.faults().contains(DetectorFault.HV_DRIFT);

        // 5. Isotope identification (strictly requires calibration + photopeak capability + stable HV)
        String identified = "";
        if (calibration.calibrated() && arch.gammaPhotopeakCapable && !hvDrifted && fwhm662 <= 22.0 && !lines.isEmpty()) {
            identified = identifyGammaNuclide(peaks, fwhm662);
        }

        return new GammaSpectrum(bins, NOMINAL_MAX_KEV, false, false, hvDrifted, hasLu176,
                primaryComptonEdge, fwhm662, peaks, identified);
    }

    private static GammaSpectrum simulateLsc(OpticalChainModel.AssemblyInput assembly,
                                             OpticalChainModel.OpticalChainReport report,
                                             Map<String, Double> sampleComposition,
                                             boolean leadShielded) {
        double[] bins = new double[BINS];
        double bg = leadShielded ? 1.2 : 12.0;
        for (int i = 0; i < BINS; i++) {
            bins[i] = bg * Math.exp(-i / 60.0);
        }

        double quenchShift = assembly.oxygenQuenched() ? 0.52 : 1.0;
        double highestEndpoint = 0.0;
        String matched = "";
        for (var entry : sampleComposition.entrySet()) {
            if (entry.getValue() <= 1e-6 || !NuclideRegistry.all().containsKey(entry.getKey())) continue;
            var spec = NuclideRegistry.require(entry.getKey());
            for (var branch : spec.branches()) {
                for (var em : branch.emissions()) {
                    if (em.type() == RadiationType.BETA_MINUS) {
                        double meanKeV = em.energyMeV() * 1000.0;
                        double endpointKeV = Math.min(245.0, meanKeV * 3.25) * quenchShift;
                        if (endpointKeV > highestEndpoint) {
                            highestEndpoint = endpointKeV;
                            matched = spec.id();
                        }
                        double amp = 500.0 * branch.branchingRatio() * (entry.getValue() / 10000.0);
                        for (int i = 1; i < BINS; i++) {
                            double e = i + 0.5;
                            if (e < endpointKeV) {
                                double u = e / endpointKeV;
                                double fermi = Math.sqrt(u) * (1.0 - u) * (1.0 - u) * 6.5;
                                bins[i] += amp * fermi;
                            }
                        }
                    }
                }
            }
        }

        // Peak of the LSC beta distribution
        int bestBin = -1;
        double bestVal = 25.0;
        for (int i = 2; i < BINS - 2; i++) {
            if (bins[i] > bestVal) {
                bestVal = bins[i];
                bestBin = i;
            }
        }
        List<DetectedPeak> peaks = bestBin > 0
                ? List.of(new DetectedPeak(bestBin, bestBin + 0.5, bestVal, "beta_lsc"))
                : List.of();
        String identified = (!assembly.oxygenQuenched() && highestEndpoint > 5.0) ? matched : "";
        return new GammaSpectrum(bins, LSC_MAX_KEV, true, false, false, false,
                highestEndpoint, report.fwhmPercentAt662KeV(), peaks, identified);
    }

    private record GammaLine(double energyKeV, double weight) {}

    private static List<GammaLine> extractEffectiveGammaLines(Map<String, Double> composition) {
        if (composition == null || composition.isEmpty()) return List.of();
        // Advance a tiny equilibrium window for Cs-137 -> Ba-137m so sealed Cs-137 calibration sources
        // always emit their authentic 661.7 keV daughter line even immediately upon crafting.
        var effective = new LinkedHashMap<String, Double>(composition);
        double cs = effective.getOrDefault("cs137", 0.0);
        if (cs > 1.0 && effective.getOrDefault("ba137m", 0.0) < cs * 0.05) {
            var stepped = DecayEngine.step(Map.of("cs137", cs), 45.0);
            effective.merge("ba137m", stepped.getOrDefault("ba137m", 0.0) * 8.0, Double::sum);
        }

        double total = effective.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total <= 0) return List.of();

        var lines = new ArrayList<GammaLine>();
        for (var entry : effective.entrySet()) {
            if (entry.getValue() <= 0 || !NuclideRegistry.all().containsKey(entry.getKey())) continue;
            var spec = NuclideRegistry.require(entry.getKey());
            double frac = entry.getValue() / total;
            for (var branch : spec.branches()) {
                for (var em : branch.emissions()) {
                    if (em.type() == RadiationType.GAMMA && em.energyMeV() > 0.04) {
                        double eKeV = em.energyMeV() * 1000.0;
                        if (eKeV <= NOMINAL_MAX_KEV - 40.0) {
                            double w = frac * branch.branchingRatio() * em.intensityPerDecay();
                            if (w > 0.005) lines.add(new GammaLine(eKeV, w));
                        }
                    }
                }
            }
        }
        // Normalize weights so active samples fill the MCA plot consistently
        double maxW = lines.stream().mapToDouble(GammaLine::weight).max().orElse(1.0);
        if (maxW <= 0) return List.of();
        return lines.stream().map(l -> new GammaLine(l.energyKeV(), l.weight() / maxW)).toList();
    }

    private static List<DetectedPeak> findPhotopeaks(double[] bins, McaCalibration calibration,
                                                     boolean photopeakCapable, boolean hasLu176, boolean hasSample) {
        if (!photopeakCapable) return List.of();
        var found = new ArrayList<DetectedPeak>();
        double threshold = hasSample ? 85.0 : 40.0;
        for (int i = 5; i < BINS - 5; i++) {
            double v = bins[i];
            if (v < threshold) continue;
            if (v >= bins[i - 1] && v >= bins[i + 1] && v > bins[i - 2] && v > bins[i + 2]) {
                // Adaptive baseline window scales with sqrt(E) resolution width so 1.3-1.5 MeV peaks resolve cleanly
                int span = Math.max(5, Math.min(13, 4 + i / 20));
                double left = Math.min(bins[Math.max(0, i - span)], bins[Math.max(0, i - span + 2)]);
                double right = Math.min(bins[Math.min(BINS - 1, i + span)], bins[Math.min(BINS - 1, i + span - 2)]);
                double prominence = v - 0.5 * (left + right);
                if (prominence > (hasSample ? 50.0 : 22.0)) {
                    double eCal = calibration.channelToKeV(i + 0.5);
                    String tag = (hasLu176 && !hasSample) ? "lu176_self" : "photopeak";
                    found.add(new DetectedPeak(i, eCal, v, tag));
                }
            }
        }
        found.sort(Comparator.comparingDouble(DetectedPeak::height).reversed());
        return found.size() > 6 ? List.copyOf(found.subList(0, 6)) : List.copyOf(found);
    }

    private static String identifyGammaNuclide(List<DetectedPeak> peaks, double fwhm662) {
        if (peaks.isEmpty()) return "";
        double tol = Math.max(22.0, 661.657 * (fwhm662 / 100.0) * 0.55);
        boolean has511 = hasPeakNear(peaks, 511.0, tol);
        boolean has1173 = hasPeakNear(peaks, 1173.23, tol * 1.3);
        boolean has1332 = hasPeakNear(peaks, 1332.49, tol * 1.3);
        if (has1173 && has1332) return "co60";
        if (has511 && hasPeakNear(peaks, 1274.54, tol * 1.3)) return "na22";
        if (hasPeakNear(peaks, 661.66, tol)) return "cs137";
        if (hasPeakNear(peaks, 1460.82, tol * 1.3)) return "k40";
        if (hasPeakNear(peaks, 364.49, tol * 0.85)) return "i131";
        if (hasPeakNear(peaks, 311.90, tol * 0.85)) return "pa233";
        if (hasPeakNear(peaks, 249.79, tol * 0.85)) return "xe135";
        if (hasPeakNear(peaks, 140.51, tol * 0.75)) return "tc99m";
        if (has511) return "f18";
        // Honest resolution limit: Scintillators cannot resolve U-235 (185.7 keV) vs Ra-226 (186.2 keV)!
        if (hasPeakNear(peaks, 185.9, tol * 0.8)) {
            return fwhm662 < 1.0 ? "u235" : "u235_or_ra226";
        }
        return "";
    }

    private static boolean hasPeakNear(List<DetectedPeak> peaks, double targetKeV, double toleranceKeV) {
        for (var peak : peaks) {
            if (Math.abs(peak.calibratedKeV() - targetKeV) <= toleranceKeV) return true;
        }
        return false;
    }

    private static void addGaussian(double[] bins, double centerKeV, double amplitude,
                                    double fwhm662Percent, double keVPerBin) {
        if (amplitude <= 0.1 || centerKeV <= 0 || centerKeV >= bins.length * keVPerBin) return;
        double sigma = Math.max(keVPerBin * 0.75, sigmaKeV(centerKeV, fwhm662Percent));
        int minBin = Math.max(0, (int) Math.floor((centerKeV - 4.0 * sigma) / keVPerBin));
        int maxBin = Math.min(bins.length - 1, (int) Math.ceil((centerKeV + 4.0 * sigma) / keVPerBin));
        for (int i = minBin; i <= maxBin; i++) {
            double e = (i + 0.5) * keVPerBin;
            double z = (e - centerKeV) / sigma;
            bins[i] += amplitude * Math.exp(-0.5 * z * z);
        }
    }

    private static double sigmaKeV(double energyKeV, double fwhm662Percent) {
        double fwhmKeV = Math.max(8.0, 661.657 * (fwhm662Percent / 100.0)
                * Math.sqrt(Math.max(50.0, energyKeV) / 661.657));
        return fwhmKeV / 2.35482;
    }

    private static double erf(double x) {
        // Abramowitz & Stegun 7.1.26 approximation (max error < 1.5e-7)
        double sign = x < 0 ? -1.0 : 1.0;
        double ax = Math.abs(x);
        double t = 1.0 / (1.0 + 0.3275911 * ax);
        double y = 1.0 - (((((1.061405429 * t - 1.453152027) * t) + 1.421413741) * t - 0.284496736) * t + 0.254829592)
                * t * Math.exp(-ax * ax);
        return sign * y;
    }
}
