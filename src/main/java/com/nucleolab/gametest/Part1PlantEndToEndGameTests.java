package com.nucleolab.gametest;

import com.nucleolab.guide.Experiment;
import com.nucleolab.grid.Grid;
import com.nucleolab.hv.LineEntity;
import com.nucleolab.hv.LineShape;
import net.minecraft.core.Direction;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.plant.NeutronSpectrum;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.plant.CondenserBasinBlockEntity;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.radiation.RadiationField;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.guide.GuideContent.DISCOVERY;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class Part1PlantEndToEndGameTests {
    // Standing at (8, 1, 40) facing NORTH (yRot = 180): right = EAST (+X), forward = NORTH (-Z).
    // Entire 42x28x23 plant + 15x21x15 cooling tower sits inside x in [3..43], z in [11..39], y in [1..24].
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

    private static void wireTail(GameTestHelper h,String plant,int tailX,int ahead,int bars){
        try(var p=northPlayer(h)){
            h.assertTrue(run(p,"demo "+plant+"_plant")==1,plant);
            var level=h.getLevel();
            PlantReactorControllerBlockEntity core=h.getBlockEntity(local(0,1,4));
            var tail=h.absolutePos(local(tailX,2,ahead));
            var terminal=tail.east(bars+1);
            h.assertTrue(level.getBlockEntity(tail.east()) instanceof EnergyBufferBlock.Entity,"Expected old buffer");
            level.removeBlock(tail.east(),false);
            LineShape.draw(terminal,LineShape.Kind.BOOST,Direction.NORTH,(pos,state)->{
                h.assertTrue(level.isEmptyBlock(pos),"Overlap at "+pos);
                level.setBlock(pos,state,18);
            });
            LineShape.draw(terminal.south(),LineShape.Kind.PYLON,Direction.NORTH,(pos,state)->{
                h.assertTrue(level.isEmptyBlock(pos),"No room for pylon "+pos);
                level.setBlock(pos,state,18);
            });
            var booster=(LineEntity)level.getBlockEntity(terminal);
            booster.commission();
            h.assertTrue(booster.intact(level),"Booster shell");
            for(int i=1;i<=bars;i++)if(i!=2)level.setBlockAndUpdate(tail.east(i),Grid.BUS.get().defaultBlockState());
            core.advance(.25);
            h.assertTrue(booster.energy()==0&&booster.utilityUntil<level.getGameTime(),"Power jumped a gap");
            level.setBlockAndUpdate(tail.east(2),Grid.BUS.get().defaultBlockState());
            core.advance(.25);
            int paid=booster.energy();
            int generated=(int)Math.round(core.powerIslandState().electricalFePerTick()*5);
            h.assertTrue(generated>0 && paid==Math.min(generated,com.nucleolab.physics.hvgrid.Transmission.BATCH)
                    &&booster.clean()&&booster.utilityUntil>=level.getGameTime(),"No authenticated output over "+bars+" bars: "+paid+"/"+generated);
        }
        h.succeed();
    }

    @GameTest(template="megaplant")
    public static void pwrFeedsPylonBeyondTurbineShell(GameTestHelper h){wireTail(h,"pwr",31,7,2);}
    @GameTest(template="megaplant")
    public static void bwrFeedsPylonBeyondTurbineShell(GameTestHelper h){wireTail(h,"bwr",26,7,6);}
    @GameTest(template="megaplant")
    public static void smrFeedsPylonBeyondTurbineShell(GameTestHelper h){wireTail(h,"smr",18,6,7);}

    @GameTest(template = "megaplant")
    public static void turbineRotorNeedsARealShaft(GameTestHelper h) {
        var panel = local(17,2,7);
        h.setBlock(panel,com.nucleolab.plant.PlantContent.TURBINE_CONTROLLER.get());
        GiantTurbineControllerBlockEntity bare = h.getBlockEntity(panel);
        h.assertTrue(bare.visualLength() == 0 && bare.visualWidth() == 0, "Floating rotor on a bare panel");
        h.setBlock(panel,Blocks.AIR);
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player,"demo pwr_plant") == 1,"Turbine demo");
            GiantTurbineControllerBlockEntity turbine = h.getBlockEntity(panel);
            h.assertTrue(turbine.inspect().valid() && turbine.visualLength() == 15, "Missing assembled shaft");
            h.setBlock(local(18,2,5),Blocks.AIR);
            h.assertTrue(!turbine.inspect().valid() && turbine.visualLength() == 0 && !turbine.visualRunning(),
                    "Rotor remained visible after removing shell");
        }
        h.succeed();
    }

    @GameTest(template = "megaplant")
    public static void pwrPlantDemoProtectsObstructionAndEarnsExperiment18(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            // Obstruction inside the cooling tower footprint must block placement cleanly
            var obstacle = local(28, 1, 21);
            h.setBlock(obstacle, Blocks.OBSIDIAN);
            h.assertTrue(run(player, "demo pwr_plant") == 0, "Obstructed PWR plant demo must fail");
            h.assertBlockPresent(Blocks.AIR, local(0, 1, 4));
            h.setBlock(obstacle, Blocks.AIR);

            h.assertTrue(run(player, "demo pwr_plant") == 1, "PWR plant demo placement failed");
            h.assertBlockPresent(Blocks.POLISHED_ANDESITE, local(2,11,7));
            h.assertBlockPresent(Blocks.STONE_BRICK_SLAB, local(0,13,7));
            h.assertBlockPresent(Blocks.AIR, local(0,14,7));
            h.assertTrue(player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()),
                    "Placing demo must not grant free progress");

            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            GiantTurbineControllerBlockEntity turbine = h.getBlockEntity(local(17, 2, 7));
            EnergyBufferBlock.Entity buffer = h.getBlockEntity(local(32, 2, 7));
            CondenserBasinBlockEntity basin = h.getBlockEntity(local(28, 0, 21));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.PWR
                    && core.reactorState().pressureMPa() > 12.0 && core.reactorState().voidFraction() == 0.0,
                    "Demo PWR must run pressurized with zero boiling");
            h.assertTrue(turbine != null && turbine.layout().valid() && turbine.visualRpm() > 1500f
                    && turbine.emission().isEmpty(), "PWR 5x5x15 turbine must spin cleanly with zero N-16");
            h.assertTrue(buffer != null && buffer.storage().getEnergyStored() > 5000,
                    "PWR demo must charge rear generator FE buffer");
            h.assertTrue(basin != null && basin.inspect().valid() && basin.inspect().height() == 21,
                    "PWR demo must include valid 15x21x15 hyperbolic cooling tower");

            player.inspect(core);
            h.assertTrue(earned(player, Experiment.PWR_LOOP)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("pwr"),
                    "Inspecting PWR demo must award exp_18 and record PWR in Reactor Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void bwrPlantDemoDirectCycleEarnsExperiment19WithN16Gamma(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            var high = local(0,21,7);
            h.setBlock(high,Blocks.CHEST);
            h.assertTrue(run(player,"demo bwr_plant") == 0,"Tall shell overwrote a container");
            h.assertBlockPresent(Blocks.CHEST,high);
            h.assertBlockPresent(Blocks.AIR,local(0,1,4));
            h.setBlock(high,Blocks.AIR);
            h.assertTrue(run(player, "demo bwr_plant") == 1, "BWR plant demo placement failed");
            h.assertBlockPresent(Blocks.POLISHED_ANDESITE,high);
            h.assertBlockPresent(Blocks.LIGHT_BLUE_STAINED_GLASS,local(0,14,4));
            h.assertBlockPresent(Blocks.AIR,local(0,22,7));
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            GiantTurbineControllerBlockEntity turbine = h.getBlockEntity(local(12, 2, 7));
            CondenserBasinBlockEntity basin = h.getBlockEntity(local(23, 0, 21));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.BWR
                    && core.reactorState().voidFraction() > 0.02, "Demo BWR must boil directly in core");
            h.assertTrue(turbine != null && turbine.layout().valid() && turbine.visualRpm() > 1200f
                    && turbine.emission().isPresent() && turbine.emission().get().strength().gamma() > 5.0,
                    "BWR direct-cycle turbine must emit live N-16 gamma");
            h.assertTrue(basin != null && basin.inspect().valid(), "BWR cooling tower must validate");
            var nearTurbine = RadiationField.at(h.getLevel(), RadiationField.center(h.absolutePos(local(19, 2, 4))));
            h.assertTrue(nearTurbine.gamma() > 0.5, "Geiger field outside BWR turbine hall must detect N-16 gamma");

            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(local(12, 1, 4))));
            player.inspect(turbine);
            h.assertTrue(earned(player, Experiment.BWR_DIRECT)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("bwr"),
                    "Inspecting BWR direct-cycle turbine must award exp_19 and record BWR in Reactor Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void msrPlantDemoFreezePlugDrainEarnsExperiment20(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo msr_plant") == 1, "MSR plant demo placement failed");
            PlantPanelGameTests.assertEntrance(h,player,local(0,5,3),local(0,6,4));
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 6, 4));
            GiantTurbineControllerBlockEntity turbine = h.getBlockEntity(local(17, 2, 7));
            CondenserBasinBlockEntity basin = h.getBlockEntity(local(28, 0, 21));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.MSR_THERMAL
                    && Math.abs(core.reactorState().pressureMPa() - 0.1) < 0.05,
                    "Demo MSR must run at atmospheric pressure");
            h.assertTrue(turbine != null && turbine.layout().valid() && turbine.visualRpm() > 1200f,
                    "MSR demo turbine must spin before freeze-plug test");
            h.assertTrue(basin != null && basin.inspect().valid(), "MSR cooling tower must validate");

            h.assertTrue(core.isRunning()&&!core.reactorState().saltDrained(),"MSR already drained during warm-up");
            for(int step=0;step<120;step++)core.advance(.25);
            h.assertTrue(core.isRunning()&&core.batchProgress()==100&&core.liveThermalPowerMW()>1,
                    "MSR must reach a usable recycling batch before the operator drains it");

            // Stand on the elevated deck and press Freeze Drain (button 7) in the console menu
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(local(0, 5, 3))));
            var menu = player.inspect(core);
            h.assertTrue(menu.clickMenuButton(player, 7), "Freeze Drain button must succeed on MSR demo");
            h.assertTrue(core.reactorState().saltDrained() && core.reactorState().keff() == 0.0,
                    "Freeze plug drain must make MSR passively subcritical");
            h.assertTrue(earned(player, Experiment.MSR_DRAIN)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("msr_thermal"),
                    "Triggering MSR freeze drain must award exp_20 and record TMSR in Reactor Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant")
    public static void sfrPlantDemoFastBreederPersistsAtlasAndUpgradesLegacySave(GameTestHelper h) {
        try (var player = northPlayer(h)) {
            h.assertTrue(run(player, "demo sfr_plant") == 1, "SFR plant demo placement failed");
            PlantReactorControllerBlockEntity core = h.getBlockEntity(local(0, 1, 4));
            GiantTurbineControllerBlockEntity turbine = h.getBlockEntity(local(17, 2, 7));
            CondenserBasinBlockEntity basin = h.getBlockEntity(local(28, 0, 21));
            h.assertTrue(core != null && core.classified().archetype() == ReactorArchetype.SFR
                    && core.classified().spectrum() == NeutronSpectrum.FAST
                    && core.reactorState().breedingRatio() > 1.05 && core.reactorState().breedingProgress() > 0.01,
                    "Demo SFR must operate in fast spectrum with 3-loop IHX and Pu-239 breeding");
            h.assertTrue(turbine != null && turbine.layout().valid() && turbine.visualRpm() > 1200f,
                    "SFR 3-loop turbine must spin");
            h.assertTrue(basin != null && basin.inspect().valid(), "SFR cooling tower must validate");

            player.inspect(core);
            h.assertTrue(earned(player, Experiment.SFR_BREED)
                    && player.getData(DISCOVERY).reactorArchetypes().contains("sfr"),
                    "Inspecting SFR demo must award exp_21 and record SFR in Reactor Atlas");

            // Verify reload persistence of reactorArchetypes
            try (var copy = new LabTestPlayer(h.getLevel())) {
                var saved = player.saveWithoutId(new CompoundTag());
                copy.load(saved);
                h.assertTrue(copy.getData(DISCOVERY).equals(player.getData(DISCOVERY)),
                        "Reactor Atlas progress must survive player save/load");

                // Simulate 1.0.0 legacy player tag (strip reactor_archetypes) and verify clean upgrade
                saved.getCompound("neoforge:attachments").getCompound("nucleolab:discovery").remove("reactor_archetypes");
                copy.setData(DISCOVERY, PlayerDiscoveryData.empty());
                copy.load(saved);
                h.assertTrue(copy.getData(DISCOVERY).reactorArchetypes().isEmpty()
                        && copy.getData(DISCOVERY).completedExperiments().contains(Experiment.SFR_BREED.id),
                        "1.0.0 legacy save without reactor_archetypes must upgrade cleanly");
            }

            // Verify unlock_all and reset cover all 25 experiments and all 11 live reactor archetypes
            h.assertTrue(run(player, "discovery unlock_all") == 1
                    && player.getData(DISCOVERY).completedExperiments().size() == Experiment.values().length
                    && player.getData(DISCOVERY).reactorArchetypes().size() == ReactorArchetype.CATALOG.size(),
                    "unlock_all must grant all experiments and all 11 reactor archetypes");
            h.assertTrue(run(player, "discovery reset") == 1
                    && player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()),
                    "reset must clear reactor archetypes and all 21 experiments");
            h.succeed();
        }
    }
}
