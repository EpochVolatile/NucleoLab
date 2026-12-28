package com.nucleolab.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.NucleoLab;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolReactorMenu;
import com.nucleolab.reactor.ReactorControlActionPayload;
import com.nucleolab.sample.NuclideAnalyzerBlockEntity;
import com.nucleolab.sample.NuclideAnalyzerMenu;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.guide.Experiment.*;
import static com.nucleolab.guide.GuideContent.DISCOVERY;
import static com.nucleolab.radiation.RadiationContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class EndToEndMvpGameTests {
    private static final List<String> COMMANDS = List.of("demo shielding_lab", "demo pool_reactor",
            "demo nuclear_apps", "demo cloud_chamber", "demo particle_lab", "demo fuel_cycle",
            "discovery unlock_all", "discovery reset");

    private static int execute(LabTestPlayer player, String args, int permission) throws CommandSyntaxException {
        var source = player.createCommandSourceStack().withPermission(permission).withSuppressedOutput();
        return player.server.getCommands().getDispatcher().execute("nucleolab " + args, source);
    }

    static int run(LabTestPlayer player, String args) {
        try {
            return execute(player, args, 2);
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException("Command failed " + args, e);
        }
    }

    @GameTest(template = "lab")
    public static void permissionPlacementAndNotebookCommands(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var origin = h.absolutePos(new BlockPos(8, 2, 3));
            player.setPos(Vec3.atBottomCenterOf(origin));
            player.setYRot(0);
            for (String command : COMMANDS) {
                boolean denied = false;
                try { execute(player, command, 1); }
                catch (CommandSyntaxException expected) { denied = true; }
                h.assertTrue(denied, "Non-operator could invoke " + command);
            }
            var obstruction = origin.south(4).above(2);
            h.getLevel().setBlockAndUpdate(obstruction, Blocks.CHEST.defaultBlockState());
            var chest = h.getLevel().getBlockEntity(obstruction);
            h.assertTrue(run(player, "demo pool_reactor") == 0 && run(player, "demo shielding_lab") == 0,
                    "An obstructed demo succeeded");
            h.assertTrue(chest != null && chest == h.getLevel().getBlockEntity(obstruction)
                    && h.getLevel().isEmptyBlock(origin.south(4)) && h.getLevel().isEmptyBlock(origin.south(6).east(4)),
                    "An obstructed demo overwrote the chest or left a partial structure");
            var recipe = player.server.getAdvancements().get(NucleoLab.id("recipes/misc/lab_notebook"));
            h.assertTrue(recipe != null && player.getAdvancements().award(recipe, "ingredients"), "Missing notebook recipe");
            h.assertTrue(run(player, "discovery unlock_all") == 1, "Unlock command rejected");
            var data = player.getData(DISCOVERY);
            h.assertTrue(data.discoveredNuclides().size() == NuclideRegistry.core().size()
                    && data.completedExperiments().size() == Experiment.values().length
                    && data.unlockedArticles().size() == Experiment.values().length, "Incomplete operator unlock");
            for (var experiment : Experiment.values()) h.assertTrue(earned(player, experiment), "Missing " + experiment.id);
            var packet = player.lastDiscoveryPacket();
            h.assertTrue(packet != null && packet.data().equals(data) && packet.shields() == 7, "Unlock not synchronized");
            var first = player.flushAdvancements();
            h.assertTrue(first != null && first.getProgress().get(GuideContent.FIELD_NOTES).isDone(), "Missing notebook tab");
            h.assertTrue(run(player, "discovery reset") == 1, "Reset rejected");
            h.assertTrue(player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()), "Reset left discoveries");
            packet = player.lastDiscoveryPacket();
            h.assertTrue(packet.data().equals(PlayerDiscoveryData.empty()) && packet.shields() == 0, "Reset not synchronized");
            h.assertTrue(player.getAdvancements().getOrStartProgress(recipe).isDone(), "Reset erased a recipe");
            var reset = player.flushAdvancements();
            h.assertTrue(reset != null && reset != first && !reset.getRemoved().contains(GuideContent.FIELD_NOTES),
                    "Reset removed the notebook tab");
            for (var exp : Experiment.values()) {
                var goal = reset.getProgress().get(exp.advancement());
                h.assertTrue(goal != null && !goal.hasProgress() && !reset.getRemoved().contains(exp.advancement()),
                        "Reset should leave an empty, visible goal for " + exp.id);
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, GEIGER.toStack());
            player.setPos(Vec3.atBottomCenterOf(origin.above(60)));
            RadiationField.tick(new PlayerTickEvent.Post(player));
            h.assertTrue(earned(player, BACKGROUND) && player.getData(DISCOVERY).completedExperiments().size() == 1,
                    "Cannot restart from an empty notebook");
            h.succeed();
        }
    }

    @GameTest(template = "lab", timeoutTicks = 210)
    public static void measureIdentifyGenerateAndShutDown(GameTestHelper h) {
        var level = h.getLevel();
        var player = new LabTestPlayer(level);
        var start = h.absolutePos(new BlockPos(8, 2, 2));
        player.setYRot(0);
        player.setPos(Vec3.atBottomCenterOf(start));
        h.assertTrue(run(player, "demo shielding_lab") == 1, "Shielding lab command failed");
        var supplies = start.south(4).east(6);
        var barrel = (BarrelBlockEntity) level.getBlockEntity(supplies);
        h.assertTrue(barrel != null && barrel.getItem(0).is(GEIGER.get()) && barrel.getItem(1).is(DOSIMETER.get())
                && barrel.getItem(2).is(GuideContent.NOTEBOOK.get()), "Missing instruments");
        player.setItemInHand(InteractionHand.MAIN_HAND, barrel.removeItem(0, 1));
        player.setPos(Vec3.atBottomCenterOf(start.above(60)));
        RadiationField.tick(new PlayerTickEvent.Post(player));
        h.assertTrue(earned(player, BACKGROUND), "Background observation failed");
        int mask = 0;
        for (int i = 0; i < 3; i++) {
            int lane = 4 * (1 - i);
            var pos = start.south(2).east(lane);
            var sign = level.getBlockEntity(pos.south(2).above(2));
            h.assertTrue(sign instanceof SignBlockEntity label && label.getFrontText().hasGlowingText()
                    && label.getBackText().hasGlowingText() && label.getFrontText().getMessage(1, false)
                    .getString().equals(List.of("α", "β", "γ").get(i)), "Missing lane label " + i);
            player.setPos(Vec3.atBottomCenterOf(pos));
            RadiationField.tick(new PlayerTickEvent.Post(player));
            mask |= 1 << i;
            h.assertTrue(player.lastDiscoveryPacket().shields() == mask, "Wrong shields in lane " + i);
        }
        h.assertTrue(earned(player, SHIELDING), "Shielding incomplete");
        var analyzer = (NuclideAnalyzerBlockEntity) level.getBlockEntity(supplies.above());
        player.setPos(Vec3.atBottomCenterOf(supplies.north()));
        h.assertTrue(analyzer.samples().insertItem(0, barrel.removeItem(4, 1), false).isEmpty(), "Sample rejected");
        var menu = new NuclideAnalyzerMenu(1, player.getInventory(), analyzer.getBlockPos());
        player.containerMenu = menu;
        h.assertTrue(menu.clickMenuButton(player, 0) && earned(player, CHART), "Identify failed");
        var sample = analyzer.samples().extractItem(0, 1, false);
        player.containerMenu = player.inventoryMenu;
        player.setItemInHand(InteractionHand.MAIN_HAND, sample);
        h.runAfterDelay(25, () -> {
            sample.use(level, player, InteractionHand.MAIN_HAND);
            var mixture = sample.get(SampleContent.COMPONENT.get());
            h.assertTrue(earned(player, HALF_LIFE) && mixture.leadingDaughter().orElseThrow().equals("tc99"),
                    "Failed to observe growing Tc-99");
            var origin = h.absolutePos(new BlockPos(8, 2, 15));
            player.setYRot(180);
            player.setPos(Vec3.atBottomCenterOf(origin));
            h.assertTrue(run(player, "demo pool_reactor") == 1, "Pool command failed");
            var panel = origin.north(4).above(2);
            var core = (PoolReactorControllerBlockEntity) level.getBlockEntity(panel);
            h.assertTrue(core.assembled() && core.structure().size() == 3 && core.state().inTeachingBand(), "Pool not operational");
            player.setNoGravity(true);
            level.addNewPlayer(player);
            h.runAfterDelay(115, () -> {
                try (player) {
                    for (var exp : Experiment.stageOne()) h.assertTrue(earned(player, exp), "Missing " + exp.id);
                    var bufferPos = panel.south().west(2);
                    var storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, bufferPos, Direction.EAST);
                    h.assertTrue(storage != null && storage.getEnergyStored() > 0 && storage.canReceive() && storage.canExtract(),
                            "Turbine did not fill an accessible buffer");
                    int stored = storage.getEnergyStored();
                    h.assertTrue(storage.extractEnergy(50, true) == 50 && storage.getEnergyStored() == stored, "Simulation mutated buffer");
                    var original = (EnergyBufferBlock.Entity) level.getBlockEntity(bufferPos);
                    var restored = new EnergyBufferBlock.Entity(bufferPos, original.getBlockState());
                    restored.loadWithComponents(original.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
                    h.assertTrue(restored.storage().getEnergyStored() == stored, "Buffer lost energy across save");
                    player.containerMenu = new PoolReactorMenu(2, player.getInventory(), panel);
                    var stop = new ReactorControlActionPayload(panel, 2, ReactorControlActionPayload.Action.SCRAM);
                    h.assertTrue(stop.apply(player) && core.state().scramActive() && core.fePerTick() == 0,
                            "Failed to shut down from console");
                    h.assertTrue(storage.extractEnergy(50, false) == 50 && storage.getEnergyStored() == stored - 50,
                            "Stored FE not usable after shutdown");
                    var book = barrel.removeItem(2, 1);
                    player.setItemInHand(InteractionHand.MAIN_HAND, book);
                    book.use(level, player, InteractionHand.MAIN_HAND);
                    var last = player.lastDiscoveryPacket();
                    h.assertTrue(last.open() && last.data().equals(player.getData(DISCOVERY))
                            && last.data().completedExperiments().size() == 6, "Notebook missed a result");
                    h.succeed();
                } finally {
                    level.removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
                }
            });
        });
    }
}
