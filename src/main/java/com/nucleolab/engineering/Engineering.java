package com.nucleolab.engineering;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.nucleolab.NucleoLab;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

public final class Engineering {
    private Engineering() {}

    private static ModConfigSpec.BooleanValue required, medical, danger;
    public static void configure(ModConfigSpec.Builder b) {
        b.push("engineering");
        required = b.comment("Survival precision kits need a qualified villager and a powered blueprint cannon. Existing installations stay commissioned.")
                .define("requireEngineerForPrecisionBuilds", true);
        medical = b.comment("Light duties for early findings and medical leave for clinical cases. Also respects oncology.enabled.")
                .define("medicalLeave", true);
        danger = b.comment("Seek shelter from monsters and strong fields during an active shift.")
                .define("seekShelter", true);
        b.pop();
    }
    public static boolean required() { return required.getAsBoolean(); }
    public static boolean clinical() { return medical.getAsBoolean() && com.nucleolab.oncology.Clinic.rules().enabled(); }
    public static boolean shelter() { return danger.getAsBoolean(); }

    public static final DeferredBlock<WorksBlock> TABLE = block("engineering_table", () -> new WorksBlock(WorksBlock.Design.TABLE));
    public static final DeferredBlock<WorksBlock> CANNON = block("blueprint_cannon", () -> new WorksBlock(WorksBlock.Design.CANNON));
    public static final DeferredBlock<WorksBlock> STORES = block("builders_chest", () -> new WorksBlock(WorksBlock.Design.STORES));
    public static final DeferredBlock<WorksBlock> SLIP = block("vehicle_assembly_dock", () -> new WorksBlock(WorksBlock.Design.SLIP));
    public static final Supplier<BlockEntityType<Works>> WORKS = ENTITIES.register("works", () ->
            BlockEntityType.Builder.of(Works::new,TABLE.get(),CANNON.get(),STORES.get(),SLIP.get()).build(null));
    public static final DeferredItem<Dispatch> BOARD = ITEMS.register("work_order", Dispatch::new);
    public static final DeferredItem<Item> PROOF = ITEMS.register("commissioning_certificate",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final Supplier<DataComponentType<UUID>> EMPLOYEE = COMPONENTS.register("contractor", () ->
            DataComponentType.<UUID>builder().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build());
    public static final Supplier<DataComponentType<Long>> CHECKED_AT = COMPONENTS.register("instrument_checked_at", () ->
            DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());
    public static final Supplier<DataComponentType<Boolean>> PACKED = COMPONENTS.register("assembly_required", () ->
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());
    public static final Supplier<AttachmentType<CompoundTag>> SERVICE = ATTACHMENTS.register("engineer", () ->
            AttachmentType.builder(()->new CompoundTag()).serialize(CompoundTag.CODEC).build());

    // Public sleeve marking only. Owner, travel orders and health records stay server-side.
    public static final Supplier<AttachmentType<Integer>> BADGE = ATTACHMENTS.register("engineer_badge", () ->
            AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());
    private static final DeferredRegister<PoiType> SITES = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE,MODID);
    private static final DeferredRegister<VillagerProfession> JOBS = DeferredRegister.create(Registries.VILLAGER_PROFESSION,MODID);
    public static final DeferredHolder<PoiType,PoiType> DESK = SITES.register("engineering_table",
            () -> new PoiType(Set.copyOf(TABLE.get().getStateDefinition().getPossibleStates()),1,1));
    public static final Supplier<VillagerProfession> ENGINEER = JOBS.register("construction_engineer", () ->
            new VillagerProfession("nucleolab:construction_engineer", p -> p.is(DESK.getKey()), p -> p.is(DESK.getKey()),
                    ImmutableSet.of(), ImmutableSet.of(),SoundEvents.VILLAGER_WORK_TOOLSMITH));

    public static void register(IEventBus bus) {
        SITES.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
            net.neoforged.bus.api.EventPriority.LOWEST,(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e)->{
                if(e.getLevel() instanceof net.minecraft.server.level.ServerLevel l&&!e.isCanceled())
                    Precision.remember(l,e.getPos(),e.getState().getBlock());
            });
        JOBS.register(bus);
        bus.addListener(Works::ports);
        WorkOrder.init(bus);
    }
    public static MutableComponent msg(String key, Object... args) {
        return Component.translatable("works.nucleolab."+key,args);
    }
    public static void say(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(msg(key,args));
    }
    public static void award(ServerPlayer player, String key) {
        var a = player.server.getAdvancements().get(NucleoLab.id("engineering/"+key));
        if(a!=null) player.getAdvancements().award(a,"done");
    }
}
