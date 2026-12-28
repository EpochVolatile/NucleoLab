package com.nucleolab.physics.detector;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Unified 10-entry Radiation Detector Atlas spanning Gas-Filled, Scintillation (Organic, Liquid,
 * Inorganic Halide & Rare-Earth Oxide), and 77 K Semiconductor (HPGe) generations.
 * Physical reference parameters (density, Z_eff, refractive index, light yield, decay time, peak wavelength)
 * follow published nuclear instrumentation references (Knoll; Saint-Gobain / Hamamatsu data sheets).
 */
public final class DetectorArchetype {
    public final String id;
    public final DetectorFamily family;
    public final GrowthRoute route;
    public final double densityGcm3;
    public final double effectiveZ;
    public final double refractiveIndex;
    public final double nominalLightYieldPhPerMeV;
    public final double decayTimeNs;
    public final double emissionWavelengthNm;
    public final double intrinsicFwhm662Percent;
    public final double hygroscopicity;
    public final double optimalDopantPpm;
    public final boolean selfBackgroundLu176;
    public final boolean gammaPhotopeakCapable;
    public final boolean lowEnergyBetaLsc;
    public final boolean requiresCryo77K;
    public final boolean live;
    public final int emissionRgb;
    public final String referenceApps;

    private DetectorArchetype(String id, DetectorFamily family, GrowthRoute route,
                              double densityGcm3, double effectiveZ, double refractiveIndex,
                              double nominalLightYieldPhPerMeV, double decayTimeNs, double emissionWavelengthNm,
                              double intrinsicFwhm662Percent, double hygroscopicity, double optimalDopantPpm,
                              boolean selfBackgroundLu176, boolean gammaPhotopeakCapable, boolean lowEnergyBetaLsc,
                              boolean requiresCryo77K, boolean live, int emissionRgb, String referenceApps) {
        this.id = id;
        this.family = family;
        this.route = route;
        this.densityGcm3 = densityGcm3;
        this.effectiveZ = effectiveZ;
        this.refractiveIndex = refractiveIndex;
        this.nominalLightYieldPhPerMeV = nominalLightYieldPhPerMeV;
        this.decayTimeNs = decayTimeNs;
        this.emissionWavelengthNm = emissionWavelengthNm;
        this.intrinsicFwhm662Percent = intrinsicFwhm662Percent;
        this.hygroscopicity = hygroscopicity;
        this.optimalDopantPpm = optimalDopantPpm;
        this.selfBackgroundLu176 = selfBackgroundLu176;
        this.gammaPhotopeakCapable = gammaPhotopeakCapable;
        this.lowEnergyBetaLsc = lowEnergyBetaLsc;
        this.requiresCryo77K = requiresCryo77K;
        this.live = live;
        this.emissionRgb = emissionRgb;
        this.referenceApps = referenceApps;
    }

    public static final DetectorArchetype IONIZATION_CHAMBER = new DetectorArchetype(
            "ionization_chamber", DetectorFamily.GAS_FILLED, GrowthRoute.GAS_TUBE,
            0.0018, 18.0, 1.0, 0, 1_000_000, 0, 0, 0.0, 0,
            false, false, false, false, true, 0x8ECAE6,
            "Reference dosimetry, high-flux beam monitors");

    public static final DetectorArchetype PROPORTIONAL_COUNTER = new DetectorArchetype(
            "proportional_counter", DetectorFamily.GAS_FILLED, GrowthRoute.GAS_TUBE,
            0.0017, 17.0, 1.0, 0, 500, 0, 16.0, 0.0, 0,
            false, false, false, false, true, 0x52B788,
            "P-10 Ar/CH4 alpha-beta discrimination, soft X-rays");

    public static final DetectorArchetype GEIGER_MULLER = new DetectorArchetype(
            "geiger_muller", DetectorFamily.GAS_FILLED, GrowthRoute.GAS_TUBE,
            0.0016, 18.0, 1.0, 0, 100_000, 0, 0, 0.0, 0,
            false, false, false, false, true, 0xF4A261,
            "Survey rate meters (count-only, no energy spectroscopy)");

    public static final DetectorArchetype PLASTIC_SCINTILLATOR = new DetectorArchetype(
            "plastic_scintillator", DetectorFamily.SCINTILLATOR_ORGANIC, GrowthRoute.ORGANIC_POLYMERIZATION,
            1.03, 5.7, 1.58, 10_000, 2.1, 425.0, 14.0, 0.0, 0,
            false, false, false, false, true, 0x4EA8DE,
            "EJ-200 / BC-408 · LHAASO cosmic arrays, portal monitors, fast timing");

    public static final DetectorArchetype LIQUID_SCINTILLATOR = new DetectorArchetype(
            "liquid_scintillator", DetectorFamily.SCINTILLATOR_LIQUID, GrowthRoute.LIQUID_COCKTAIL,
            0.88, 5.5, 1.50, 8_000, 3.0, 420.0, 16.0, 0.0, 0,
            false, false, true, false, true, 0x72EFDD,
            "PPO/POPOP LSC cocktail · 4pi low-energy beta (H-3, C-14)");

    public static final DetectorArchetype CSI_TL = new DetectorArchetype(
            "csi_tl", DetectorFamily.SCINTILLATOR_INORGANIC, GrowthRoute.BRIDGMAN,
            4.51, 54.0, 1.79, 54_000, 1000.0, 550.0, 5.2, 0.25, 1000.0,
            false, true, false, false, true, 0x9EF01A,
            "CsI(Tl) + SiPM · Handheld RIID spectrometers, luggage X-ray scanners");

    public static final DetectorArchetype NAI_TL = new DetectorArchetype(
            "nai_tl", DetectorFamily.SCINTILLATOR_INORGANIC, GrowthRoute.BRIDGMAN,
            3.67, 51.0, 1.85, 38_000, 230.0, 415.0, 5.8, 1.00, 1000.0,
            false, true, false, false, true, 0x6C8CFF,
            "NaI(Tl) + PMT · SPECT nuclear medicine, standard lab gamma spectroscopy");

    public static final DetectorArchetype BGO = new DetectorArchetype(
            "bgo", DetectorFamily.SCINTILLATOR_INORGANIC, GrowthRoute.CZOCHRALSKI,
            7.13, 75.0, 2.15, 8_500, 300.0, 480.0, 7.2, 0.0, 0.0,
            false, true, false, false, true, 0x38BDF8,
            "Bi4Ge3O12 · High-Z gamma stopping, HEP calorimeters (L3), classic PET");

    public static final DetectorArchetype LYSO_CE = new DetectorArchetype(
            "lyso_ce", DetectorFamily.SCINTILLATOR_INORGANIC, GrowthRoute.CZOCHRALSKI,
            7.10, 66.0, 1.81, 32_000, 40.0, 420.0, 7.3, 0.0, 1500.0,
            true, true, false, false, true, 0x818CF8,
            "Lu1.8Y0.2SiO5(Ce) · Modern TOF-PET, fast high-Z calorimetry (intrinsic Lu-176)");

    public static final DetectorArchetype SBD_SILICON = new DetectorArchetype(
            "sbd_silicon", DetectorFamily.SEMICONDUCTOR, GrowthRoute.SURFACE_BARRIER_SILICON,
            2.33, 14.0, 3.42, 0, 15.0, 0, 0.38, 0.0, 0,
            false, false, false, false, true, 0xFACC15,
            "Au-Si Surface Barrier · Thin-window alpha & heavy-ion spectroscopy (Am-241)");

    public static final DetectorArchetype SI_PIN = new DetectorArchetype(
            "si_pin", DetectorFamily.SEMICONDUCTOR, GrowthRoute.PLANAR_PIN_SILICON,
            2.33, 14.0, 3.42, 0, 25.0, 0, 2.60, 0.0, 0,
            false, false, false, false, true, 0x38BDF8,
            "SiO2-Passivated Silicon PIN · Low-energy X-ray (Fe-55 5.9 keV) & beta detection");

    public static final DetectorArchetype CVD_DIAMOND = new DetectorArchetype(
            "cvd_diamond", DetectorFamily.SEMICONDUCTOR, GrowthRoute.CVD_DIAMOND,
            3.52, 6.0, 2.42, 0, 1.5, 0, 0.45, 0.0, 0,
            false, false, false, false, true, 0xE879F9,
            "5.47 eV Wide-Bandgap CVD Diamond · Radiation-hard, 450 K high-temp & accelerator beam monitor");

    public static final DetectorArchetype HPGE_SEMICONDUCTOR = new DetectorArchetype(
            "hpge_semiconductor", DetectorFamily.SEMICONDUCTOR, GrowthRoute.ZONE_REFINING_HPGE,
            5.32, 32.0, 4.0, 0, 150.0, 0, 0.18, 0.0, 0,
            false, true, false, true, true, 0xC084FC,
            "77 K LN2 / Electrocooler HPGe (P/N-Type) · 0.18% FWHM nuclear safeguards & metrology");

    public static final DetectorArchetype HE3_PROPORTIONAL = new DetectorArchetype(
            "he3_proportional", DetectorFamily.NEUTRON, GrowthRoute.NEUTRON_CONVERSION,
            0.0012, 2.0, 1.0, 0, 800.0, 0, 0, 0.0, 0,
            false, false, false, false, true, 0x34D399,
            "4-10 atm He-3 / BF3 + Bonner PE Spheres · Thermal & moderated fast neutron spectrometry");

    public static final DetectorArchetype FISSION_CHAMBER = new DetectorArchetype(
            "fission_chamber", DetectorFamily.NEUTRON, GrowthRoute.NEUTRON_CONVERSION,
            0.0020, 92.0, 1.0, 0, 120.0, 0, 0, 0.0, 0,
            false, false, false, false, true, 0x10B981,
            "U-235 Lined Fission Chamber · 165 MeV fission pulses with >10^6:1 gamma rejection (Ex-Core NIS)");

    public static final DetectorArchetype CLYC_PSD = new DetectorArchetype(
            "clyc_psd", DetectorFamily.NEUTRON, GrowthRoute.BRIDGMAN,
            3.31, 45.0, 1.81, 20_000, 1000.0, 370.0, 4.5, 0.90, 500.0,
            false, true, false, false, true, 0x2DD4BF,
            "Cs2LiYCl6:Ce Dual-Mode Scintillator · Pulse Shape Discrimination (PSD) separating neutrons vs gamma");

    public static final DetectorArchetype ACTIVATION_FOIL = new DetectorArchetype(
            "activation_foil", DetectorFamily.NEUTRON, GrowthRoute.NEUTRON_CONVERSION,
            19.30, 79.0, 1.0, 0, 0, 0, 0, 0.0, 0,
            false, false, false, false, true, 0xFBBF24,
            "Au-197 Activation Foil & CR-39 Track · Passive neutron fluence counted via 411.8 keV Au-198 in HPGe");

    // 5.1.0 Modern Spectrometers, Passive Personal Dosimetry & 2D Micro-Pattern Beam Trackers (22 Total, ALL LIVE!)
    public static final DetectorArchetype LABR3_CE = new DetectorArchetype(
            "labr3_ce", DetectorFamily.SCINTILLATOR_INORGANIC, GrowthRoute.BRIDGMAN,
            5.08, 47.0, 1.90, 63_000, 16.0, 380.0, 2.8, 1.50, 50_000.0,
            false, true, false, false, true, 0x60A5FA,
            "LaBr3(Ce) · 2.8% FWHM ultra-fast 16 ns scintillator (intrinsic La-138 789/1436 keV self-BG)");

    public static final DetectorArchetype CZT_SEMICONDUCTOR = new DetectorArchetype(
            "czt_semiconductor", DetectorFamily.SEMICONDUCTOR, GrowthRoute.THM_COMPOUND,
            5.78, 50.0, 2.70, 0, 40.0, 0, 1.40, 0.0, 0,
            false, true, false, false, true, 0xA855F7,
            "CdZnTe (THM + Frisch Grid / Pixel) · Room-temp 1.4% FWHM handheld RIID & space X/gamma telescopes");

    public static final DetectorArchetype SDD_XRF = new DetectorArchetype(
            "sdd_xrf", DetectorFamily.SEMICONDUCTOR, GrowthRoute.SILICON_DRIFT,
            2.33, 14.0, 3.42, 0, 12.0, 0, 0.125, 0.0, 0,
            false, false, false, false, true, 0x22D3EE,
            "Silicon Drift Detector (Peltier -30 C) · 125 eV ultra-sharp XRF elemental fluorescence analysis");

    public static final DetectorArchetype TLD_OSL_DOSIMETER = new DetectorArchetype(
            "tld_osl_dosimeter", DetectorFamily.DOSIMETRY, GrowthRoute.PASSIVE_DOSIMETER,
            2.64, 8.2, 1.39, 0, 0, 400.0, 0, 0.0, 0,
            false, false, false, false, true, 0xFB7185,
            "TLD-100 (LiF:Mg,Ti) & OSL (Al2O3:C) · Wearable personal badge with Glow Curve / laser readout & annealing");

    public static final DetectorArchetype MWPC_GEM_TRACKER = new DetectorArchetype(
            "mwpc_gem_tracker", DetectorFamily.GAS_FILLED, GrowthRoute.MICRO_PATTERN_GAS,
            0.0018, 18.0, 1.0, 0, 35.0, 0, 0, 0.0, 0,
            false, false, false, false, true, 0x38BDF8,
            "MWPC Multi-Wire & Triple-GEM (70 um holes) · 2D beam profile imaging & high-rate particle tracking");

    public static final List<DetectorArchetype> CATALOG = List.of(
            IONIZATION_CHAMBER, PROPORTIONAL_COUNTER, GEIGER_MULLER, MWPC_GEM_TRACKER,
            PLASTIC_SCINTILLATOR, LIQUID_SCINTILLATOR, CSI_TL, NAI_TL, BGO, LYSO_CE, LABR3_CE,
            SBD_SILICON, SI_PIN, CVD_DIAMOND, CZT_SEMICONDUCTOR, SDD_XRF, HPGE_SEMICONDUCTOR,
            HE3_PROPORTIONAL, FISSION_CHAMBER, CLYC_PSD, ACTIVATION_FOIL,
            TLD_OSL_DOSIMETER
    );

    public static final List<DetectorArchetype> SCINTILLATORS = CATALOG.stream()
            .filter(a -> a.family.isScintillator()).toList();

    public static final List<DetectorArchetype> SEMICONDUCTORS = CATALOG.stream()
            .filter(a -> a.family == DetectorFamily.SEMICONDUCTOR).toList();

    public static final List<DetectorArchetype> NEUTRON_DETECTORS = CATALOG.stream()
            .filter(a -> a.family == DetectorFamily.NEUTRON).toList();

    private static final Map<String, DetectorArchetype> BY_ID = CATALOG.stream()
            .collect(Collectors.toUnmodifiableMap(a -> a.id, Function.identity()));

    public static DetectorArchetype byId(String id) {
        return BY_ID.getOrDefault(id, PLASTIC_SCINTILLATOR);
    }

    public static boolean exists(String id) {
        return BY_ID.containsKey(id);
    }

    public static long liveCount() {
        return CATALOG.stream().filter(a -> a.live).count();
    }

    public boolean requiresDopant() {
        return optimalDopantPpm > 0;
    }

    public boolean isInorganicCrystal() {
        return family == DetectorFamily.SCINTILLATOR_INORGANIC;
    }

    public boolean isSemiconductor() {
        return family == DetectorFamily.SEMICONDUCTOR;
    }

    public boolean isNeutronDetector() {
        return family == DetectorFamily.NEUTRON;
    }
}
