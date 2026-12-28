package com.nucleolab.physics.medicine;

import java.util.List;

/**
 * Pure-Java Interactive Nuclear Control Room Emergency Drill Simulator (11.0.0, WP-86):
 * 6 Authentic Reactor/Accelerator/Cryo Emergency Operating Procedure (EOP) scenarios!
 * Players diagnose live telemetry alarms (pressure, H2%, Xe-135, SG radiation, Tune Q, Dewar vacuum)
 * and execute the scientifically safe mitigation step to earn their Senior Reactor Operator (SRO) License!
 */
public final class EmergencyDrillSimulator {
    private EmergencyDrillSimulator() {}

    public record Scenario(
            int id,
            String code,
            int correctActionIndex,
            double alarmPressureMPa,
            double alarmTempK,
            double alarmDoseUSvH
    ) {
        public String titleKey() { return "drill.nucleolab.s" + id + ".title"; }
        public String telemetryKey() { return "drill.nucleolab.s" + id + ".telemetry"; }
        public String actionKey(int idx) { return "drill.nucleolab.s" + id + ".a" + idx; }
        public String debriefKey() { return "drill.nucleolab.s" + id + ".debrief"; }
    }

    public static final List<Scenario> SCENARIOS = List.of(
            // 1. Large-Break LOCA (Loss-of-Coolant Accident): Verify SCRAM + Actuate HPSI ECCS & Containment Spray!
            new Scenario(1, "loca_depressurization", 0, 6.2, 640.0, 850.0),
            // 2. Station Blackout (SBO, Zero AC Power): Open Passive PRHR Valves + Confirm PAR Catalytic H2 Mitigation!
            new Scenario(2, "station_blackout_sbo", 2, 15.8, 615.0, 120.0),
            // 3. Xenon-135 Poisoning Pit after Trip: Hold Safe Shutdown Margin & Wait Out I-135 -> Xe-135 Peak (NEVER bypass interlock!)
            new Scenario(3, "xenon_135_pit_restart", 1, 15.5, 565.0, 14.0),
            // 4. Steam Generator Tube Rupture (SGTR): Isolate Faulted SG & Cooldown via Intact Loop to Equalize Pressure!
            new Scenario(4, "steam_gen_tube_rupture", 3, 12.4, 580.0, 420.0),
            // 5. Synchrotron Tune Resonance (Q = 4.50) Alarm: Fire Fast BLM Extraction Kicker to Beam Dump & Retune Q = 4.23!
            new Scenario(5, "synchrotron_tune_q45", 0, 0.0, 2.0, 3200.0),
            // 6. HPGe Dewar Vacuum Loss & Crystal Warm-Up: Immediately Ramp HV Bias Down to 0 V Before Crystal > 110 K!
            new Scenario(6, "hpge_dewar_vacuum_loss", 2, 0.0, 108.0, 0.12)
    );

    public record DrillGrade(
            boolean correct,
            int scenariosPassedMask,
            int uniquePassedCount,
            int xpAwarded,
            boolean sroLicensed
    ) {}

    public static Scenario byIndex(int idx) {
        return SCENARIOS.get(Math.floorMod(idx, SCENARIOS.size()));
    }

    public static DrillGrade evaluateAction(int scenarioIndex, int actionIndex, int priorMask) {
        int safeIdx = Math.floorMod(scenarioIndex, SCENARIOS.size());
        var sc = SCENARIOS.get(safeIdx);
        boolean ok = actionIndex == sc.correctActionIndex();
        int nextMask = ok ? (priorMask | (1 << safeIdx)) : priorMask;
        int count = Integer.bitCount(nextMask);
        int xp = ok ? (priorMask == nextMask ? 15 : 60) : 0;
        return new DrillGrade(ok, nextMask, count, xp, count >= 4);
    }
}
