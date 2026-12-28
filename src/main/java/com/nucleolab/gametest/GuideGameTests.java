package com.nucleolab.gametest;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.radiation.Vec3d;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.reactor.PoolBlueprint;
import com.nucleolab.reactor.PoolReactorControllerBlock;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolStructure;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.sample.NuclideAnalyzerBlockEntity;
import com.nucleolab.sample.NuclideAnalyzerMenu;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.guide.Experiment.*;
import static com.nucleolab.guide.GuideContent.DISCOVERY;
import static com.nucleolab.power.PowerContent.*;
import static com.nucleolab.radiation.RadiationContent.*;
import static com.nucleolab.sample.SampleContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class GuideGameTests {
    @GameTest(template = "lab")
    public static void blueprintMatchesValidatorAndHeatLoop(GameTestHelper h) {
        for (var facing : Direction.Plane.HORIZONTAL) {
            var anchor = PoolFixture.PANEL;
            for (int page = 0; page <= 3; page++) {
                for (var part : PoolBlueprint.layer(page)) {
                    var pos = PoolStructure.at(anchor, facing, 3, part.x(), part.y(), part.z());
                    var state = part.block().defaultBlockState();
                    if (part.block() == ReactorContent.CONTROLLER.get()) {
                        h.assertTrue(pos.equals(anchor), "Wrong front rim");
                        state = state.setValue(PoolReactorControllerBlock.FACING, facing);
                    }
                    h.setBlock(pos, state);
                }
            }
            PoolReactorControllerBlockEntity core = h.getBlockEntity(anchor);
            h.assertTrue(core.inspect().valid() && core.structure().grid().equals(PoolStructure.REFERENCE),
                    "Invalid blueprint from " + facing);
            var heat = core.getBlockPos().relative(facing);
            var tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, heat, null);
            h.assertTrue(tank != null && tank.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE) == 1000,
                    "Exchanger does not fit");
            core.setInsertion(0.05);
            core.advance(90);
            core.advance(0.25);
            h.assertTrue(core.fePerTick() > 0 && core.state().inTeachingBand(), "Instructions did not generate FE");
            for (int page = 3; page >= 0; page--) for (var part : PoolBlueprint.layer(page)) {
                h.setBlock(PoolStructure.at(anchor, facing, 3, part.x(), part.y(), part.z()), Blocks.AIR);
            }
        }
        h.succeed();
    }

    static boolean earned(LabTestPlayer player, Experiment experiment) {
        var holder = player.server.getAdvancements().get(experiment.advancement());
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone()
                && player.getData(DISCOVERY).completed(experiment)
                && player.getData(DISCOVERY).unlockedArticles().contains(experiment.article);
    }

    @GameTest(template = "lab")
    public static void meterChecksTheInterveningShield(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var pos = new BlockPos(4, 3, 5);
            var absolute = h.absolutePos(pos);
            var quiet = RadiationField.center(absolute.above(60));
            player.setPos(quiet.x(), quiet.y() - 1, quiet.z());
            RadiationField.measure(player, quiet);
            h.assertTrue(!earned(player, BACKGROUND), "Missing meter earned the background experiment");
            player.setItemInHand(InteractionHand.MAIN_HAND, GEIGER.toStack());
            RadiationField.measure(player, quiet);
            h.assertTrue(earned(player, BACKGROUND), "Background not recorded");
            Vec3d near = RadiationField.center(absolute.east(4));
            player.setPos(near.x(), near.y() - 1, near.z());
            h.setBlock(pos, ALPHA.get());
            h.setBlock(pos.east(2).north(), Blocks.OAK_PLANKS);
            RadiationField.measure(player, near);
            h.setBlock(pos, BETA.get());
            h.setBlock(pos.east(2), Blocks.GLASS);
            RadiationField.measure(player, near);
            h.setBlock(pos, GAMMA.get());
            h.setBlock(pos.east(2), LEAD.get());
            RadiationField.measure(player, near);
            h.assertTrue(!earned(player, SHIELDING), "Wood beside the ray counted");
            h.setBlock(pos, ALPHA.get());
            h.setBlock(pos.east(2), Blocks.OAK_PLANKS);
            RadiationField.measure(player, near);
            h.assertTrue(earned(player, SHIELDING), "Correct three rays not recorded");
            var holder = player.server.getAdvancements().get(SHIELDING.advancement());
            h.assertTrue(player.getAdvancements().revoke(holder, "alpha_wood"), "Revoke failed");
            h.assertTrue(!player.getData(DISCOVERY).completed(SHIELDING)
                    && !player.getData(DISCOVERY).unlockedArticles().contains(SHIELDING.article),
                    "Revoke left stale records");
            h.succeed();
        }
    }

    @GameTest(template = "lab")
    public static void sampleProgressSurvivesPlayerSave(GameTestHelper h) {
        var pos = new BlockPos(6, 4, 7);
        h.setBlock(pos, ANALYZER.get());
        NuclideAnalyzerBlockEntity analyzer = h.getBlockEntity(pos);
        var player = new LabTestPlayer(h.getLevel());
        player.setPos(h.absolutePos(pos).getCenter().add(1, 0, 0));
        analyzer.samples().insertItem(0, sample("tc99m"), false);
        var menu = new NuclideAnalyzerMenu(4, player.getInventory(), analyzer.getBlockPos());
        player.containerMenu = menu;
        h.assertTrue(menu.clickMenuButton(player, 0) && earned(player, CHART), "Analysis not recorded");
        h.assertTrue(!earned(player, HALF_LIFE), "Fresh sample counted as daughter");
        var stack = analyzer.samples().extractItem(0, 1, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        h.runAfterDelay(25, () -> {
            try (player; var restored = new LabTestPlayer(h.getLevel())) {
                stack.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
                h.assertTrue(earned(player, HALF_LIFE), "Decayed sample not recorded");
                var expected = new PlayerDiscoveryData(Set.of("tc99m"), Set.of(CHART.id, HALF_LIFE.id),
                        Set.of(CHART.article, HALF_LIFE.article));
                h.assertTrue(expected.equals(player.getData(DISCOVERY)), "Wrong attachment before reload");
                var tag = player.saveWithoutId(new CompoundTag());
                restored.load(tag);
                h.assertTrue(expected.equals(restored.getData(DISCOVERY)), "Discovery attachment lost on player reload");
                h.succeed();
            }
        });
    }

    @GameTest(template = "lab", timeoutTicks = 200)
    public static void sustainedCriticalityUsesContinuousServerTime(GameTestHelper h) {
        var core = PoolFixture.standard(h);
        var panel = PoolFixture.PANEL;
        h.setBlock(panel.north(), EXCHANGER.get());
        h.setBlock(panel.north(2), TURBINE.get());
        var tank = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(panel.north()), null);
        tank.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE);
        core.setInsertion(0.05);
        core.advance(260);
        h.assertTrue(core.criticalTicks() == 0, "Accelerated simulation awarded real observation time");
        h.runAfterDelay(30, () -> {
            try (var early = new LabTestPlayer(h.getLevel())) {
                early.setPos(core.getBlockPos().getCenter().add(1, 1, 0));
                GuideProgress.observeReactor(early, core);
                h.assertTrue(earned(early, POWER) && !earned(early, CRITICALITY), "Wrong first FE or early criticality");
                h.assertTrue(core.criticalTicks() > 0, "Missing sustained operation");
                core.scram();
                h.assertTrue(core.criticalTicks() == 0 && core.reset() && core.setInsertion(0.05), "Trip did not reset observation");
            }
        });
        h.runAfterDelay(110, () -> h.assertTrue(core.criticalTicks() < 100, "Time across trips was combined"));
        h.runAfterDelay(145, () -> {
            try (var observer = new LabTestPlayer(h.getLevel())) {
                observer.setPos(core.getBlockPos().getCenter().add(18, 0, 0));
                GuideProgress.observeReactor(observer, core);
                h.assertTrue(!earned(observer, CRITICALITY), "Remote experiment completed");
                observer.setPos(core.getBlockPos().getCenter().add(1, 1, 0));
                GuideProgress.observeReactor(observer, core);
                h.assertTrue(earned(observer, CRITICALITY) && earned(observer, POWER), "Continuous criticality or FE not observed");
                h.succeed();
            }
        });
    }
}
