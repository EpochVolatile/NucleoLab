package com.nucleolab;

import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.advancedeng.AdvancedEngContent;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.collider.ColliderContent;
import com.nucleolab.command.LabCommands;
import com.nucleolab.data.ModDataGenerators;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.ic.IcContent;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.radiation.RadiationSafetyBadgeItem;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.power.PowerContent;
import com.nucleolab.sample.SampleContent;
import net.minecraft.world.inventory.MenuType;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import com.nucleolab.geometry.FittingIndex;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(NucleoLab.MODID)
public final class NucleoLab {
    public static final String MODID = "nucleolab";
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredBlock<com.nucleolab.machine.ArcSection> ARC_SECTION =
            BLOCKS.register("arc_section", com.nucleolab.machine.ArcSection::new);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> ARC_ITEM = ITEMS.registerSimpleBlockItem(ARC_SECTION);
    public static final DeferredBlock<com.nucleolab.machine.ArcSection.Field> FIELD_SECTION =
            BLOCKS.register("field_section", com.nucleolab.machine.ArcSection.Field::new);
    public static final DeferredItem<net.minecraft.world.item.BlockItem> FIELD_ITEM = ITEMS.registerSimpleBlockItem(FIELD_SECTION);
    public static final DeferredBlock<com.nucleolab.machine.InstrumentSection> INSTRUMENT_SECTION =
            BLOCKS.register("instrument_section", com.nucleolab.machine.InstrumentSection::new);
    public static final DeferredBlock<com.nucleolab.oncology.StationTop> STATION_TOP =
            BLOCKS.register("station_top", com.nucleolab.oncology.StationTop::new);
    public static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);
    // Level-local and deliberately not serialized. Reloads rebuild from actual block entities.
    public static final java.util.function.Supplier<AttachmentType<FittingIndex>> FITTINGS =
            ATTACHMENTS.register("fittings", () -> AttachmentType.builder(FittingIndex::new).build());
    public static final DeferredItem<RadiationSafetyBadgeItem> LAB_BADGE =
            ITEMS.register("lab_badge", RadiationSafetyBadgeItem::new);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public NucleoLab(IEventBus bus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, LabClientConfig.SPEC);
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, com.nucleolab.climate.ClimateData.CONFIG);
        com.nucleolab.climate.ClimateContent.register(bus);
        com.nucleolab.oncology.Clinic.register(bus);
        com.nucleolab.engineering.Engineering.register(bus);
        com.nucleolab.museum.Museum.register(bus);
        com.nucleolab.xfel.Xfel.register(bus);
        com.nucleolab.orbital.Orbit.register(bus);
        com.nucleolab.field.Field.register(bus);
        com.nucleolab.process.Materials.register();
        com.nucleolab.process.ProcessRecipe.register(bus);
        com.nucleolab.isotope.Isotopes.register(bus);
        com.nucleolab.light.Lighting.register(bus);
        com.nucleolab.grid.Grid.register(bus);
        com.nucleolab.hv.HighVoltage.register(bus);
        com.nucleolab.town.Town.register();
        com.nucleolab.expedition.Expedition.register(bus);
        com.nucleolab.expedition.Polar.register();
        com.nucleolab.ocean.SeaLab.register(bus);
        LabSounds.register(bus);
        com.nucleolab.server.Telemetry.register(bus);
        com.nucleolab.guide.SectionHint.register(bus);
        com.nucleolab.command.PlannedPlacement.register();
        com.nucleolab.team.Access.register();
        RadiationContent.register(bus);
        SampleContent.register(bus);
        ReactorContent.register(bus);
        PowerContent.register(bus);
        AppsContent.register(bus);
        ParticleContent.register(bus);
        FuelContent.register(bus);
        FusionContent.register(bus);
        FusionLabContent.register(bus);
        DetectorContent.register(bus);
        IcContent.register(bus);
        AdvancedContent.register(bus);
        MetrologyContent.register(bus);
        AcceleratorContent.register(bus);
        MegascienceContent.register(bus);
        AdvancedEngContent.register(bus);
        FrontierContent.register(bus);
        MedicineContent.init(bus);
        NobelContent.init(bus);
        QuantumContent.init(bus);
        AppliedContent.init(bus);
        CentennialContent.init(bus);
        HistoryContent.init(bus);
        PrecisionContent.init(bus);
        CosmosContent.init(bus);
        EngFrontierContent.init(bus);
        Grand20Content.init(bus);
        QuantumBioContent.init(bus);
        Civ22Content.init(bus);
        ColliderContent.register(bus);
        PlantContent.register(bus);
        GuideContent.register(bus);
        TABS.register("lab", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.nucleolab"))
                .icon(LAB_BADGE::toStack)
                .displayItems((params, output) -> {
                    ITEMS.getEntries().forEach(item -> {
                        // A blank serialised lot cannot be used. Creative labs get live lots from the demo.
                        if (!(item.get() instanceof com.nucleolab.isotope.LotItem)
                                && !(item.get() instanceof com.nucleolab.museum.Specimen)
                                && item.get()!=com.nucleolab.engineering.Engineering.PROOF.get()) output.accept(item.get());
                    });
                    SampleContent.references(output);
                    DetectorContent.references(output);
                    for (var piece:com.nucleolab.museum.Piece.ALL) output.accept(com.nucleolab.museum.Stamp.study(piece).item());
                })
                .build());
        BLOCKS.register(bus);
        COMPONENTS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        ATTACHMENTS.register(bus);
        TABS.register(bus);
        bus.addListener(ModDataGenerators::gather);
        NeoForge.EVENT_BUS.addListener(LabCommands::register);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static <B extends Block> DeferredBlock<B> block(String name, Supplier<B> factory) {
        var block = BLOCKS.register(name, factory);
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }
}
