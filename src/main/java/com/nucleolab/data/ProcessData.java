package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.orbital.Orbit;
import com.nucleolab.detector.ScintillatorIngotItem;
import com.nucleolab.detector.ScintillatorCrystalComponent;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.climate.ClimateContent;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.fuel.*;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.physics.field.FieldPhysics;
import com.nucleolab.process.Materials;
import com.nucleolab.process.ProcessRecipe;
import com.nucleolab.process.ProcessSpec.Mode;
import com.nucleolab.reactor.ReactorContent;
import com.nucleolab.ocean.SeaLab;
import com.nucleolab.sample.SampleContent;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import static com.nucleolab.field.Field.*;

/** Game recipes. Isotope identity, cooling, irradiation and site interlocks remain server checks. */
final class ProcessData {
    private final RecipeOutput out;
    ProcessData(RecipeOutput out){this.out=out;}

    private static Ingredient tag(String path){return Ingredient.of(Materials.common(path));}
    private static Ingredient item(ItemLike object){return Ingredient.of(object);}
    private static ItemStack form(String path){return new ItemStack(Materials.item(path));}

    private void add(ItemLike machine,String id,Mode mode,int fe,int duration,int water,String isotope,
                     List<Ingredient> inputs,ItemStack... products) {
        var r=new ProcessRecipe(machine.asItem(),inputs,List.of(products),fe,duration,water,mode,isotope);
        var station=BuiltInRegistries.ITEM.getKey(machine.asItem()).getPath();
        out.accept(NucleoLab.id("process/"+station+"/"+id),r,null);
    }
    private void run(ItemLike machine,String id,int fe,int duration,Ingredient input,ItemStack... products){
        add(machine,id,Mode.DIRECT,fe,duration,0,"",List.of(input),products);
    }
    void generate(){
        add(Orbit.BRIDGE,"lyso",Mode.DIRECT,43200,240,0,"",
                List.of(item(DetectorContent.RARE_EARTH_OXIDE),item(DetectorContent.CERIUM_DOPANT)),
                ScintillatorIngotItem.of(ScintillatorCrystalComponent.flight(DetectorArchetype.LYSO_CE,0)));
        add(Orbit.BRIDGE,"nai",Mode.DIRECT,28800,200,0,"",
                List.of(item(DetectorContent.PURIFIED_HALIDE_SALT),item(DetectorContent.THALLIUM_DOPANT)),
                ScintillatorIngotItem.of(ScintillatorCrystalComponent.flight(DetectorArchetype.NAI_TL,0)));
        add(Orbit.BRIDGE,"germanium",Mode.DIRECT,61600,280,0,"",
                List.of(item(AdvancedContent.HPGE_12N_INGOT),item(DetectorContent.INERT_GAS_CYLINDER)),Orbit.GE.toStack());
        add(Orbit.BRIDGE,"watch",Mode.DIRECT,21600,180,0,"",
                List.of(item(com.nucleolab.museum.Museum.BLANK),item(Items.AMETHYST_SHARD)),Orbit.CHART.toStack(),Orbit.DRAWING.toStack(2));
        add(Orbit.BRIDGE,"specimen",Mode.DIRECT,38400,240,0,"",
                List.of(item(Orbit.GE),item(Orbit.DRAWING)),Orbit.GEM.toStack());
        var line=com.nucleolab.xfel.Xfel.CONSOLE;
        var movie=com.nucleolab.xfel.Xfel.MOVIE;
        add(line,"target",Mode.DIRECT,36000,200,0,"",List.of(item(com.nucleolab.xfel.Xfel.SPECIMEN)),
                com.nucleolab.xfel.Xfel.MAP.toStack(3),movie.toStack());
        add(line,"alloy",Mode.DIRECT,48000,240,0,"",List.of(item(CLAD),item(SCANNED)),
                com.nucleolab.xfel.Xfel.ARMOUR.toStack(),movie.toStack());
        add(line,"flux",Mode.DIRECT,42000,220,0,"",List.of(item(com.nucleolab.xfel.Xfel.TAPE)),
                com.nucleolab.xfel.Xfel.COIL.toStack(),movie.toStack());
        add(Clinic.BENCH,"reference",Mode.DIRECT,200,20,0,"",List.of(item(com.nucleolab.museum.Museum.BLANK),item(Items.APPLE)),
                com.nucleolab.xfel.Xfel.SPECIMEN.toStack());
        for(var showcase:List.of(com.nucleolab.museum.Museum.PEDESTAL,com.nucleolab.museum.Museum.WALL)){
            for(var item:List.of(com.nucleolab.museum.Museum.PARTICLE,com.nucleolab.museum.Museum.FRAME,com.nucleolab.museum.Museum.STUDY)){
                add(showcase,item.getId().getPath(),Mode.EXHIBIT,0,1,0,"",List.of(item(com.nucleolab.museum.Museum.BLANK)),item.toStack());
            }
        }
        var dock=com.nucleolab.engineering.Engineering.SLIP;
        var chassis=com.nucleolab.expedition.Expedition.KIT;
        run(dock,"rover",1600,80,item(chassis),chassis.toStack());
        run(dock,"sounder",3200,140,item(SeaLab.HULL),SeaLab.HULL.toStack());
        int cost=GasCentrifugeBlockEntity.COST*GasCentrifugeBlockEntity.TICKS;
        run(FuelContent.CENTRIFUGE,"ore",cost,GasCentrifugeBlockEntity.TICKS,tag("ores/uranium"),
                FuelContent.PELLET.toStack(),FuelContent.DEPLETED.toStack());
        run(FuelContent.CENTRIFUGE,"feed",cost,GasCentrifugeBlockEntity.TICKS,item(GAS),
                HALEU.toStack(),FuelContent.DEPLETED.toStack());
        for(var form:List.of("ores","dusts"))
            add(FuelContent.KILN,"waste_"+form,Mode.COOLED,VitrificationKilnBlockEntity.COST*VitrificationKilnBlockEntity.TICKS,
                    VitrificationKilnBlockEntity.TICKS,0,"",List.of(item(FuelContent.SPENT),item(Items.GLASS),tag(form+"/borax")),
                    FuelContent.WASTE.toStack());
        run(TOWER,"nodules",800,40,item(SeaLab.NODULE),RARE.toStack(),com.nucleolab.detector.DetectorContent.RARE_EARTH_OXIDE.toStack(),YB.toStack(),TAIL.toStack());
        add(TOWER,"abyss_water",Mode.DIRECT,3200,160,0,"",List.of(item(SeaLab.BRINE),item(Items.IRON_INGOT)),
                com.nucleolab.nobel.NobelContent.HEAVY_WATER_D2O_DRUM.toStack(),new ItemStack(Items.GLASS_BOTTLE));
        run(TOWER,"monazite",400,20,tag("ores/monazite"),SampleContent.sample("th232"),RARE.toStack(2),YB.toStack(),TAIL.toStack());
        var batch=FieldPhysics.separate(1);
        run(TOWER,"zircon",400,20,tag("ores/zircon"),CLAD.toStack(batch.zirconium()),HAF.toStack(batch.hafnium()),TAIL.toStack());
        run(TOWER,"brine",400,20,tag("ores/lithium"),LI6.toStack(),LI7.toStack(2),TAIL.toStack());
        run(TOWER,"fluorite",400,20,tag("ores/fluorite"),
                com.nucleolab.quantumbio.QuantumBioContent.TH229_CAF2_CRYSTAL.toStack(),TAIL.toStack());
        add(TOWER,"salt",Mode.DIRECT,400,20,0,"th232",List.of(item(SampleContent.SAMPLE),
                item(com.nucleolab.engfrontier.EngFrontierContent.FLIBE_ENRICHED_SALT)),
                com.nucleolab.plant.PlantContent.FUEL_THORIUM_SALT.toStack(4));
        // Raw concentrates have their own commodity route. They cannot stand in for assayed samples.
        for(var name:List.of("uranium","lead","borax","lithium"))
            run(TOWER,"raw_"+name,400,20,tag("raw_materials/"+name),form("dusts/"+name));
        run(TOWER,"raw_zircon",400,20,tag("raw_materials/zircon"),form("dusts/zirconium"),form("dusts/hafnium"));
        run(TOWER,"raw_monazite",400,20,tag("raw_materials/monazite"),form("dusts/thorium"),RARE.toStack());
        run(TOWER,"raw_fluorite",400,20,tag("raw_materials/fluorite"),form("gems/fluorite"));
        run(TOWER,"fluorite_dust",400,20,tag("gems/fluorite"),form("dusts/fluorite"));
        for(var name:Materials.METALS)run(ClimateContent.Kind.FURNACE.get(),name,1600,40,tag("dusts/"+name),form("ingots/"+name));
        for(var input:List.of(Items.DEEPSLATE,Items.COBBLED_DEEPSLATE,TAIL.get()))
            add(PGNA,BuiltInRegistries.ITEM.getKey(input).getPath(),Mode.PGNA,600,20,0,"",List.of(item(input)),
                    RARE.toStack(),AdvancedContent.HPGE_12N_INGOT.toStack(),DUST.toStack(2),
                    new ItemStack(Items.GOLD_INGOT),new ItemStack(Items.GRAVEL));
        add(ISL,"leach",Mode.WELL,2400,20,1000,"",List.of(),CAKE.toStack(3));
        add(HYDRO,"hydrogen",Mode.HYDROGEN,0,200,1000,"",List.of(item(Items.BUCKET)),H2.toStack());
        for(var food:List.of(Items.BREAD,Items.COOKED_BEEF))
            add(BREED,BuiltInRegistries.ITEM.getKey(food).getPath(),Mode.SOURCE,80,20,0,"co60",List.of(item(food)),RATION.toStack());
        for(var seed:List.of(Items.WHEAT_SEEDS,Items.WHEAT,Items.CARROT,Items.POTATO))
            add(BREED,BuiltInRegistries.ITEM.getKey(seed).getPath(),Mode.SELECTION,80,20,0,"co60",List.of(item(seed)),
                    (seed==Items.CARROT?ROOT:seed==Items.POTATO?TUBER:GRAIN).toStack(2));
        add(BREED,"tree",Mode.SELECTION,80,20,0,"co60",List.of(Ingredient.of(ItemTags.SAPLINGS)),TREE.toStack(2));
        for(var station:List.of(RADIO,NANO,CDI)){
            run(station,"map",160,20,item(CASE),OPEN.toStack());
            run(station,"relic",160,20,item(OPEN),CORE.toStack(),PLAN.toStack(),new ItemStack(Items.DIAMOND,2));
            if(station==RADIO){
                run(station,"repair",160,20,item(BROKEN),Clinic.MONITOR.toStack());
            }else{
                run(station,"surface",160,20,item(com.nucleolab.expedition.Polar.CHIP),TAIL.toStack());
                run(station,"cracks",160,20,item(DAMAGED),SCANNED.toStack());
                run(station,"mapping",160,20,item(ReactorContent.FUEL),SCANNED.toStack());
                add(station,"cladding",Mode.DIRECT,160,20,0,"",List.of(item(SCANNED),item(CLAD)),REPAIRED.toStack());
                run(station,"hpge",160,20,item(AdvancedContent.HPGE_12N_INGOT),DetectorContent.HPGE_CRYSTAL_CORE.toStack());
            }
        }
        var kiln=ClimateContent.Kind.KILN.get();
        for(var carbon:List.of(Items.COAL,Items.CHARCOAL,Items.COAL_BLOCK)){
            int count=carbon==Items.COAL_BLOCK?10:1;
            run(kiln,BuiltInRegistries.ITEM.getKey(carbon).getPath(),6400*count,80*count,item(carbon),
                    ClimateContent.GRAPHITE.toStack(count));
        }
        add(ClimateContent.Kind.DAC.get(),"carbonate",Mode.CAPTURE,Atmosphere.DAC_FE,160,0,"",List.of(),ClimateContent.STONE.toStack());
        for(var form:List.of("ores","dusts"))
            add(Clinic.BENCH,"bpa_"+form,Mode.DIRECT,200,20,0,"",List.of(tag(form+"/borax"),item(Items.SUGAR)),Clinic.BPA.toStack());
        add(Clinic.BENCH,"lu177_psma",Mode.CHECKED,200,20,0,"lu177",
                List.of(item(com.nucleolab.accelerator.AcceleratorContent.LU177_PSMA_VIAL)),Clinic.LUTETIUM.toStack());
        for(var name:List.of("i131","lu177","ac225"))add(Clinic.BENCH,name,Mode.CHECKED,200,20,0,name,
                List.of(item(SampleContent.SAMPLE)),(name.equals("i131")?Clinic.IODINE:name.equals("lu177")?Clinic.LUTETIUM:Clinic.ACTINIUM).toStack());
    }
}
