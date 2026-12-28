package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.detector.SemiconductorDetectorComponent;
import com.nucleolab.detector.SemiconductorDetectorItem;
import com.nucleolab.ic.AreaRadiationMonitorBlockEntity;
import com.nucleolab.ic.AutoCrdmControllerBlockEntity;
import com.nucleolab.ic.ControlRoomConsoleBlockEntity;
import com.nucleolab.ic.RpsVotingCabinetBlockEntity;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.plant.PlantReactorControllerBlock;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.PlantTopologyScanner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.ic.IcContent.*;
import static com.nucleolab.plant.PlantContent.*;

/**
 * WP-43 live in-world Nuclear I&C Coupling GameTests proving real hardwired interaction between
 * detectors, safety cabinets, PID controllers, ARM beacons, SCADA consoles, and a live 7x11x7 PWR:
 *  1. Auto-CRDM PID closed-loop control actively steers live PWR control rods with zero SCRAM.
 *  2. Area Radiation Monitor (ARM) emits real Redstone (15/15) and demonstrates CVD Diamond survival
 *     versus Silicon PIN radiation damage in a harsh radiation field.
 *  3. Control Room SCADA Console auto-wires Facility + RPS + PID + ARMs and exports a report card.
 *  4. RPS 2-out-of-3: 1-of-3 trip triggers ALARM only (live PWR keeps running!); 2-of-3 with Ch3
 *     faulted/bypassed ACTUALLY triggers hardwired SCRAM on the live PWR!
 *  5. Control Room remote hardwired SCRAM immediately trips a restarted live PWR.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class NuclearIcCouplingGameTests {
    private NuclearIcCouplingGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 300)
    public static void livePwrCoupledToRps2of3AutoCrdmPidArmAndScadaWorks(GameTestHelper h) {
        var lvl = h.getLevel();
        // 1. Build a real 7x11x7 Modular PWR with Pressurizer, Pump, and Steam Generator inside megaplant
        BlockPos ctrlPos = h.absolutePos(new BlockPos(10, 3, 14));
        Direction front = Direction.NORTH;
        int w = 7, height = 11;
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < w; z++) {
                for (int x = 0; x < w; x++) {
                    var pos = PlantTopologyScanner.vesselAt(ctrlPos, front, w, x, y, z);
                    boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                    if (y == 0 || y == height - 1) {
                        lvl.setBlockAndUpdate(pos, VESSEL_HULL.get().defaultBlockState());
                    } else if (onWall) {
                        if (pos.equals(ctrlPos)) {
                            lvl.setBlockAndUpdate(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                    .setValue(PlantReactorControllerBlock.FACING, front));
                        } else if (x == w - 1 && z == w / 2 && y == 2) {
                            lvl.setBlockAndUpdate(pos, COOLANT_PORT.get().defaultBlockState());
                        } else {
                            lvl.setBlockAndUpdate(pos, VESSEL_HULL.get().defaultBlockState());
                        }
                    } else {
                        lvl.setBlockAndUpdate(pos, ((x + z) % 2 == 0 ? FUEL_LEU : MOD_WATER).get().defaultBlockState());
                    }
                }
            }
        }
        int c = w / 2;
        for (int[] off : new int[][]{{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            lvl.setBlockAndUpdate(PlantTopologyScanner.vesselAt(ctrlPos, front, w, c + off[0], height, c + off[1]),
                    CRDM_DRIVE.get().defaultBlockState());
        }
        // Attach coolant loop right off the port at x = w - 1, z = c, y = 2
        BlockPos portPos = PlantTopologyScanner.vesselAt(ctrlPos, front, w, w - 1, 2, c);
        Direction outDir = front.getCounterClockWise(); // right of vessel facing north is east? Wait: compute from vesselAt!
        // Derive exact outward step from vesselAt(w, 2, c) so orientation is 100% invariant
        BlockPos p1 = PlantTopologyScanner.vesselAt(ctrlPos, front, w, w, 2, c);
        BlockPos p2 = PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 1, 2, c);
        BlockPos p3 = PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 2, 2, c);
        BlockPos pPz = PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 2, 2, c - 1);
        BlockPos pSg = PlantTopologyScanner.vesselAt(ctrlPos, front, w, w + 3, 2, c);
        lvl.setBlockAndUpdate(p1, COOLANT_PIPE.get().defaultBlockState());
        lvl.setBlockAndUpdate(p2, COOLANT_PUMP.get().defaultBlockState());
        lvl.setBlockAndUpdate(p3, COOLANT_PIPE.get().defaultBlockState());
        lvl.setBlockAndUpdate(pPz, PRESSURIZER.get().defaultBlockState());
        lvl.setBlockAndUpdate(pSg, STEAM_GENERATOR.get().defaultBlockState());

        var pwr = (PlantReactorControllerBlockEntity) lvl.getBlockEntity(ctrlPos);
        h.assertTrue(pwr != null, "PWR controller missing");
        pwr.configure(CoolantType.PRESSURIZED_WATER, 0.25, true);
        for (int i = 0; i < 60; i++) pwr.advance(0.25);
        h.assertTrue(pwr.isRunning() && pwr.liveThermalPowerMW() > 30.0 && !pwr.isScramLatched(),
                "PWR must be running before I&C coupling, got MW=" + pwr.liveThermalPowerMW()
                        + " status=" + pwr.reactorState().statusCode());

        // 2. Place Safety-Grade Nuclear I&C Control Room directly in front of the live PWR!
        BlockPos rpsPos = ctrlPos.offset(-2, 0, -4);
        BlockPos pidPos = ctrlPos.offset(0, 0, -4);
        BlockPos scadaPos = ctrlPos.offset(2, 0, -4);
        BlockPos armDiamondPos = ctrlPos.offset(-2, 0, -2);
        BlockPos armSiliconPos = ctrlPos.offset(2, 0, -2);
        lvl.setBlockAndUpdate(rpsPos, RPS_VOTING_CABINET.get().defaultBlockState());
        lvl.setBlockAndUpdate(pidPos, AUTO_CRDM_CONTROLLER.get().defaultBlockState());
        lvl.setBlockAndUpdate(scadaPos, CONTROL_ROOM_CONSOLE.get().defaultBlockState());
        lvl.setBlockAndUpdate(armDiamondPos, AREA_RADIATION_MONITOR.get().defaultBlockState());
        lvl.setBlockAndUpdate(armSiliconPos, AREA_RADIATION_MONITOR.get().defaultBlockState());

        var rps = (RpsVotingCabinetBlockEntity) lvl.getBlockEntity(rpsPos);
        var pid = (AutoCrdmControllerBlockEntity) lvl.getBlockEntity(pidPos);
        var scada = (ControlRoomConsoleBlockEntity) lvl.getBlockEntity(scadaPos);
        var armDia = (AreaRadiationMonitorBlockEntity) lvl.getBlockEntity(armDiamondPos);
        var armSi = (AreaRadiationMonitorBlockEntity) lvl.getBlockEntity(armSiliconPos);
        h.assertTrue(rps != null && pid != null && scada != null && armDia != null && armSi != null, "I&C BEs missing");

        // 3. Test Auto-CRDM Closed-Loop PID steering the REAL live PWR control rods!
        h.assertTrue(pid.bindIcSource(ctrlPos, "reactor"), "Auto-CRDM failed to bind PWR");
        pid.inventory().setStackInSlot(0, FISSION_CHAMBER_PROBE.toStack());
        double rodBefore = pwr.rodInsertion();
        pid.configure(true, 160);
        for (int i = 0; i < 20; i++) {
            pid.stepNow(0.5);
            pwr.advance(0.5);
        }
        h.assertTrue(Math.abs(pwr.rodInsertion() - rodBefore) > 0.005,
                "Auto-CRDM PID must actively modulate live PWR rods (before=" + rodBefore + ", after=" + pwr.rodInsertion() + ")");
        h.assertTrue(pwr.isRunning() && !pwr.isScramLatched(), "Auto-CRDM PID with RWP must never SCRAM the PWR");
        h.assertTrue(pid.latestNis().detectorMatchedToRange(), "Fission chamber should match live Ex-Core NIS range");

        // 4. Test ARM Live Redstone Alarm & Harsh-Field CVD Diamond vs Silicon PIN Endurance!
        armDia.inventory().setStackInSlot(0, SemiconductorDetectorItem.of(
                SemiconductorDetectorComponent.ideal(DetectorArchetype.CVD_DIAMOND, true)));
        armSi.inventory().setStackInSlot(0, SemiconductorDetectorItem.of(
                SemiconductorDetectorComponent.ideal(DetectorArchetype.SI_PIN, true)));
        armDia.configure(25, true);
        armSi.configure(25, true);
        h.assertTrue(armDia.redstoneSignal() == 15, "ARM above threshold must output full 15 Redstone");
        h.assertTrue(lvl.getSignal(armDiamondPos, Direction.UP) == 15, "ARM block must emit live Minecraft Redstone 15");
        h.assertTrue(armDia.detectorHealthy(), "CVD Diamond must survive harsh 260 uSv/h neutron+gamma field");
        h.assertTrue(!armSi.detectorHealthy(), "Silicon PIN must suffer radiation damage in harsh 260 uSv/h field");

        // 5. Test Main Control Room SCADA Console Auto-Wiring & Report Export!
        int wired = scada.autoWireRoom();
        h.assertTrue(wired >= 5, "SCADA Auto-Wire should bind Facility + RPS + PID + 2 ARMs, got " + wired);
        h.assertTrue(scada.facilityPowerMW() > 30.0 && scada.pidActive() && scada.anyArmDamaged(),
                "SCADA must reflect live PWR power, active PID, and damaged Si ARM");
        scada.inventory().setStackInSlot(0, DetectorContent.SPECTRUM_DATA_CARD.toStack());
        h.assertTrue(scada.exportScadaLog() && !scada.inventory().getStackInSlot(1).isEmpty(),
                "SCADA report export failed");

        // 6. Test RPS 2-out-of-3 Safety Voting Logic on the LIVE PWR!
        h.assertTrue(rps.bindIcSource(ctrlPos, "reactor"), "RPS failed to bind PWR");
        rps.inventory().setStackInSlot(0, FISSION_CHAMBER_PROBE.toStack());
        rps.inventory().setStackInSlot(1, FISSION_CHAMBER_PROBE.toStack());
        rps.inventory().setStackInSlot(2, FISSION_CHAMBER_PROBE.toStack());
        rps.setTripSetpointMW(500);

        // 6a. 1-of-3 Trip -> ALARM ONLY, ZERO false SCRAM!
        rps.setManualTrips(true, false, false);
        var v1 = rps.evaluateNow();
        h.assertTrue(v1.singleChannelAlarm() && !v1.scramCommanded(), "1-of-3 must only alarm");
        h.assertTrue(pwr.isRunning() && !pwr.isScramLatched(), "1-of-3 must NEVER false-SCRAM the live PWR!");

        // 6b. 2-of-3 Trip EVEN WITH Ch.3 FAULTED/BYPASSED -> ACTUATES REAL HARDWIRED SCRAM ON LIVE PWR!
        rps.setFaultBypass3(true);
        rps.setManualTrips(true, true, false);
        var v2 = rps.evaluateNow();
        h.assertTrue(v2.scramCommanded(), "2-of-3 with Ch3 bypassed must command SCRAM");
        h.assertTrue(pwr.isScramLatched() && !pwr.isRunning() && pwr.rodInsertion() >= 0.99,
                "RPS 2-of-3 must execute real hardwired SCRAM on the bound live PWR!");

        // 7. Reset & restart the SAME live 7x11x7 PWR, and prove Control Room Remote Hardwired SCRAM shuts it down!
        rps.setManualTrips(false, false, false);
        rps.setFaultBypass3(false);
        pid.configure(false, 160);
        h.assertTrue(pwr.resetScram(), "PWR SCRAM reset failed");
        pwr.configure(CoolantType.PRESSURIZED_WATER, 0.25, true);
        for (int i = 0; i < 40; i++) pwr.advance(0.25);
        h.assertTrue(pwr.isRunning() && !pwr.isScramLatched(), "PWR must restart cleanly after SCRAM reset");
        h.assertTrue(scada.triggerRemoteScram() && pwr.isScramLatched() && !pwr.isRunning(),
                "Control Room remote hardwired SCRAM must actuate the bound live PWR!");

        h.succeed();
    }
}
