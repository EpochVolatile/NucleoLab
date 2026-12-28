package com.nucleolab.physics.detector;

/**
 * Photodetector converting scintillation photons into electrical charge pulses.
 * Contrasts vacuum bialkali PMTs (peak ~415 nm, high HV sensitivity G ~ V^7, light-damage trip)
 * against solid-state SiPM arrays (broad 420-550 nm PDE, low ~42 V bias, higher thermal dark noise).
 */
public enum PhotodetectorType {
    NONE("none", 0.0, 0.0, 0.0, 0.0, 0.0, false),
    PMT_BIALKALI("pmt_bialkali", 415.0, 0.26, 1000.0, 7.0, 0.35, true),
    SIPM_ARRAY("sipm_array", 460.0, 0.42, 42.0, 0.4, 1.15, false);

    public final String id;
    public final double peakWavelengthNm;
    public final double peakEfficiency;
    public final double nominalBiasVolts;
    public final double hvGainExponent;
    public final double electronicNoisePercent;
    public final boolean tripsOnBrightLight;

    PhotodetectorType(String id, double peakWavelengthNm, double peakEfficiency,
                      double nominalBiasVolts, double hvGainExponent,
                      double electronicNoisePercent, boolean tripsOnBrightLight) {
        this.id = id;
        this.peakWavelengthNm = peakWavelengthNm;
        this.peakEfficiency = peakEfficiency;
        this.nominalBiasVolts = nominalBiasVolts;
        this.hvGainExponent = hvGainExponent;
        this.electronicNoisePercent = electronicNoisePercent;
        this.tripsOnBrightLight = tripsOnBrightLight;
    }

    public static PhotodetectorType byId(String id) {
        for (var type : values()) {
            if (type.id.equals(id)) return type;
        }
        return NONE;
    }

    /**
     * Wavelength-dependent quantum / photon detection efficiency (QE / PDE).
     * Bialkali PMTs peak sharply near 415 nm (ideal for NaI(Tl)/LYSO) and drop steeply by 550 nm (CsI(Tl)),
     * whereas SiPMs sustain high PDE across 420-550 nm.
     */
    public double efficiencyAt(double wavelengthNm) {
        if (this == NONE || wavelengthNm <= 0) return 0.0;
        if (this == PMT_BIALKALI) {
            double sigma = wavelengthNm >= peakWavelengthNm ? 88.0 : 55.0;
            double d = (wavelengthNm - peakWavelengthNm) / sigma;
            return Math.max(0.03, peakEfficiency * Math.exp(-0.5 * d * d));
        }
        // SiPM broad silicon response across blue-green-yellow scintillation spectra
        double sigma = wavelengthNm >= peakWavelengthNm ? 165.0 : 90.0;
        double d = (wavelengthNm - peakWavelengthNm) / sigma;
        return Math.max(0.08, peakEfficiency * Math.exp(-0.5 * d * d));
    }

    /** Multiplicative gain factor for a fractional bias-voltage offset (e.g. +0.02 = +2% HV drift). */
    public double gainForVoltageOffset(double fractionalOffset) {
        if (this == NONE) return 0.0;
        double ratio = Math.max(0.25, Math.min(1.50, 1.0 + fractionalOffset));
        return Math.pow(ratio, hvGainExponent);
    }
}
