package com.nucleolab.expedition;

import java.util.function.Supplier;
import com.nucleolab.NucleoLab;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.*;

import static com.nucleolab.NucleoLab.*;

public final class Expedition {
    private Expedition() {}
    private static final DeferredRegister<EntityType<?>> VEHICLES = DeferredRegister.create(Registries.ENTITY_TYPE, MODID);
    public static final Supplier<EntityType<Rover>> ROVER = VEHICLES.register("survey_rover", () ->
            EntityType.Builder.<Rover>of(Rover::new, MobCategory.MISC).sized(1.40f,1.14f)
                    .clientTrackingRange(10).updateInterval(1).build(NucleoLab.id("survey_rover").toString()));
    public static final DeferredItem<RoverKit> KIT = ITEMS.register("rover_kit", RoverKit::new);
    public static final DeferredItem<FieldSlate> SLATE = ITEMS.register("field_slate", FieldSlate::new);
    public static final Supplier<DataComponentType<Transect>> LINE = COMPONENTS.register("survey_transect", () ->
            DataComponentType.<Transect>builder().persistent(Transect.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodec(Transect.CODEC)).build());
    public static final DeferredBlock<OutpostBlock> HUB = block("outpost_terminal", OutpostBlock::new);
    public static final Supplier<BlockEntityType<Outpost>> STATION = ENTITIES.register("outpost_terminal", () ->
            BlockEntityType.Builder.of(Outpost::new,HUB.get()).build(null));
    public static final Supplier<MenuType<OutpostMenu>> MENU = MENUS.register("outpost_terminal", () ->
            new MenuType<>(OutpostMenu::new,net.minecraft.world.flag.FeatureFlags.VANILLA_SET));

    public static void register(IEventBus bus) {
        VEHICLES.register(bus);
        bus.addListener(Expedition::ports);
        bus.addListener(Expedition::controls);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Expedition::beforeLogout);
    }

    /** PlayerList saves a lone rider together with the vehicle. With two riders
     * the vehicle stays in the world, so save the leaver on the ground beside it. */
    private static void beforeLogout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getVehicle() instanceof com.nucleolab.ocean.Icebreaker boat
                && boat.getPassengers().size()>1) player.stopRiding();
        if (event.getEntity() instanceof ServerPlayer player && player.getVehicle() instanceof Rover car
                && car.getPassengers().size()>1) player.stopRiding();
    }
    private static void ports(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, STATION.get(), Outpost::supply);
    }
    private static void controls(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToServer(DriveInput.TYPE, DriveInput.CODEC, (p,ctx) -> {
            if (ctx.player() instanceof ServerPlayer driver) p.apply(driver);
        });
    }
    public static MutableComponent say(String key, Object... args) {
        return Component.translatable("expedition.nucleolab." + key,args);
    }
    static void award(ServerPlayer user,String key) {
        var goal=user.server.getAdvancements().get(id("expedition/"+key));
        if (goal!=null) user.getAdvancements().award(goal,"done");
    }
}
