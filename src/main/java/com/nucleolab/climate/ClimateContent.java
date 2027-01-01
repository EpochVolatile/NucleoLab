package com.nucleolab.climate;

import com.nucleolab.machine.AutomationPorts;
import com.google.common.collect.ImmutableSet;
import com.nucleolab.NucleoLab;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.*;
import static com.nucleolab.NucleoLab.*;

public final class ClimateContent {
    public enum Kind {
        PODIUM("science_lectern"), TRACK("mist_lab"), METER("geiger_desk"), BOARD("science_board"),
        BOILER("village_boiler"), GENERATOR("coal_generator"), OBSERVER("climate_observatory"),
        FURNACE("induction_furnace"), KILN("graphite_kiln"), GRID("district_grid"), DAC("dac_tower");
        public final String id;
        public final DeferredBlock<ScienceBlock> block;
        Kind(String id){
            this.id=id;
            block=BLOCKS.register(id,this::create);
            ITEMS.registerSimpleBlockItem(block);
        }
        private ScienceBlock create(){return this==BOILER?new ScienceBlock.Boiler():this==GENERATOR?new ScienceBlock.Power(this):new ScienceBlock(this);}
        public ScienceBlock get(){return block.get();}
        public boolean consumer(){return this==FURNACE||this==KILN||this==GRID||this==DAC;}
    }
    private static final DeferredRegister<PoiType> POIS=DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE,MODID);
    private static final DeferredRegister<VillagerProfession> JOBS=DeferredRegister.create(Registries.VILLAGER_PROFESSION,MODID);
    public static final DeferredHolder<PoiType,PoiType> SCHOOL=POIS.register("science_lectern",
        ()->new PoiType(Set.copyOf(Kind.PODIUM.get().getStateDefinition().getPossibleStates()),1,1));
    public static final Supplier<VillagerProfession> MENTOR=JOBS.register("mentor",()->new VillagerProfession(
        "nucleolab:mentor",p->p.is(SCHOOL.getKey()),p->p.is(SCHOOL.getKey()),ImmutableSet.of(),ImmutableSet.of(),
        net.minecraft.sounds.SoundEvents.VILLAGER_WORK_LIBRARIAN));
    public static final Supplier<BlockEntityType<ClimateUnit>> TYPE=ENTITIES.register("climate_unit",()->
        BlockEntityType.Builder.of(ClimateUnit::new,Arrays.stream(Kind.values()).map(Kind::get).toArray(ScienceBlock[]::new)).build(null));
    public static final Supplier<MenuType<ClimateMenu>> MENU=MENUS.register("climate",()->new MenuType<>(ClimateMenu::new,FeatureFlags.VANILLA_SET));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> STONE=BLOCKS.registerSimpleBlock("stored_carbonate",
        net.minecraft.world.level.block.Block.Properties.ofFullCopy(net.minecraft.world.level.block.Blocks.CALCITE));
    public static final DeferredItem<Item> GRAPHITE=ITEMS.registerSimpleItem("nuclear_graphite");
    public static final DeferredItem<SurveyTool> SCANNER=ITEMS.register("carbon_analyzer",()->new SurveyTool(0));
    public static final DeferredItem<SurveyTool> COMPASS=ITEMS.register("ore_compass",()->new SurveyTool(1));
    public static final DeferredItem<SurveyTool> PLAN=ITEMS.register("power_blueprint",()->new SurveyTool(2));
    public static void register(IEventBus bus){
        Kind.values();
        CleanGrid.init();
        SkyReading.bind(bus);
        SchoolNet.bind(bus);
        InfoPanelNet.bind(bus);
        ITEMS.registerSimpleBlockItem(STONE);
        POIS.register(bus);JOBS.register(bus);
        bus.addListener(ClimateContent::caps);
    }
    static void caps(RegisterCapabilitiesEvent e){
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,TYPE.get(),(be,side)->AutomationPorts.energy(be,be.automationEnergy()));
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK,TYPE.get(),(be,side)->be.automation());
    }
}
