package com.nucleolab.sample;

import com.nucleolab.NucleoLab;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

public final class SampleContent {
    public static final Supplier<DataComponentType<NuclideSampleComponent>> COMPONENT = COMPONENTS.register("sample",
            () -> DataComponentType.<NuclideSampleComponent>builder().persistent(NuclideSampleComponent.CODEC)
                    .networkSynchronized(NuclideSampleComponent.STREAM_CODEC).build());
    public static final DeferredItem<NuclideSampleItem> SAMPLE = ITEMS.register("nuclide_sample", NuclideSampleItem::new);
    public static final DeferredBlock<NuclideAnalyzerBlock> ANALYZER = NucleoLab.block("nuclide_analyzer", NuclideAnalyzerBlock::new);
    public static final Supplier<BlockEntityType<NuclideAnalyzerBlockEntity>> ENTITY = ENTITIES.register("nuclide_analyzer",
            () -> BlockEntityType.Builder.of(NuclideAnalyzerBlockEntity::new, ANALYZER.get()).build(null));
    public static final Supplier<MenuType<NuclideAnalyzerMenu>> MENU = MENUS.register("nuclide_analyzer",
            () -> IMenuTypeExtension.create((id, inventory, buf) -> new NuclideAnalyzerMenu(id, inventory, buf.readBlockPos())));

    private SampleContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(SampleContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENTITY.get(), (entity, side) -> entity.automation());
    }

    public static ItemStack sample(String id) {
        var stack = SAMPLE.toStack();
        stack.set(COMPONENT.get(), NuclideSampleComponent.fresh(id));
        return stack;
    }

    public static void references(CreativeModeTab.Output output) {
        for (var spec : NuclideRegistry.core()) {
            var stack = sample(spec.id());
            stack.set(COMPONENT.get(), stack.get(COMPONENT.get()).identify());
            output.accept(stack);
        }
    }
}
