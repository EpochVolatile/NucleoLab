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
 * Pure-Java physics kernel for a 77 K Liquid-Nitrogen Cooled High-Purity Germanium (HPGe)
 * coaxial semiconductor gamma spectrometer.
 *
 * Key physics:
 *  - Direct electron-hole pair creation (W = 2.96 eV/pair, Fano factor F = 0.11) bypasses the noisy
 *    scintillator optical chain, yielding ~0.18-0.20% FWHM at 662 keV (~1.3 keV) and ~0.85 keV at 186 keV.
 *  - Small 0.67 eV germanium bandgap drives exponential thermal dark leakage above ~110 K, enforcing
 *    continuous 77 K liquid-nitrogen cooling before +3500 V HV bias can be safely applied.
 *  - Ultra-narrow line widths cleanly split the famous U-235 (185.715 keV) vs Ra-226 (186.211 keV) doublet
 *    that merges into a single unresolved peak in NaI(Tl) / CsI(Tl) / LYSO(Ce) scintillators.
 */
public final class HpgeDetectorSimulator {
    public static final double LN2_TEMP_K = 77.4;
    public static final double MAX_OPERATING_TEMP_K = 105.0;
    public static final double GE_BANDGAP_EV = 0.67;
    public static final double GE_W_EV = 2.96;
    public static final double FANO_FACTOR = 0.11;
    public static final double KB_EV_PER_K = 8.617333e-5;
    public static final double U235_KEV = 185.715;
    public static final double RA226_KEV = 186.211;
    public static final int ZOOM_BINS = 120; // 180.0 .. 192.0 keV @ 0.10 keV/bin
    public static final double ZOOM_MIN_KEV = 180.0;
    public static final double ZOOM_STEP_KEV = 0.10;

    private HpgeDetectorSimulator() {}

    public enum HpgeCrystalType {
        P_TYPE_COAXIAL("p_type_coaxial"),
        N_TYPE_THIN_WINDOW("n_type_thin_window");

        public final String id;

        HpgeCrystalType(String id) {
            this.id = id;
        }

        public static HpgeCrystalType byId(String id) {
            for (var t : values()) if (t.id.equals(id)) return t;
            return P_TYPE_COAXIAL;
        }
    }

    public enum HpgeCryoMode {
        LN2_DEWAR_77K("ln2_77k", 77.4, 0.0),
        ELECTROCOOLER_95K("electrocooler_95k", 95.0, 0.22);

        public final String id;
        public final double targetTempK;
        public final double microphonicNoiseKeV;

        HpgeCryoMode(String id, double targetTempK, double microphonicNoiseKeV) {
            this.id = id;
            this.targetTempK = targetTempK;
            this.microphonicNoiseKeV = microphonicNoiseKeV;
        }

        public static HpgeCryoMode byId(String id) {
            for (var m : values()) if (m.id.equals(id)) return m;
            return LN2_DEWAR_77K;
        }
    }

    public record HpgeDewarConfig(
            HpgeCrystalType crystalType,
            HpgeCryoMode cryoMode,
            boolean vacuumIntact,
            boolean guardRingInstalled,
            boolean coldPreampHealthy
    ) {
        public static HpgeDewarConfig defaultPType() {
            return new HpgeDewarConfig(HpgeCrystalType.P_TYPE_COAXIAL, HpgeCryoMode.LN2_DEWAR_77K, true, true, true);
        }
    }

    public record HpgePeak(double energyKeV, double amplitude, String label) {}

    public record HpgeResult(
            double crystalTempK,
            double thermalLeakageNanoAmps,
            boolean cryoInterlockOk,
            boolean hvBiasEngaged,
            double fwhmKeVAt662,
            double fwhmPercentAt662,
            double fwhmKeVAt186,
            double[] fullSpectrum256,
            double[] doubletZoom120,
            double[] naiReferenceZoom120,
            List<HpgePeak> peaks,
            String identifiedNuclideId,
            boolean doubletResolved
    ) {}

    /** Exponential thermal dark leakage current in nA across germanium's 0.67 eV bandgap. */
    public static double thermalLeakageNanoAmps(double tempK) {
        requireFinite(tempK);
        double t = Math.max(70.0, Math.min(350.0, tempK));
        // Calibrated to ~0.02 nA at 77.4 K, ~15 nA at 115 K, and >10^6 nA at 295 K
        double arg = -(GE_BANDGAP_EV / (2.0 * KB_EV_PER_K)) * (1.0 / t - 1.0 / 120.0);
        return Math.min(1.0e7, 0.02 + 28.0 * Math.pow(t / 120.0, 1.5) * Math.exp(Math.min(18.0, arg)));
    }

    /** Resolution FWHM in keV at photon energy E (keV): Fano statistical + cooled JFET preamp + thermal leakage noise. */
    public static double fwhmKeV(double energyKeV, double tempK) {
        return width(energyKeV,tempK,false);
    }
    private static double width(double energyKeV,double tempK,boolean flight){
        requireFinite(energyKeV, tempK);
        double fanoKeV = 2.35482 * Math.sqrt(FANO_FACTOR * GE_W_EV * Math.max(10.0, energyKeV) * 1000.0) / 1000.0;
        double preampKeV = com.nucleolab.physics.orbital.FlightCrystal.noiseKeV(flight);
        double leakNoiseKeV = Math.min(80.0, Math.sqrt(Math.max(0.0, thermalLeakageNanoAmps(tempK) - 0.02)) * 2.2);
        return Math.sqrt(fanoKeV * fanoKeV + preampKeV * preampKeV + leakNoiseKeV * leakNoiseKeV);
    }

    public static HpgeResult simulate(double crystalTempK, boolean hvBiasRequested,
                                      boolean leadShielded, Map<String, Double> sampleComposition) {
        return simulate(crystalTempK, hvBiasRequested, leadShielded, HpgeDewarConfig.defaultPType(), sampleComposition);
    }

    public static HpgeResult simulate(double crystalTempK, boolean hvBiasRequested, boolean leadShielded,
                                      HpgeDewarConfig config, Map<String, Double> sampleComposition) {
        return simulate(crystalTempK,hvBiasRequested,leadShielded,config,sampleComposition,false);
    }

    public static HpgeResult simulate(double crystalTempK,boolean hvBiasRequested,boolean leadShielded,
                                      HpgeDewarConfig config,Map<String,Double> sampleComposition,boolean flight) {
        requireFinite(crystalTempK);
        var cfg = config == null ? HpgeDewarConfig.defaultPType() : config;
        double effectiveTemp = cfg.vacuumIntact() ? crystalTempK : Math.max(crystalTempK, 220.0);
        double leakNa = thermalLeakageNanoAmps(effectiveTemp)
                + (cfg.guardRingInstalled() ? 0.0 : 120.0)
                + (cfg.vacuumIntact() ? 0.0 : 5_000.0);
        boolean cryoOk = cfg.vacuumIntact() && effectiveTemp <= MAX_OPERATING_TEMP_K;
        boolean hvActive = cryoOk && hvBiasRequested;
        double microKeV = cfg.cryoMode().microphonicNoiseKeV + (cfg.coldPreampHealthy() ? 0.0 : 3.5);
        double base662 = width(661.657,effectiveTemp,flight);
        double base186 = width(186.0,effectiveTemp,flight);
        double guardPenalty = cfg.guardRingInstalled() ? 0.0 : 2.8;
        double fwhm662KeV = Math.sqrt(base662 * base662 + microKeV * microKeV + guardPenalty * guardPenalty);
        double fwhm662Pct = (fwhm662KeV / 661.657) * 100.0;
        double fwhm186KeV = Math.sqrt(base186 * base186 + microKeV * microKeV + guardPenalty * guardPenalty);

        double[] full = new double[GammaSpectrumSimulator.BINS];
        double[] zoom = new double[ZOOM_BINS];
        double[] naiRef = new double[ZOOM_BINS];

        if (!hvActive) {
            return new HpgeResult(effectiveTemp, leakNa, cryoOk, false,
                    fwhm662KeV, fwhm662Pct, fwhm186KeV, full, zoom, naiRef, List.of(), "", false);
        }

        // Low-background continuum
        double bg = leadShielded ? 0.8 : 14.0;
        for (int i = 0; i < full.length; i++) {
            full[i] = bg * Math.exp(-i / 70.0) + (leadShielded ? 0.15 : 1.5);
        }
        for (int i = 0; i < ZOOM_BINS; i++) {
            zoom[i] = leadShielded ? 0.5 : 8.0;
            naiRef[i] = leadShielded ? 0.5 : 8.0;
        }

        double minKeV = cfg.crystalType() == HpgeCrystalType.N_TYPE_THIN_WINDOW ? 3.0 : 40.0;
        var lines = extractExactGammaLines(sampleComposition, minKeV);
        var peaks = new ArrayList<HpgePeak>();
        boolean hasU235Line = false;
        boolean hasRa226Line = false;

        for (var line : lines) {
            double e = line.energyKeV();
            double amp = 900.0 * line.weight();
            peaks.add(new HpgePeak(e, amp, line.sourceId()));

            // Ultra-sharp 1-2 bin needle peak on 256-bin overview
            int bin = (int) Math.floor(e / GammaSpectrumSimulator.NOMINAL_KEV_PER_BIN);
            if (bin >= 0 && bin < full.length) {
                full[bin] += amp;
                if (bin > 0) full[bin - 1] += amp * 0.14;
                if (bin + 1 < full.length) full[bin + 1] += amp * 0.14;
            }
            // Mild Compton shelf below exact kinematic edge
            double ec = GammaSpectrumSimulator.comptonEdgeKeV(e);
            int ecBin = Math.min(full.length - 1, (int) Math.floor(ec / GammaSpectrumSimulator.NOMINAL_KEV_PER_BIN));
            for (int i = 1; i <= ecBin; i++) {
                full[i] += amp * 0.08 * (0.4 + 0.6 * i / Math.max(1.0, ecBin));
            }

            // Populate high-resolution 180-192 keV doublet zoom window (and broad NaI 22 keV FWHM comparison!)
            if (e >= 170.0 && e <= 202.0) {
                if (Math.abs(e - U235_KEV) < 0.12) hasU235Line = true;
                if (Math.abs(e - RA226_KEV) < 0.12) hasRa226Line = true;
                double sigmaHpge = Math.max(0.18, fwhm186KeV / 2.35482);
                double sigmaNai = 22.0 / 2.35482; // ~9.3 keV sigma blurs 185.7 & 186.2 completely!
                for (int i = 0; i < ZOOM_BINS; i++) {
                    double ez = ZOOM_MIN_KEV + (i + 0.5) * ZOOM_STEP_KEV;
                    double zh = (ez - e) / sigmaHpge;
                    zoom[i] += amp * Math.exp(-0.5 * zh * zh);
                    double zn = (ez - e) / sigmaNai;
                    naiRef[i] += amp * 0.55 * Math.exp(-0.5 * zn * zn);
                }
            }
        }

        peaks.sort(Comparator.comparingDouble(HpgePeak::amplitude).reversed());
        String identified = identifyHighRes(peaks, hasU235Line, hasRa226Line);
        boolean doubletResolved = (hasU235Line || hasRa226Line) && fwhm186KeV < 1.3;

        return new HpgeResult(crystalTempK, leakNa, true, true,
                fwhm662KeV, fwhm662Pct, fwhm186KeV, full, zoom, naiRef,
                peaks.size() > 6 ? List.copyOf(peaks.subList(0, 6)) : List.copyOf(peaks),
                identified, doubletResolved);
    }

    private record ExactLine(double energyKeV, double weight, String sourceId) {}

    private static List<ExactLine> extractExactGammaLines(Map<String, Double> composition, double minEnergyKeV) {
        if (composition == null || composition.isEmpty()) return List.of();
        var effective = new LinkedHashMap<String, Double>(composition);
        double cs = effective.getOrDefault("cs137", 0.0);
        if (cs > 1.0 && effective.getOrDefault("ba137m", 0.0) < cs * 0.05) {
            var stepped = DecayEngine.step(Map.of("cs137", cs), 45.0);
            effective.merge("ba137m", stepped.getOrDefault("ba137m", 0.0) * 8.0, Double::sum);
        }
        double total = effective.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total <= 0) return List.of();

        var lines = new ArrayList<ExactLine>();
        for (var entry : effective.entrySet()) {
            if (entry.getValue() <= 0 || !NuclideRegistry.all().containsKey(entry.getKey())) continue;
            var spec = NuclideRegistry.require(entry.getKey());
            double frac = entry.getValue() / total;
            for (var branch : spec.branches()) {
                for (var em : branch.emissions()) {
                    if (em.type() == RadiationType.GAMMA && em.energyMeV() * 1000.0 >= minEnergyKeV) {
                        double eKeV = em.energyMeV() * 1000.0;
                        if (eKeV <= GammaSpectrumSimulator.NOMINAL_MAX_KEV - 20.0) {
                            double w = frac * branch.branchingRatio() * em.intensityPerDecay();
                            if (w > 0.002) lines.add(new ExactLine(eKeV, w, spec.id()));
                        }
                    }
                }
            }
        }
        double maxW = lines.stream().mapToDouble(ExactLine::weight).max().orElse(1.0);
        if (maxW <= 0) return List.of();
        return lines.stream().map(l -> new ExactLine(l.energyKeV(), l.weight() / maxW, l.sourceId())).toList();
    }

    private static String identifyHighRes(List<HpgePeak> peaks, boolean hasU235, boolean hasRa226) {
        if (peaks.isEmpty()) return "";
        if (hasU235 && hasRa226) return "u235+ra226";
        if (hasU235) return "u235";
        if (hasRa226) return "ra226";
        if (hasLine(peaks, 1173.23) && hasLine(peaks, 1332.49)) return "co60";
        if (hasLine(peaks, 511.0) && hasLine(peaks, 1274.54)) return "na22";
        if (hasLine(peaks, 661.66)) return "cs137";
        if (hasLine(peaks, 1460.82)) return "k40";
        if (hasLine(peaks, 364.49)) return "i131";
        if (hasLine(peaks, 411.80)) return "au198";
        if (hasLine(peaks, 311.90)) return "pa233";
        if (hasLine(peaks, 249.79)) return "xe135";
        if (hasLine(peaks, 140.51)) return "tc99m";
        if (hasLine(peaks, 59.54)) return "am241";
        if (hasLine(peaks, 5.90)) return "fe55";
        if (hasLine(peaks, 511.0)) return "f18";
        return peaks.get(0).label();
    }

    private static boolean hasLine(List<HpgePeak> peaks, double targetKeV) {
        for (var p : peaks) if (Math.abs(p.energyKeV() - targetKeV) <= 1.2) return true;
        return false;
    }
}
