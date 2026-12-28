package com.nucleolab.physics.metrology;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Ionizing Radiation Dosimetry Primary & Secondary Standards Kernel (ISO 4037 / BIPM / NIM / NIST):
 *  1. Free-Air Ionization Chamber (FAIC, 10-300 kV X-rays): Charged Particle Equilibrium (CPE) + k_TP / k_pol / k_s.
 *  2. Graphite Cavity Ionization Chamber (Bragg-Gray theory for Co-60 / Cs-137 Air Kerma primary standard).
 *  3. Water Absorbed-Dose Calorimeter (D_w = c_w * dT / (1 - h), sub-millikelvin thermistor bridge).
 *  4. ISO 4037 Laser Calibration Rail + 30x30x15 cm PMMA Water Slab Phantom (Hp(10) backscatter vs free-in-air).
 */
public final class DosimetryStandardsSimulator {
    public static final double SPECIFIC_HEAT_WATER_J_KG_K = 4184.0;
    public static final double STP_TEMP_K = 293.15;
    public static final double STP_PRESSURE_KPA = 101.325;

    private DosimetryStandardsSimulator() {}

    public enum PrimaryDosimetryMode {
        FREE_AIR_CHAMBER("faic_xray", 120.0),
        GRAPHITE_CAVITY("graphite_cavity_co60", 1250.0),
        WATER_CALORIMETER("water_calorimeter_dw", 6000.0);

        public final String id;
        public final double nominalBeamKeV;

        PrimaryDosimetryMode(String id, double nominalBeamKeV) {
            this.id = id;
            this.nominalBeamKeV = nominalBeamKeV;
        }
    }

    public enum IsoReferenceField {
        N60_XRAY("n60_xray", 48.0, 1.35, 0.85, 80.0),
        N120_XRAY("n120_xray", 100.0, 1.42, 1.00, 140.0),
        CS137_GAMMA("cs137_gamma", 661.7, 1.08, 1.21, 240.0),
        CO60_GAMMA("co60_gamma", 1250.0, 1.04, 1.19, 480.0);

        public final String id;
        public final double meanEnergyKeV;
        public final double phantomBackscatterFactor;
        public final double hp10OverKa;
        public final double kermaAt1mMgyH;

        IsoReferenceField(String id, double meanEnergyKeV, double phantomBackscatterFactor,
                          double hp10OverKa, double kermaAt1mMgyH) {
            this.id = id;
            this.meanEnergyKeV = meanEnergyKeV;
            this.phantomBackscatterFactor = phantomBackscatterFactor;
            this.hp10OverKa = hp10OverKa;
            this.kermaAt1mMgyH = kermaAt1mMgyH;
        }
    }

    public record PrimaryStandardInput(
            PrimaryDosimetryMode mode,
            double roomTempC,
            double roomPressureKPa,
            boolean applyKtpCorrection,
            boolean applyKpolKsCorrection,
            boolean guardRingActive,
            boolean cpePlateSpacingOk,
            boolean hydrogenSaturatedWater,
            double deliveredDoseGy
    ) {}

    public record PrimaryStandardResult(
            PrimaryDosimetryMode mode,
            double trueValue,
            double measuredValue,
            double relativeErrorPercent,
            double kTp,
            double kPol,
            double kS,
            double deltaTempMilliKelvin,
            double expandedUncertaintyPctK2,
            boolean primaryQualified,
            String statusCode
    ) {}

    public record IsoRailInput(
            IsoReferenceField field,
            double distanceMeters,
            boolean waterSlabPhantomMounted,
            boolean laserAligned,
            boolean lowScatterCollimatorOn
    ) {}

    public record IsoRailResult(
            double airKermaRateMgyH,
            double trueHp10RateMsvH,
            double measuredBadgeRateMsvH,
            double backscatterFactor,
            double calibrationFactorN,
            double relativeBiasPercent,
            double expandedUncertaintyPctK2,
            boolean isoQualified,
            String statusCode
    ) {}

    public static PrimaryStandardResult evaluatePrimary(PrimaryStandardInput in) {
        requireFinite(in.roomTempC(), in.roomPressureKPa(), in.deliveredDoseGy());
        double tempK = Math.max(273.15, Math.min(330.0, in.roomTempC() + 273.15));
        double pressure = Math.max(85.0, Math.min(110.0, in.roomPressureKPa()));
        double kTpTrue = (tempK / STP_TEMP_K) * (STP_PRESSURE_KPA / pressure);
        double kPolTrue = 1.0018;
        double kSTrue = 1.0042;
        double dose = Math.max(0.2, Math.min(20.0, in.deliveredDoseGy()));

        if (in.mode() == PrimaryDosimetryMode.FREE_AIR_CHAMBER) {
            double trueKa = dose * 100.0; // mGy air kerma
            double appliedKtp = in.applyKtpCorrection() ? kTpTrue : 1.0;
            double appliedPolS = in.applyKpolKsCorrection() ? (kPolTrue * kSTrue) : 1.0;
            double cpeLoss = in.cpePlateSpacingOk() ? 1.0 : 0.84; // Secondary electrons hit plates -> CPE broken!
            double guardLeak = in.guardRingActive() ? 1.0 : 1.075;
            double measured = trueKa * (appliedKtp / kTpTrue) * (appliedPolS / (kPolTrue * kSTrue)) * cpeLoss * guardLeak;
            double relErrPct = Math.abs(measured - trueKa) / trueKa * 100.0;
            double uncK2 = (in.applyKtpCorrection() && in.applyKpolKsCorrection() && in.cpePlateSpacingOk() && in.guardRingActive())
                    ? 0.52 : (0.52 + relErrPct * 0.9);
            boolean ok = relErrPct < 0.35 && in.cpePlateSpacingOk() && in.guardRingActive();
            String status = !in.cpePlateSpacingOk() ? "faic_cpe_broken_plate_loss"
                    : !in.guardRingActive() ? "guard_ring_leakage_bias"
                    : !in.applyKtpCorrection() ? "missing_ktp_air_density_bias"
                    : !in.applyKpolKsCorrection() ? "missing_kpol_ks_correction"
                    : "primary_faic_qualified";
            return new PrimaryStandardResult(in.mode(), trueKa, measured, relErrPct, kTpTrue, kPolTrue, kSTrue,
                    0.0, uncK2, ok, status);
        }

        if (in.mode() == PrimaryDosimetryMode.GRAPHITE_CAVITY) {
            double trueKa = dose * 100.0;
            double sGraphiteAir = 1.0012;
            double kWall = 1.0225;
            double appliedKtp = in.applyKtpCorrection() ? kTpTrue : 1.0;
            double appliedPolS = in.applyKpolKsCorrection() ? (kPolTrue * kSTrue) : 1.0;
            double guardFactor = in.guardRingActive() ? 1.0 : 1.09;
            // Exact Bragg-Gray recovers trueKa when kTp, kPol*kS, and Guard Ring are active
            double measured = trueKa * (appliedKtp / kTpTrue) * (appliedPolS / (kPolTrue * kSTrue))
                    * guardFactor * (sGraphiteAir / sGraphiteAir) * (kWall / kWall);
            double relErrPct = Math.abs(measured - trueKa) / trueKa * 100.0;
            double uncK2 = (in.applyKtpCorrection() && in.applyKpolKsCorrection() && in.guardRingActive())
                    ? 0.44 : (0.44 + relErrPct * 0.95);
            boolean ok = relErrPct < 0.30 && in.guardRingActive();
            String status = !in.guardRingActive() ? "guard_ring_leakage_bias"
                    : !in.applyKtpCorrection() ? "missing_ktp_air_density_bias"
                    : !in.applyKpolKsCorrection() ? "missing_kpol_ks_correction"
                    : "primary_graphite_cavity_qualified";
            return new PrimaryStandardResult(in.mode(), trueKa, measured, relErrPct, kTpTrue, kPolTrue, kSTrue,
                    0.0, uncK2, ok, status);
        }

        // WATER_CALORIMETER: D_w = c_w * dT / (1 - h)
        double heatDefectH = in.hydrogenSaturatedWater() ? 0.0 : -0.024; // O2 radiolysis causes 2.4% exothermic heat defect!
        double deltaTK = (dose / SPECIFIC_HEAT_WATER_J_KG_K) * (1.0 - heatDefectH);
        double deltaTMk = deltaTK * 1000.0;
        double measuredDw = SPECIFIC_HEAT_WATER_J_KG_K * deltaTK; // Without H2 saturation, heat defect biases reading!
        if (!in.guardRingActive()) measuredDw *= 1.06; // Thermal bridge drift without thermal guard shield
        double relErrPct = Math.abs(measuredDw - dose) / dose * 100.0;
        double uncK2 = (in.hydrogenSaturatedWater() && in.guardRingActive()) ? 0.38 : (0.38 + relErrPct);
        boolean ok = relErrPct < 0.35 && in.hydrogenSaturatedWater() && in.guardRingActive();
        String status = !in.hydrogenSaturatedWater() ? "water_calorimeter_o2_heat_defect"
                : !in.guardRingActive() ? "thermal_guard_bridge_drift"
                : "primary_water_calorimeter_qualified";
        return new PrimaryStandardResult(in.mode(), dose, measuredDw, relErrPct, 1.0, 1.0, 1.0,
                deltaTMk, uncK2, ok, status);
    }

    public static IsoRailResult evaluateIsoRail(IsoRailInput in) {
        requireFinite(in.distanceMeters());
        // Legacy desks still limit the encoder to 4 m. Long benches use the actual detector position.
        double r = Math.max(0.5, Math.min(7.0, in.distanceMeters()));
        double ka = in.field().kermaAt1mMgyH / (r * r);
        double trueHp10 = ka * in.field().hp10OverKa;
        double bsTrue = in.field().phantomBackscatterFactor;
        double alignFactor = in.laserAligned() ? 1.0 : 0.91;
        double scatterError = in.lowScatterCollimatorOn() ? 1.0 : 1.11;
        // Free-in-air badge misses human-body backscatter (reads 1 / bsTrue too low for Hp(10)!)
        double phantomFactor = in.waterSlabPhantomMounted() ? 1.0 : (1.0 / bsTrue);
        double measured = trueHp10 * phantomFactor * alignFactor * scatterError;
        double calFactorN = measured > 1e-9 ? trueHp10 / measured : 0.0;
        double relBias = Math.abs(measured - trueHp10) / Math.max(1e-9, trueHp10) * 100.0;
        boolean ok = in.waterSlabPhantomMounted() && in.laserAligned() && in.lowScatterCollimatorOn();
        double uncK2 = ok ? 2.4 : (2.4 + relBias * 0.8);
        String status = !in.waterSlabPhantomMounted() ? "free_in_air_missing_phantom_backscatter"
                : !in.laserAligned() ? "iso_rail_laser_misaligned"
                : !in.lowScatterCollimatorOn() ? "uncollimated_room_scatter"
                : "iso_hp10_phantom_qualified";
        return new IsoRailResult(ka, trueHp10, measured, in.waterSlabPhantomMounted() ? bsTrue : 1.0,
                calFactorN, relBias, uncK2, ok, status);
    }
}
