package com.nucleolab.power;

import com.nucleolab.machine.AutomationPorts;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

import static com.nucleolab.NucleoLab.*;

public final class PowerContent {
    public static final DeferredBlock<HeatExchangerBlock> EXCHANGER = block("heat_exchanger", HeatExchangerBlock::new);
    public static final DeferredBlock<SteamTurbineBlock> TURBINE = block("steam_turbine", SteamTurbineBlock::new);
    public static final DeferredBlock<EnergyBufferBlock> BUFFER = block("energy_buffer", EnergyBufferBlock::new);
    public static final Supplier<BlockEntityType<EnergyBufferBlock.Entity>> BUFFER_ENTITY = ENTITIES.register("energy_buffer",
            () -> BlockEntityType.Builder.of(EnergyBufferBlock.Entity::new, BUFFER.get()).build(null));
    public static final Supplier<BlockEntityType<HeatExchangerBlock.Entity>> HEAT_ENTITY = ENTITIES.register("heat_exchanger",
            () -> BlockEntityType.Builder.of(HeatExchangerBlock.Entity::new, EXCHANGER.get()).build(null));
    public static final Supplier<BlockEntityType<SteamTurbineBlock.Entity>> TURBINE_ENTITY = ENTITIES.register("steam_turbine",
            () -> BlockEntityType.Builder.of(SteamTurbineBlock.Entity::new, TURBINE.get()).build(null));

    private PowerContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(PowerContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HEAT_ENTITY.get(), (be, side) -> AutomationPorts.fluid(be,be.tank(),true));
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TURBINE_ENTITY.get(), (be, side) -> AutomationPorts.energy(be,be.output()));
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BUFFER_ENTITY.get(), (be, side) -> AutomationPorts.energy(be,be.storage()));
    }
}
