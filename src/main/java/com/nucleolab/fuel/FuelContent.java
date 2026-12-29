package com.nucleolab.fuel;

import com.nucleolab.machine.AutomationPorts;
import com.mojang.serialization.Codec;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.physics.reactor.CentrifugeCascadeModel;
import com.nucleolab.radiation.RadiationContent;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

public final class FuelContent {
    public static final Supplier<DataComponentType<Double>> HEAT = COMPONENTS.register("decay_heat",
            () -> DataComponentType.<Double>builder().persistent(Codec.doubleRange(0, 1))
                    .networkSynchronized(ByteBufCodecs.DOUBLE).build());
    public static final DeferredItem<FuelMaterialItem> PELLET = ITEMS.register("enriched_uranium_pellet",
            () -> new FuelMaterialItem(CentrifugeCascadeModel.BATCH.enriched()));
    public static final DeferredItem<FuelMaterialItem> DEPLETED = ITEMS.register("depleted_uranium_ingot",
            () -> new FuelMaterialItem(CentrifugeCascadeModel.BATCH.depleted()));
    public static final DeferredItem<SpentFuelAssemblyItem> SPENT =
            ITEMS.register("spent_fuel_assembly", SpentFuelAssemblyItem::new);
    public static final DeferredBlock<Block> SHIELD = block("depleted_uranium_block",
            () -> new Block(Block.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<MachineBlock> CENTRIFUGE = block("gas_centrifuge",
            () -> new FloorInstrumentBlock(GasCentrifugeBlockEntity::new));
    public static final DeferredBlock<SpentFuelRackBlock> RACK = block("spent_fuel_rack", SpentFuelRackBlock::new);
    public static final DeferredBlock<MachineBlock> KILN = block("vitrification_kiln",
            () -> new FloorInstrumentBlock(VitrificationKilnBlockEntity::new));
    public static final DeferredBlock<VitrifiedWasteBlock> WASTE = block("vitrified_waste_block", VitrifiedWasteBlock::new);
    public static final Supplier<BlockEntityType<GasCentrifugeBlockEntity>> CENTRIFUGE_ENTITY = ENTITIES.register(
            "gas_centrifuge", () -> BlockEntityType.Builder.of(GasCentrifugeBlockEntity::new, CENTRIFUGE.get()).build(null));
    public static final Supplier<BlockEntityType<SpentFuelRackBlockEntity>> RACK_ENTITY = ENTITIES.register(
            "spent_fuel_rack", () -> BlockEntityType.Builder.of(SpentFuelRackBlockEntity::new, RACK.get()).build(null));
    public static final Supplier<BlockEntityType<VitrificationKilnBlockEntity>> KILN_ENTITY = ENTITIES.register(
            "vitrification_kiln", () -> BlockEntityType.Builder.of(VitrificationKilnBlockEntity::new, KILN.get()).build(null));
    public static final Supplier<BlockEntityType<VitrifiedWasteBlock.Sealed>> WASTE_ENTITY = ENTITIES.register(
            "vitrified_waste_block", () -> BlockEntityType.Builder.of(VitrifiedWasteBlock.Sealed::new, WASTE.get()).build(null));
    public static final MachineMenu.Layout CENTRIFUGE_MENU = new MachineMenu.Layout("gas_centrifuge", 2,
            new Port(23, 57, s -> s.is(RadiationContent.URANINITE.get().asItem()) || s.is(com.nucleolab.field.Field.GAS.get())),
            Port.output(263, 37), Port.output(263, 77));
    public static final MachineMenu.Layout RACK_MENU = new MachineMenu.Layout("spent_fuel_rack", 2,
            new Port(24, 59, s -> s.is(SPENT.get()), true));
    public static final MachineMenu.Layout KILN_MENU = new MachineMenu.Layout("vitrification_kiln", 2,
            new Port(23, 54, SpentFuelAssemblyItem::cooled),
            new Port(85, 54, s -> s.is(Items.GLASS)),
            new Port(147, 54, s -> s.is(RadiationContent.BORAX.get().asItem())), Port.output(260, 54));

    private FuelContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(FuelContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CENTRIFUGE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RACK_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, KILN_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CENTRIFUGE_ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.input()));
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, KILN_ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.input()));
    }
}
