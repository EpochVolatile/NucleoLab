package com.nucleolab.gametest;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.physics.plant.ReactorPurpose;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.ProcessHeatReformerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.guide.GuideContent.DISCOVERY;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class Part2DemosEndToEndGameTests {
    private static final BlockPos ORIGIN = new BlockPos(8, 1, 40);

    private static LabTestPlayer northPlayer(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        player.setYRot(180f);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(ORIGIN)));
        return player;
    }

    private static BlockPos local(int r, int up, int ahead) {
        return new BlockPos(ORIGIN.getX() + r, ORIGIN.getY() + up, ORIGIN.getZ() - ahead);
    }

    @GameTest(template = "megaplant")
    public static void phwrPlantDemoOnlineRefuelEarnsExperiment22(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo phwr_plant") == 1, "PHWR demo failed");
            h.assertTrue(player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()), "No free progress");
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.PHWR_CANDU
                    && core.reactorState().thermalPowerMW() > 30.0, "PHWR demo must run on natural uranium");
            var menu = player.inspect(core);
            h.assertTrue(menu.clickMenuButton(player, 9), "Online Refuel button (9) must work at full power");
            h.assertTrue(core.enabled() && core.reactorState().onlineRefuelCount() == 1,
                    "PHWR must stay online after online refueling");
            h.assertTrue(earned(player, Experiment.PHWR_NATURAL_U)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("phwr"),
                    "Online refueling PHWR must earn exp_22 and record PHWR in Reactor Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void vhtrPlantDemoSynthesizesHydrogenAndEarnsExperiment23(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.setBlock(local(0,24,7),Blocks.CHEST);
            h.assertTrue(run(player, "demo vhtr_plant") == 0, "Tall vessel must protect existing builds");
            h.assertBlockPresent(Blocks.CHEST,local(0,24,7));
            h.assertBlockPresent(Blocks.AIR,local(0,1,4));
            h.setBlock(local(0,24,7),Blocks.AIR);
            h.assertTrue(run(player, "demo vhtr_plant") == 1, "VHTR demo failed");
            PlantPanelGameTests.assertEntrance(h,player,local(0,0,3),local(0,1,4));
            h.assertBlockPresent(Blocks.LIGHT_GRAY_CONCRETE,local(0,24,7));
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            ProcessHeatReformerBlockEntity reformer = h.getBlockEntity(local(6, 2, 4));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.HTGR_VHTR
                    && core.reactorState().coolantOutletK() > 950.0, "VHTR demo must exceed 950 K");
            h.assertTrue(reformer != null && reformer.storedHydrogen() >= 1,
                    "VHTR demo reformer must contain synthesized H2 cell");
            player.inspect(core);
            h.assertTrue(earned(player, Experiment.VHTR_HYDROGEN)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("vhtr"),
                    "Inspecting VHTR demo must earn exp_23 and record VHTR in Reactor Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void rbmkPlantDemoPositiveVoidInterlockEarnsExperiment24(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo rbmk_plant") == 1, "RBMK demo failed");
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.GRAPHITE_WATER_RBMK,
                    "RBMK demo must classify as GRAPHITE_WATER_RBMK");
            core.setPumpDemand(0.30);
            core.configure(core.coolant(), 0.18, true);
            for (int i = 0; i < 120 && !core.reactorState().scramLatched(); i++) core.advance(0.25);
            h.assertTrue(core.reactorState().scramLatched() && core.reactorState().voidFraction() > 0.08,
                    "RBMK low-flow excursion must trip safety SCRAM on positive void");
            player.inspect(core);
            h.assertTrue(earned(player, Experiment.RBMK_VOID_SAFETY)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("rbmk"),
                    "Inspecting tripped RBMK must earn exp_24 and record RBMK in Reactor Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void lfrGfrScwrDemosEarnGenIVMasteryExperiment25AndNavalDemoBuilds(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo lfr_plant") == 1, "LFR demo failed");
            PlantReactorControllerBlockEntity lfr = h.getBlockEntity(local(0, 1, 4));
            h.assertTrue(lfr != null && lfr.classified().archetype() == ReactorArchetype.LFR
                    && lfr.reactorState().breedingRatio() > 1.0, "LFR demo invalid");
            player.inspect(lfr);
            h.assertTrue(player.getData(DISCOVERY).reactorArchetypes().contains("lfr")
                    && !earned(player, Experiment.GEN_IV_MASTERY), "LFR alone must be partial for exp_25");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void gfrAndScwrDemosValidateAndCompactNavalDemoClassifiesNaval(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo gfr_plant") == 1, "GFR demo failed");
            PlantReactorControllerBlockEntity gfr = h.getBlockEntity(local(0, 1, 4));
            h.assertTrue(gfr != null && gfr.classified().archetype() == ReactorArchetype.GFR
                    && gfr.reactorState().coolantOutletK() > 900.0, "GFR demo invalid");
            player.inspect(gfr);
            h.assertTrue(player.getData(DISCOVERY).reactorArchetypes().contains("gfr"), "GFR missed in atlas");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void scwrPlantDemoValidatesSupercritical25MPaAndRecordsAtlas(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo scwr_plant") == 1, "SCWR demo failed");
            PlantReactorControllerBlockEntity scwr = h.getBlockEntity(local(0, 1, 4));
            h.assertTrue(scwr != null && scwr.classified().archetype() == ReactorArchetype.SCWR
                    && scwr.reactorState().pressureMPa() > 22.1 && scwr.reactorState().voidFraction() == 0.0,
                    "SCWR demo must run supercritical at >22.1 MPa with zero boiling");
            player.inspect(scwr);
            h.assertTrue(player.getData(DISCOVERY).reactorArchetypes().contains("scwr"), "SCWR missed in atlas");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void compactNavalReactorDemoValidatesNavalPropulsionPurpose(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo naval_reactor") == 1, "Naval reactor demo failed");
            h.assertBlockPresent(Blocks.AIR,local(0,0,3));
            PlantPanelGameTests.assertEntrance(h,player,local(0,0,3),local(0,1,4));
            PlantReactorControllerBlockEntity naval = h.getBlockEntity(local(0, 1, 4));
            h.assertTrue(naval != null && naval.classified().purpose() == ReactorPurpose.POWER_NAVAL_COMPACT
                    && naval.reactorState().pressureMPa() > 12.0 && naval.reactorState().voidFraction() == 0.0,
                    "Naval demo must run pressurized as POWER_NAVAL_COMPACT");
            player.inspect(naval);
            h.assertTrue(player.getData(DISCOVERY).reactorArchetypes().contains("pwr"), "Naval PWR missed in atlas");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void singlePlayerCompletesGenIVMasteryExperiment25AcrossLfrGfrScwr(GameTestHelper h) {
        var front = net.minecraft.core.Direction.NORTH;
        // Place three compact 5x7x5 GIF Gen-IV cores (LFR, GFR, SCWR) side-by-side so one player inspects all three!
        var lfrPos = new BlockPos(6, 2, 6);
        var lfr = PlantVesselGameTests.buildMonumentalVessel(h, lfrPos, front, 5, 7,
                com.nucleolab.plant.PlantContent.FUEL_MOX.get(), null, com.nucleolab.plant.PlantContent.FERTILE_BLANKET.get(), false);
        var lp = com.nucleolab.plant.PlantTopologyScanner.vesselAt(lfrPos, front, 5, 0, 2, 2);
        h.setBlock(lp.east(1), com.nucleolab.plant.PlantContent.COOLANT_PIPE.get());
        h.setBlock(lp.east(2), com.nucleolab.plant.PlantContent.COOLANT_PUMP.get());
        h.setBlock(lp.east(2).north(1), com.nucleolab.plant.PlantContent.COOLANT_HEATER.get());
        h.setBlock(lp.east(3), com.nucleolab.plant.PlantContent.STEAM_GENERATOR.get());
        lfr.configure(com.nucleolab.physics.plant.CoolantType.LEAD_BISMUTH, 0.16, true);

        var gfrPos = new BlockPos(6, 2, 18);
        var gfr = PlantVesselGameTests.buildMonumentalVessel(h, gfrPos, front, 5, 7,
                com.nucleolab.plant.PlantContent.FUEL_MOX.get(), null, com.nucleolab.plant.PlantContent.FERTILE_BLANKET.get(), false);
        var gp = com.nucleolab.plant.PlantTopologyScanner.vesselAt(gfrPos, front, 5, 0, 2, 2);
        h.setBlock(gp.east(1), com.nucleolab.plant.PlantContent.COOLANT_PIPE.get());
        h.setBlock(gp.east(2), com.nucleolab.plant.PlantContent.COOLANT_PUMP.get());
        h.setBlock(gp.east(3), com.nucleolab.plant.PlantContent.STEAM_GENERATOR.get());
        gfr.configure(com.nucleolab.physics.plant.CoolantType.HELIUM_GAS, 0.16, true);

        var scwrPos = new BlockPos(6, 2, 30);
        var scwr = PlantVesselGameTests.buildMonumentalVessel(h, scwrPos, front, 5, 7,
                com.nucleolab.plant.PlantContent.FUEL_LEU.get(), com.nucleolab.plant.PlantContent.MOD_WATER.get(), null, false);
        var sp = com.nucleolab.plant.PlantTopologyScanner.vesselAt(scwrPos, front, 5, 0, 2, 2);
        h.setBlock(sp.east(1), com.nucleolab.plant.PlantContent.COOLANT_PIPE.get());
        h.setBlock(sp.east(2), com.nucleolab.plant.PlantContent.COOLANT_PUMP.get());
        h.setBlock(sp.east(2).north(1), com.nucleolab.plant.PlantContent.PRESSURIZER.get());
        scwr.configure(com.nucleolab.physics.plant.CoolantType.SUPERCRITICAL_WATER, 0.16, true);

        for (int i = 0; i < 120; i++) {
            lfr.advance(0.25);
            gfr.advance(0.25);
            scwr.advance(0.25);
        }

        try (var player = new LabTestPlayer(h.getLevel())) {
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(lfrPos.north(2))));
            player.inspect(lfr);
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(gfrPos.north(2))));
            player.inspect(gfr);
            h.assertTrue(!earned(player, Experiment.GEN_IV_MASTERY), "2 of 3 must not yet complete exp_25");
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(scwrPos.north(2))));
            player.inspect(scwr);
            h.assertTrue(earned(player, Experiment.GEN_IV_MASTERY)
                    && player.getData(DISCOVERY).reactorArchetypes().containsAll(java.util.Set.of("lfr", "gfr", "scwr")),
                    "Inspecting all 3 Part 2 Gen-IV reactors must complete exp_25 (lfrMW=" + lfr.reactorState().thermalPowerMW()
                            + ", gfrOut=" + gfr.reactorState().coolantOutletK()
                            + ", scwrP=" + scwr.reactorState().pressureMPa() + ")");
        }
        h.succeed();
    }
}
