package com.nucleolab.physics.megascience;

/** On-axis fundamental of the historical FLASH1 planar undulator.
 * The electron input is total energy. This estimates resonance, not FEL gain or flux. */
public record FlashSpectrum(double wavelengthNm,double photonEv) {
    public static FlashSpectrum at(double energyMeV) {
        if(!(energyMeV>=350 && energyMeV<=1250))throw new IllegalArgumentException("FLASH1 electron energy");
        double gamma=energyMeV/.51099895;
        double nm=27.3e6*(1+1.23*1.23/2)/(2*gamma*gamma);
        return new FlashSpectrum(nm,1239.84198433/nm);
    }
}
