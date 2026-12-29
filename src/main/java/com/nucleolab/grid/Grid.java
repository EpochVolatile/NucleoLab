package com.nucleolab.grid;

import com.mojang.serialization.Codec;
import com.nucleolab.physics.climate.Dispatch;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;

import static com.nucleolab.NucleoLab.*;

public final class Grid {
    private Grid() {}
    public enum Kind { HUB, RACK, TAP, BANK }
    public static final DeferredBlock<AnchorBlock> ANCHOR=block("grid_anchor",AnchorBlock::new);
    public static final Supplier<BlockEntityType<AnchorEntity>> ANCHOR_ENTITY=ENTITIES.register("grid_anchor",()->
            BlockEntityType.Builder.of(AnchorEntity::new,ANCHOR.get()).build(null));
    public static final DeferredBlock<GridBlock> HUB = block("island_inverter", () -> new GridBlock(Kind.HUB));
    public static final DeferredBlock<GridBlock> RACK = block("storage_frame", () -> new GridBlock(Kind.RACK));
    public static final DeferredBlock<GridBlock> TAP = block("priority_tap", () -> new GridBlock(Kind.TAP));
    public static final DeferredBlock<GridBlock> BANK = block("load_bank", () -> new GridBlock(Kind.BANK));
    public static final DeferredBlock<Bus> BUS = block("power_trunk", Bus::new);
    public static final Supplier<DataComponentType<Integer>> CHARGE = COMPONENTS.register("reserve_charge", () ->
            DataComponentType.<Integer>builder().persistent(Codec.intRange(0,Dispatch.STORAGE))
                    .networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final DeferredItem<Pack> PACK = ITEMS.register("reserve_pack", Pack::new);
    public static final Supplier<BlockEntityType<Inverter>> BOARD = ENTITIES.register("island_inverter", () ->
            BlockEntityType.Builder.of(Inverter::new, HUB.get()).build(null));
    public static final Supplier<BlockEntityType<Frame>> STORAGE = ENTITIES.register("storage_frame", () ->
            BlockEntityType.Builder.of(Frame::new, RACK.get()).build(null));
    public static final Supplier<BlockEntityType<Branch>> BRANCH = ENTITIES.register("grid_branch", () ->
            BlockEntityType.Builder.of(Branch::new,TAP.get(),BANK.get()).build(null));
    public static final Supplier<MenuType<GridMenu>> MENU = MENUS.register("island_inverter",
            () -> new MenuType<>(GridMenu::new,net.minecraft.world.flag.FeatureFlags.VANILLA_SET));

    public static void register(IEventBus bus) {
        AnchorBook.register(bus);
        bus.addListener(Grid::ports);
    }
    private static void ports(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ANCHOR_ENTITY.get(), AnchorEntity::input);
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BOARD.get(), Inverter::input);
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, STORAGE.get(), (frame,side)->frame.charger);
    }
    public static MutableComponent say(String key, Object... args) {
        return Component.translatable("grid.nucleolab." + key, args);
    }
    static void award(ServerPlayer user, String id) {
        var progress = user.server.getAdvancements().get(id("grid/" + id));
        if (progress != null) user.getAdvancements().award(progress,"done");
    }
}
