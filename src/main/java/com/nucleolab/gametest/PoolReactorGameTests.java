package com.nucleolab.gametest;

import com.nucleolab.physics.radiation.DoseCalculator;
import com.nucleolab.physics.radiation.Vec3d;
import com.nucleolab.physics.reactor.ReactorGrid;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolStructure;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.PoolFixture.*;
import static com.nucleolab.reactor.ReactorContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class PoolReactorGameTests {
    @GameTest(template = "lab")
    public static void validateAndFindBrokenCells(GameTestHelper h) {
        var reactor = standard(h);
        h.assertTrue(reactor.inspect().grid().equals(PoolStructure.REFERENCE), "Incorrect 3×3 layout");
        h.setBlock(WATER.above(), Blocks.STONE);
        h.assertTrue(reactor.inspect().fault() == PoolStructure.Fault.OPEN_TOP, "Blocked pool was accepted");
        h.setBlock(WATER.above(), Blocks.AIR);
        h.setBlock(WATER.below().south(), WALL.get());
        h.assertTrue(reactor.inspect().fault() == PoolStructure.Fault.MISSING_ROD, "Missing control rod was accepted");
        h.setBlock(WATER.below().south(), CONTROL.get());
        h.setBlock(WATER.below(2), Blocks.STONE);
        var result = reactor.inspect();
        h.assertTrue(result.fault() == PoolStructure.Fault.FLOOR && result.location().equals(h.absolutePos(WATER.below(2))),
                "Wrong floor diagnostic");
        h.assertTrue(!reactor.setInsertion(0), "Incomplete reactor accepted startup");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void evenWidthAndRotation(GameTestHelper h) {
        var grid = ReactorGrid.rows("#G##", "GFG#", "#C~#", "####");
        var reactor = build(h, Direction.EAST, grid);
        h.assertTrue(reactor.inspect().valid() && reactor.inspect().grid().equals(grid), "4×4 rotated core");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void fiveWideAutomaticTrip(GameTestHelper h) {
        var grid = ReactorGrid.rows("##G##", "#GFG#", "#GCG#", "#GFG#", "##G##");
        var reactor = build(h, Direction.WEST, grid);
        h.assertTrue(reactor.inspect().valid() && reactor.inspect().grid().equals(grid), "5×5 rotated core");
        reactor.setInsertion(0);
        h.assertTrue(reactor.state().scramActive() && reactor.state().statusCode().equals("high_k")
                && reactor.insertion() == 1, "High multiplication did not latch shutdown");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void liveTickerAndSafeShutdown(GameTestHelper h) {
        var reactor = standard(h);
        reactor.advance(0);
        h.assertTrue(reactor.state().keff() < 0.85, "Cold rods not inserted");
        h.assertTrue(reactor.setInsertion(0) && reactor.state().keff() > 1, "Withdrawal did not reach criticality");
        h.runAfterDelay(25, () -> {
            h.assertTrue(reactor.state().neutronFlux() > 0.002 && reactor.state().delayedPrecursor() > 0,
                    "World ticker did not advance reactor");
            reactor.advance(20);
            var active = reactor.state();
            h.assertTrue(active.cherenkovIntensity() > 0 && active.thermalPowerMW() > 0, "No active core");
            try (var sounds = new ScramSounds()) {
                reactor.scram();
                reactor.scram();
                h.assertTrue(sounds.count == 1, "Expected one alarm on manual SCRAM");
            }
            h.assertTrue(reactor.state().scramActive() && reactor.state().keff() < 0.85, "Manual trip failed");
            h.assertTrue(!reactor.setInsertion(0), "Latched shutdown bypassed");
            var registry = h.getLevel().registryAccess();
            var copy = new PoolReactorControllerBlockEntity(reactor.getBlockPos(), reactor.getBlockState());
            copy.loadWithComponents(reactor.saveWithFullMetadata(registry), registry);
            h.assertTrue(copy.state().equals(reactor.state()) && copy.insertion() == 1, "SCRAM lost in save");
            reactor.advance(180);
            h.assertTrue(reactor.state().thermalPowerMW() < 1e-9 && reactor.state().cherenkovIntensity() == 0,
                    "Unsafe final power");
            h.assertTrue(reactor.reset() && reactor.insertion() == 1 && !reactor.state().scramActive(), "Unsafe reset");
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void waterShieldsAWorkingPoolAndLossOfCoverTripsIt(GameTestHelper h) {
        var reactor = standard(h);
        reactor.setInsertion(0);
        reactor.advance(18);
        var source = reactor.emission().orElseThrow();
        var origin = source.position();
        var detector = new Vec3d(origin.x(), origin.y() + 3, origin.z());
        var shielded = DoseCalculator.from(source, detector, (x, y, z) -> RadiationField.material(h.getLevel(), x, y, z));
        h.setBlock(WATER, Blocks.AIR);
        var open = DoseCalculator.from(source, detector, (x, y, z) -> RadiationField.material(h.getLevel(), x, y, z));
        h.assertTrue(shielded.neutron() > 0 && shielded.neutron() < open.neutron() * 0.3
                && shielded.gamma() < open.gamma(), "Water shielding missing");
        reactor.advance(0.25);
        h.assertTrue(reactor.state().scramActive() && !reactor.state().waterCovered()
                && reactor.state().cherenkovIntensity() == 0 && !reactor.reset(), "Dry core stayed active");
        h.setBlock(WATER, Blocks.WATER);
        h.assertTrue(reactor.reset() && reactor.insertion() == 1, "Restored pool could not be reset safely");
        h.succeed();
    }
}
