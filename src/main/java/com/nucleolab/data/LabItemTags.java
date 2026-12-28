package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.radiation.RadiationContent;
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
        tag(C_STORAGE_LEAD).add(RadiationContent.LEAD.asItem(), DetectorContent.MCA_LEAD_CASTLE.asItem());
        tag(C_ORES_LEAD).add(RadiationContent.GALENA.asItem());
        tag(C_DUSTS_BORAX).add(RadiationContent.BORAX.asItem());
        tag(NL_PROBES).add(DetectorContent.DETECTOR_PROBE.get(), DetectorContent.LSC_VIAL.get());
        tag(NL_PHOTODETECTORS).add(DetectorContent.PMT_TUBE.get(), DetectorContent.SIPM_SENSOR.get());
        tag(NL_INERT_GASES).add(DetectorContent.INERT_GAS_CYLINDER.get());
    }

    static TagKey<Item> cTag(String path) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", path));
    }

    private static TagKey<Item> nlTag(String path) {
        return ItemTags.create(NucleoLab.id(path));
    }
}
