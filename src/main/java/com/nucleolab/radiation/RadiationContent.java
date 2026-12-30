package com.nucleolab.radiation;

import com.mojang.serialization.Codec;
import com.nucleolab.NucleoLab;
import com.nucleolab.physics.radiation.DoseBreakdown;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.nucleolab.NucleoLab.*;
import static net.minecraft.world.item.ArmorItem.Type.*;

public final class RadiationContent {
    public static final DeferredBlock<Block> GALENA = block("galena_ore",
            () -> new com.nucleolab.field.DepositBlock(Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> URANINITE = block("uraninite_ore",
            () -> new com.nucleolab.field.DepositBlock(Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> BORAX = block("borax_ore",
            () -> new com.nucleolab.field.DepositBlock(Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> LEAD = solid("lead_block", Blocks.IRON_BLOCK);
    public static final DeferredBlock<TransparentBlock> LEAD_GLASS = block("lead_glass",
            () -> new TransparentBlock(Properties.ofFullCopy(Blocks.GLASS).strength(1.2F).noOcclusion()));
    public static final DeferredBlock<Block> CONCRETE = solid("heavy_concrete", Blocks.GRAY_CONCRETE);
    public static final DeferredBlock<Block> PARAFFIN = solid("paraffin_block", Blocks.HONEYCOMB_BLOCK);
    public static final DeferredBlock<CalibrationSourceBlock> ALPHA = source("alpha", new DoseBreakdown(240, 0, 0, 0));
    public static final DeferredBlock<CalibrationSourceBlock> BETA = source("beta", new DoseBreakdown(0, 180, 0, 0));
    public static final DeferredBlock<CalibrationSourceBlock> GAMMA = source("gamma", new DoseBreakdown(0, 0, 120, 0));
    public static final Supplier<BlockEntityType<CalibrationSourceBlock.Emitter>> SOURCE = ENTITIES.register("calibration_source",
            () -> BlockEntityType.Builder.of(CalibrationSourceBlock.Emitter::new, ALPHA.get(), BETA.get(), GAMMA.get()).build(null));

    public static final Supplier<DataComponentType<Double>> DOSE = COMPONENTS.register("cumulative_dose",
            () -> DataComponentType.<Double>builder().persistent(Codec.doubleRange(0, Double.MAX_VALUE))
                    .networkSynchronized(ByteBufCodecs.DOUBLE).build());
    public static final Supplier<AttachmentType<DailyDose>> DAILY_DOSE = ATTACHMENTS.register("daily_dose",
            () -> AttachmentType.builder(DailyDose::empty).serialize(DailyDose.CODEC).copyOnDeath().build());
    public static final Supplier<AttachmentType<PlayerRadiation>> RADIATION = ATTACHMENTS.register("radiation",
            () -> AttachmentType.builder(PlayerRadiation::initial).serialize(PlayerRadiation.CODEC).copyOnDeath().build());
    public static final DeferredItem<Item> GEIGER = ITEMS.register("geiger_counter", () ->
            new Item(new Item.Properties().stacksTo(1)) {
                // The desk can award the counter directly into the selected slot on the first click.
                @Override public boolean doesSneakBypassUse(net.minecraft.world.item.ItemStack stack,
                        net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos,
                        net.minecraft.world.entity.player.Player player) {
                    return level.getBlockState(pos).is(com.nucleolab.climate.ClimateContent.Kind.METER.block.get());
                }
            });
    public static final DeferredItem<DosimeterItem> DOSIMETER = ITEMS.register("personal_dosimeter", DosimeterItem::new);

    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SUIT = MATERIALS.register("lab_suit",
            () -> new ArmorMaterial(Map.of(HELMET, 1, CHESTPLATE, 3, LEGGINGS, 2, BOOTS, 1), 8,
                    SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.WHITE_WOOL),
                    List.of(new ArmorMaterial.Layer(NucleoLab.id("lab_suit"))), 0, 0));
    public static final DeferredItem<ArmorItem> HOOD = clothing(HELMET);
    public static final DeferredItem<ArmorItem> COAT = clothing(CHESTPLATE);
    public static final DeferredItem<ArmorItem> PANTS = clothing(LEGGINGS);
    public static final DeferredItem<ArmorItem> SHOES = clothing(BOOTS);

    private RadiationContent() {}

    public static void register(IEventBus bus) {
        MATERIALS.register(bus);
        bus.addListener(RadiationContent::payloads);
        NeoForge.EVENT_BUS.addListener(RadiationField::tick);
    }

    private static void payloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(SyncDosePayload.TYPE, SyncDosePayload.CODEC,
                (payload, context) -> context.player().setData(RADIATION, payload.data()));
    }

    private static DeferredBlock<Block> solid(String id, Block base) {
        return block(id, () -> new Block(Properties.ofFullCopy(base)));
    }

    private static DeferredBlock<CalibrationSourceBlock> source(String channel, DoseBreakdown strength) {
        return block("calibration_source_" + channel, () -> new CalibrationSourceBlock(strength));
    }

    private static DeferredItem<ArmorItem> clothing(ArmorItem.Type type) {
        return ITEMS.register("lab_" + type.getName(), () ->
                new ArmorItem(SUIT, type, new Item.Properties().durability(type.getDurability(6))));
    }
}
