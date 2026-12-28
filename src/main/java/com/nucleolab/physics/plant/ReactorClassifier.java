package com.nucleolab.physics.plant;

import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic classifier separating neutron spectrum, moderator/coolant/fuel technology,
 * engineering mission/purpose, and GIF Generation-IV reference status.
 */
public final class ReactorClassifier {
    private ReactorClassifier() {}

    public static ClassifiedReactor classify(PlantAssemblySpec spec) {
        NeutronSpectrum spectrum = spec.moderator() == ModeratorType.NONE
                ? NeutronSpectrum.FAST : NeutronSpectrum.THERMAL;
        ReactorArchetype archetype = determineArchetype(spec, spectrum);
        double breeding = breedingPotential(spec, spectrum, archetype);
        ReactorPurpose purpose = determinePurpose(spec, breeding);
        double voidCoeff = voidCoefficient(archetype);
        double xenonSens = spectrum == NeutronSpectrum.FAST ? 0.06 : 1.0;

        String diagnostic = validate(spec, spectrum, archetype);
        boolean operable = "ok".equals(diagnostic);
        var traits = new ArrayList<String>();
        traits.add(spectrum == NeutronSpectrum.FAST ? "fast_spectrum" : "thermal_spectrum");
        if (archetype.genIV) traits.add("gen_iv");
        if (breeding > 1.0) traits.add("breeder");
        if (spec.coolant() == CoolantType.MOLTEN_SALT) traits.add("atmospheric_pressure");
        if (spec.hasFreezePlug() && spec.hasDrainTank()) traits.add("passive_freeze_plug");
        if (voidCoeff > 0) traits.add("positive_void_warning");
        if (archetype == ReactorArchetype.BWR) traits.add("direct_cycle_n16");
        if (archetype == ReactorArchetype.LFR) traits.add("inert_lead_bismuth");
        if (archetype == ReactorArchetype.GFR) traits.add("fast_helium");
        if (archetype == ReactorArchetype.SCWR) traits.add("supercritical_no_boiling");
        if (archetype == ReactorArchetype.MAGNOX_AGR) traits.add("co2_boudouard_limit");
        if (archetype == ReactorArchetype.SMR_INTEGRAL) traits.add("integral_natural_circulation");
        if (purpose == ReactorPurpose.POWER_NAVAL_COMPACT) traits.add("naval_propulsion");
        if (purpose == ReactorPurpose.PRODUCTION_BREEDER) traits.add("plutonium_production");

        return new ClassifiedReactor(
                archetype, spectrum, purpose, archetype.genIV, operable,
                voidCoeff, xenonSens, breeding, diagnostic, List.copyOf(traits));
    }

    private static ReactorArchetype determineArchetype(PlantAssemblySpec spec, NeutronSpectrum spectrum) {
        return switch (spec.coolant()) {
            case MOLTEN_SALT -> spectrum == NeutronSpectrum.FAST
                    ? ReactorArchetype.MSR_FAST : ReactorArchetype.MSR_THERMAL;
            case LIQUID_SODIUM -> spectrum == NeutronSpectrum.FAST
                    ? ReactorArchetype.SFR : ReactorArchetype.CUSTOM_EXPERIMENTAL;
            case LEAD_BISMUTH -> spectrum == NeutronSpectrum.FAST
                    ? ReactorArchetype.LFR : ReactorArchetype.CUSTOM_EXPERIMENTAL;
            case HELIUM_GAS -> spectrum == NeutronSpectrum.FAST
                    ? ReactorArchetype.GFR
                    : (spec.moderator() == ModeratorType.GRAPHITE
                            ? ReactorArchetype.HTGR_VHTR : ReactorArchetype.CUSTOM_EXPERIMENTAL);
            case SUPERCRITICAL_WATER -> ReactorArchetype.SCWR;
            case HEAVY_WATER -> spec.moderator() == ModeratorType.HEAVY_WATER
                    ? ReactorArchetype.PHWR_CANDU : ReactorArchetype.CUSTOM_EXPERIMENTAL;
            case CARBON_DIOXIDE -> spec.moderator() == ModeratorType.GRAPHITE
                    ? ReactorArchetype.MAGNOX_AGR : ReactorArchetype.CUSTOM_EXPERIMENTAL;
            case BOILING_WATER -> spec.moderator() == ModeratorType.GRAPHITE
                    ? ReactorArchetype.GRAPHITE_WATER_RBMK
                    : (spec.moderator() == ModeratorType.LIGHT_WATER
                            ? ReactorArchetype.BWR : ReactorArchetype.CUSTOM_EXPERIMENTAL);
            case PRESSURIZED_WATER -> spec.hasIntegralModule() && spec.moderator() == ModeratorType.LIGHT_WATER
                    ? ReactorArchetype.SMR_INTEGRAL
                    : (spec.moderator() == ModeratorType.GRAPHITE
                            ? ReactorArchetype.GRAPHITE_WATER_RBMK
                            : (spec.moderator() == ModeratorType.LIGHT_WATER
                                    ? ReactorArchetype.PWR : ReactorArchetype.CUSTOM_EXPERIMENTAL));
        };
    }

    private static ReactorPurpose determinePurpose(PlantAssemblySpec spec, double breeding) {
        if (spec.fuel() == FuelRoute.HEU_COMPACT && spec.vesselWidth() <= 5) return ReactorPurpose.POWER_NAVAL_COMPACT;
        if (breeding > 1.05 && !spec.hasTurbine()) return ReactorPurpose.PRODUCTION_BREEDER;
        if (spec.hasTurbine()) return ReactorPurpose.POWER_COMMERCIAL;
        return breeding > 1.05 ? ReactorPurpose.PRODUCTION_BREEDER : ReactorPurpose.RESEARCH_TEST;
    }

    private static double breedingPotential(PlantAssemblySpec spec, NeutronSpectrum spectrum, ReactorArchetype archetype) {
        double blanket = spec.fertileBlanketFraction();
        if (spectrum == NeutronSpectrum.FAST) {
            if (spec.fuel() == FuelRoute.MOX_PLUTONIUM || spec.fuel() == FuelRoute.THORIUM_MOLTEN_SALT) {
                return 0.92 + 0.38 * Math.min(1.0, blanket * 2.0 + (spec.fuel() == FuelRoute.THORIUM_MOLTEN_SALT ? 0.45 : 0.0));
            }
            return 0.72 + 0.25 * blanket;
        }
        if (archetype == ReactorArchetype.MSR_THERMAL && spec.fuel() == FuelRoute.THORIUM_MOLTEN_SALT) {
            return 1.01 + 0.06 * Math.min(1.0, blanket * 2.0);
        }
        if (archetype == ReactorArchetype.PHWR_CANDU) return 0.78;
        return 0.58 + 0.08 * blanket;
    }

    private static double voidCoefficient(ReactorArchetype archetype) {
        return switch (archetype) {
            case PWR -> -0.018;
            case SMR_INTEGRAL -> -0.022;
            case BWR -> -0.022;
            case PHWR_CANDU -> -0.008;
            case MAGNOX_AGR -> -0.012;
            case HTGR_VHTR -> -0.004;
            case GRAPHITE_WATER_RBMK -> +0.024;
            case MSR_THERMAL, MSR_FAST -> -0.025;
            case SFR -> -0.005;
            case LFR -> -0.007;
            case GFR -> -0.002;
            case SCWR -> -0.015;
            case CUSTOM_EXPERIMENTAL -> -0.010;
        };
    }

    private static String validate(PlantAssemblySpec spec, NeutronSpectrum spectrum, ReactorArchetype archetype) {
        if (!spec.vesselValid()) return "vessel_open";
        if (spec.fuelColumns() <= 0) return "no_fuel";
        if (spec.crdmCount() <= 0) return "no_crdm";
        if (!spec.hasPrimaryPump() && !spec.hasIntegralModule()) return "no_pump";
        if (spec.coolant().reactsViolentlyWithWater && spec.sodiumWaterHazard()) return "sodium_water_hazard";
        if (archetype == ReactorArchetype.SFR && spec.hasSteamGenerator() && !spec.hasIntermediateHx()) {
            return "sodium_water_hazard";
        }
        if (archetype == ReactorArchetype.LFR && !spec.hasCoolantHeater()) return "lfr_needs_heater";
        if (archetype == ReactorArchetype.SCWR && !spec.hasPressurizer()
                && !(spec.topology() == LoopTopology.SUPERCRITICAL_ONCE_THROUGH && spec.hasPrimaryPump()
                    && spec.hasTurbine() && !spec.hasSteamGenerator())) return "scwr_needs_pressurizer";
        if (archetype == ReactorArchetype.PWR && !spec.hasPressurizer()) return "pwr_needs_pressurizer";
        if (archetype == ReactorArchetype.PWR && spec.hasTurbine() && !spec.hasSteamGenerator()) return "pwr_needs_sg";
        if ((archetype == ReactorArchetype.MSR_THERMAL || archetype == ReactorArchetype.MSR_FAST)
                && spec.fuel() != FuelRoute.THORIUM_MOLTEN_SALT) {
            return "msr_needs_salt_fuel";
        }
        if (spectrum == NeutronSpectrum.FAST && !spec.fuel().fastCapable) return "fast_needs_mox_or_salt";
        if (spec.fuel() == FuelRoute.NATURAL_URANIUM
                && spec.moderator() != ModeratorType.HEAVY_WATER
                && spec.moderator() != ModeratorType.GRAPHITE) {
            return "natural_u_needs_heavy_water";
        }
        return "ok";
    }
}
