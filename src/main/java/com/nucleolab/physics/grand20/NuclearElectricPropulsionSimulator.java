package com.nucleolab.physics.grand20;

/**
 * Pure-Java Deep-Space Nuclear Electric Propulsion (NEP) & Hall/Ion Thruster Simulator (20.0.0):
 *  - Modeled on NASA Prometheus / JIMO & MW-class Nuclear Electric outer-planet missions:
 *    * 1 MWe compact fast reactor + Closed Brayton Cycle + Stefan-Boltzmann (P_rad = eps * sigma * A * T^4) radiator wings!
 *    * Xenon-131 Hall-Effect / Gridded Ion Thrusters deliver Specific Impulse I_sp = 3,200 - 5,800 s
 *      (vs ~450 s chemical LOX/LH2 & ~900 s NTR!) -> via Tsiolkovsky rocket equation:
 *        m_final / m_initial = exp(-DeltaV / (g0 * I_sp))
 *      slashing propellant mass fraction for a 15 km/s Jupiter/Saturn orbit transfer!
 *    * Radiator Tradeoff (T^4 law):
 *        - Too cold (450 K): radiator area balloons > 1,800 m^2 (heavier than the whole spacecraft -> mission stalls!)
 *        - Sweet spot (900 K potassium heat pipes): compact ~140 m^2 radiator array, high payload fraction (>48%)!
 *        - Too hot (1350 K): exceeds refractory Nb-1Zr / C-C radiator creep limit -> thermal failure!
 */
public final class NuclearElectricPropulsionSimulator {
    private NuclearElectricPropulsionSimulator() {}

    public enum ThrusterType {
        CHEMICAL_REF("chemical_ref", 450.0, 0.90),      // Reference chemical rocket (huge propellant!)
        HALL_XENON("hall_xenon", 3200.0, 0.68),         // High-thrust-density Xe-131 Hall thruster
        GRIDDED_ION_XE("gridded_ion_xe", 5600.0, 0.74); // Ultra-high-Isp Xe-131 gridded ion engine

        public final String id;
        public final double ispSeconds;
        public final double thrusterEff;

        ThrusterType(String id, double ispSeconds, double thrusterEff) {
            this.id = id;
            this.ispSeconds = ispSeconds;
            this.thrusterEff = thrusterEff;
        }
    }

    public record NepInput(
            ThrusterType thruster,
            int radiatorTempK,        // 450, 900, 1350 K
            boolean xenon131FeedOn,
            boolean magneticNozzleOn,
            boolean monumentalScale
    ) {}

    public record NepResult(
            double ispSeconds,
            double thrustNewtons,
            double radiatorAreaM2,
            double payloadFractionPct,
            double jupiterDays,
            boolean missionQualified,
            String statusCode,
            double[] massBudget20
    ) {}

    public static NepResult evaluate(NepInput in) {
        double tK = Math.clamp(in.radiatorTempK(), 400, 1450);
        // Reject 3.2 MWth waste heat for 1 MWe (~24% closed Brayton) via two-sided radiator (eps=0.85, fin eff=0.75):
        double sigma = 5.670374419e-8;
        double qWasteW = 3.2e6;
        double areaM2 = qWasteW / (2.0 * 0.85 * 0.75 * sigma * Math.pow(tK, 4.0));

        double g0 = 9.80665;
        double deltaV = 15_000.0; // 15 km/s Earth-escape + Jupiter-orbit-capture delta-V
        double effIsp = in.thruster().ispSeconds * (in.magneticNozzleOn() ? 1.05 : 0.82) * (in.monumentalScale() ? 1.04 : 1.0);
        if (!in.xenon131FeedOn() && in.thruster() != ThrusterType.CHEMICAL_REF) {
            effIsp = 0.0;
        }

        // Tsiolkovsky dry mass fraction = exp(-dV / (g0 * Isp))
        double dryFrac = effIsp > 100.0 ? Math.exp(-deltaV / (g0 * effIsp)) : 0.0;
        // Radiator + reactor structural penalty: 6 kg/m^2 radiator on 40-ton spacecraft
        double radMassFrac = Math.min(0.80, (areaM2 * 6.0) / 40_000.0);
        double reactorFrac = 0.14;
        double payloadFrac = Math.max(0.0, dryFrac - radMassFrac - reactorFrac);

        // 1 MWe electric beam -> Thrust F = 2 * eta * P / (g0 * Isp)
        double thrustN = effIsp > 100.0 ? (2.0 * in.thruster().thrusterEff * 1.0e6) / (g0 * effIsp) : 0.0;
        double tripDays = (thrustN > 1.0 && payloadFrac > 0.05) ? Math.clamp(820.0 * (30.0 / Math.max(10.0, thrustN)) + 260.0, 320.0, 1400.0) : 9999.0;

        // 20-bar Tsiolkovsky payload fraction vs delta-V curve (1..20 km/s)
        double[] curve = new double[20];
        for (int i = 0; i < 20; i++) {
            double dv = (i + 1) * 1000.0;
            double frac = effIsp > 100.0 ? Math.exp(-dv / (g0 * effIsp)) : 0.04;
            curve[i] = Math.clamp(frac, 0.03, 1.0);
        }

        boolean radTooCold = areaM2 > 600.0;
        boolean radOverheated = tK > 1150.0;
        boolean qualified = in.thruster() != ThrusterType.CHEMICAL_REF && in.xenon131FeedOn()
                && in.magneticNozzleOn() && !radTooCold && !radOverheated && payloadFrac >= 0.35;

        String status;
        if (in.thruster() == ThrusterType.CHEMICAL_REF) status = "chemical_propellant_trap";
        else if (!in.xenon131FeedOn()) status = "no_xenon_propellant";
        else if (radOverheated) status = "radiator_alloy_melt";
        else if (radTooCold) status = "radiator_too_massive";
        else if (!in.magneticNozzleOn()) status = "plume_wall_erosion";
        else status = "nep_jupiter_qualified";

        return new NepResult(effIsp, thrustN, areaM2, payloadFrac * 100.0, tripDays, qualified, status, curve);
    }
}
