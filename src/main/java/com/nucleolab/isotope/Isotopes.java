package com.nucleolab.isotope;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.field.Field;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.physics.apps.SourceModel;
import com.nucleolab.physics.apps.SourceModel.Family;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.sample.SampleContent;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

public final class Isotopes {
    private Isotopes() {}

    public static final Supplier<DataComponentType<SourceLot>> LOT = COMPONENTS.register("source_lot",
            () -> DataComponentType.<SourceLot>builder().persistent(SourceLot.CODEC)
                    .networkSynchronized(SourceLot.STREAM).build());
    public static final DeferredItem<Item> JACKET = ITEMS.registerSimpleItem("source_jacket");
    public static final DeferredItem<Item> JUNCTION = ITEMS.registerSimpleItem("diamond_junction");
    public static final DeferredItem<Item> COUPLE = ITEMS.registerSimpleItem("thermopile_stack");
    public static final DeferredItem<LotItem> RETURN = ITEMS.register("return_capsule", LotItem::new);
    public static final DeferredItem<LotItem> SEALED = ITEMS.register("assayed_source", LotItem::new);
    private static final Map<Isotope, DeferredItem<LotItem>> CELLS = new EnumMap<>(Isotope.class);
    static {
        for (var isotope : Isotope.values()) if (isotope.family != Family.TRANSMISSION)
            CELLS.put(isotope, ITEMS.register(isotope.id + "_power_module", LotItem::new));
    }

    public static final DeferredBlock<SourceStation> RABBIT = block("isotope_rabbit",
            () -> new SourceStation(Stage.RETURN));
    public static final DeferredBlock<SourceStation> ASSAY = block("source_assay",
            () -> new SourceStation(Stage.ASSAY));
    public static final DeferredBlock<SourceStation> PRESS = block("isotope_cell_press",
            () -> new SourceStation(Stage.PRESS));
    public static final DeferredBlock<SourceStation> DOCK = block("isotope_power_dock",
            () -> new SourceStation(Stage.POWER));
    public static final DeferredBlock<SourceStation> GAUGE = block("transmission_gauge",
            () -> new SourceStation(Stage.GAUGE));
    public static final DeferredBlock<SourceStation.Receiver> RECEIVER =
            block("transmission_receiver", SourceStation.Receiver::new);
    public static final Supplier<BlockEntityType<SourceBench>> TYPE = ENTITIES.register("source_bench", () ->
            BlockEntityType.Builder.of(SourceBench::new, RABBIT.get(), ASSAY.get(), PRESS.get(), DOCK.get(), GAUGE.get())
                    .build(null));

    public enum Stage {
        RETURN("isotope_rabbit", 120, 3, new Port(29, 57, Isotopes::target), Port.output(102, 57)),
        ASSAY("source_assay", 80, 4, new Port(17, 57, Isotopes::feed),
                new Port(56, 57, s -> s.is(JACKET.get())), Port.output(105, 57)),
        PRESS("isotope_cell_press", 100, 6, new Port(17, 57, s -> sealed(s, false)),
                new Port(56, 57, s -> s.is(JUNCTION.get()) || s.is(COUPLE.get())), Port.output(105, 57)),
        POWER("isotope_power_dock", 0, 0, new Port(58, 57, Isotopes::module)),
        GAUGE("transmission_gauge", 0, 0, new Port(58, 57, s -> sealed(s, true)));

        public final String key;
        public final int duration, cost;
        public final MachineMenu.Layout layout;
        Stage(String key, int duration, int cost, Port... ports) {
            this.key = key;
            this.duration = duration;
            this.cost = cost;
            this.layout = MachineMenu.Layout.sideBySide(key, 13, ports);
        }
        public boolean production() { return duration > 0; }
    }

    private static boolean target(ItemStack stack) {
        return SourceLot.read(stack) == null && (stack.is(Field.NI62.get()) || stack.is(ParticleContent.CO59.get()));
    }
    private static boolean feed(ItemStack stack) {
        if (stack.is(Field.NI63.get())) return SourceLot.read(stack) == null;
        if (stack.is(RETURN.get())) {
            var lot = SourceLot.read(stack);
            return lot != null && (lot.isotope() == Isotope.NICKEL || lot.isotope() == Isotope.COBALT);
        }
        var sample = stack.get(SampleContent.COMPONENT.get());
        return SourceLot.read(stack) == null && stack.is(SampleContent.SAMPLE.get()) && sample != null
                && Isotope.find(sample.primaryNuclideId()).isPresent();
    }
    private static boolean sealed(ItemStack stack, boolean gauge) {
        var lot = SourceLot.read(stack);
        return stack.is(SEALED.get()) && lot != null && (lot.isotope().family == Family.TRANSMISSION) == gauge;
    }
    public static boolean module(ItemStack stack) {
        var lot = SourceLot.read(stack);
        return lot != null && lot.isotope().family != Family.TRANSMISSION && stack.is(CELLS.get(lot.isotope()).get());
    }
    public static boolean portable(ItemStack stack, long now) {
        if (stack.is(Field.BATTERY.get())) return true;
        var lot = SourceLot.read(stack);
        return module(stack) && SourceModel.fieldSupply(lot.isotope(), lot.remaining(now));
    }

    public static ItemStack cell(SourceLot lot) {
        if (lot.isotope().family == Family.TRANSMISSION) throw new IllegalArgumentException("Not a power source");
        return lot.mark(CELLS.get(lot.isotope()).toStack());
    }

    static void award(net.minecraft.server.level.ServerPlayer player, String step) {
        var achievement = player.server.getAdvancements().get(id("isotope/" + step));
        if (achievement != null) player.getAdvancements().award(achievement, "done");
    }

    public static void register(IEventBus bus) {
        // Layouts must register before the menu registry closes.
        Stage.values();
        bus.addListener(Isotopes::capabilities);
    }
    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TYPE.get(), (be, side) -> AutomationPorts.energy(be,be.energy()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TYPE.get(), (be, side) -> be.automation());
    }

    public static net.minecraft.network.chat.MutableComponent text(String key, Object... args) {
        return Component.translatable("isotope.nucleolab." + key, args);
    }
}
