package com.nucleolab.gametest;

import com.nucleolab.fuel.GasCentrifugeBlockEntity;
import com.nucleolab.fuel.SpentFuelAssemblyItem;
import com.nucleolab.fuel.SpentFuelRackBlockEntity;
import com.nucleolab.fuel.VitrificationKilnBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.physics.radiation.ShieldingProfile;
import com.nucleolab.physics.reactor.DecayHeatModel;
import com.nucleolab.physics.reactor.ReactorControlInput;
import com.nucleolab.physics.reactor.ReactorSimulator;
import com.nucleolab.physics.reactor.XenonPoisonModel;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import com.nucleolab.reactor.PoolReactorMenu;
import com.nucleolab.reactor.PoolStructure;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.reactor.ReactorControlActionPayload;
import com.nucleolab.reactor.SyncReactorTelemetryPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.fuel.FuelContent.*;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.radiation.RadiationContent.BORAX;
import static com.nucleolab.radiation.RadiationContent.URANINITE;
import static com.nucleolab.reactor.ReactorControlActionPayload.Action.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class FuelCycleGameTests {
    @GameTest(template = "lab")
    public static void optInPeakPersistenceAndSafeExchange(GameTestHelper h) {
        var core = PoolFixture.standard(h);
        var level = h.getLevel();
        var registries = level.registryAccess();
        var pos = core.getBlockPos();
        var toggle = new ReactorControlActionPayload(pos, 5, TOGGLE_XENON);
        var swap = new ReactorControlActionPayload(pos, 5, EXCHANGE);
        var simulator = new ReactorSimulator(PoolStructure.REFERENCE);
        var control = new ReactorControlInput(.05, false, true, ReactorSimulator.POOL_COOLING);
        var buf = new FriendlyByteBuf(Unpooled.buffer());
        try (var player = new LabTestPlayer(level)) {
            h.assertTrue(!core.xenonEnabled() && core.setInsertion(.05), "Old pools must start without poison");
            var start = core.state();
            core.advance(8);
            var legacy = core.saveWithFullMetadata(registries);
            h.assertTrue(!legacy.contains("xenonLesson") && core.state().equals(simulator.step(start, control, true, 8)),
                    "Default pool drifted");
            player.setPos(pos.north().getCenter());
            h.assertTrue(!toggle.apply(player), "Toggle without menu");
            var panel = new PoolReactorMenu(5, player.getInventory(), pos);
            player.containerMenu = panel;
            player.setPos(pos.north(18).getCenter());
            h.assertTrue(!toggle.apply(player), "Remote Xe toggle");
            player.setPos(pos.north().getCenter());
            h.assertTrue(toggle.apply(player) && core.xenonEnabled() && !swap.apply(player), "Early fuel exchange");
            core.advance(34);
            double before = core.xenon().state().xenon();
            h.assertTrue(core.xenon().spent() && !swap.apply(player) && core.xenon().state().deltaK() < 0
                    && Math.abs(core.state().keff() - simulator.keff(.05, core.state().coreTempKelvin())
                    - core.xenon().state().deltaK()) < 1e-12, "Feedback lost or live discharge accepted");
            h.assertTrue(new ReactorControlActionPayload(pos, 5, SCRAM).apply(player), "No emergency shutdown");
            core.advance(12);
            panel.broadcastChanges();
            h.assertTrue(core.state().scramActive() && core.xenon().state().xenon() > before
                    && !earned(player, Experiment.FUEL_CYCLE) && !swap.apply(player), "Peak granted too early or free fuel");
            var transientState = core.xenon();
            var snapshot = core.saveWithFullMetadata(registries);
            core.loadWithComponents(legacy, registries);
            h.assertTrue(!core.xenonEnabled() && core.xenon().equals(XenonPoisonModel.Lesson.EMPTY), "Legacy tag leaked Xe");
            core.loadWithComponents(snapshot, registries);
            h.assertTrue(core.xenonEnabled() && core.xenon().equals(transientState), "Transient lost on reload");
            SyncReactorTelemetryPayload.CODEC.encode(buf, core.telemetry());
            h.assertTrue(core.telemetry().equals(SyncReactorTelemetryPayload.CODEC.decode(buf)) && !buf.isReadable(),
                    "Xe telemetry mismatch");
            core.advance(75);
            h.assertTrue(core.xenon().phase() == XenonPoisonModel.Phase.PAST_PEAK
                    && core.xenon().peak() > core.xenon().state().xenon() && !earned(player, Experiment.FUEL_CYCLE),
                    "Missing transient or granted without observation");
            panel.broadcastChanges();
            h.assertTrue(earned(player, Experiment.FUEL_CYCLE) && player.lastDiscoveryPacket().fuelSteps() == 3,
                    "Peak should suffice without the fuel stations");
            var inventory = player.getInventory();
            inventory.setItem(0, ReactorContent.FUEL.toStack(2));
            h.assertTrue(swap.apply(player) && !swap.apply(player) && core.state().scramActive() && !core.xenon().spent()
                    && inventory.countItem(ReactorContent.FUEL.get().asItem()) == 1 && inventory.countItem(SPENT.get()) == 1,
                    "Fuel exchange duplicated items or released trip");
            h.assertTrue(SpentFuelAssemblyItem.heat(inventory.getItem(inventory.findSlotMatchingItem(SPENT.toStack()))) == 1,
                    "Discharged assembly was not hot");
            h.assertTrue(toggle.apply(player) && !core.xenonEnabled() && core.state().scramActive() && core.interlock(),
                    "Turning off Xe bypassed shutdown");
            h.succeed();
        } finally {
            buf.release();
        }
    }

    @GameTest(template = "lab")
    public static void oneDischargeAcrossTwoOpenConsolesAndFullInventories(GameTestHelper h) {
        var core = PoolFixture.standard(h);
        var pos = core.getBlockPos();
        var exchange = new ReactorControlActionPayload(pos, 5, EXCHANGE);
        try (var first = new LabTestPlayer(h.getLevel()); var second = new LabTestPlayer(h.getLevel())) {
            for (var player : java.util.List.of(first, second)) {
                player.setPos(pos.north().getCenter());
                var inventory = player.getInventory();
                for (int i = 1; i < inventory.items.size(); i++) inventory.setItem(i, new ItemStack(Items.STONE, 64));
                player.containerMenu = new PoolReactorMenu(5, inventory, pos);
            }
            var a = first.getInventory();
            var b = second.getInventory();
            a.setItem(0, ReactorContent.FUEL.toStack(2));
            b.setItem(0, ReactorContent.FUEL.toStack());
            h.assertTrue(core.setInsertion(.05)
                    && new ReactorControlActionPayload(pos, 5, TOGGLE_XENON).apply(first), "Cannot start Xe");
            core.advance(40);
            core.scram();
            h.assertTrue(core.xenon().spent() && a.getFreeSlot() < 0 && b.getFreeSlot() < 0, "Test setup");
            h.assertTrue(!exchange.apply(first) && core.xenon().spent() && a.getItem(0).getCount() == 2
                    && a.countItem(SPENT.get()) == 0, "Full inventory lost an item");
            h.assertTrue(exchange.apply(second) && b.getItem(0).is(SPENT.get())
                    && b.countItem(ReactorContent.FUEL.get().asItem()) == 0, "Freed slot did not receive spent fuel");
            a.setItem(1, ItemStack.EMPTY);
            h.assertTrue(!exchange.apply(first) && !exchange.apply(second) && core.state().scramActive()
                    && !core.xenon().spent() && a.getItem(0).getCount() == 2
                    && a.countItem(SPENT.get()) + b.countItem(SPENT.get()) == 1, "Duplicate discharge");
            h.succeed();
        }
    }

    @GameTest(template = "lab", timeoutTicks = 170)
    public static void conserveFeedAndFeThroughPowerLossAndBlockedOutput(GameTestHelper h) {
        var pos = new BlockPos(4, 3, 4);
        h.setBlock(pos, CENTRIFUGE.get());
        GasCentrifugeBlockEntity machine = h.getBlockEntity(pos);
        var world = h.getLevel();
        var energy = world.getCapability(Capabilities.EnergyStorage.BLOCK, machine.getBlockPos(), Direction.DOWN);
        var slots = world.getCapability(Capabilities.ItemHandler.BLOCK, machine.getBlockPos(), Direction.NORTH);
        h.assertTrue(energy != null && energy.canReceive() && !energy.canExtract() && slots != null
                && !slots.insertItem(0, BORAX.toStack(), false).isEmpty() && slots.insertItem(0, URANINITE.toStack(), false).isEmpty()
                && !slots.insertItem(1, PELLET.toStack(), false).isEmpty(), "Centrifuge port predicates");
        energy.receiveEnergy(240, false);
        h.runAfterDelay(28, () -> {
            h.assertTrue(!slots.getStackInSlot(0).isEmpty() && slots.getStackInSlot(1).isEmpty()
                    && energy.getEnergyStored() == 0, "Free enrichment during outage");
            var saved = machine.saveWithFullMetadata(world.registryAccess());
            h.assertTrue(saved.getInt("progress") == 10, "Wrong partial progress");
            machine.loadWithComponents(saved, world.registryAccess());
            for (int i = 0; i < 4; i++) energy.receiveEnergy(512, false);
        });
        h.runAfterDelay(105, () -> {
            var product = slots.extractItem(1, 1, false);
            h.assertTrue(product.is(PELLET.get()) && slots.getStackInSlot(2).is(DEPLETED.get())
                    && slots.getStackInSlot(0).isEmpty() && energy.getEnergyStored() == 368, "Failed to finish one batch");
            slots.insertItem(0, URANINITE.toStack(), false);
        });
        h.runAfterDelay(143, () -> {
            h.assertTrue(energy.getEnergyStored() == 368 && slots.getStackInSlot(0).is(URANINITE.get().asItem())
                    && slots.getStackInSlot(1).isEmpty() && slots.getStackInSlot(2).getCount() == 1, "Tails overwritten");
            h.setBlock(pos.east(), SHIELD.get());
            h.assertTrue(RadiationField.profile(h.getBlockState(pos.east())).equals(ShieldingProfile.DEPLETED)
                    && ShieldingProfile.DEPLETED.muGamma() > ShieldingProfile.CONCRETE.muGamma(), "Missing heavy shield");
            h.succeed();
        });
    }

    @GameTest(template = "lab", timeoutTicks = 270)
    public static void waterLossPausesAndBareRackDoesNotCool(GameTestHelper h) {
        var pos = new BlockPos(6, 2, 8);
        var level = h.getLevel();
        h.setBlock(pos.below(), Blocks.STONE);
        for (var dir : Direction.Plane.HORIZONTAL) {
            h.setBlock(pos.relative(dir), Blocks.GLASS);
            h.setBlock(pos.relative(dir).above(), Blocks.GLASS);
        }
        h.setBlock(pos, RACK.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        SpentFuelRackBlockEntity rack = h.getBlockEntity(pos);
        var slots = rack.inventory();
        h.assertTrue(rack.emission().isEmpty() && !rack.submerged() && slots.insertItem(0, SPENT.toStack(), false).isEmpty(),
                "Need water above the rack");
        double dry = rack.emission().orElseThrow().strength().gamma();
        double[] heat = new double[1];
        h.runAfterDelay(26, () -> {
            h.assertTrue(SpentFuelAssemblyItem.heat(slots.getStackInSlot(0)) == 1, "Dry cooling");
            h.setBlock(pos.above(), Blocks.WATER);
            h.assertTrue(rack.submerged() && rack.emission().orElseThrow().strength().gamma() < dry / 50,
                    "Water did not attenuate the field");
        });
        h.runAfterDelay(165, () -> {
            var snapshot = rack.saveWithFullMetadata(level.registryAccess());
            var item = slots.extractItem(0, 1, false);
            heat[0] = SpentFuelAssemblyItem.heat(item);
            h.assertTrue(rack.emission().isEmpty() && DecayHeatModel.stage(heat[0]) == DecayHeatModel.Stage.COOLING,
                    "Heat stage or transfer failed");
            h.setBlock(pos.above(), Blocks.AIR);
            rack.loadWithComponents(snapshot, level.registryAccess());
            h.assertTrue(!rack.submerged() && rack.emission().orElseThrow().strength().gamma() > 10,
                    "Heat or gamma lost during reload");
        });
        h.runAfterDelay(220, () -> {
            h.assertTrue(SpentFuelAssemblyItem.heat(slots.getStackInSlot(0)) == heat[0], "Heat changed while uncovered");
            h.setBlock(pos.above(), Blocks.WATER);
        });
        h.runAfterDelay(250, () -> {
            h.assertTrue(SpentFuelAssemblyItem.heat(slots.getStackInSlot(0)) < heat[0], "Cooling failed to resume");
            h.succeed();
        });
    }

    @GameTest(template = "lab", timeoutTicks = 175)
    public static void kilnRejectsHeatAndNeverGrantsTheCycleAlone(GameTestHelper h) {
        var pos = new BlockPos(6, 3, 6);
        h.setBlock(pos, KILN.get());
        VitrificationKilnBlockEntity kiln = h.getBlockEntity(pos);
        var world = h.getLevel();
        var energy = world.getCapability(Capabilities.EnergyStorage.BLOCK, kiln.getBlockPos(), Direction.UP);
        var slots = kiln.inventory();
        h.assertTrue(energy != null && energy.canReceive() && !energy.canExtract()
                && !slots.insertItem(0, SPENT.toStack(), false).isEmpty(), "Hot fuel or wrong FE capability");
        var cooled = SPENT.toStack();
        cooled.set(HEAT.get(), DecayHeatModel.step(1, true, 21));
        slots.insertItem(0, cooled, false);
        slots.insertItem(1, new ItemStack(Items.GLASS), false);
        slots.insertItem(2, BORAX.toStack(), false);
        h.runAfterDelay(30, () -> {
            h.assertTrue(slots.getStackInSlot(3).isEmpty() && SpentFuelAssemblyItem.cooled(slots.getStackInSlot(0)),
                    "No power consumed feedstock");
            for (int i = 0; i < 7; i++) energy.receiveEnergy(512, false);
        });
        h.runAfterDelay(150, () -> {
            try (var player = new LabTestPlayer(world)) {
                player.inspect(kiln);
                var item = slots.extractItem(3, 1, false);
                h.assertTrue(item.is(WASTE.get().asItem()) && slots.getStackInSlot(0).isEmpty()
                        && slots.getStackInSlot(1).isEmpty() && slots.getStackInSlot(2).isEmpty()
                        && energy.getEnergyStored() == 384, "Kiln mass or energy loss");
                h.assertTrue(!earned(player, Experiment.FUEL_CYCLE), "Skipped prior stations");
                h.setBlock(pos.east(), WASTE.get());
                var sealed = (RadiationEmitter) h.getBlockEntity(pos.east());
                h.assertTrue(sealed.emission().orElseThrow().strength().equals(DecayHeatModel.SEALED_WASTE)
                        && RadiationField.sources(world, RadiationField.center(kiln.getBlockPos().east()), 0).size() == 1,
                        "Sealed waste must retain a small photon field");
                h.succeed();
            }
        });
    }
}
