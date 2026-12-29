package com.nucleolab.light;

import com.nucleolab.physics.climate.LightCycle.Fixture;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

public final class Lighting {
    private Lighting() {}

    public static final DeferredItem<Item> WICK = ITEMS.registerSimpleItem("charcoal_wick");
    public static final DeferredBlock<HandTorch> TORCH = block("field_torch", HandTorch::new);
    public static final DeferredBlock<Walkover> COVER = block("lamp_access_cover", Walkover::new);
    public static final DeferredBlock<Wire> WIRE = block("light_conduit", Wire::new);
    public static final DeferredBlock<LightBlock> FEED = block("light_feeder", LightBlock::new);
    public static final DeferredBlock<LightBlock> STRIP = block("work_strip", () -> new LightBlock(Fixture.STRIP));
    public static final DeferredBlock<LightBlock> BAY = block("high_bay", () -> new LightBlock(Fixture.BAY));
    public static final DeferredBlock<LightBlock> LANTERN = block("community_lantern", () -> new LightBlock(Fixture.STRIP,true));
    public static final DeferredBlock<LightBlock> FLOOD = block("yard_flood", () -> new LightBlock(Fixture.FLOOD));
    public static final Supplier<BlockEntityType<HandTorch.Clock>> FLAME = ENTITIES.register("torch_clock", () ->
            BlockEntityType.Builder.of(HandTorch.Clock::new, TORCH.get()).build(null));
    public static final Supplier<BlockEntityType<LightPoint>> LOAD = ENTITIES.register("light_point", () ->
            BlockEntityType.Builder.of(LightPoint::new, STRIP.get(), BAY.get(), FLOOD.get(), LANTERN.get()).build(null));
    public static final Supplier<BlockEntityType<Feed>> PANEL = ENTITIES.register("lighting_panel", () ->
            BlockEntityType.Builder.of(Feed::new, FEED.get()).build(null));
    public static final Supplier<net.minecraft.world.inventory.MenuType<FeedMenu>> MENU =
            MENUS.register("lighting_panel", () -> new net.minecraft.world.inventory.MenuType<>(FeedMenu::new,
                    net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    private static ModConfigSpec.BooleanValue finite;

    public static void configure(ModConfigSpec.Builder b) {
        finite = b.comment("Only newly placed normal torches in survival are converted. Existing lamps and clocks keep their state.")
                .define("finiteTorches", true);
    }

    public static void register(IEventBus bus) {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, Lighting::placed);
        bus.addListener(Lighting::ports);
    }

    private static void ports(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PANEL.get(), (entity, side) -> entity.input(side));
    }

    // Only the block in the placing player's snapshot. Never scan generated structures or chunks.
    private static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)
                || player.getAbilities().instabuild || !player.getAbilities().mayBuild || !finite.getAsBoolean()
                || event instanceof BlockEvent.EntityMultiPlaceEvent || level.restoringBlockSnapshots) return;
        var p = event.getPos();
        var old = event.getPlacedBlock();
        if (!(old.is(Blocks.TORCH) || old.is(Blocks.WALL_TORCH)) || level.getBlockState(p) != old) return;
        var face = old.is(Blocks.TORCH) ? Direction.UP : old.getValue(WallTorchBlock.FACING);
        // NeoForge performs the normal notification and restoration around this event.
        level.setBlock(p, TORCH.get().defaultBlockState().setValue(HandTorch.OUT, face),
                Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        if (level.getBlockEntity(p) instanceof HandTorch.Clock clock) clock.placed(level);
    }

    public static void award(ServerPlayer player, String key) {
        var advancement = player.server.getAdvancements().get(id("lighting/" + key));
        if (advancement != null) player.getAdvancements().award(advancement, "done");
    }
    public static net.minecraft.network.chat.MutableComponent say(String key, Object... args) {
        return Component.translatable("lighting.nucleolab." + key, args);
    }
}
