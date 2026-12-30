package com.nucleolab.gametest;

import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.NeutronSpectrum;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.plant.CoolantPipeBlockEntity;
import com.nucleolab.plant.CoolantPumpBlockEntity;
import com.nucleolab.plant.CrdmDriveBlockEntity;
import com.nucleolab.plant.FreezePlugBlockEntity;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.plant.PlantReactorControllerBlock;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.PlantTopologyScanner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.plant.PlantContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class PlantVesselGameTests {
    static PlantReactorControllerBlockEntity buildMonumentalVessel(
            GameTestHelper h, BlockPos controller, Direction front, int w, int height,
            Block fuel, Block moderator, Block blanket, boolean freezePlug) {
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < w; z++) {
                for (int x = 0; x < w; x++) {
                    var pos = PlantTopologyScanner.vesselAt(controller, front, w, x, y, z);
                    boolean onWall = x == 0 || x == w - 1 || z == 0 || z == w - 1;
                    boolean bottom = y == 0, top = y == height - 1;
                    boolean centerFloor = Math.abs(x - w / 2) <= 1 && Math.abs(z - w / 2) <= 1;
                    if (bottom) {
                        h.setBlock(pos, freezePlug && centerFloor ? FREEZE_PLUG.get() : VESSEL_HULL.get());
                    } else if (top) {
                        h.setBlock(pos, VESSEL_HULL.get());
                    } else if (onWall) {
                        if (pos.equals(controller)) {
                            h.setBlock(pos, REACTOR_CONTROLLER.get().defaultBlockState()
                                    .setValue(PlantReactorControllerBlock.FACING, front));
                        } else if (x == 0 && z == w / 2 && y == 2) {
                            h.setBlock(pos, COOLANT_PORT.get());
                        } else if (y >= 3 && y <= height - 3 && (x >= 2 && x <= w - 3 || z >= 2 && z <= w - 3)) {
                            h.setBlock(pos, VESSEL_WINDOW.get());
                        } else {
                            h.setBlock(pos, VESSEL_HULL.get());
                        }
                    } else {
                        boolean ringEdge = x == 1 || x == w - 2 || z == 1 || z == w - 2;
                        if (ringEdge && blanket != null) h.setBlock(pos, blanket);
                        else if ((x + z) % 2 == 0) h.setBlock(pos, fuel);
                        else if (moderator != null) h.setBlock(pos, moderator);
                    }
                }
            }
        }
        // Roof CRDM drive towers (5 drives in cross pattern on 7x11x7 lid)
        int c = w / 2;
        for (int[] off : new int[][]{{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
            h.setBlock(PlantTopologyScanner.vesselAt(controller, front, w, c + off[0], height, c + off[1]),
                    CRDM_DRIVE.get());
        }
        // Underground 7x4x7 MSR passive drain hall
        if (freezePlug) {
            for (int dy = 1; dy <= 4; dy++) {
                for (int dx = -3; dx <= 3; dx++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        boolean wall = dy == 4 || Math.abs(dx) == 3 || Math.abs(dz) == 3;
                        if (wall) {
                            var p = PlantTopologyScanner.vesselAt(controller, front, w, c + dx, 0, c + dz).below(dy);
                            h.setBlock(p, SALT_DRAIN_TANK.get());
                        }
                    }
                }
            }
        }
        return h.getBlockEntity(controller);
    }

    @GameTest(template = "megaplant")
    public static void monumentalPwrClassifiesPressurizesAndDrivesMachinery(GameTestHelper h) {
        var ctrlPos = new BlockPos(10, 6, 10);
        var front = Direction.NORTH;
        var be = buildMonumentalVessel(h, ctrlPos, front, 7, 11, FUEL_LEU.get(), MOD_WATER.get(), null, false);
        // East-side outlet port is at x=0, y=2, z=3 -> local (+3 east, +1 up, +3 south)
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        var pipe1 = port.east(1);
        var pump = port.east(2);
        var pipe2 = port.east(3);
        var pressurizer = port.east(3).north(1);
        var sg = port.east(4);
        h.setBlock(pipe1, COOLANT_PIPE.get());
        h.setBlock(pump, COOLANT_PUMP.get());
        h.setBlock(pipe2, COOLANT_PIPE.get());
        h.setBlock(sg, STEAM_GENERATOR.get());

        // Without pressurizer -> PWR must refuse startup with exact diagnostic
        be.configure(CoolantType.PRESSURIZED_WATER, 0.20, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.PWR, "Expected PWR classification");
        h.assertTrue(!be.classified().operable() && "pwr_needs_pressurizer".equals(be.classified().diagnosticCode()),
                "PWR without pressurizer must diagnose pwr_needs_pressurizer");

        // Add pressurizer -> now operable!
        h.setBlock(pressurizer, PRESSURIZER.get());
        be.configure(CoolantType.PRESSURIZED_WATER, 0.20, true);
        h.assertTrue(be.classified().operable(), "PWR with pressurizer & SG must be operable: " + be.classified().diagnosticCode());
        for (int i = 0; i < 80; i++) be.advance(0.25);
        h.assertTrue(be.reactorState().pressureMPa() > 12.0 && be.reactorState().voidFraction() == 0.0,
                "PWR must run pressurized without boiling (got P=" + be.reactorState().pressureMPa()
                        + ", T=" + be.reactorState().coreTempK() + ", void=" + be.reactorState().voidFraction() + ")");
        CrdmDriveBlockEntity crdm = h.getBlockEntity(PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 3, 11, 3));
        CoolantPumpBlockEntity pumpBe = h.getBlockEntity(pump);
        CoolantPipeBlockEntity pipeBe = h.getBlockEntity(pipe1);
        h.assertTrue(crdm != null && Math.abs(crdm.insertion() - 0.20f) < 0.02f, "CRDM stroke must sync");
        h.assertTrue(pumpBe != null && pumpBe.rpm() > 1200f, "Primary pump must spin");
        h.assertTrue(pipeBe != null && pipeBe.flowSpeed() > 0.5f, "Pipe must animate flow");
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void monumentalThoriumMsrRunsAtmosphericAndPassivelyDrains(GameTestHelper h) {
        var ctrlPos = new BlockPos(10, 8, 10);
        var front = Direction.NORTH;
        var be = buildMonumentalVessel(h, ctrlPos, front, 7, 11,
                FUEL_THORIUM_SALT.get(), MOD_GRAPHITE.get(), FERTILE_BLANKET.get(), true);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), STEAM_GENERATOR.get());

        be.configure(CoolantType.MOLTEN_SALT, 0.22, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.MSR_THERMAL && be.classified().operable(),
                "Expected operable MSR_THERMAL, got " + be.classified().archetype() + " / " + be.classified().diagnosticCode());
        for (int i = 0; i < 50; i++) be.advance(0.25);
        h.assertTrue(Math.abs(be.reactorState().pressureMPa() - 0.1) < 0.05, "MSR runs at atmospheric pressure");
        try(var p=new LabTestPlayer(h.getLevel())){
            p.setPos(be.getBlockPos().south().getBottomCenter());
            var feed=com.nucleolab.sample.SampleContent.sample("th232");
            for(int i=0;i<150&&be.batchProgress()<100;i++)be.advance(.25);
            h.assertTrue(com.nucleolab.plant.IndustrialService.service(be,p,feed)&&feed.isEmpty()
                    &&p.getInventory().countItem(com.nucleolab.plant.PlantContent.FUEL_THORIUM_SALT.asItem())==2,
                    "Recycle charge "+be.batchProgress()+" power "+be.liveThermalPowerMW());
        }
        h.assertTrue(be.triggerFreezePlugTest(), "Freeze plug test must drain salt");
        h.assertTrue(be.reactorState().saltDrained() && be.reactorState().keff() == 0.0,
                "Drained MSR must be passively subcritical");
        FreezePlugBlockEntity plug = h.getBlockEntity(PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 3, 0, 3));
        h.assertTrue(plug != null && plug.melted() && plug.drainFill() > 0.5f, "Freeze plug must sync melted drain state");
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void monumentalSfrEnforcesSodiumSafetyAndBreedsFastSpectrum(GameTestHelper h) {
        var ctrlPos = new BlockPos(10, 6, 10);
        var front = Direction.NORTH;
        var be = buildMonumentalVessel(h, ctrlPos, front, 7, 11,
                FUEL_MOX.get(), null, FERTILE_BLANKET.get(), false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), STEAM_GENERATOR.get());

        // Direct sodium -> steam generator MUST be blocked!
        be.configure(CoolantType.LIQUID_SODIUM, 0.26, true);
        h.assertTrue(be.classified().archetype() == ReactorArchetype.SFR
                && be.classified().spectrum() == NeutronSpectrum.FAST, "Expected Fast SFR");
        h.assertTrue(!be.classified().operable() && "sodium_water_hazard".equals(be.classified().diagnosticCode()),
                "Direct sodium to water SG must trigger sodium_water_hazard");

        // Insert Intermediate Sodium Heat Exchanger -> safe 3-loop SFR!
        h.setBlock(port.east(3), INTERMEDIATE_HX.get());
        h.setBlock(port.east(4), COOLANT_PIPE.get());
        h.setBlock(port.east(5), STEAM_GENERATOR.get());
        be.configure(CoolantType.LIQUID_SODIUM, 0.26, true);
        h.assertTrue(be.classified().operable() && be.classified().breedingRatioPotential() > 1.05,
                "3-loop SFR with fertile blanket must operate with BR > 1");
        for (int i = 0; i < 60; i++) be.advance(0.25);
        h.assertTrue(be.reactorState().thermalPowerMW() > 20.0 && be.reactorState().breedingProgress() > 0.01,
                "SFR must generate power and breed Pu-239");
        try(var p=new LabTestPlayer(h.getLevel())){
            p.setPos(be.getBlockPos().south().getBottomCenter());
            var feed=com.nucleolab.fuel.FuelContent.DEPLETED.toStack();
            for(int i=0;i<150&&be.batchProgress()<100;i++)be.advance(.25);
            h.assertTrue(com.nucleolab.plant.IndustrialService.service(be,p,feed)&&feed.isEmpty()
                    &&p.getInventory().countItem(com.nucleolab.plant.PlantContent.FUEL_MOX.asItem())==2,
                    "Recycle charge "+be.batchProgress()+" power "+be.liveThermalPowerMW());
        }
        h.succeed();
    }
}
