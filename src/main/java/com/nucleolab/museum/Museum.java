package com.nucleolab.museum;

import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.*;

import static com.nucleolab.NucleoLab.*;

public final class Museum {
    private Museum() {}
    public static final DeferredBlock<Showcase> PEDESTAL=block("holographic_pedestal",()->new Showcase(false));
    public static final DeferredBlock<Showcase> WALL=block("museum_exhibit_wall",()->new Showcase(true));
    public static final Supplier<BlockEntityType<Cabinet>> CABINET=ENTITIES.register("museum_display",()->
            BlockEntityType.Builder.of(Cabinet::new,PEDESTAL.get(),WALL.get()).build(null));
    public static final DeferredItem<DrillBook> JOURNAL=ITEMS.register("defence_journal",DrillBook::new);
    public static final DeferredItem<Item> BLANK=ITEMS.registerSimpleItem("archive_glass");
    public static final DeferredItem<Specimen> PARTICLE=ITEMS.register("particle_core",Specimen::new);
    public static final DeferredItem<Specimen> FRAME=ITEMS.register("track_portrait",Specimen::new);
    public static final DeferredItem<Specimen> STUDY=ITEMS.register("museum_specimen",Specimen::new);
    public static final DeferredItem<Specimen> MEDAL=ITEMS.register("defence_medal",Specimen::new);
    public static final Supplier<DataComponentType<Stamp>> STAMP=COMPONENTS.register("exhibit",()->
            DataComponentType.<Stamp>builder().persistent(Stamp.CODEC).networkSynchronized(Stamp.STREAM).build());
    public static final Supplier<DataComponentType<GlobalPos>> PLANT=link("drill_reactor"), SALT=link("drill_store");
    private static Supplier<DataComponentType<GlobalPos>> link(String id){
        return COMPONENTS.register(id,()->DataComponentType.<GlobalPos>builder()
                .persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC).build());
    }
    public static final Supplier<AttachmentType<CompoundTag>> ARCHIVE=ATTACHMENTS.register("exhibition_archive",()->
            AttachmentType.builder(()->new CompoundTag()).serialize(CompoundTag.CODEC).copyOnDeath().build());
    public static final Supplier<MenuType<DrillMenu>> DRILL=MENUS.register("defence_simulator",()->
            new MenuType<>(DrillMenu::new,FeatureFlags.VANILLA_SET));
    public static final Supplier<MenuType<ExhibitMenu>> CARD=MENUS.register("exhibit_card",()->
            IMenuTypeExtension.create(ExhibitMenu::new));
    public static ModConfigSpec.BooleanValue drills,awards,collect;
    public static void configure(ModConfigSpec.Builder b){
        b.push("museum");
        drills=b.comment("Allow isolated exercises on operating units. The existing EOP console always remains available.")
                .define("defenceExercises",true);
        awards=b.comment("Best-grade research credits, medals and commendations. Disable to practise without rewards.")
                .define("drillRewards",true);
        collect=b.comment("Record new measurements and allow making display copies. Does not discard prior records or items.")
                .define("archiveDiscoveries",true);
        b.pop();
    }
    public static void register(IEventBus bus){bus.addListener(Cabinet::ports);}
    public static MutableComponent text(String key,Object... args){
        return Component.translatable("museum.nucleolab."+key,args);
    }
}
