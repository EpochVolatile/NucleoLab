package com.nucleolab.physics.grand20;

/**
 * Pure-Java ITER Shattered-Pellet Injection (SPI) Disruption & Runaway-Electron Mitigation Simulator (20.0.0):
 *  - Modeled on ITER DMS (Disruption Mitigation System) & DIII-D / JET / KSTAR SPI experiments:
 *    * Unmitigated 15 MA tokamak disruption triggers a ~1 ms thermal quench, inducing huge toroidal electric fields
 *      that avalanche into 15-20 MeV relativistic Runaway Electrons (RE > 8 MA) capable of perforating the first wall!
 *    * Firing a 20 K cryogenic D2 + Neon frozen pellet shattered at 300 m/s into micro-shards penetrates to the plasma core:
 *        1. Radiates >90% of thermal + magnetic energy isotropically as UV light before wall contact.
 *        2. Raises core electron density n_e above the Rosenbluth critical density (n_e / n_crit > 1.2),
 *           damping runaway electron avalanches below 0.1 MA!
 *        3. Cuts electromagnetic halo-current vessel forces below 35% of structural design limits.
 */
public final class DisruptionMitigationSimulator {
    private DisruptionMitigationSimulator() {}

    public enum InjectionMethod {
        UNMITIGATED("unmitigated", 0.15, 0.10),
        MASSIVE_GAS_MGI("massive_gas_mgi", 0.65, 0.55), // Slow gas stops at plasma edge!
        SHATTERED_PELLET_SPI("shattered_pellet_spi", 0.94, 1.45); // 300 m/s frozen shards reach the core!

        public final String id;
        public final double radiatedEnergyFrac;
        public final double rosenbluthDensityRatio;

        InjectionMethod(String id, double radiatedEnergyFrac, double rosenbluthDensityRatio) {
            this.id = id;
            this.radiatedEnergyFrac = radiatedEnergyFrac;
            this.rosenbluthDensityRatio = rosenbluthDensityRatio;
        }
    }

    public record DisruptionInput(
            InjectionMethod method,
            boolean cryo20KPelletReady,
            boolean neonD2MixOn,
            boolean fastValveTriggerOn,
            boolean monumentalScale
    ) {}

    public record DisruptionResult(
            double runawayCurrentMA,
            double rosenbluthRatio,
            double radiatedFractionPct,
            double wallForceMN,
            boolean vesselProtected,
            String statusCode,
            double[] currentQuench20
    ) {}

    public static DisruptionResult evaluate(DisruptionInput in) {
        boolean spiActive = in.method() == InjectionMethod.SHATTERED_PELLET_SPI
                && in.cryo20KPelletReady() && in.fastValveTriggerOn();
        boolean mgiActive = in.method() == InjectionMethod.MASSIVE_GAS_MGI && in.fastValveTriggerOn();

        double radFrac = spiActive
                ? (in.neonD2MixOn() ? 0.94 : 0.58)
                : (mgiActive ? 0.62 : 0.15);
        double rosen = spiActive
                ? (in.neonD2MixOn() ? 1.48 : 0.92) * (in.monumentalScale() ? 1.12 : 1.0)
                : (mgiActive ? 0.55 : 0.08);

        double reCurrentMA = rosen >= 1.15 ? 0.05 : Math.clamp(10.5 * (1.15 - rosen), 0.2, 11.2);
        double wallForceMN = Math.clamp(85.0 * (1.0 - 0.74 * radFrac), 18.0, 92.0);

        // 20-step plasma current quench trace (0..40 ms):
        // Unmitigated: drops from 15 MA then plateaus at dangerous ~9 MA relativistic runaway beam!
        // SPI mitigated: smoothly decays from 15 MA cleanly to 0 MA in ~35 ms with ZERO runaway plateau!
        double[] quench = new double[20];
        for (int i = 0; i < 20; i++) {
            double tMs = (i + 1) * 2.0;
            double ip = 15.0 * Math.exp(-tMs / 10.5);
            double totalMA = Math.max(reCurrentMA * (1.0 - Math.exp(-tMs / 4.0)), ip);
            quench[i] = Math.clamp(totalMA / 15.0, 0.03, 1.0);
        }

        boolean safe = spiActive && in.neonD2MixOn() && reCurrentMA < 0.2 && wallForceMN < 32.0;
        String status;
        if (!in.fastValveTriggerOn()) status = "trigger_missed_quench";
        else if (in.method() == InjectionMethod.UNMITIGATED) status = "runaway_wall_pierce";
        else if (in.method() == InjectionMethod.MASSIVE_GAS_MGI) status = "mgi_edge_stopped";
        else if (!in.cryo20KPelletReady()) status = "pellet_not_frozen_20k";
        else if (!in.neonD2MixOn()) status = "pure_d2_low_radiation";
        else status = "spi_disruption_safe";

        return new DisruptionResult(reCurrentMA, rosen, radFrac * 100.0, wallForceMN, safe, status, quench);
    }
}
