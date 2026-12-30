package com.nucleolab.physics.detector;

import com.nucleolab.physics.orbital.FlightCrystal;

import static com.nucleolab.physics.Quantities.requireFinite;

import java.util.ArrayList;
import java.util.List;

/**
 * Models the full scintillation optical and readout chain:
 * Crystal light yield -> Reflector (BaSO4/PTFE) -> Surface polish -> Optical coupling (silicone grease vs air-gap TIR)
 * -> Hygroscopic deliquescence (NaI(Tl)) -> Photodetector spectral QE/PDE (PMT vs SiPM)
 * -> Ambient light shielding & HV gain stability -> Statistical + intrinsic energy resolution (FWHM @ 662 keV).
 */
public final class OpticalChainModel {
    private static final double CS137_MEV = 0.661657;

    private OpticalChainModel() {}

    public record AssemblyInput(
            DetectorArchetype archetype,
            double crystalQuality,
            double dopantEfficiency,
            boolean cracked,
            boolean oxygenQuenched,
            boolean annealed,
            boolean polished,
            boolean reflectorCoated,
            boolean opticalCoupled,
            boolean hermeticSealed,
            double moistureDamage,
            boolean lightTightHousing,
            PhotodetectorType photodetector,
            double hvVoltageOffsetFraction,
            double hvRippleFraction,
            int ambientLightLevel,
            boolean orbital
    ) {
        public AssemblyInput(DetectorArchetype archetype, double crystalQuality, double dopantEfficiency, boolean cracked,
            boolean oxygenQuenched, boolean annealed, boolean polished, boolean reflectorCoated,
            boolean opticalCoupled, boolean hermeticSealed, double moistureDamage, boolean lightTightHousing,
            PhotodetectorType photodetector, double hvVoltageOffsetFraction, double hvRippleFraction,
            int ambientLightLevel){
            this(archetype, crystalQuality, dopantEfficiency, cracked, oxygenQuenched, annealed, polished,
            reflectorCoated, opticalCoupled, hermeticSealed, moistureDamage, lightTightHousing, photodetector,
            hvVoltageOffsetFraction, hvRippleFraction, ambientLightLevel, false);
        }

        public static AssemblyInput ideal(DetectorArchetype archetype, PhotodetectorType sensor) {
            return new AssemblyInput(archetype, 1.0, 1.0, false, false, true, true, true, true,
                    true, 0.0, true, sensor, 0.0, 0.0, 15);
        }
    }

    public record OpticalChainReport(
            double effectiveLightYieldPhPerMeV,
            double photonCollectionEfficiency,
            double photoelectronsAt662KeV,
            double fwhmPercentAt662KeV,
            double gainFactor,
            double photoelectricFractionAt662,
            boolean ambientFlooded,
            boolean deliquescedRuined,
            boolean usableForSpectroscopy,
            DetectorFault primaryFault,
            List<DetectorFault> faults
    ) {}

    /**
     * Advances hygroscopic moisture absorption on an unsealed crystal.
     * Hermetic aluminum/beryllium window sealing prevents moisture ingress completely.
     * Unsealed NaI(Tl) rapidly absorbs humidity (especially in rain) and turns opaque white (ruined >= 0.85).
     */
    public static double advanceMoisture(DetectorArchetype archetype, boolean hermeticSealed,
                                         double currentMoisture, boolean exposedToRain, double dtSeconds) {
        double clamped = Math.max(0.0, Math.min(1.0, currentMoisture));
        if (hermeticSealed || archetype.hygroscopicity <= 0.0 || dtSeconds <= 0.0) {
            return clamped;
        }
        double baseRatePerSec = 0.014 * archetype.hygroscopicity;
        double rate = exposedToRain ? baseRatePerSec * 4.5 : baseRatePerSec;
        return Math.min(1.0, clamped + rate * dtSeconds);
    }

    /**
     * Fresnel + Total Internal Reflection (TIR) escape factor for an uncoupled air gap (n = 1.0)
     * versus index-matched optical silicone grease (n ~ 1.47).
     */
    public static double couplingTransmission(double crystalRefractiveIndex, boolean opticalCoupled) {
        if (opticalCoupled) return 0.94;
        double n = Math.max(1.05, crystalRefractiveIndex);
        double sinCritSq = 1.0 / (n * n);
        double singleBounceCone = 1.0 - Math.sqrt(Math.max(0.0, 1.0 - sinCritSq));
        double fresnel = 1.0 - Math.pow((n - 1.0) / (n + 1.0), 2.0);
        // Multiple diffuse reflections partially recycle trapped photons, still losing >55-65% in air gaps
        return Math.max(0.18, Math.min(0.42, singleBounceCone * fresnel * 2.25));
    }

    /**
     * Effective full-energy peak-to-total probability in a standard 3"x3" detector crystal
     * (including multiple-Compton full absorption) at photon energy E (keV).
     */
    public static double photoelectricFraction(DetectorArchetype archetype, double energyKeV) {
        if (!archetype.gammaPhotopeakCapable || archetype.effectiveZ < 10.0) {
            return 0.002;
        }
        double zTerm = Math.pow(archetype.effectiveZ / 51.0, 2.4);
        double eTerm = Math.pow(Math.max(40.0, energyKeV) / 661.657, 1.55);
        double ratio = 0.78 * zTerm / eTerm;
        return Math.max(0.002, Math.min(0.96, ratio / (1.0 + ratio)));
    }

    public static OpticalChainReport evaluate(AssemblyInput in) {
        requireFinite(in.crystalQuality(), in.dopantEfficiency(), in.moistureDamage(),
                in.hvVoltageOffsetFraction(), in.hvRippleFraction());
        var arch = in.archetype();
        var faults = new ArrayList<DetectorFault>();

        if (arch.requiresCryo77K) {
            faults.add(DetectorFault.NEEDS_CRYO_77K);
            return new OpticalChainReport(0, 0, 0, arch.intrinsicFwhm662Percent, 1.0,
                    photoelectricFraction(arch, 661.657), false, false, false,
                    DetectorFault.NEEDS_CRYO_77K, List.copyOf(faults));
        }

        double moisture = Math.max(0.0, Math.min(1.0, in.moistureDamage()));
        boolean deliquescedRuined = arch.hygroscopicity >= 0.8 && moisture >= 0.85;
        if (deliquescedRuined) faults.add(DetectorFault.DELIQUESCED);
        else if (arch.hygroscopicity >= 0.5 && !in.hermeticSealed()) faults.add(DetectorFault.UNSEALED_HYGROSCOPIC);

        if (in.cracked()) faults.add(DetectorFault.CRYSTAL_CRACKED);
        if (in.oxygenQuenched()) faults.add(DetectorFault.OXYGEN_QUENCHED);
        if (arch.requiresDopant() && in.dopantEfficiency() < 0.72) faults.add(DetectorFault.DOPANT_MISMATCH);
        if (!in.annealed()) faults.add(DetectorFault.UNANNEALED_STRESS);
        if (arch.isInorganicCrystal() && !in.polished()) faults.add(DetectorFault.UNPOLISHED_SURFACE);
        if (!arch.lowEnergyBetaLsc && !in.reflectorCoated()) faults.add(DetectorFault.MISSING_REFLECTOR);
        if (!arch.lowEnergyBetaLsc && !in.opticalCoupled()) faults.add(DetectorFault.MISSING_OPTICAL_COUPLING);
        if (in.photodetector() == PhotodetectorType.NONE) faults.add(DetectorFault.MISSING_PHOTODETECTOR);

        boolean ambientFlooded = !in.lightTightHousing() && in.ambientLightLevel() > 0;
        if (ambientFlooded) faults.add(DetectorFault.AMBIENT_LIGHT_FLOOD);

        double gainFactor = in.photodetector().gainForVoltageOffset(in.hvVoltageOffsetFraction());
        boolean hvDrifted = Math.abs(gainFactor - 1.0) > 0.045 || in.hvRippleFraction() > 0.015;
        if (hvDrifted && in.photodetector() != PhotodetectorType.NONE) faults.add(DetectorFault.HV_DRIFT);

        if (!arch.gammaPhotopeakCapable && !arch.lowEnergyBetaLsc) {
            faults.add(DetectorFault.NO_PHOTOPEAK_COMPTON_ONLY);
        }

        double moistureFactor = deliquescedRuined ? 0.0 : Math.max(0.05, 1.0 - 0.92 * moisture);
        var flight = !in.orbital() ? null : arch==DetectorArchetype.NAI_TL ? FlightCrystal.Kind.NAI :
                arch==DetectorArchetype.LYSO_CE ? FlightCrystal.Kind.LYSO : null;
        double intrinsic = arch.intrinsicFwhm662Percent * (flight==null ? 1 : FlightCrystal.intrinsicMultiplier(flight));
        double effectiveYield = arch.nominalLightYieldPhPerMeV
                * (flight==null ? 1 : FlightCrystal.yieldMultiplier(flight))
                * Math.max(0.05, Math.min(1.0, in.crystalQuality()))
                * Math.max(0.08, Math.min(1.0, in.dopantEfficiency()))
                * (in.oxygenQuenched() ? 0.55 : 1.0)
                * moistureFactor;

        double reflectorFactor = (arch.lowEnergyBetaLsc || in.reflectorCoated()) ? 0.90 : 0.34;
        double polishFactor = (!arch.isInorganicCrystal() || in.polished()) ? 1.00 : 0.56;
        double couplingFactor = arch.lowEnergyBetaLsc
                ? 0.86
                : couplingTransmission(arch.refractiveIndex, in.opticalCoupled());
        double crackScatterFactor = in.cracked() ? 0.25 : 1.0;

        double collection = Math.max(0.0, Math.min(1.0,
                reflectorFactor * polishFactor * couplingFactor * crackScatterFactor));
        double qe = in.photodetector().efficiencyAt(arch.emissionWavelengthNm);
        double nPe = effectiveYield * CS137_MEV * collection * qe;

        double fwhm;
        if (deliquescedRuined || ambientFlooded || in.photodetector() == PhotodetectorType.NONE || nPe < 5.0) {
            fwhm = 99.9;
        } else {
            double statPercent = 235.5 / Math.sqrt(nPe);
            double defectPercent = (in.cracked() ? 18.0 : 0.0)
                    + (!in.annealed() ? 3.2 : 0.0)
                    + (arch.isInorganicCrystal() && !in.polished() ? 4.5 : 0.0)
                    + (!arch.lowEnergyBetaLsc && !in.opticalCoupled() ? 7.2 : 0.0)
                    + (moisture * 16.0);
            double hvRipplePercent = in.hvRippleFraction() * in.photodetector().hvGainExponent * 100.0 * 1.2;
            double elecPercent = in.photodetector().electronicNoisePercent;
            fwhm = Math.sqrt(statPercent * statPercent
                    + intrinsic * intrinsic
                    + defectPercent * defectPercent
                    + hvRipplePercent * hvRipplePercent
                    + elecPercent * elecPercent);
            fwhm = Math.min(99.9, fwhm);
        }

        boolean usable = !deliquescedRuined && !ambientFlooded
                && in.photodetector() != PhotodetectorType.NONE
                && nPe >= 40.0;

        DetectorFault primary = faults.isEmpty() ? DetectorFault.READY : faults.get(0);
        return new OpticalChainReport(effectiveYield, collection, nPe, fwhm, gainFactor,
                photoelectricFraction(arch, 661.657), ambientFlooded, deliquescedRuined,
                usable, primary, List.copyOf(faults));
    }
}
