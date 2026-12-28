package com.nucleolab.physics.frontier;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Deep-Space Nuclear Propulsion & Power Kernel (WP-74):
 *  1. Nuclear Thermal Rocket (NTR — NERVA / DRACO):
 *     Exhaust velocity & Specific Impulse scale strictly as Isp ~ sqrt(T_chamber / M_propellant)!
 *     Liquid Hydrogen (M = 2.016 g/mol @ 2700 K) reaches ~910 s Isp — double LOX/LH2 chemical rockets (~450 s),
 *     cutting Earth-to-Mars transit from ~240 days to ~115 days! Heavier CH4 or H2O slash Isp sharply.
 *  2. Kilopower / KRUSTY Lunar Fission Micro-Reactor:
 *     Vacuum heat rejection obeys Stefan-Boltzmann radiation P_rad = eps * sigma * A * T^4 (ZERO air convection!).
 *     Folded radiators trigger immediate thermal trip; deployed umbrella radiator wings sustain 10-40 kWe through
 *     14-day freezing lunar nights!
 */
public final class SpaceNuclearSimulator {
    private static final double STEFAN_BOLTZMANN = 5.670374e-8; // W/(m^2*K^4)

    private SpaceNuclearSimulator() {}

    public enum PropellantGas {
        LIQUID_HYDROGEN("lh2", 2.016, "Liquid H₂ (M=2)"),
        METHANE("ch4", 16.04, "Methane CH₄ (M=16)"),
        WATER_STEAM("h2o", 18.015, "Water Steam H₂O (M=18)");

        public final String id;
        public final double molarMassGPerMol;
        public final String label;

        PropellantGas(String id, double molarMassGPerMol, String label) {
            this.id = id;
            this.molarMassGPerMol = molarMassGPerMol;
            this.label = label;
        }
    }

    public record NtrInput(
            PropellantGas propellant,
            double coreTempK,             // Optimal 2500 - 2850 K (UC/ZrC melts > 2950 K!)
            double reactorPowerMW,        // 300 - 1500 MWth
            boolean carbideFuelLoaded,
            boolean nozzleExtensionAttached
    ) {}

    public record NtrResult(
            double specificImpulseSec,
            double thrustKN,
            double marsTransitDays,
            boolean highIspQualified,
            String statusCode
    ) {}

    public record KilopowerInput(
            double thermalPowerKw,        // 40 - 160 kWth
            double radiatorAreaM2,        // 1.5 m^2 folded vs 18 m^2 deployed umbrella!
            double radiatorTempK,         // 650 - 950 K
            boolean umbrellaDeployed,
            boolean stirlingEnginesOnline
    ) {}

    public record KilopowerResult(
            double radiatedWasteHeatKw,
            double electricOutputKw,
            double radiatorMarginPct,
            boolean lunarNightSustained,
            String statusCode
    ) {}

    public static NtrResult evaluateNtr(NtrInput in) {
        requireFinite(in.coreTempK(), in.reactorPowerMW());
        if (!in.carbideFuelLoaded()) {
            return new NtrResult(0, 0, 260, false, "space10_load_carbide_ntr_fuel");
        }
        double temp = Math.max(900.0, Math.min(3400.0, in.coreTempK()));
        if (temp > 2950.0) {
            return new NtrResult(0, 0, 260, false, "space10_carbide_core_overtemp_trip");
        }
        double mw = Math.max(50.0, Math.min(2000.0, in.reactorPowerMW()));
        double nozzleFactor = in.nozzleExtensionAttached() ? 1.0 : 0.78;
        // Real thermodynamics calibration: LH2 (M=2.016) @ 2700 K with full bell nozzle -> ~910 s Isp!
        double isp = 910.0 * nozzleFactor * Math.sqrt((temp / 2700.0) * (2.016 / in.propellant().molarMassGPerMol));
        double exhaustVelMs = isp * 9.80665;
        // Thrust F = 2 * eta_nozzle * P_jet / v_e
        double thrustKN = (2.0 * 0.88 * mw * 1000.0) / Math.max(1000.0, exhaustVelMs);
        double marsDays = Math.max(95.0, Math.min(255.0, 240.0 * (450.0 / Math.max(280.0, isp))));
        if (!in.nozzleExtensionAttached()) {
            return new NtrResult(isp, thrustKN, marsDays, false, "space10_mount_ntr_bell_nozzle");
        }
        if (in.propellant() != PropellantGas.LIQUID_HYDROGEN) {
            return new NtrResult(isp, thrustKN, marsDays, false, "space10_heavy_propellant_low_isp_use_lh2");
        }
        boolean ok = isp >= 850.0 && temp >= 2450.0;
        String status = ok ? "space10_nerva_900s_mars_qualified" : "space10_raise_ntr_core_temp_2700k";
        return new NtrResult(isp, thrustKN, marsDays, ok, status);
    }

    public static KilopowerResult evaluateKilopower(KilopowerInput in) {
        requireFinite(in.thermalPowerKw(), in.radiatorAreaM2(), in.radiatorTempK());
        double pTh = Math.max(10.0, Math.min(200.0, in.thermalPowerKw()));
        double area = in.umbrellaDeployed() ? Math.max(12.0, in.radiatorAreaM2()) : 1.4;
        double temp = Math.max(400.0, Math.min(1100.0, in.radiatorTempK()));
        double emissivity = 0.88;
        // Both sides of flat titanium-water/sodium heat-pipe umbrella panels radiate into 3 K deep space!
        double pRadKw = (2.0 * emissivity * STEFAN_BOLTZMANN * area * Math.pow(temp, 4.0)) / 1000.0;
        double eff = in.stirlingEnginesOnline() ? 0.27 : 0.0;
        double wasteRequiredKw = pTh * (1.0 - eff);
        double marginPct = (pRadKw / Math.max(1.0, wasteRequiredKw) - 1.0) * 100.0;
        if (!in.umbrellaDeployed() || pRadKw < wasteRequiredKw) {
            return new KilopowerResult(pRadKw, 0.0, marginPct, false, "space10_vacuum_no_air_deploy_radiators");
        }
        if (!in.stirlingEnginesOnline()) {
            return new KilopowerResult(pRadKw, 0.0, marginPct, false, "space10_start_stirling_converters");
        }
        double pElec = pTh * eff;
        return new KilopowerResult(pRadKw, pElec, marginPct, pElec >= 10.0, "space10_kilopower_lunar_night_online");
    }
}
