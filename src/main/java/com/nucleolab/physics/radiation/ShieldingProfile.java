package com.nucleolab.physics.radiation;

/** Effective game attenuation per block. These are dimensionless teaching coefficients. */
public record ShieldingProfile(double muAlpha, double muBeta, double muGamma, double muNeutron) {
    public static final ShieldingProfile VACUUM = new ShieldingProfile(0, 0, 0, 0);
    public static final ShieldingProfile AIR = new ShieldingProfile(0.8, 0.08, 0.005, 0.01);
    public static final ShieldingProfile WOOD = new ShieldingProfile(12, 0.45, 0.05, 0.22);
    public static final ShieldingProfile GLASS = new ShieldingProfile(16, 8, 0.18, 0.12);
    public static final ShieldingProfile WATER = new ShieldingProfile(16, 4, 0.12, 1.4);
    public static final ShieldingProfile CONCRETE = new ShieldingProfile(18, 9, 0.85, 0.55);
    public static final ShieldingProfile LEAD = new ShieldingProfile(20, 10, 2.6, 0.17);
    public static final ShieldingProfile DEPLETED = new ShieldingProfile(20, 10, 3.1, 0.17);
    public static final ShieldingProfile LEAD_GLASS = new ShieldingProfile(18, 9, 1.8, 0.15);
    public static final ShieldingProfile STONE = new ShieldingProfile(15, 6, 0.4, 0.32);

    public ShieldingProfile {
        if (muAlpha < 0 || muBeta < 0 || muGamma < 0 || muNeutron < 0 ||
                !Double.isFinite(muAlpha + muBeta + muGamma + muNeutron)) {
            throw new IllegalArgumentException("Invalid attenuation");
        }
    }
}
