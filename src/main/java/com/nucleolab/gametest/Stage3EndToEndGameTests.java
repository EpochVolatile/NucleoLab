package com.nucleolab.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nucleolab.apps.GammaIrradiatorBlockEntity;
import com.nucleolab.apps.MedicalGeneratorBlockEntity;
import com.nucleolab.apps.RtgBlockEntity;
import com.nucleolab.collider.ColliderContent;
import com.nucleolab.collider.ColliderControllerBlockEntity;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fuel.GasCentrifugeBlockEntity;
import com.nucleolab.fuel.SpentFuelAssemblyItem;
import com.nucleolab.fuel.SpentFuelRackBlockEntity;
import com.nucleolab.fuel.VitrificationKilnBlockEntity;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusion.TokamakControllerBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.particle.CloudChamberBlockEntity;
import com.nucleolab.particle.CyclotronBlockEntity;
import com.nucleolab.particle.RutherfordBenchBlockEntity;
import com.nucleolab.physics.particle.CyclotronModel.Ion;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.sample.NuclideAnalyzerBlockEntity;
import com.nucleolab.sample.NuclideAnalyzerMenu;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import java.util.Set;
import net.minecraft.commands.CommandSource;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.collider.ColliderControllerBlockEntity.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.gametest.ParticleLabGameTests.tune;
import static com.nucleolab.guide.Experiment.*;
import static com.nucleolab.guide.GuideContent.DISCOVERY;
import static com.nucleolab.radiation.RadiationContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class Stage3EndToEndGameTests {
    private static BlockPos at(int right, int up, int ahead) {
        return new BlockPos(21 - right, 1 + up, 1 + ahead);
    }

    private static void arrive(GameTestHelper h, LabTestPlayer player) {
        player.setYRot(0);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(at(0, 0, 0))));
    }

    @GameTest(template = "campus", batch = "classroom", timeoutTicks = 680)
    public static void allSeventeenAtOneCampusWithoutUnlock(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        arrive(h, player);
        h.assertTrue(run(player, "classroom") == 1, "Could not build the classroom");
        h.assertTrue(player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()), "Campus granted free progress");
        ChestBlockEntity chest = h.getBlockEntity(at(2, 1, 4));
        h.assertTrue(chest.getItem(0).is(GuideContent.NOTEBOOK.get()) && chest.getItem(1).is(GEIGER.get())
                && chest.getItem(2).is(DOSIMETER.get()) && chest.getItem(3).is(HOOD.get()) && chest.getItem(4).is(COAT.get())
                && chest.getItem(5).is(PANTS.get()) && chest.getItem(6).is(SHOES.get())
                && chest.getItem(7).get(SampleContent.COMPONENT.get()).identified()
                && chest.getItem(8).get(SampleContent.COMPONENT.get()).identified()
                && chest.getItem(11).is(FusionContent.HELIUM3.get()) && chest.getItem(18).is(ColliderContent.PIPE.get().asItem()),
                "Incomplete starter kit");
        for (int z : List.of(7, 15, 23, 31)) for (int x : List.of(-3, 3)) {
            SignBlockEntity label = h.getBlockEntity(at(x, 3, z));
            var face = label.getFrontText();
            h.assertTrue(face.hasGlowingText() && label.getBackText().hasGlowingText()
                    && face.getMessage(1, false).getString().matches("[0-9]{2}.*[A-Za-z].*")
                    && face.getMessage(2, false).getString().codePoints().anyMatch(Character::isIdeographic),
                    "Missing glowing bilingual station label");
        }
        for (int z = 3; z <= 30; z++) for (int y = 1; y <= 2; y++) h.assertBlockPresent(Blocks.AIR, at(0, y, z));
        measureAndIdentify(h, player, chest);
        PoolReactorControllerBlockEntity pool = h.getBlockEntity(at(-10, 3, 15));
        EnergyBufferBlock.Entity buffer = h.getBlockEntity(at(-12, 3, 14));
        h.assertTrue(pool.assembled() && pool.state().inTeachingBand() && !pool.xenonEnabled(), "Cold or changed pool");
        MedicalGeneratorBlockEntity medical = h.getBlockEntity(at(7, 2, 15));
        GammaIrradiatorBlockEntity irradiator = h.getBlockEntity(at(9, 2, 15));
        RtgBlockEntity pu = h.getBlockEntity(at(11, 2, 15)), sr = h.getBlockEntity(at(13, 2, 15));
        CyclotronBlockEntity beam = h.getBlockEntity(at(-14, 2, 23));
        CloudChamberBlockEntity chamber = h.getBlockEntity(at(-10, 2, 23));
        RutherfordBenchBlockEntity bench = h.getBlockEntity(at(-6, 2, 23));
        GasCentrifugeBlockEntity centrifuge = h.getBlockEntity(at(7, 2, 23));
        SpentFuelRackBlockEntity rack = h.getBlockEntity(at(10, 2, 25));
        VitrificationKilnBlockEntity kiln = h.getBlockEntity(at(13, 2, 23));
        TokamakControllerBlockEntity tokamak = h.getBlockEntity(at(-10, 2, 30));
        ColliderControllerBlockEntity ring = h.getBlockEntity(at(10, 2, 31));
        h.assertBlockPresent(ColliderContent.DISPLAY.get(), at(6, 2, 31));
        h.assertTrue(rack.submerged() && !SpentFuelAssemblyItem.cooled(rack.inventory().getStackInSlot(0)), "Dry rack");
        h.assertTrue(player.inspect(irradiator).clickMenuButton(player, 0), "Cannot start exposure");
        h.assertTrue(player.inspect(bench).clickMenuButton(player, 0), "Cannot fire alpha beam");
        tune(player, player.inspect(beam), Ion.PROTON);
        h.assertTrue(tokamak.inspect().ready() && player.inspect(tokamak).clickMenuButton(player, 5), "Fusion start");

        // Keep the screen open for a full sky-muon interval. Each 12-tick exposure replaces the last.
        var view = player.inspect(chamber);
        for (int tick = 1; tick < 60; tick++) h.runAfterDelay(tick, view::broadcastChanges);
        h.runAfterDelay(60, () -> {
            player.inspect(pu);
            player.inspect(sr);
            h.assertTrue(chamber.active() && chamber.tesla() != 0, "Chamber cooling or field missing");
            h.assertTrue(earned(player, TRACKS) && earned(player, POSITRON), "Tracks " + player.getData(DISCOVERY));
            h.assertTrue(earned(player, RTG), "RTG pair missing");
        });
        h.runAfterDelay(110, () -> {
            h.assertTrue(player.inspect(medical).clickMenuButton(player, 0), "No elution");
            player.inspect(beam);
            player.inspect(centrifuge);
            h.assertTrue(earned(player, CYCLOTRON) && player.lastDiscoveryPacket().fuelSteps() == 1, "No enrichment");
        });
        h.runAfterDelay(180, () -> {
            player.inspect(irradiator);
            player.setPos(pool.getBlockPos().above().getCenter());
            GuideProgress.observeReactor(player, pool);
            h.assertTrue(buffer.storage().getEnergyStored() > 0 && earned(player, CRITICALITY) && earned(player, POWER),
                    "Warm pool did not feed the turbine");
            h.assertTrue(player.inspect(tokamak).value(11) > 0 && tokamak.state().breakeven() && earned(player, TOKAMAK),
                    "No sustained Q or net power");
            h.assertTrue(player.inspect(ring).clickMenuButton(player, 5), "Could not select 500 GeV");
        });
        for (int i = 0; i < 17; i++) {
            int shot = i;
            h.runAfterDelay(200 + 20 * i, () ->
                    h.assertTrue(player.inspect(ring).clickMenuButton(player, FIRE), "No beam for shot " + shot));
            h.runAfterDelay(218 + 20 * i, () -> {
                var event = ring.event();
                h.assertTrue(ring.phase() == PENDING && event != null && player.inspect(ring).clickMenuButton(player,
                        IDENTIFY + event.choices().indexOf(event.target())) && ring.phase() == CORRECT
                        && player.getData(DISCOVERY).standardModel().size() == shot + 1, "Reconstruction " + shot);
            });
        }
        h.runAfterDelay(427, () -> {
            player.inspect(rack);
            var cooled = rack.inventory().extractItem(0, 1, false);
            h.assertTrue(player.lastDiscoveryPacket().fuelSteps() == 2 && SpentFuelAssemblyItem.cooled(cooled)
                    && kiln.inventory().insertItem(0, cooled, false).isEmpty(), "Wet tank to kiln transfer");
        });
        h.runAfterDelay(570, () -> {
            try (player) {
                player.inspect(kiln);
                h.assertTrue(kiln.inventory().getStackInSlot(3).is(FuelContent.WASTE.get().asItem()), "No sealed waste");
                for (var exp : Experiment.stageOneToThree()) h.assertTrue(earned(player, exp), "Missing " + exp.id);
                var book = chest.removeItem(0, 1);
                player.setItemInHand(InteractionHand.MAIN_HAND, book);
                book.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
                var data = player.getData(DISCOVERY);
                var packet = player.lastDiscoveryPacket();
                h.assertTrue(packet.open() && packet.data().equals(data) && data.completedExperiments().size() == 17
                        && data.unlockedArticles().size() == 17 && data.standardModel().size() == 17, "Incomplete notebook");
                h.succeed();
            }
        });
    }

    private static void measureAndIdentify(GameTestHelper h, LabTestPlayer player, ChestBlockEntity chest) {
        player.setItemInHand(InteractionHand.MAIN_HAND, chest.removeItem(1, 1));
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(at(0, 60, 0))));
        RadiationField.tick(new PlayerTickEvent.Post(player));
        h.assertTrue(earned(player, BACKGROUND), "No background measurement");
        for (int x : List.of(-14, -10, -6)) {
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(at(x, 1, 5))));
            RadiationField.tick(new PlayerTickEvent.Post(player));
        }
        h.assertTrue(earned(player, SHIELDING) && player.lastDiscoveryPacket().shields() == 7, "Missed shielding lane");
        BarrelBlockEntity samples = h.getBlockEntity(at(7, 2, 7));
        NuclideAnalyzerBlockEntity analyzer = h.getBlockEntity(at(10, 2, 7));
        player.setPos(analyzer.getBlockPos().north().getCenter());
        h.assertTrue(analyzer.samples().insertItem(0, samples.removeItem(0, 1), false).isEmpty(), "Sample rejected");
        var menu = new NuclideAnalyzerMenu(1, player.getInventory(), analyzer.getBlockPos());
        player.containerMenu = menu;
        h.assertTrue(menu.clickMenuButton(player, 0) && earned(player, CHART), "Could not identify Tc-99m");
        var sample = analyzer.samples().extractItem(0, 1, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, sample);
        h.runAfterDelay(25, () -> {
            sample.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(earned(player, HALF_LIFE) && sample.get(SampleContent.COMPONENT.get()).leadingDaughter()
                    .orElseThrow().equals("tc99"), "Daughter not observed");
        });
    }

    @GameTest(template = "campus", batch = "classroom")
    public static void classroomProtectsSpaceReportsCoordinatesAndRotates(GameTestHelper h) throws CommandSyntaxException {
        try (var player = new LabTestPlayer(h.getLevel())) {
            arrive(h, player);
            var output = new Feedback();
            var dispatcher = player.server.getCommands().getDispatcher();
            var source = player.createCommandSourceStack().withSource(output);
            String command = "nucleolab classroom";
            boolean denied = false;
            try { dispatcher.execute(command, source.withPermission(1)); }
            catch (CommandSyntaxException expected) { denied = true; }
            h.assertTrue(denied, "A non-operator placed a campus");

            // The old chest is above a walkway, in space where the plan would never set a block.
            var air = at(0, 2, 28);
            h.setBlock(air, Blocks.CHEST);
            ChestBlockEntity existing = h.getBlockEntity(air);
            existing.setItem(0, new ItemStack(Items.EMERALD, 3));
            var pos = h.absolutePos(air);
            h.assertTrue(dispatcher.execute(command, source.withPermission(2)) == 0 && output.reported(pos),
                    "Expected exact blocking coordinates " + pos + ", got " + output.message);
            h.assertTrue(h.getLevel().getBlockEntity(pos) == existing && existing.getItem(0).getCount() == 3
                    && existing.getItem(0).is(Items.EMERALD), "Obstruction changed existing chest");
            h.assertBlockPresent(Blocks.AIR, at(2, 1, 4));
            h.assertBlockPresent(Blocks.AIR, at(-10, 2, 30));
            existing.clearContent();
            h.setBlock(air, Blocks.AIR);

            var center = h.absolutePos(at(-10, 2, 32)).getCenter();
            var item = new ItemEntity(h.getLevel(), center.x, center.y, center.z, new ItemStack(Items.DIAMOND));
            h.getLevel().addFreshEntity(item);
            output.message = null;
            h.assertTrue(dispatcher.execute(command, source.withPermission(2)) == 0
                    && output.reported(item.blockPosition()) && item.isAlive(), "Did not protect occupant or report location");
            h.assertBlockPresent(Blocks.AIR, at(0, 0, 2));
            item.discard();

            var west = new BlockPos(41, 1, 21);
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(west)));
            player.setYRot(90);
            h.assertTrue(run(player, "classroom") == 1, "West-facing campus failed");
            h.assertBlockPresent(Blocks.CHEST, west.west(4).north(2).above());
            TokamakControllerBlockEntity tokamak = h.getBlockEntity(west.west(30).south(10).above(2));
            h.assertTrue(tokamak.inspect().ready(), "Rotated fusion pattern invalid");
            h.succeed();
        }
    }

    private static final class Feedback implements CommandSource {
        private Component message;

        @Override public boolean acceptsSuccess() { return false; }
        @Override public boolean acceptsFailure() { return true; }
        @Override public boolean shouldInformAdmins() { return false; }
        @Override public void sendSystemMessage(Component text) { message = text; }

        boolean reported(BlockPos pos) {
            var expected = Component.translatable("command.nucleolab.blocked", pos.getX(), pos.getY(), pos.getZ());
            return message != null && (message.getContents().equals(expected.getContents())
                    || message.getSiblings().stream().anyMatch(part -> part.getContents().equals(expected.getContents())));
        }
    }

    @GameTest(template = "lab")
    public static void stageTwoPlayerUpgradesWithPartialAdvancementAndInventory(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var sample = SampleContent.sample("na22");
            sample.set(SampleContent.COMPONENT.get(), sample.get(SampleContent.COMPONENT.get()).identify());
            player.getInventory().setItem(0, sample);
            var meter = DOSIMETER.toStack();
            meter.set(DOSE.get(), 42.125);
            player.getInventory().setItem(1, meter);
            GuideProgress.identified(player, sample.get(SampleContent.COMPONENT.get()));
            GuideProgress.award(player, SHIELDING, 0);
            GuideProgress.award(player, FUEL_CYCLE, 0);
            var old = player.getData(DISCOVERY).withObservations(Set.of("electron", "positron"), Set.of("electron@1"));
            player.setData(DISCOVERY, old);
            var tag = player.saveWithoutId(new CompoundTag());
            var saved = tag.getCompound("neoforge:attachments").getCompound("nucleolab:discovery");
            h.assertTrue(saved.contains("particles") && saved.contains("deflections") && !saved.contains("standard_model"),
                    "Expected a Stage 2 attachment without a Standard Model field");
            player.setData(DISCOVERY, PlayerDiscoveryData.empty());
            player.getInventory().clearContent();
            player.load(tag);
            GuideProgress.sync(player, false);
            var packet = player.lastDiscoveryPacket();
            h.assertTrue(old.equals(player.getData(DISCOVERY)) && old.equals(packet.data()) && old.standardModel().isEmpty()
                    && old.discoveredNuclides().contains("na22") && earned(player, CHART)
                    && packet.shields() == 1 && packet.fuelSteps() == 1 && !earned(player, FUEL_CYCLE)
                    && ItemStack.matches(sample, player.getInventory().getItem(0))
                    && player.getInventory().getItem(1).get(DOSE.get()) == 42.125, "Lost Stage 2 state on reload");
            h.succeed();
        }
    }
}
