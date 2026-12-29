package com.nucleolab.field;

import com.nucleolab.machine.AutomationPorts;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

public final class Field {
    public static final DeferredBlock<Block> MONAZITE=block("monazite_sand",()->new DepositBlock(Block.Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> ZIRCON=block("zircon_ore",()->new DepositBlock(Block.Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> FLUOR=block("fluorite_cluster",()->new DepositBlock(Block.Properties.ofFullCopy(Blocks.IRON_ORE).lightLevel(s->9)));
    public static final DeferredBlock<Block> BRINE=block("brine_ore",()->new DepositBlock(Block.Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> OKLO=block("oklo_seam",()->new Block(Block.Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> CLAY=block("bentonite",()->new Block(Block.Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<ProcessBlock> RIG=block("neutron_logging_rig",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> TOWER=block("separation_tower",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> ISL=block("isl_wellhead",ProcessBlock::new);
    public static final DeferredBlock<com.nucleolab.oncology.Station> INJECT=block("injection_well",com.nucleolab.oncology.Station::fixedWell);
    public static final DeferredBlock<ProcessBlock> PGNA=block("pgna_sorter",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> NANO=block("heps_nano",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> CDI=block("heps_diffraction",ProcessBlock::new);
    public static final DeferredBlock<com.nucleolab.oncology.Station> MAGNET=block("heps_dipole",com.nucleolab.oncology.Station::new);
    public static final DeferredBlock<ProcessBlock> RADIO=block("neutron_chamber",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> BREED=block("breeding_chamber",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> DEMO=block("demo_grid",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> HYDRO=block("iodine_plant",ProcessBlock::new);
    public static final DeferredBlock<ProcessBlock> REPO=block("deep_repository",ProcessBlock::new);
    public static final DeferredBlock<com.nucleolab.oncology.Station> WELL=block("monitoring_well",com.nucleolab.oncology.Station::fixedWell);
    public static final DeferredBlock<ProcessBlock> RELAY=block("isotope_monitor",ProcessBlock::new);
    public static final DeferredBlock<HardyCrop> GRAIN=block("hardy_wheat",HardyCrop::new);
    public static final DeferredBlock<HardyCrop> TUBER=block("hardy_potato",HardyCrop::new);
    public static final DeferredBlock<HardyCrop> ROOT=block("hardy_carrot",HardyCrop::new);
    public static final DeferredBlock<HardyCrop> TREE=block("hardy_oak",HardyCrop::new);
    public static final DeferredItem<Item> PROBE=ITEMS.register("gamma_prospector",()->new FieldItem(new Item.Properties().durability(256)));
    public static final DeferredItem<Item> NI62=ITEMS.register("nickel_target",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> NI63=ITEMS.registerSimpleItem("sealed_nickel_source");
    public static final DeferredItem<Item> BATTERY=ITEMS.register("nickel_diamond_cell",()->new FieldItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> RARE=ITEMS.register("rare_earth",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> YB=ITEMS.register("yb_target",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> CLAD=ITEMS.register("zircon_cladding",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> HAF=ITEMS.register("hafnium_rod",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> LI6=ITEMS.register("lithium6_blanket",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> LI7=ITEMS.register("lithium7_salt",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> CAKE=ITEMS.register("yellowcake",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> GAS=ITEMS.register("uf6_feed",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> HALEU=ITEMS.register("haleu_pellet",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> DUST=ITEMS.register("uranium_grain",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> TAIL=ITEMS.register("mineral_tailings",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> CASE=ITEMS.register("ancient_case",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> OPEN=ITEMS.register("mapped_case",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> PLAN=ITEMS.register("relic_plan",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> CORE=ITEMS.register("rare_core",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> DAMAGED=ITEMS.register("cracked_assembly",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> SCANNED=ITEMS.register("mapped_fuel",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> REPAIRED=ITEMS.register("long_life_fuel",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> CAN=ITEMS.register("disposal_canister",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> RATION=ITEMS.register("sterile_ration",()->new FieldItem(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(9).saturationModifier(1.1f).build())));
    public static final DeferredItem<Item> H2=ITEMS.register("clean_hydrogen",()->new FieldItem(new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
    public static final DeferredItem<Item> NH3=ITEMS.register("green_ammonia",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> LOG=ITEMS.register("muon_record",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> NOTES=ITEMS.register("field_journal",()->new FieldItem(new Item.Properties()));
    public static final DeferredItem<Item> BROKEN=ITEMS.register("broken_meter",()->new FieldItem(new Item.Properties()));

    public static final Supplier<BlockEntityType<ProcessUnit>> TYPE=ENTITIES.register("field_unit",()->
        BlockEntityType.Builder.of(ProcessUnit::new,RIG.get(),TOWER.get(),ISL.get(),PGNA.get(),NANO.get(),CDI.get(),RADIO.get(),BREED.get(),DEMO.get(),HYDRO.get(),REPO.get(),RELAY.get()).build(null));
    public static final Supplier<MenuType<LogMenu>> LOG_MENU=MENUS.register("well_log",()->new MenuType<>(LogMenu::new,FeatureFlags.VANILLA_SET));
    private static final DeferredRegister<Feature<?>> FEATURES=DeferredRegister.create(Registries.FEATURE,MODID);
    public static final Supplier<DiscoveryFeature> DISCOVERY=FEATURES.register("discovery",DiscoveryFeature::new);
    public static void register(IEventBus bus){
        FEATURES.register(bus);
        bus.addListener(Field::capabilities);
    }
    private static void capabilities(RegisterCapabilitiesEvent e){
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,TYPE.get(),(unit,side)->AutomationPorts.energy(unit,unit.port()));
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,TYPE.get(),(unit,side)->unit.automation());
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK,TYPE.get(),(unit,side)->unit.fluid());
    }
    public static Component msg(String key,Object...args){return Component.translatable("field.nucleolab."+key,args);}
    public static void award(ServerPlayer p,String key){
        var a=p.server.getAdvancements().get(id("field/"+key));
        if(a!=null)p.getAdvancements().award(a,"done");
    }
}
