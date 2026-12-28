package com.nucleolab.gametest;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.physics.plant.ReactorPurpose;
import com.nucleolab.plant.CondenserBasinBlockEntity;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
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
public final class MagnoxSmrProductionGameTests {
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
    public static void monumental9x13x9MagnoxCo2DemoRefuelsOnlineAndEarnsExperiment26(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo magnox_plant") == 1, "Magnox demo placement failed");
            h.assertTrue(player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()), "No free progress");
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            GiantTurbineControllerBlockEntity turbine = h.getBlockEntity(local(17, 2, 8));
            CondenserBasinBlockEntity basin = h.getBlockEntity(local(28, 0, 22));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.MAGNOX_AGR
                    && core.lastScan().vesselWidth() == 9 && core.lastScan().vesselHeight() == 13
                    && core.reactorState().thermalPowerMW() > 50.0,
                    "9x13x9 Magnox/AGR must run on natural uranium with CO2");
            h.assertTrue(turbine != null && turbine.layout().valid() && turbine.visualRpm() > 1200f,
                    "Magnox 5x5x15 turbine must spin");
            h.assertTrue(basin != null && basin.inspect().valid(), "Magnox cooling tower must validate");

            var menu = player.inspect(core);
            h.assertTrue(menu.clickMenuButton(player, 9), "Online Refuel must succeed on Magnox/AGR");
            h.assertTrue(core.enabled() && core.reactorState().onlineRefuelCount() == 1,
                    "Magnox/AGR must stay online during online refueling");
            h.assertTrue(earned(player, Experiment.MAGNOX_AGR_CO2)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("magnox_agr"),
                    "Online refueling Magnox must award exp_26 and record magnox_agr in Reactor Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void slender5x13x5IntegralSmrRunsNaturalCirculationWithZeroPrimaryLoop(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo smr_plant") == 1, "SMR demo placement failed");
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            GiantTurbineControllerBlockEntity turbine = h.getBlockEntity(local(8, 2, 6));
            CondenserBasinBlockEntity basin = h.getBlockEntity(local(15, 0, 20));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.SMR_INTEGRAL
                    && core.lastScan().vesselWidth() == 5 && core.lastScan().vesselHeight() == 13
                    && core.lastScan().spec().hasIntegralModule() && !core.lastScan().spec().hasPrimaryPump()
                    && core.reactorState().pressureMPa() > 12.0 && core.reactorState().voidFraction() == 0.0,
                    "5x13x5 Integral SMR must operate passively without external primary pump");
            h.assertTrue(turbine != null && turbine.layout().valid() && turbine.visualRpm() > 1000f
                    && turbine.emission().isEmpty(), "Integral SMR must drive clean secondary 5x5x11 turbine");
            h.assertTrue(basin != null && basin.inspect().valid(), "SMR cooling tower must validate");

            player.inspect(core);
            h.assertTrue(player.getData(DISCOVERY).reactorArchetypes().contains("smr_integral")
                    && !earned(player, Experiment.SMR_AND_PRODUCTION),
                    "SMR alone records smr_integral and completes half of exp_27");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void monumental9x11x9ProductionPileBreedsPu239AndRejectsHeatToTower(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo production_reactor") == 1, "Production reactor demo failed");
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            CondenserBasinBlockEntity basin = h.getBlockEntity(local(21, 0, 8));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.SFR
                    && core.classified().purpose() == ReactorPurpose.PRODUCTION_BREEDER
                    && core.lastScan().vesselWidth() == 9 && core.lastScan().vesselHeight() == 11
                    && !core.lastScan().spec().hasTurbine() && core.reactorState().breedingRatio() > 1.20,
                    "9x11x9 Production Pile must classify as PRODUCTION_BREEDER with BR > 1.20 and no turbine");
            h.assertTrue(basin != null && basin.inspect().valid() && basin.plumeIntensity() > 0.25f,
                    "Production Pile must reject heat directly into 15x21x15 hyperbolic cooling tower");
            var bred = core.inventory().getStackInSlot(0);
            var comp = bred.get(SampleContent.COMPONENT.get());
            h.assertTrue(!bred.isEmpty() && comp != null && "pu239".equals(comp.primaryNuclideId()),
                    "Production Pile must breed a Pu-239 sample into its output slot");

            player.inspect(core);
            h.assertTrue(player.getData(DISCOVERY).reactorArchetypes().contains("sfr"),
                    "Inspecting Production Pile records SFR");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void singlePlayerCompletesExperiment27AcrossSmrAndProductionPile(GameTestHelper h) {
        // Place SMR at left & Production Pile at right inside megaplant so one player inspects both!
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo smr_plant") == 1, "SMR build failed");
            PlantReactorControllerBlockEntity smr = h.getBlockEntity(local(0, 1, 4));
            player.inspect(smr);
            h.assertTrue(!earned(player, Experiment.SMR_AND_PRODUCTION), "1 of 2 must not finish exp_27");

            // Place a compact 5x7x5 fast breeder production pile beside the walkway (no turbine!)
            var prodPos = local(-4, 2, 14);
            var front = net.minecraft.core.Direction.NORTH;
            var prod = PlantVesselGameTests.buildMonumentalVessel(h, prodPos, front, 5, 7,
                    com.nucleolab.plant.PlantContent.FUEL_MOX.get(), null,
                    com.nucleolab.plant.PlantContent.FERTILE_BLANKET.get(), false);
            var pp = com.nucleolab.plant.PlantTopologyScanner.vesselAt(prodPos, front, 5, 0, 2, 2);
            h.setBlock(pp.east(1), com.nucleolab.plant.PlantContent.COOLANT_PIPE.get());
            h.setBlock(pp.east(2), com.nucleolab.plant.PlantContent.COOLANT_PUMP.get());
            h.setBlock(pp.east(3), com.nucleolab.plant.PlantContent.INTERMEDIATE_HX.get());
            prod.configure(com.nucleolab.physics.plant.CoolantType.LIQUID_SODIUM, 0.16, true);
            for (int i = 0; i < 80; i++) prod.advance(0.25);

            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(prodPos.north(2))));
            player.inspect(prod);
            h.assertTrue(earned(player, Experiment.SMR_AND_PRODUCTION),
                    "Inspecting both SMR and Production Pile must complete exp_27");
            h.succeed();
        }
    }
}
