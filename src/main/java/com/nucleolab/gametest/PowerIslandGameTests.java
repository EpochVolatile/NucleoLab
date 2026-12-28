package com.nucleolab.gametest;

import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.plant.CondenserBasinBlockEntity;
import com.nucleolab.plant.CoolingTowerStructure;
import com.nucleolab.plant.GiantTurbineControllerBlock;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.plant.GiantTurbineStructure;
import com.nucleolab.plant.PlantTopologyScanner;
import com.nucleolab.power.PowerContent;
import com.nucleolab.radiation.RadiationField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.plant.PlantContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class PowerIslandGameTests {
    static GiantTurbineControllerBlockEntity buildGiantTurbine(
            GameTestHelper h, BlockPos controller, Direction front, int w, int length) {
        int half = w / 2;
        for (int z = 0; z < length; z++) {
            for (int y = 0; y < w; y++) {
                for (int x = 0; x < w; x++) {
                    var pos = GiantTurbineStructure.at(controller, front, w, x, y, z);
                    boolean onShell = x == 0 || x == w - 1 || y == 0 || y == w - 1 || z == 0 || z == length - 1;
                    if (onShell) {
                        if (pos.equals(controller)) {
                            h.setBlock(pos, TURBINE_CONTROLLER.get().defaultBlockState()
                                    .setValue(GiantTurbineControllerBlock.FACING, front));
                        } else if (x == w - 1 && y == 1 && z == length - 4) {
                            h.setBlock(pos, COOLANT_PORT.get()); // Side exhaust port toward cooling tower
                        } else if ((y >= 1 && y <= w - 2) && (x == 0 || x == w - 1 || y == w - 1) && z >= 1 && z <= length - 2) {
                            h.setBlock(pos, TURBINE_WINDOW.get());
                        } else {
                            h.setBlock(pos, TURBINE_CASING.get());
                        }
                    } else if (x == half && y == half) {
                        if (z >= length - 4) h.setBlock(pos, GENERATOR_COIL.get());
                        else if (z % 2 == 0) h.setBlock(pos, TURBINE_BLADE.get());
                        else h.setBlock(pos, TURBINE_SHAFT.get());
                    }
                }
            }
        }
        return h.getBlockEntity(controller);
    }

    static CondenserBasinBlockEntity buildHyperbolicTower(GameTestHelper h, BlockPos basin) {
        h.setBlock(basin, CONDENSER_BASIN.get());
        for (var off : CoolingTowerStructure.flagshipOffsets()) {
            h.setBlock(basin.offset(off), COOLING_TOWER_SHELL.get());
        }
        return h.getBlockEntity(basin);
    }

    @GameTest(template = "megaplant")
    public static void monumentalPwrDrivesGiant5x5x15TurbineAnd15x21x15CoolingTower(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var reactor = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_LEU.get(), MOD_WATER.get(), null, false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3); // (9, 4, 9)
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), COOLANT_PIPE.get());
        h.setBlock(port.east(3).north(1), PRESSURIZER.get());
        h.setBlock(port.east(4), STEAM_GENERATOR.get());
        h.setBlock(port.east(5), COOLANT_PIPE.get());
        h.setBlock(port.east(6), COOLANT_PIPE.get());
        h.setBlock(port.east(7), COOLANT_PIPE.get());

        // Giant 5x5x15 Rotating Turbine-Generator facing WEST at (17, 4, 9), extending EAST to x=31!
        var turbinePos = port.east(8);
        var turbine = buildGiantTurbine(h, turbinePos, Direction.WEST, 5, 15);
        // Energy buffer touching the rear copper generator output at x=32!
        var bufferPos = turbinePos.east(15);
        h.setBlock(bufferPos, PowerContent.BUFFER.get());

        // First run WITHOUT cooling tower to measure baseline FE/t
        reactor.configure(CoolantType.PRESSURIZED_WATER, 0.20, true);
        for (int i = 0; i < 80; i++) reactor.advance(0.25);
        double feWithoutTower = reactor.powerIslandState().electricalFePerTick();
        h.assertTrue(turbine.layout().valid() && turbine.layout().width() == 5 && turbine.layout().length() == 15,
                "5x5x15 giant turbine must validate");
        h.assertTrue(turbine.visualRpm() > 1500f && feWithoutTower > 300.0,
                "Giant turbine must spin up and generate >300 FE/t, got rpm=" + turbine.visualRpm() + " fe=" + feWithoutTower);
        var cap = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, h.absolutePos(bufferPos), Direction.WEST);
        h.assertTrue(cap != null && cap.getEnergyStored() > 1000, "Turbine must export FE to rear generator buffer");

        // Now build the monumental 15x21x15 true curved hyperbolic cooling tower and pipe exhaust south into it!
        var exhaustPort = GiantTurbineStructure.at(turbinePos, Direction.WEST, 5, 4, 1, 11);
        var basinPos = exhaustPort.south(11);
        for (int i = 1; i < 11; i++) h.setBlock(exhaustPort.south(i), COOLANT_PIPE.get());
        var basin = buildHyperbolicTower(h, basinPos);
        for (int i = 0; i < 30; i++) reactor.advance(0.25);
        double feWithTower = reactor.powerIslandState().electricalFePerTick();
        h.assertTrue(basin.inspect().valid() && basin.inspect().height() == 21,
                "15x21x15 hyperbolic tower must validate (h=" + basin.inspect().height()
                        + ", shells=" + basin.inspect().shellBlocks() + ")");
        h.assertTrue(feWithTower > feWithoutTower * 1.15,
                "Hyperbolic cooling tower must boost FE/t (" + feWithTower + " vs " + feWithoutTower + ")");
        h.assertTrue(basin.plumeIntensity() > 0.25f, "Cooling tower must emit visible white water-vapor plume");
        // PWR turbine hall must have ZERO N-16 gamma!
        h.assertTrue(turbine.emission().isEmpty(), "PWR secondary-loop turbine must stay clean of N-16 gamma");
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void directCycleBwrSpinsGiantTurbineWithShortLivedN16Gamma(GameTestHelper h) {
        var ctrlPos = new BlockPos(6, 3, 6);
        var front = Direction.NORTH;
        var reactor = PlantVesselGameTests.buildMonumentalVessel(
                h, ctrlPos, front, 7, 11, FUEL_LEU.get(), MOD_WATER.get(), null, false);
        var port = PlantTopologyScanner.vesselAt(ctrlPos, front, 7, 0, 2, 3);
        h.setBlock(port.east(1), COOLANT_PIPE.get());
        h.setBlock(port.east(2), COOLANT_PUMP.get());
        h.setBlock(port.east(3), COOLANT_PIPE.get());
        // Direct cycle: straight from BWR core -> Giant 5x5x15 Turbine facing WEST (NO steam generator!)
        var turbinePos = port.east(4);
        var turbine = buildGiantTurbine(h, turbinePos, Direction.WEST, 5, 15);

        reactor.configure(CoolantType.BOILING_WATER, 0.20, true);
        for (int i = 0; i < 80; i++) reactor.advance(0.25);
        h.assertTrue(turbine.visualRpm() > 1200f && reactor.powerIslandState().electricalFePerTick() > 250.0,
                "Direct-cycle BWR must drive giant turbine without a steam generator");
        h.assertTrue(turbine.emission().isPresent() && turbine.emission().get().strength().gamma() > 5.0,
                "Direct-cycle BWR turbine must emit short-lived N-16 gamma");
        var nearTurbine = RadiationField.at(h.getLevel(), RadiationField.center(h.absolutePos(turbinePos.east(7).south(3))));
        h.assertTrue(nearTurbine.gamma() > 0.5, "Geiger meter near BWR turbine must detect N-16 gamma");
        h.succeed();
    }
}
