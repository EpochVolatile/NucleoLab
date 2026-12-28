package com.nucleolab.physics.fusionlab;

/** Ideal beam power and cold-ion resonance for the two auxiliary-heating exhibits. */
public final class HeatingComparison {
    private static final double ELEMENTARY_CHARGE=1.602176634e-19;
    private static final double HELION_KG=5.0064127862e-27;
    private HeatingComparison() {}

    public record Beam(double chargedMW,double neutralMW,double rejectedMW) {}

    public static Beam beam(double voltageMV,double currentA,double neutralFraction){
        if(!Double.isFinite(voltageMV)||voltageMV<0||!Double.isFinite(currentA)||currentA<0
                ||!Double.isFinite(neutralFraction)||neutralFraction<0||neutralFraction>1)
            throw new IllegalArgumentException("Invalid beam power or neutral fraction");
        double beamMW=voltageMV*currentA;
        if(!Double.isFinite(beamMW))throw new IllegalArgumentException("Non-finite beam power");
        double neutral=beamMW*neutralFraction;
        return new Beam(beamMW,neutral,beamMW-neutral);
    }

    public static double heliumThreeMHz(double tesla){
        if(!Double.isFinite(tesla)||tesla<0)throw new IllegalArgumentException("Expected field magnitude");
        return (2*ELEMENTARY_CHARGE/(2*Math.PI*HELION_KG*1e6))*tesla;
    }
}
