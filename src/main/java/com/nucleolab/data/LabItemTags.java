package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.process.Materials;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Common cross-mod item tags (c:*) and NucleoLab tags enabling seamless optional interoperability
 * with Create, Applied Energistics 2 (AE2), and Tinkers' Construct without mandatory dependencies.
 */
final class LabItemTags extends ItemTagsProvider {
    static final TagKey<Item> C_STORAGE_LEAD = cTag("storage_blocks/lead");
    static final TagKey<Item> C_ORES_LEAD = cTag("ores/lead");
    static final TagKey<Item> C_DUSTS_BORAX = cTag("dusts/borax");
    static final TagKey<Item> NL_PROBES = nlTag("scintillator_probes");
    static final TagKey<Item> NL_PHOTODETECTORS = nlTag("photodetectors");
    static final TagKey<Item> NL_INERT_GASES = nlTag("inert_gases");

    LabItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper helper) {
        super(output, lookup, blockTags, NucleoLab.MODID, helper);
    }

    @Override protected void addTags(HolderLookup.Provider lookup) {
        copy(Tags.Blocks.ORES,Tags.Items.ORES);
        copy(Tags.Blocks.STORAGE_BLOCKS,Tags.Items.STORAGE_BLOCKS);
        for(var name:Materials.MINERALS) copyCommon("ores/"+name);
        for(var name:java.util.List.of("lead","depleted_uranium")) copyCommon("storage_blocks/"+name);
        for(var key:Materials.paths()) form(key,Materials.item(key));
        form("ingots/depleted_uranium",com.nucleolab.fuel.FuelContent.DEPLETED.get());
        form("ingots/germanium",com.nucleolab.advanced.AdvancedContent.HPGE_12N_INGOT.get());
        form("rods/hafnium",com.nucleolab.field.Field.HAF.get());
        tag(NL_PROBES).add(DetectorContent.DETECTOR_PROBE.get(), DetectorContent.LSC_VIAL.get());
        tag(NL_PHOTODETECTORS).add(DetectorContent.PMT_TUBE.get(), DetectorContent.SIPM_SENSOR.get());
        tag(NL_INERT_GASES).add(DetectorContent.INERT_GAS_CYLINDER.get());
    }

    private void copyCommon(String path) {
        copy(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c",path)),cTag(path));
    }
    private void form(String path,Item item) {
        var key=cTag(path);
        tag(key).add(item);
        tag(cTag(path.substring(0,path.indexOf('/')))).addTag(key);
    }

    static TagKey<Item> cTag(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
    }

    private static TagKey<Item> nlTag(String path) {
        return ItemTags.create(NucleoLab.id(path));
    }
}
