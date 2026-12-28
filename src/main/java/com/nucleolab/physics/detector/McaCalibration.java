package com.nucleolab.physics.detector;

/**
 * Linear Multi-Channel Analyzer (MCA) energy calibration: E(channel) = slopeKeVPerChannel * channel + interceptKeV.
 * Before calibration with standard reference sources (Cs-137 661.7 keV and Co-60 1332.5 keV),
 * the MCA displays raw channel numbers only and cannot identify unknown isotopes.
 */
public record McaCalibration(
        boolean calibrated,
        double slopeKeVPerChannel,
        double interceptKeV,
        double referenceGainFactor,
        double measuredFwhm662Percent
) {
    public static final double CS137_KEV = 661.657;
    public static final double CO60_LOW_KEV = 1173.23;
    public static final double CO60_HIGH_KEV = 1332.49;

    public static McaCalibration uncalibrated() {
        return new McaCalibration(false, GammaSpectrumSimulator.NOMINAL_KEV_PER_BIN, 0.0, 1.0, 0.0);
    }

    /** Two-point linear calibration anchored on Cs-137 (661.7 keV) and Co-60 upper line (1332.5 keV). */
    public static McaCalibration calibrateTwoPoint(double cs137Channel, double co60HighChannel,
                                                   double gainFactorAtCalibration, double measuredFwhm662Percent) {
        if (co60HighChannel <= cs137Channel + 4.0) {
            return uncalibrated();
        }
        double slope = (CO60_HIGH_KEV - CS137_KEV) / (co60HighChannel - cs137Channel);
        double intercept = CS137_KEV - slope * cs137Channel;
        return new McaCalibration(true, slope, intercept, gainFactorAtCalibration, measuredFwhm662Percent);
    }

    public double channelToKeV(double channel) {
        return slopeKeVPerChannel * channel + interceptKeV;
    }

    public boolean gainDrifted(double currentGainFactor) {
        if (!calibrated || referenceGainFactor <= 0) return false;
        return Math.abs(currentGainFactor - referenceGainFactor) / referenceGainFactor > 0.04;
    }
}
