package com.nucleolab.oncology;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.nucleolab.server.SavedValues;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.nucleolab.physics.oncology.Exposure.*;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

public final class Clinic {
    private static ModConfigSpec.BooleanValue enabled, spontaneous;
    private static ModConfigSpec.DoubleValue speed, progression;

    public static void configure(ModConfigSpec.Builder b) {
        b.push("oncology");
        enabled=b.define("enabled",true);
        spontaneous=b.define("spontaneousFindings",true);
        speed=b.defineInRange("riskRate",1d,0d,10d);
        progression=b.defineInRange("progressionRate",1d,0d,10d);
        b.pop();
    }
    public static Rules rules() {
        return new Rules(enabled.getAsBoolean(),spontaneous.getAsBoolean(),speed.get(),progression.get());
    }
    static final Codec<Health> CODEC=RecordCodecBuilder.create(b->b.group(
        SavedValues.NONNEGATIVE.fieldOf("risk").orElse(0d).forGetter(Health::score),
        SavedValues.enumName(Lesion.class).fieldOf("lesion").orElse(Lesion.NONE).forGetter(Health::lesion),
        SavedValues.NONNEGATIVE.fieldOf("time").orElse(0d).forGetter(Health::elapsed),
        Codec.BOOL.fieldOf("exam").orElse(false).forGetter(Health::screened),
        Codec.BOOL.fieldOf("bpa").orElse(false).forGetter(Health::boron),
        Codec.LONG.fieldOf("episode").orElse(0L).forGetter(Health::episode),
        SavedValues.NONNEGATIVE.fieldOf("followup").orElse(0d).forGetter(Health::protection)
    ).apply(b,Health::new));
    public static final Supplier<AttachmentType<Health>> HEALTH=ATTACHMENTS.register("health",
        ()->AttachmentType.builder(()->Health.CLEAR).serialize(CODEC).copyOnDeath().build());
    public static final Supplier<DataComponentType<Report>> RECORD=COMPONENTS.register("clinical_report",
        ()->DataComponentType.<Report>builder().persistent(Report.CODEC)
            .networkSynchronized(ByteBufCodecs.fromCodec(Report.CODEC)).build());
    public static final Supplier<DataComponentType<UUID>> PATIENT=COMPONENTS.register("escort",
        ()->DataComponentType.<UUID>builder().persistent(net.minecraft.core.UUIDUtil.CODEC)
            .networkSynchronized(net.minecraft.core.UUIDUtil.STREAM_CODEC).build());

    public static final DeferredBlock<Station> DESK=block("consultation_desk",Station.Desk::new);
    public static final DeferredBlock<Station> BENCH=block("radiopharmacy_qc",Station.Pharmacy::new);
    public static final DeferredBlock<Station.Mounted> FAN=block("radon_exhaust",Station.Fan::new);
    public static final DeferredBlock<Station.Mounted> PENNANT=block("healer_pennant",Station.Mounted::new);
    public static final DeferredBlock<FlashSuite> FLASH=block("flash_suite",FlashSuite::new);
    public static final Supplier<BlockEntityType<Station.Unit>> UNIT=ENTITIES.register("clinic",
        ()->BlockEntityType.Builder.of(Station.Unit::new,DESK.get(),FAN.get(),BENCH.get()).build(null));
    public static final DeferredItem<ClinicalItem> MONITOR=tool("radon_monitor"), REPORT=tool("diagnosis_report"),
        FOLLOWUP=tool("recovery_certificate"), IODINE=tool("iodine_capsule"), LUTETIUM=tool("lutetium_rlt"),
        ACTINIUM=tool("actinium_rlt"), BPA=tool("boron_bpa");
    private static DeferredItem<ClinicalItem> tool(String name){return ITEMS.register(name,ClinicalItem::new);}
    private static final DeferredRegister<PoiType> POIS=DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE,MODID);
    private static final DeferredRegister<VillagerProfession> JOBS=DeferredRegister.create(Registries.VILLAGER_PROFESSION,MODID);
    public static final DeferredHolder<PoiType,PoiType> SITE=POIS.register("consultation",
        ()->new PoiType(Set.copyOf(DESK.get().getStateDefinition().getPossibleStates()),1,1));
    public static final Supplier<VillagerProfession> PHYSICIAN=JOBS.register("physician",()->new VillagerProfession(
        "nucleolab:physician",p->p.is(SITE.getKey()),p->p.is(SITE.getKey()),ImmutableSet.of(),ImmutableSet.of(),
        net.minecraft.sounds.SoundEvents.VILLAGER_WORK_CLERIC));
    public static void register(IEventBus bus){
        POIS.register(bus);
        JOBS.register(bus);
        bus.addListener(Station::capabilities);
        Vitals.bind(bus);
    }
    public static Component msg(String key,Object... args){return Component.translatable("oncology.nucleolab."+key,args);}
    public static void say(ServerPlayer player,String key,Object... args){player.sendSystemMessage(msg(key,args));}
    public static void award(ServerPlayer player,String key){
        var a=player.server.getAdvancements().get(id("oncology/"+key));
        if(a!=null)player.getAdvancements().award(a,"done");
    }
}
