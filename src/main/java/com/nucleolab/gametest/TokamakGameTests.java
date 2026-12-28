package com.nucleolab.gametest;

import com.nucleolab.fusion.TokamakControllerBlock;
import com.nucleolab.fusion.TokamakControllerBlockEntity;
import com.nucleolab.fusion.TokamakStructure;
import com.nucleolab.guide.Experiment;
import com.nucleolab.physics.fusion.FusionFuel;
import com.nucleolab.physics.fusion.TokamakConfig;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.DoseCalculator;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.RadiationField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.fusion.FusionContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class TokamakGameTests {
    private static final BlockPos PANEL = new BlockPos(8, 2, 6);

    private static LabTestPlayer observer(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        player.setYRot(0);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(PANEL.north(4).below())));
        return player;
    }

    // Restrict the sample to this vessel so parallel GameTests cannot add their own sources.
    private static double neutrons(GameTestHelper h, TokamakControllerBlockEntity core) {
        var level = h.getLevel();
        var sensor = RadiationField.center(core.getBlockPos().north(2));
        var sources = RadiationField.sources(level, sensor, 4);
        h.assertTrue(sources.size() == 1 && sources.getFirst().position().equals(RadiationField.center(core.center())),
                "No unique plasma source at the vessel center");
        return DoseCalculator.total(sources, sensor, (x,y,z) -> RadiationField.material(level,x,y,z)).neutron()
                - DoseBreakdown.BACKGROUND.neutron();
    }

    @GameTest(template = "lab", timeoutTicks = 860)
    public static void demoBreakevenBreedingQuenchAndHeliumPulse(GameTestHelper h) {
        var world = h.getLevel();
        var player = observer(h);
        h.assertTrue(run(player, "demo tokamak") == 1, "Tokamak command failed");
        TokamakControllerBlockEntity core = h.getBlockEntity(PANEL);
        BarrelBlockEntity barrel = h.getBlockEntity(PANEL.east(4).north());
        SignBlockEntity sign = h.getBlockEntity(PANEL.west(4).north());
        var buffer = world.getCapability(Capabilities.EnergyStorage.BLOCK, core.getBlockPos().below(), Direction.UP);
        h.assertTrue(core.inspect().equals(TokamakConfig.COMPLETE) && buffer != null && buffer.getEnergyStored() > 0
                && barrel.getItem(2).is(DEUTERIUM.get()) && barrel.getItem(4).is(HELIUM3.get())
                && sign.getFrontText().hasGlowingText(), "Incomplete demo supplies");
        int initial = buffer.getEnergyStored();
        var menu = player.inspect(core);
        h.assertTrue(menu.clickMenuButton(player, 5) && !menu.clickMenuButton(player, 0), "Start and lock the fuel");
        h.runAfterDelay(5, () -> h.assertTrue(buffer.getEnergyStored() < initial && !earned(player, Experiment.TOKAMAK)
                && core.inventory().getStackInSlot(0).isEmpty(), "Startup must cost FE and reactants"));
        h.runAfterDelay(180, () -> {
            menu.broadcastChanges();
            h.assertTrue(core.state().gainQ() > 1 && core.sustainedTicks() == 100 && menu.value(11) > 0
                    && buffer.getEnergyStored() > initial && earned(player, Experiment.TOKAMAK), "No net FE / observation");
            var before = core.state();
            var tag = core.saveWithFullMetadata(world.registryAccess());
            core.loadWithComponents(tag, world.registryAccess());
            h.assertTrue(before.equals(core.state()) && core.saveWithFullMetadata(world.registryAccess()).equals(tag),
                    "Pulse state changed across reload");
        });
        h.runAfterDelay(570, () -> {
            h.assertTrue(core.inventory().extractItem(2, 1, false).is(TRITIUM.get()), "Blanket did not breed a cell");
            double dt = neutrons(h, core);
            int bred = menu.value(13);
            h.setBlock(PANEL.north(), RadiationContent.PARAFFIN.get());
            h.assertTrue(dt > 0 && neutrons(h, core) < dt * .3, "External moderator did not shield fast neutrons");
            h.setBlock(PANEL.north(), Blocks.AIR);
            h.setBlock(PANEL.south().above(), Blocks.AIR);
            h.runAfterDelay(4, () -> {
                h.assertTrue(core.state().disruptionLatched() && core.state().statusCode().equals("vacuum")
                        && core.state().fusionPowerMW() == 0 && core.emission().isEmpty() && core.state().plasmaGlow() > 0
                        && !menu.clickMenuButton(player, 6), "Breach must latch, stop immediately and fade");
                h.setBlock(PANEL.south().above(), WINDOW.get());
            });
            h.runAfterDelay(62, () -> {
                h.assertTrue(core.state().disruptionLatched() && core.state().plasmaGlow() == 0
                        && !menu.clickMenuButton(player, 5) && menu.clickMenuButton(player, 6), "Unsafe automatic restart");
                h.assertTrue(menu.clickMenuButton(player, 0) && !menu.clickMenuButton(player, 5), "No free He-3");
                core.inventory().insertItem(0, barrel.removeItem(2, 1), false);
                core.inventory().insertItem(1, barrel.removeItem(4, 1), false);
                for (int i = 0; i < 5; i++) menu.clickMenuButton(player, 2);
                for (int i = 0; i < 7; i++) menu.clickMenuButton(player, 4);
                h.assertTrue(menu.clickMenuButton(player, 5), "Restart after repair");
            });
            h.runAfterDelay(245, () -> {
                double he = neutrons(h, core);
                h.assertTrue(core.fuel() == FusionFuel.D_HE3 && core.state().breakeven() && core.state().temperatureKeV() > 50
                        && he > 0 && he < dt / 100, "Expected a small residual D-D signal, DT=" + dt + " He=" + he);
                h.assertTrue(menu.value(13) == bred && core.inventory().getStackInSlot(2).isEmpty(),
                        "The D-He3 pulse must preserve partial breeding without producing more tritium");
                h.assertTrue(menu.clickMenuButton(player, 5) && core.emission().isEmpty(), "Stop must end emission");
                player.close();
                h.succeed();
            });
        });
    }

    @GameTest(template = "lab")
    public static void rotatedColdStartAndLostCryogen(GameTestHelper h) {
        var front = Direction.EAST;
        for (int y = 0; y < 3; y++) for (var part : TokamakStructure.layer(y)) {
            var pos = TokamakStructure.at(PANEL, front, part.x(), y, part.z());
            var state = part.block().defaultBlockState();
            if (pos.equals(PANEL)) state = state.setValue(TokamakControllerBlock.FACING, front);
            h.setBlock(pos, state);
        }
        TokamakControllerBlockEntity core = h.getBlockEntity(PANEL);
        var socket = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, core.getBlockPos(), front);
        var player = observer(h);
        var menu = player.inspect(core);
        h.assertTrue(core.inspect().ready() && socket != null && socket.canReceive() && socket.canExtract()
                && !menu.clickMenuButton(player, 5), "Empty reactor should not start");
        core.inventory().insertItem(0, DEUTERIUM.toStack(), false);
        core.inventory().insertItem(1, TRITIUM.toStack(), false);
        h.assertTrue(menu.clickMenuButton(player, 5), "Initiate cold pulse");
        h.runAfterDelay(3, () -> {
            h.assertTrue(core.state().inputPowerMW() == 0 && core.inventory().getStackInSlot(1).is(TRITIUM.get())
                    && socket.receiveEnergy(512, false) == 512 && menu.clickMenuButton(player, 5), "Loss of FE wasted fuel");
        });
        var ice = TokamakStructure.at(PANEL, front, 2, 0, 2);
        h.runAfterDelay(10, () -> {
            h.assertTrue(core.state().temperatureKeV() > 0, "Controller never drew energy");
            h.setBlock(ice, Blocks.AIR);
        });
        h.runAfterDelay(14, () -> {
            h.assertTrue(core.state().disruptionLatched() && core.state().statusCode().equals("cryo")
                    && core.state().confinementTimeS() == 0, "Missing ice did not quench");
            h.setBlock(ice, Blocks.PACKED_ICE);
            h.assertTrue(core.inspect().ready() && menu.clickMenuButton(player, 6), "Packed ice not recognized");
            player.close();
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void obstructedVacuumPreservesClearing(GameTestHelper h) {
        try (var player = observer(h)) {
            var obstacle = PANEL.south(3).west();
            h.setBlock(obstacle, Blocks.OBSIDIAN);
            h.assertTrue(run(player, "demo tokamak") == 0, "Demo ignored an occupied plasma cell");
            h.assertBlockPresent(Blocks.OBSIDIAN, obstacle);
            h.assertBlockPresent(Blocks.AIR, PANEL);
            h.assertBlockPresent(Blocks.AIR, PANEL.east(4).north());
            h.succeed();
        }
    }
}
