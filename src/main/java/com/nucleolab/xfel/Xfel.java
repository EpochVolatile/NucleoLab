package com.nucleolab.xfel;

import com.mojang.serialization.Codec;
import com.nucleolab.facility.Sculpture;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.*;

import static com.nucleolab.NucleoLab.*;

public final class Xfel {
    private Xfel(){}
    public static final DeferredBlock<com.nucleolab.facility.ResearchConsole> CONSOLE=block("xfel_console",()->
            new com.nucleolab.facility.ResearchConsole(BeamModels.console(),()->Xfel.UNIT.get()));
    public static final DeferredBlock<Sculpture> CAVITY=block("niobium_cavity",()->new Sculpture(BeamModels.cavity()));
    public static final DeferredBlock<Sculpture> POLES=block("sc_undulator",()->new Sculpture(BeamModels.period()));
    public static final DeferredBlock<Sculpture> PIPE=block("beam_bellows",()->new Sculpture(BeamModels.bellows()));
    public static final DeferredBlock<Sculpture> LENS=block("xfel_lens",()->new Sculpture(BeamModels.lens()));
    public static final DeferredBlock<Sculpture> PIXEL=block("xfel_sensor",()->new Sculpture(BeamModels.sensor()));
    public static final DeferredBlock<Sculpture> PUMP=block("pump_optics",()->new Sculpture(BeamModels.pump()));
    public static final DeferredBlock<Stage.Block> STAGE=block("pump_probe_stage",Stage.Block::new);
    public static final Supplier<BlockEntityType<BeamLine>> UNIT=ENTITIES.register("xfel_console",()->
            BlockEntityType.Builder.of(BeamLine::new,CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<Stage>> SCREEN=ENTITIES.register("xfel_stage",()->
            BlockEntityType.Builder.of(Stage::new,STAGE.get()).build(null));
    public static final Supplier<MenuType<BeamMenu>> MENU=MENUS.register("xfel_console",()->
            new MenuType<>(BeamMenu::new,FeatureFlags.VANILLA_SET));
    public static final DeferredItem<Item> SPECIMEN=sample("clinical_microcrystal"), TAPE=sample("rebco_tape"),
            MAP=sample("femtosecond_target_map"), ARMOUR=sample("screened_cladding"), COIL=sample("screened_rebco");
    public static final DeferredItem<Movie> MOVIE=ITEMS.register("molecular_movie",Movie::new);
    public static final Supplier<DataComponentType<Movie.Shot>> SHOT=COMPONENTS.register("xfel_film",()->
            DataComponentType.<Movie.Shot>builder().persistent(Movie.Shot.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(Movie.Shot.CODEC)).build());
    public static final Supplier<DataComponentType<Boolean>> GUIDED=COMPONENTS.register("mapped_target",()->
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());
    public static final Supplier<net.neoforged.neoforge.attachment.AttachmentType<Long>> INFUSION=ATTACHMENTS.register("mapped_infusion",()->
            net.neoforged.neoforge.attachment.AttachmentType.builder(()->-1L).serialize(Codec.LONG).copyOnDeath().build());
    private static DeferredItem<Item> sample(String key){
        return ITEMS.register(key,()->new Item(new Item.Properties()){
            @Override public void appendHoverText(ItemStack s,TooltipContext context,java.util.List<Component> lines,TooltipFlag flag){
                lines.add(text("tip."+key).withStyle(net.minecraft.ChatFormatting.AQUA));
            }
        });
    }
    public static ModConfigSpec.BooleanValue tuning, cooling, benefits;
    public static void configure(ModConfigSpec.Builder b){
        b.push("xfel");
        tuning=b.comment("Require a saturated beam in the specimen's energy and pulse window. Off selects presets automatically.")
                .define("requirePulseTuning",true);
        cooling=b.comment("Spend FE cooling the RF string before the first shot. Disable for instant cooldown.")
                .define("cooldown",true);
        benefits=b.comment("Allow target maps and screened components to improve game performance. Never deletes stored samples.")
                .define("researchBonuses",true);
        b.pop();
    }
    public static void register(IEventBus bus){bus.addListener(BeamLine::ports);}
    public static MutableComponent text(String key,Object... args){
        return Component.translatable("xfel.nucleolab."+key,args);
    }
}
