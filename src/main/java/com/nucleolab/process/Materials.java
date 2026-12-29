package com.nucleolab.process;

import com.nucleolab.NucleoLab;
import com.nucleolab.field.Field;
import com.nucleolab.radiation.RadiationContent;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;

/** Expose physical commodity forms, never substitute an isotope, dose, cladding or detector for a metal. */
public final class Materials {
    private Materials() {}

    public static final List<String> METALS=List.of("lead","uranium","zirconium","hafnium","thorium");
    public static final List<String> MINERALS=List.of("lead","uranium","borax","fluorite","zircon","monazite","lithium");
    private static final Map<String,DeferredItem<Item>> FORMS=new LinkedHashMap<>();
    public static void register() {
        for (var ore:MINERALS) add("raw_materials/"+ore,"raw_"+ore);
        for (var metal:METALS) {
            add("ingots/"+metal,metal+"_ingot");
            add("plates/"+metal,metal+"_plate");
            add("dusts/"+metal,metal+"_dust");
        }
        for(var mineral:List.of("borax","fluorite","lithium")) add("dusts/"+mineral,mineral+"_dust");
        add("gems/fluorite","fluorite_gem");
    }
    private static void add(String path,String id) {
        FORMS.put(path,NucleoLab.ITEMS.registerSimpleItem(id));
    }
    public static Set<String> paths(){return Collections.unmodifiableSet(FORMS.keySet());}
    public static Item item(String path){return FORMS.get(path).get();}
    public static TagKey<Item> common(String path){return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c",path));}
    public static Block ore(String name) {
        return switch(name) {
            case "lead" -> RadiationContent.GALENA.get();
            case "uranium" -> RadiationContent.URANINITE.get();
            case "borax" -> RadiationContent.BORAX.get();
            case "fluorite" -> Field.FLUOR.get();
            case "zircon" -> Field.ZIRCON.get();
            case "monazite" -> Field.MONAZITE.get();
            case "lithium" -> Field.BRINE.get();
            default -> throw new IllegalArgumentException(name);
        };
    }
}
