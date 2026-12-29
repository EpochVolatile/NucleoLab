package com.nucleolab.particle;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.machine.LabMachine;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.physics.particle.CyclotronModel.Target;
import com.nucleolab.physics.particle.RutherfordScatteringModel.Foil;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

public final class ParticleContent {
    public static final DeferredBlock<MachineBlock> CHAMBER = block("cloud_chamber",
            () -> new MachineBlock(CloudChamberBlockEntity::new));
    public static final DeferredBlock<ElectromagnetCoilBlock> COIL = block("electromagnet_coil", ElectromagnetCoilBlock::new);
    public static final Supplier<BlockEntityType<CloudChamberBlockEntity>> CHAMBER_ENTITY = ENTITIES.register("cloud_chamber",
            () -> BlockEntityType.Builder.of(CloudChamberBlockEntity::new, CHAMBER.get()).build(null));
    public static final Supplier<BlockEntityType<ElectromagnetCoilBlock.Entity>> COIL_ENTITY =
            ENTITIES.register("electromagnet_coil",
                    () -> BlockEntityType.Builder.of(ElectromagnetCoilBlock.Entity::new, COIL.get()).build(null));
    public static final MachineMenu.Layout CHAMBER_MENU = MachineMenu.Layout.sideBySide("cloud_chamber", 8,
            new MachineMenu.Port(156, 36, s -> LabMachine.acceptsSample(s, "u238", "ra226", "sr90", "cs137", "na22", "f18")));

    public static final DeferredItem<TargetItem> O18 = ITEMS.register("o18_target", () -> new TargetItem(Target.O18));
    public static final DeferredItem<TargetItem> NE22 = ITEMS.register("ne22_target", () -> new TargetItem(Target.NE22));
    public static final DeferredItem<TargetItem> MO98 = ITEMS.register("mo98_target", () -> new TargetItem(Target.MO98));
    public static final DeferredItem<TargetItem> CO59 = ITEMS.register("co59_target", () -> new TargetItem(Target.CO59));
    public static final DeferredBlock<MachineBlock> CYCLOTRON = block("cyclotron",
            () -> new FloorInstrumentBlock(CyclotronBlockEntity::new));
    public static final DeferredBlock<MachineBlock> BENCH = block("rutherford_bench",
            () -> new MachineBlock(RutherfordBenchBlockEntity::new));
    public static final Supplier<BlockEntityType<CyclotronBlockEntity>> CYCLOTRON_ENTITY = ENTITIES.register("cyclotron",
            () -> BlockEntityType.Builder.of(CyclotronBlockEntity::new, CYCLOTRON.get()).build(null));
    public static final Supplier<BlockEntityType<RutherfordBenchBlockEntity>> BENCH_ENTITY = ENTITIES.register("rutherford_bench",
            () -> BlockEntityType.Builder.of(RutherfordBenchBlockEntity::new, BENCH.get()).build(null));
    public static final MachineMenu.Layout CYCLOTRON_MENU = MachineMenu.Layout.sideBySide("cyclotron", 5,
            new MachineMenu.Port(156, 35, s -> s.getItem() instanceof TargetItem), MachineMenu.Port.output(286, 35));
    public static final MachineMenu.Layout BENCH_MENU = MachineMenu.Layout.sideBySide("rutherford_bench", 22,
            new MachineMenu.Port(156, 35, RutherfordBenchBlockEntity::alphaSource),
            new MachineMenu.Port(286, 35, s -> RutherfordBenchBlockEntity.foil(s) != Foil.NONE));

    private ParticleContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(ParticleContent::capabilities);
        bus.addListener(ParticleContent::payloads);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHAMBER_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BENCH_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CYCLOTRON_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CYCLOTRON_ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.input()));
    }

    private static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(SyncCloudChamberPayload.TYPE, SyncCloudChamberPayload.CODEC,
                (packet, context) -> NeoForge.EVENT_BUS.post(new SyncCloudChamberPayload.Received(packet)));
    }
}
