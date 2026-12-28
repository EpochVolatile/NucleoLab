package com.nucleolab.physics.plant;

import java.util.List;

/**
 * Full nuclear engineering taxonomy covering commercial thermal reactors,
 * fast neutron breeders, and all six Generation IV International Forum (GIF) concepts.
 */
public enum ReactorArchetype {
    PWR("pwr", NeutronSpectrum.THERMAL, false, true, true, "Hualong One / AP1000"),
    SMR_INTEGRAL("smr_integral", NeutronSpectrum.THERMAL, false, false, true, "ACP100 Linglong One / NuScale"),
    BWR("bwr", NeutronSpectrum.THERMAL, false, true, true, "ABWR / ESBWR"),
    PHWR_CANDU("phwr", NeutronSpectrum.THERMAL, false, false, true, "CANDU-6"),
    MAGNOX_AGR("magnox_agr", NeutronSpectrum.THERMAL, false, false, true, "Calder Hall / Torness AGR"),
    HTGR_VHTR("vhtr", NeutronSpectrum.THERMAL, true, false, true, "HTR-PM / VHTR"),
    GRAPHITE_WATER_RBMK("rbmk", NeutronSpectrum.THERMAL, false, false, true, "RBMK-1000"),
    MSR_THERMAL("msr_thermal", NeutronSpectrum.THERMAL, true, true, true, "TMSR / MSRE"),
    MSR_FAST("msr_fast", NeutronSpectrum.FAST, true, true, true, "MSFR"),
    SFR("sfr", NeutronSpectrum.FAST, true, true, true, "BN-800 / CFR-600"),
    LFR("lfr", NeutronSpectrum.FAST, true, false, true, "BREST-OD-300"),
    GFR("gfr", NeutronSpectrum.FAST, true, false, true, "ALLEGRO"),
    SCWR("scwr", NeutronSpectrum.THERMAL, true, false, true, "SCWR"),
    CUSTOM_EXPERIMENTAL("custom", NeutronSpectrum.THERMAL, false, true, true, "Experimental");

    public static final List<ReactorArchetype> CATALOG = List.of(
            PWR, SMR_INTEGRAL, BWR, PHWR_CANDU, MAGNOX_AGR, HTGR_VHTR, GRAPHITE_WATER_RBMK,
            MSR_THERMAL, MSR_FAST, SFR, LFR, GFR, SCWR);
    public static final List<ReactorArchetype> PART1_LIVE = List.of(
            PWR, BWR, MSR_THERMAL, MSR_FAST, SFR);
    public static final List<ReactorArchetype> GEN_IV = List.of(
            HTGR_VHTR, MSR_THERMAL, MSR_FAST, SFR, LFR, GFR, SCWR);

    public final String id;
    public final NeutronSpectrum defaultSpectrum;
    public final boolean genIV;
    public final boolean implementedInPart1;
    public final boolean live;
    public final String referenceDesign;

    ReactorArchetype(String id, NeutronSpectrum defaultSpectrum, boolean genIV,
                     boolean implementedInPart1, boolean live, String referenceDesign) {
        this.id = id;
        this.defaultSpectrum = defaultSpectrum;
        this.genIV = genIV;
        this.implementedInPart1 = implementedInPart1;
        this.live = live;
        this.referenceDesign = referenceDesign;
    }

    public static ReactorArchetype byId(String id) {
        for (var value : values()) if (value.id.equals(id)) return value;
        return CUSTOM_EXPERIMENTAL;
    }
}
