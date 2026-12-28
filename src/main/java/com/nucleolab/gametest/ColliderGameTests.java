package com.nucleolab.gametest;

import com.nucleolab.collider.ColliderControllerBlock;
import com.nucleolab.collider.ColliderControllerBlockEntity;
import com.nucleolab.collider.ColliderStructure;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.collider.EnergyTier;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.collider.StandardModelParticle.Signature;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.collider.ColliderContent.*;
import static com.nucleolab.collider.ColliderControllerBlockEntity.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.guide.GuideContent.DISCOVERY;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ColliderGameTests {
    private static final BlockPos PANEL = new BlockPos(8, 2, 5);

    @GameTest(template = "lab", timeoutTicks = 490)
    public static void poweredDemoAllTiersFourSignaturesAndFullWall(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        player.setYRot(0);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(PANEL.north(3).below())));
        h.assertTrue(run(player, "demo collider_lab") == 1, "Collider demo failed");
        ColliderControllerBlockEntity core = h.getBlockEntity(PANEL);
        h.assertTrue(core.inspect(), "Incomplete demo ring");
        var display = h.absolutePos(PANEL.west(3));
        var state = h.getLevel().getBlockState(display);
        h.assertTrue(state.is(DISPLAY.get()) && state.useWithoutItem(h.getLevel(), player,
                new BlockHitResult(display.getCenter(), Direction.NORTH, display, false)).consumesAction()
                && player.lastDiscoveryPacket().open() && player.lastDiscoveryPacket().standardModel()
                && player.getData(DISCOVERY).standardModel().isEmpty(), "Wall must open directly without granting cards");
        var menu = player.inspect(core);
        h.runAfterDelay(12, () -> next(h, player, core, menu, 0, EnumSet.noneOf(Signature.class)));
    }

    private static void next(GameTestHelper h, LabTestPlayer player, ColliderControllerBlockEntity core,
                             MachineMenu menu, int shot, Set<Signature> seen) {
        int tier = Math.min(shot, EnergyTier.TOP.ordinal());
        if (core.tier().ordinal() != tier) h.assertTrue(menu.clickMenuButton(player, tier), "Tier selection failed");
        int before = core.input().getEnergyStored();
        h.assertTrue(menu.clickMenuButton(player, FIRE) && core.phase() == FIRING
                && before - core.input().getEnergyStored() == core.tier().costFe
                && !menu.clickMenuButton(player, IDENTIFY) && !menu.clickMenuButton(player, FIRE), "Invalid shot cost or timing");
        h.runAfterDelay(FLIGHT_TICKS + 2, () -> {
            var event = core.event();
            h.assertTrue(core.phase() == PENDING && event.tier() == EnergyTier.ALL.get(tier)
                    && core.tier().allows(event.target()) && menu.value(9) == -1, "Premature identity or wrong tier");
            int slot = event.choices().indexOf(event.target());
            h.assertTrue(menu.value(5 + slot) == event.target().ordinal() && menu.clickMenuButton(player, IDENTIFY + slot)
                    && core.phase() == CORRECT && !menu.clickMenuButton(player, IDENTIFY + slot), "One correct answer per event");
            var data = player.getData(DISCOVERY);
            h.assertTrue(data.standardModel().contains(event.target().id()) && player.lastDiscoveryPacket().data().equals(data),
                    "Notebook missed " + event.target());
            seen.add(event.target().signature);
            boolean four = seen.containsAll(Set.of(Signature.TRACK, Signature.ECAL, Signature.JET, Signature.MISSING));
            h.assertTrue(earned(player, Experiment.DETECTORS) == four, "Signature lesson ignored a required channel");
            h.assertTrue(earned(player, Experiment.HIGGS) == data.standardModel().contains("higgs_boson"), "Higgs credit mismatch");
            if (shot < EnergyTier.TOP.ordinal() + 16) {
                next(h, player, core, menu, shot + 1, seen);
                return;
            }
            var all = Set.copyOf(StandardModelParticle.IDS);
            h.assertTrue(data.standardModel().equals(all) && four && earned(player, Experiment.HIGGS), "Incomplete wall");
            checkSave(h, player);
            h.assertTrue(run(player, "discovery reset") == 1 && player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()),
                    "Reset missed the wall");
            checkSave(h, player);
            h.assertTrue(run(player, "discovery unlock_all") == 1 && player.getData(DISCOVERY).standardModel().equals(all)
                    && player.getData(DISCOVERY).completedExperiments().size() == Experiment.values().length, "Operator unlock missed cards");
            checkSave(h, player);
            player.close();
            h.succeed();
        });
    }

    private static void checkSave(GameTestHelper h, LabTestPlayer player) {
        try (var copy = new LabTestPlayer(h.getLevel())) {
            copy.load(player.saveWithoutId(new CompoundTag()));
            h.assertTrue(copy.getData(DISCOVERY).equals(player.getData(DISCOVERY)), "Discovery changed on reload");
        }
    }

    private static ColliderControllerBlockEntity assemble(GameTestHelper h) {
        for (var part : ColliderStructure.layer()) {
            var pos = ColliderStructure.at(PANEL, Direction.WEST, part);
            var state = part.block().defaultBlockState();
            if (pos.equals(PANEL)) state = state.setValue(ColliderControllerBlock.FACING, Direction.WEST);
            h.setBlock(pos, state);
        }
        return h.getBlockEntity(PANEL);
    }

    @GameTest(template = "lab")
    public static void noFreeCollisionWrongAnswerStaysWrongAfterReload(GameTestHelper h) {
        var core = assemble(h);
        var world = h.getLevel();
        var player = new LabTestPlayer(world);
        var menu = player.inspect(core);
        var input = world.getCapability(Capabilities.EnergyStorage.BLOCK, core.getBlockPos(), Direction.UP);
        h.assertTrue(core.inspect() && input != null && input.canReceive() && !input.canExtract()
                && !menu.clickMenuButton(player, FIRE), "Unpowered ring fired");
        input.receiveEnergy(512, false);
        h.setBlock(PANEL.south(), Blocks.AIR);
        h.assertTrue(!menu.clickMenuButton(player, FIRE) && input.getEnergyStored() == 512, "Open loop spent energy");
        h.setBlock(PANEL.south(), PIPE.get());
        h.assertTrue(!menu.clickMenuButton(player, 50) && menu.clickMenuButton(player, FIRE), "Button range or launch");
        h.runAfterDelay(21, () -> {
            var event = core.event();
            int slot = event.choices().indexOf(event.target());
            var lookup = world.registryAccess();
            var tag = core.saveWithFullMetadata(lookup);
            core.loadWithComponents(tag, lookup);
            h.assertTrue(event.equals(core.event()) && core.phase() == PENDING, "Unanswered sample changed on reload");
            h.assertTrue(menu.clickMenuButton(player, IDENTIFY + (slot + 1) % 3) && core.phase() == WRONG
                    && menu.value(9) == slot, "Wrong answer did not reveal feedback");
            core.loadWithComponents(core.saveWithFullMetadata(lookup), lookup);
            h.assertTrue(!menu.clickMenuButton(player, IDENTIFY + slot) && core.phase() == WRONG
                    && player.getData(DISCOVERY).standardModel().isEmpty(), "Retried a failed event after reload");
            player.close();
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void interruptingTheBeamInvalidatesTheShot(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        var core = assemble(h);
        var menu = player.inspect(core);
        core.input().receiveEnergy(512, false);
        h.assertTrue(menu.clickMenuButton(player, FIRE), "Failed to start");
        h.setBlock(PANEL.east(2), Blocks.AIR);
        h.runAfterDelay(4, () -> {
            h.setBlock(PANEL.east(2), DETECTOR.get());
            h.assertTrue(core.inspect() && core.phase() == EMPTY && core.event() == null
                    && !menu.clickMenuButton(player, IDENTIFY), "Broken ring still delivered an event");
            player.close();
            h.succeed();
        });
    }
}
