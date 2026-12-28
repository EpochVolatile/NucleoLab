package com.nucleolab.gametest;

import com.nucleolab.apps.AppsContent;
import com.nucleolab.apps.GammaIrradiatorBlockEntity;
import com.nucleolab.apps.MedicalGeneratorBlockEntity;
import com.nucleolab.apps.RtgBlockEntity;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fuel.GasCentrifugeBlockEntity;
import com.nucleolab.fuel.SpentFuelAssemblyItem;
import com.nucleolab.fuel.SpentFuelRackBlockEntity;
import com.nucleolab.fuel.VitrificationKilnBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.particle.CloudChamberBlockEntity;
import com.nucleolab.particle.CyclotronBlockEntity;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.particle.RutherfordBenchBlockEntity;
import com.nucleolab.physics.particle.CyclotronModel.Ion;
import com.nucleolab.physics.particle.ParticleSpecies;
import com.nucleolab.power.PowerContent;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolReactorMenu;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.reactor.ReactorControlActionPayload;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.gametest.ParticleLabGameTests.tune;
import static com.nucleolab.guide.Experiment.*;
import static com.nucleolab.reactor.ReactorControlActionPayload.Action.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class Stage2EndToEndGameTests {
    @GameTest(template = "lab", timeoutTicks = 720)
    public static void allFourDemosOneNotebookNoOperatorUnlock(GameTestHelper h) {
        var world = h.getLevel();
        var player = new LabTestPlayer(world);
        var demos = List.of("nuclear_apps", "cloud_chamber", "particle_lab", "fuel_cycle");
        for (int n = 0; n < demos.size(); n++) {
            player.setYRot(0);
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(8, 1, 3 * n))));
            h.assertTrue(run(player, "demo " + demos.get(n)) == 1, "Missing demo " + demos.get(n));
        }
        var apps = new BlockPos(8, 2, 3);
        MedicalGeneratorBlockEntity medical = h.getBlockEntity(apps.east(2));
        GammaIrradiatorBlockEntity irradiator = h.getBlockEntity(apps);
        RtgBlockEntity pu = h.getBlockEntity(apps.west(2)), sr = h.getBlockEntity(apps.west(4));
        CloudChamberBlockEntity chamber = h.getBlockEntity(apps.south(3));
        CyclotronBlockEntity beam = h.getBlockEntity(apps.south(6).east());
        RutherfordBenchBlockEntity bench = h.getBlockEntity(apps.south(6).west(2));
        var fuel = apps.south(9);
        GasCentrifugeBlockEntity centrifuge = h.getBlockEntity(fuel.east(3));
        SpentFuelRackBlockEntity rack = h.getBlockEntity(fuel.south(2));
        VitrificationKilnBlockEntity kiln = h.getBlockEntity(fuel.west(3));
        PoolReactorControllerBlockEntity pool = h.getBlockEntity(fuel.west(6).south().above());
        BarrelBlockEntity barrel = h.getBlockEntity(fuel.east(5));
        SignBlockEntity sign = h.getBlockEntity(fuel.east(3).above());
        h.assertTrue(!pool.xenonEnabled() && pool.assembled() && pool.state().neutronFlux() > 0 && rack.submerged()
                && barrel.getItem(0).is(GuideContent.NOTEBOOK.get()) && barrel.getItem(5).is(FuelContent.SPENT.get())
                && sign.getFrontText().hasGlowingText() && sign.getBackText().hasGlowingText(), "Fuel demo incomplete");
        h.assertTrue(player.inspect(irradiator).clickMenuButton(player, 0), "Irradiator door");
        h.assertTrue(player.inspect(bench).clickMenuButton(player, 0) && earned(player, RUTHERFORD), "Demo scattering");
        tune(player, player.inspect(beam), Ion.PROTON);
        var view = player.inspect(chamber);
        h.runAfterDelay(54, () -> {
            view.broadcastChanges();
            h.assertTrue(earned(player, TRACKS) && earned(player, POSITRON), "Chamber experiment pair");
            player.inspect(pu);
            player.inspect(sr);
            h.assertTrue(earned(player, RTG) && stored(h, pu) > stored(h, sr) && stored(h, sr) > 0, "No RTG contrast");
        });
        h.runAfterDelay(105, () -> {
            var generator = player.inspect(medical);
            h.assertTrue(generator.clickMenuButton(player, 0) && generator.getSlot(1).getItem().is(AppsContent.TRACER.get()),
                    "Demo generator did not elute");
            player.inspect(beam);
            var pet = beam.inventory().extractItem(1, 1, false);
            chamber.inventory().extractItem(0, 1, false);
            h.assertTrue(earned(player, CYCLOTRON) && LabMachine.acceptsSample(pet, "f18")
                    && chamber.inventory().insertItem(0, pet, false).isEmpty(), "F-18 did not reach chamber");
            player.inspect(centrifuge);
            h.assertTrue(centrifuge.inventory().getStackInSlot(1).is(FuelContent.PELLET.get())
                    && centrifuge.inventory().getStackInSlot(2).is(FuelContent.DEPLETED.get())
                    && player.lastDiscoveryPacket().fuelSteps() == 1 && !earned(player, FUEL_CYCLE), "No first step");
            var pellet = centrifuge.inventory().extractItem(1, 1, false);
            var tails = centrifuge.inventory().extractItem(2, 1, false);
            h.assertTrue(LabMachine.acceptsSample(craft(h, tails, new ItemStack(Items.GLASS_BOTTLE)), "u238"),
                    "Tails did not produce a usable assay sample");
            var fresh = craft(h, pellet, barrel.removeItem(3, 1));
            h.assertTrue(fresh.is(ReactorContent.FUEL.get().asItem()) && fresh.getCount() == 1, "Pellet recipe");
            var inventory = player.getInventory();
            inventory.setItem(0, fresh);
            var pos = pool.getBlockPos();
            player.setPos(pos.north().getCenter());
            player.containerMenu = new PoolReactorMenu(5, inventory, pos);
            h.assertTrue(new ReactorControlActionPayload(pos, 5, TOGGLE_XENON).apply(player), "Xe lesson");
            pool.advance(40);
            h.assertTrue(new ReactorControlActionPayload(pos, 5, SCRAM).apply(player)
                    && new ReactorControlActionPayload(pos, 5, EXCHANGE).apply(player)
                    && inventory.countItem(ReactorContent.FUEL.get().asItem()) == 0
                    && inventory.countItem(FuelContent.SPENT.get()) == 1, "Could not discharge with crafted fuel");
            // Keep the demonstration assembly separate. Only the newly discharged one may reach the kiln.
            var example = rack.inventory().extractItem(0, 1, false);
            var discharged = inventory.removeItem(inventory.findSlotMatchingItem(FuelContent.SPENT.toStack()), 1);
            h.assertTrue(SpentFuelAssemblyItem.heat(example) < 1 && !SpentFuelAssemblyItem.cooled(example)
                    && SpentFuelAssemblyItem.heat(discharged) == 1
                    && rack.inventory().insertItem(0, discharged, false).isEmpty(), "Hot assembly transfer failed");
        });
        h.runAfterDelay(166, () -> {
            player.inspect(irradiator);
            h.assertTrue(irradiator.inventory().getStackInSlot(2).getOrDefault(AppsContent.IRRADIATED_FOOD.get(), false)
                    && earned(player, IRRADIATION) && earned(player, MEDICAL), "Missing application outputs");
            h.assertTrue(chamber.latest().emissions().stream().anyMatch(e -> e.species() == ParticleSpecies.POSITRON),
                    "Synthesized F-18 did not make positrons");
            h.assertTrue(!SpentFuelAssemblyItem.cooled(rack.inventory().getStackInSlot(0))
                    && player.inspect(rack).value(0) == 1 && player.lastDiscoveryPacket().fuelSteps() == 1, "Premature cooling");
        });
        h.runAfterDelay(533, () -> {
            var rackMenu = player.inspect(rack);
            h.assertTrue(player.lastDiscoveryPacket().fuelSteps() == 2 && !earned(player, FUEL_CYCLE)
                    && SpentFuelAssemblyItem.cooled(rackMenu.quickMoveStack(player, 0)), "Wet endpoint or shift-click lost");
            var kilnMenu = player.inspect(kiln);
            for (var slot : kilnMenu.slots) {
                if (slot.index >= kilnMenu.portCount() && slot.getItem().is(FuelContent.SPENT.get())) {
                    kilnMenu.quickMoveStack(player, slot.index);
                    break;
                }
            }
            h.assertTrue(SpentFuelAssemblyItem.cooled(kilnMenu.getSlot(0).getItem()), "Transfer lost heat component");
        });
        h.runAfterDelay(655, () -> {
            var menu = player.inspect(kiln);
            h.assertTrue(menu.getSlot(3).getItem().is(FuelContent.WASTE.get().asItem())
                    && player.lastDiscoveryPacket().fuelSteps() == 3, "No sealed product");
            for (var exp : Experiment.stageTwo()) h.assertTrue(earned(player, exp), "No award for " + exp.id);
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().size() == 8,
                    "Unexpected automatic advancement");
            h.assertTrue(run(player, "discovery reset") == 1 && player.lastDiscoveryPacket().fuelSteps() == 0
                    && player.getData(GuideContent.DISCOVERY).discoveredParticles().isEmpty(), "Stage 2 reset failed");
            player.close();
            h.succeed();
        });
    }

    private static ItemStack craft(GameTestHelper h, ItemStack first, ItemStack second) {
        var level = h.getLevel();
        var input = CraftingInput.of(2, 1, List.of(first, second));
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .orElseThrow().value().assemble(input, level.registryAccess());
    }

    private static int stored(GameTestHelper h, RtgBlockEntity source) {
        return h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, source.getBlockPos().below(), Direction.UP)
                .getEnergyStored();
    }

    @GameTest(template = "lab", timeoutTicks = 260)
    public static void acceleratorRestocksBothApplicationMachines(GameTestHelper h) {
        var player = new LabTestPlayer(h.getLevel());
        var start = new BlockPos(5, 2, 6);
        var machines = new CyclotronBlockEntity[2];
        for (int i = 0; i < 2; i++) {
            var pos = start.east(4 * i);
            h.setBlock(pos.below(), PowerContent.BUFFER.get());
            h.setBlock(pos, ParticleContent.CYCLOTRON.get());
            var energy = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, h.absolutePos(pos.below()), Direction.UP);
            for (int j = 0; j < 8; j++) energy.receiveEnergy(512, false);
            machines[i] = h.getBlockEntity(pos);
            machines[i].inventory().insertItem(0, (i == 0 ? ParticleContent.MO98 : ParticleContent.CO59).toStack(), false);
            tune(player, player.inspect(machines[i]), Ion.DEUTERON);
        }
        h.setBlock(start.north(), AppsContent.MEDICAL.get());
        h.setBlock(start.east(4).north(), AppsContent.IRRADIATOR.get());
        MedicalGeneratorBlockEntity med = h.getBlockEntity(start.north());
        GammaIrradiatorBlockEntity food = h.getBlockEntity(start.east(4).north());
        h.runAfterDelay(100, () -> {
            var mo = machines[0].inventory().extractItem(1, 1, false);
            var co = machines[1].inventory().extractItem(1, 1, false);
            h.assertTrue(LabMachine.acceptsSample(mo, "mo99") && LabMachine.acceptsSample(co, "co60")
                    && med.inventory().insertItem(0, mo, false).isEmpty() && food.inventory().insertItem(0, co, false).isEmpty(),
                    "Synthesized samples not compatible");
            food.inventory().insertItem(1, new ItemStack(Items.APPLE), false);
            h.assertTrue(player.inspect(food).clickMenuButton(player, 0), "Cobalt rejected");
        });
        h.runAfterDelay(228, () -> {
            h.assertTrue(player.inspect(med).clickMenuButton(player, 0)
                    && med.inventory().getStackInSlot(1).is(AppsContent.TRACER.get())
                    && food.inventory().getStackInSlot(2).getOrDefault(AppsContent.IRRADIATED_FOOD.get(), false),
                    "No usable tracer or food");
            player.close();
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void obstructedFuelTankDoesNotPlacePartialDemo(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var base = h.absolutePos(new BlockPos(8, 1, 2));
            player.setYRot(0);
            player.setPos(Vec3.atBottomCenterOf(base));
            var obstacle = base.south(5).above(2);
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.CHEST.defaultBlockState());
            var chest = h.getLevel().getBlockEntity(obstacle);
            h.assertTrue(run(player, "demo fuel_cycle") == 0 && chest != null
                    && h.getLevel().getBlockEntity(obstacle) == chest && h.getLevel().isEmptyBlock(base.south(3).east(5).above())
                    && h.getLevel().isEmptyBlock(base.south(5).above()), "Obstruction caused partial placement");
            h.succeed();
        }
    }
}
