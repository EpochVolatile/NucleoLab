package com.nucleolab.gametest;

import com.nucleolab.power.SteamTurbineBlock;
import com.nucleolab.reactor.PoolReactorMenu;
import com.nucleolab.reactor.ReactorControlActionPayload;
import com.nucleolab.reactor.ReactorControlActionPayload.Action;
import com.nucleolab.reactor.SyncReactorTelemetryPayload;
import io.netty.buffer.Unpooled;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.PoolFixture.*;
import static com.nucleolab.power.PowerContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class PowerLoopGameTests {
    @GameTest(template = "lab")
    public static void criticalPoolDrivesRealCapabilities(GameTestHelper h) {
        var reactor = standard(h);
        var heat = PANEL.north();
        var turbine = PANEL.north(2);
        h.setBlock(heat, EXCHANGER.get());
        h.setBlock(turbine, TURBINE.get());
        var water = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(heat), Direction.UP);
        var output = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, h.absolutePos(turbine), Direction.NORTH);
        h.assertTrue(water != null && output != null && output.canExtract() && !output.canReceive(), "Incorrect capabilities");
        h.assertTrue(water.fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.EXECUTE) == 0, "Lava accepted");
        reactor.setInsertion(0.1);
        reactor.advance(100);
        h.assertTrue(output.getEnergyStored() == 0 && reactor.fePerTick() == 0, "Dry exchanger produced energy");
        h.assertTrue(water.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE) == 1000, "Water rejected");
        h.runAfterDelay(15, () -> {
            int stored = output.getEnergyStored();
            h.assertTrue(reactor.state().keff() >= 0.98 && reactor.state().keff() <= 1.02, "Core not in critical band");
            h.assertTrue(stored > 0 && reactor.fePerTick() > 0, "Turbine did not generate FE on server ticks");
            int extracted = output.extractEnergy(100, true);
            h.assertTrue(extracted > 0 && output.getEnergyStored() == stored, "Simulated extraction changed energy");
            h.assertTrue(output.extractEnergy(extracted, false) == extracted && output.getEnergyStored() == stored - extracted,
                    "FE extraction was not conserved");
            h.assertTrue(water.getFluidInTank(0).getAmount() == 1000, "Closed loop lost water");
            var lookup = h.getLevel().registryAccess();
            SteamTurbineBlock.Entity original = h.getBlockEntity(turbine);
            var restored = new SteamTurbineBlock.Entity(original.getBlockPos(), original.getBlockState());
            restored.loadWithComponents(original.saveWithFullMetadata(lookup), lookup);
            h.assertTrue(restored.output().getEnergyStored() == output.getEnergyStored(), "Turbine lost FE on reload");
            water.drain(1000, FluidAction.EXECUTE);
            reactor.advance(1);
            h.assertTrue(reactor.fePerTick() == 0 && output.getEnergyStored() == stored - extracted, "Dry loop kept running");
            water.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE);
            reactor.scram();
            reactor.advance(2);
            h.assertTrue(reactor.fePerTick() == 0 && output.getEnergyStored() == stored - extracted, "Shutdown produced FE");
            h.succeed();
        });
    }

    @GameTest(template = "lab")
    public static void validateActionsAndTelemetry(GameTestHelper h) {
        var core = standard(h);
        var pos = core.getBlockPos();
        core.advance(0.25);
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try (var player = new LabTestPlayer(h.getLevel())) {
            var menu = new PoolReactorMenu(8, player.getInventory(), pos);
            var withdraw = new ReactorControlActionPayload(pos, 8, Action.WITHDRAW);
            player.setPos(pos.getCenter().add(0, 0, -1));
            h.assertTrue(!withdraw.apply(player), "Accepted action without open menu");
            player.containerMenu = menu;
            h.assertTrue(!new ReactorControlActionPayload(pos, 7, Action.WITHDRAW).apply(player), "Stale menu id accepted");
            h.assertTrue(!new ReactorControlActionPayload(pos.east(), 8, Action.WITHDRAW).apply(player), "Position mismatch accepted");
            player.setPos(pos.getCenter().add(20, 0, 0));
            h.assertTrue(!withdraw.apply(player) && core.insertion() == 1, "Remote action accepted");
            player.setPos(pos.getCenter().add(0, 0, -1));
            player.getAbilities().mayBuild = false;
            h.assertTrue(!withdraw.apply(player), "Read-only player changed state");
            player.getAbilities().mayBuild = true;
            ReactorControlActionPayload.CODEC.encode(buffer, withdraw);
            var decoded = ReactorControlActionPayload.CODEC.decode(buffer);
            h.assertTrue(withdraw.equals(decoded) && decoded.apply(player) && core.insertion() == 0.95, "Valid action failed");
            h.assertTrue(new ReactorControlActionPayload(pos, 8, Action.TOGGLE_INTERLOCK).apply(player) && !core.interlock(),
                    "Interlock command failed");
            h.assertTrue(new ReactorControlActionPayload(pos, 8, Action.SCRAM).apply(player)
                    && core.state().scramActive() && !withdraw.apply(player), "SCRAM action did not latch");
            SyncReactorTelemetryPayload.CODEC.encode(buffer, core.telemetry());
            var telemetry = SyncReactorTelemetryPayload.CODEC.decode(buffer);
            h.assertTrue(telemetry.equals(core.telemetry()) && !buffer.isReadable(), "Telemetry altered in transit");
            h.assertTrue(new ReactorControlActionPayload(pos, 8, Action.RESET).apply(player)
                    && core.insertion() == 1 && !core.state().scramActive(), "Reset failed");
            h.succeed();
        } finally {
            buffer.release();
        }
    }
}
