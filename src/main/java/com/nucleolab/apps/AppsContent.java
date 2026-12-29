package com.nucleolab.apps;

import com.nucleolab.machine.AutomationPorts;
import com.mojang.serialization.Codec;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.sample.NuclideSampleComponent;
import com.nucleolab.sample.SampleContent;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

public final class AppsContent {
    public static final Supplier<DataComponentType<Boolean>> IRRADIATED_FOOD = COMPONENTS.register("irradiated_food",
            () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());
    public static final Supplier<DataComponentType<SelectedSeedsItem.Crop>> SEED_CROP = COMPONENTS.register("seed_crop",
            () -> DataComponentType.<SelectedSeedsItem.Crop>builder().persistent(SelectedSeedsItem.Crop.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(SelectedSeedsItem.Crop.CODEC)).build());

    public static final DeferredItem<TracerItem> TRACER = ITEMS.register("tc99m_tracer", TracerItem::new);
    public static final DeferredItem<SelectedSeedsItem> SEEDS = ITEMS.register("selected_seeds", SelectedSeedsItem::new);
    public static final DeferredItem<Item> PU_CORE = cartridge("pu238");
    public static final DeferredItem<Item> SR_CORE = cartridge("sr90");

    public static final DeferredBlock<MachineBlock> MEDICAL = block("medical_isotope_generator",
            () -> new MachineBlock(MedicalGeneratorBlockEntity::new));
    public static final DeferredBlock<MachineBlock> IRRADIATOR = block("gamma_irradiator",
            () -> new FloorInstrumentBlock(GammaIrradiatorBlockEntity::new));
    public static final DeferredBlock<MachineBlock> RTG = block("rtg_generator",
            () -> new MachineBlock(RtgBlockEntity::new));

    public static final Supplier<BlockEntityType<MedicalGeneratorBlockEntity>> MEDICAL_ENTITY =
            ENTITIES.register("medical_isotope_generator",
                    () -> BlockEntityType.Builder.of(MedicalGeneratorBlockEntity::new, MEDICAL.get()).build(null));
    public static final Supplier<BlockEntityType<GammaIrradiatorBlockEntity>> IRRADIATOR_ENTITY =
            ENTITIES.register("gamma_irradiator",
                    () -> BlockEntityType.Builder.of(GammaIrradiatorBlockEntity::new, IRRADIATOR.get()).build(null));
    public static final Supplier<BlockEntityType<RtgBlockEntity>> RTG_ENTITY = ENTITIES.register("rtg_generator",
            () -> BlockEntityType.Builder.of(RtgBlockEntity::new, RTG.get()).build(null));

    public static final MachineMenu.Layout MEDICAL_MENU = new MachineMenu.Layout("medical_isotope_generator", 2,
            new Port(23, 53, s -> LabMachine.acceptsSample(s, "mo99")), Port.output(263, 53));
    public static final MachineMenu.Layout IRRADIATOR_MENU = new MachineMenu.Layout("gamma_irradiator", 5,
            new Port(23, 53, s -> LabMachine.acceptsSample(s, "co60")),
            new Port(81, 53, GammaIrradiatorBlockEntity::accepts), Port.output(263, 53));
    public static final MachineMenu.Layout RTG_MENU = new MachineMenu.Layout("rtg_generator", 6,
            new Port(23, 55, AppsContent::acceptsCore));

    private AppsContent() {}

    private static DeferredItem<Item> cartridge(String id) {
        return ITEMS.register(id + "_cartridge", () -> new Item(new Item.Properties().stacksTo(1)
                .component(SampleContent.COMPONENT.get(), NuclideSampleComponent.fresh(id).identify())));
    }

    public static boolean acceptsCore(ItemStack stack) {
        var data = stack.get(SampleContent.COMPONENT.get());
        return LabMachine.acceptsSample(stack, "pu238", "sr90") || data != null &&
                (stack.is(PU_CORE.get()) && data.primaryNuclideId().equals("pu238")
                || stack.is(SR_CORE.get()) && data.primaryNuclideId().equals("sr90"));
    }

    public static void register(IEventBus bus) {
        bus.addListener(AppsContent::capabilities);
        NeoForge.EVENT_BUS.addListener(TracerItem::scan);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MEDICAL_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, IRRADIATOR_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RTG_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, RTG_ENTITY.get(), (be, side) -> AutomationPorts.energy(be,be.output()));
    }
}
