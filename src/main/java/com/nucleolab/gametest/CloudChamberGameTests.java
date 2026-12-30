package com.nucleolab.gametest;

import com.nucleolab.museum.Archive;
import com.nucleolab.museum.Piece;

import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.particle.CloudChamberBlockEntity;
import com.nucleolab.particle.ElectromagnetCoilBlock;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.guide.Experiment.TRACKS;
import static com.nucleolab.particle.ParticleContent.*;
import static com.nucleolab.physics.particle.ParticleSpecies.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class CloudChamberGameTests {
    private static final BlockPos POS = new BlockPos(7, 2, 7);

    @GameTest(template = "lab")
    public static void coolingAndCosmicRaysWithoutSources(GameTestHelper h) {
        var cold = POS.west(3);
        var warm = POS.north(3);
        var covered = POS.east(3);
        h.setBlock(cold.below(), Blocks.BLUE_ICE);
        h.setBlock(warm.below(), Blocks.STONE);
        h.setBlock(covered.below(), Blocks.SNOW_BLOCK);
        h.setBlock(covered.above(), Blocks.STONE);
        for (var p : new BlockPos[]{cold, warm, covered}) h.setBlock(p, CHAMBER.get());
        h.runAfterDelay(78, () -> {
            CloudChamberBlockEntity a = h.getBlockEntity(cold), b = h.getBlockEntity(warm), c = h.getBlockEntity(covered);
            h.assertTrue(a.active() && !b.active() && c.active(), "Cooling does not depend on the block below");
            h.assertTrue(a.count(COSMIC_MUON) > 0 && b.count(COSMIC_MUON) == 0
                    && a.count(COSMIC_MUON) > c.count(COSMIC_MUON), "Missing cosmic ray or no cover effect");
            h.assertTrue(a.count(ALPHA) == 0 && a.count(ELECTRON) == 0 && a.count(POSITRON) == 0,
                    "Unexplained charged source in empty chamber");
            h.succeed();
        });
    }

    @GameTest(template = "lab", timeoutTicks = 145)
    public static void compareBothChargesAtSameFieldAndFlip(GameTestHelper h) {
        h.setBlock(POS.below(), Blocks.PACKED_ICE);
        h.setBlock(POS, CHAMBER.get());
        h.setBlock(POS.east(), COIL.get());
        h.setBlock(POS.east().below(), Blocks.REDSTONE_BLOCK);
        CloudChamberBlockEntity chamber = h.getBlockEntity(POS);
        chamber.inventory().insertItem(0, SampleContent.sample("sr90"), false);
        var player = new LabTestPlayer(h.getLevel());
        var menu = player.inspect(chamber);
        var opposite = com.nucleolab.guide.Experiment.POSITRON;
        double[] electron = new double[1];
        h.runAfterDelay(23, () -> {
            menu.broadcastChanges();
            electron[0] = signed(chamber, ELECTRON);
            h.assertTrue(chamber.tesla() == .5 && electron[0] < 0, "Powered coil or electron sign");
            chamber.inventory().extractItem(0, 1, false);
            chamber.inventory().insertItem(0, SampleContent.sample("na22"), false);
            flip(h, player, chamber);
        });
        h.runAfterDelay(42, () -> {
            menu.broadcastChanges();
            h.assertTrue(chamber.tesla() == -.5 && signed(chamber, POSITRON) == electron[0]
                    && !earned(player, opposite), "Opposite fields confused with opposite charges");
            flip(h, player, chamber);
        });
        h.runAfterDelay(55, () -> {
            menu.broadcastChanges();
            h.assertTrue(chamber.tesla() == .5 && signed(chamber, POSITRON) == -electron[0]
                    && earned(player, opposite), "No positron observation at matching field");
            chamber.inventory().extractItem(0, 1, false);
            chamber.inventory().insertItem(0, SampleContent.sample("u238"), false);
        });
        h.runAfterDelay(75, () -> {
            menu.broadcastChanges();
            h.assertTrue(earned(player, TRACKS) && player.lastDiscoveryPacket().data().discoveredParticles()
                    .equals(Set.of("alpha", "electron", "positron", "cosmic_muon")), "Missing cloud observations");
            h.assertTrue(Archive.entry(player,Piece.CLOUD).primary()==.5 && Archive.entry(player,Piece.ELECTRON).source().equals("track")
                    && Archive.entry(player,Piece.MUON).source().equals("track"),"Missing chamber plate, cosmic muon or electron");
            h.setBlock(POS.east().below(), Blocks.STONE);
        });
        h.runAfterDelay(94, () -> {
            h.assertTrue(chamber.tesla() == 0 && signed(chamber, ALPHA) == 0, "Coil stayed on after power cut");
            h.setBlock(POS.below(), Blocks.STONE);
            GuideProgress.setAll(player, false);
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredParticles().isEmpty()
                    && player.lastDiscoveryPacket().data().deflections().isEmpty(), "Reset retained comparison");
        });
        h.runAfterDelay(111, () -> {
            h.assertTrue(!chamber.active() && chamber.latest().emissions().isEmpty(), "Warm window kept trails");
            player.close();
            h.succeed();
        });
    }

    private static double signed(CloudChamberBlockEntity chamber, com.nucleolab.physics.particle.ParticleSpecies species) {
        return chamber.latest().tracks().stream().filter(t -> t.species() == species).findFirst().orElseThrow().signedCurvature();
    }

    private static void flip(GameTestHelper h, LabTestPlayer player, CloudChamberBlockEntity chamber) {
        var coil = chamber.getBlockPos().east();
        var hit = new BlockHitResult(coil.getCenter(), Direction.NORTH, coil, false);
        var before = h.getLevel().getBlockState(coil);
        player.gameMode.useItemOn(player, h.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        h.assertTrue(h.getLevel().getBlockState(coil).equals(before.cycle(ElectromagnetCoilBlock.REVERSED)),
                "Coil did not flip");
    }

    @GameTest(template = "lab")
    public static void loadedEmittersRespectSixBlockRadius(GameTestHelper h) {
        h.setBlock(POS.below(), Blocks.ICE);
        h.setBlock(POS, CHAMBER.get());
        h.setBlock(POS.west(6), RadiationContent.ALPHA.get());
        h.setBlock(POS.east(7), RadiationContent.BETA.get());
        CloudChamberBlockEntity chamber = h.getBlockEntity(POS);
        h.runAfterDelay(32, () -> {
            h.assertTrue(chamber.count(ALPHA) > 0 && chamber.count(ELECTRON) == 0,
                    "Six-block source boundary ignored");
            h.setBlock(POS.east(5), RadiationContent.BETA.get());
        });
        h.runAfterDelay(64, () -> {
            h.assertTrue(chamber.count(ELECTRON) > 0, "Nearby beta source not recognized");
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void demoLeverAndSampleBarrel(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        player.setYRot(0);
        var start = h.absolutePos(POS.north(3).below());
        player.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(start));
        h.assertTrue(EndToEndMvpGameTests.run(player, "demo cloud_chamber") == 1, "No cloud lab");
        CloudChamberBlockEntity chamber = h.getBlockEntity(POS);
        var barrel = (BarrelBlockEntity) h.getLevel().getBlockEntity(chamber.getBlockPos().east(2));
        for (String id : new String[]{"u238", "sr90", "na22"}) {
            h.assertTrue(java.util.stream.IntStream.range(0, barrel.getContainerSize()).mapToObj(barrel::getItem).anyMatch(s -> com.nucleolab.machine.LabMachine.acceptsSample(s, id)),
                    "Missing source " + id);
        }
        h.runAfterDelay(52, () -> {
            h.assertTrue(chamber.active() && chamber.tesla() == .5 && chamber.count(POSITRON) > 0,
                    "Demo lever, coolant or source missing");
            var lever = chamber.getBlockPos().west().above();
            var hit = new BlockHitResult(lever.getCenter(), Direction.NORTH, lever, false);
            player.gameMode.useItemOn(player, h.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
        });
        h.runAfterDelay(65, () -> {
            h.assertTrue(chamber.tesla() == 0, "Demo lever does not turn off");
            player.close();
            h.succeed();
        });
    }
}
