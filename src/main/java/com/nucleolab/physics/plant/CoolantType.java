package com.nucleolab.physics.plant;

/** Orthogonal axis 3: primary heat transport working fluid / coolant. */
public enum CoolantType {
    PRESSURIZED_WATER("pressurized_water", 0x38a6ff, 15.5, 618.0, 1.00, false, false),
    BOILING_WATER("boiling_water", 0x8beeff, 7.0, 558.0, 0.96, false, true),
    HEAVY_WATER("heavy_water", 0x5cc4ff, 10.0, 584.0, 0.98, false, false),
    CARBON_DIOXIDE("carbon_dioxide", 0xb8d8e8, 4.0, 4000.0, 1.12, false, false),
    HELIUM_GAS("helium_gas", 0xc4a6ff, 7.0, 4000.0, 1.24, false, false),
    LIQUID_SODIUM("liquid_sodium", 0xdce8f2, 0.2, 1156.0, 1.18, true, false),
    LEAD_BISMUTH("lead_bismuth", 0x8c9aa8, 0.2, 1943.0, 1.15, false, false),
    MOLTEN_SALT("molten_salt", 0xff9a3c, 0.1, 1670.0, 1.22, false, false),
    SUPERCRITICAL_WATER("supercritical_water", 0x75d8ff, 25.0, 4000.0, 1.20, false, true);

    public final String id;
    public final int colorRgb;
    public final double nominalPressureMPa;
    public final double boilingPointK;
    public final double thermalEfficiencyFactor;
    public final boolean reactsViolentlyWithWater;
    public final boolean directSteamCapable;

    CoolantType(String id, int colorRgb, double nominalPressureMPa, double boilingPointK,
                double thermalEfficiencyFactor, boolean reactsViolentlyWithWater, boolean directSteamCapable) {
        this.id = id;
        this.colorRgb = colorRgb;
        this.nominalPressureMPa = nominalPressureMPa;
        this.boilingPointK = boilingPointK;
        this.thermalEfficiencyFactor = thermalEfficiencyFactor;
        this.reactsViolentlyWithWater = reactsViolentlyWithWater;
        this.directSteamCapable = directSteamCapable;
    }
}
