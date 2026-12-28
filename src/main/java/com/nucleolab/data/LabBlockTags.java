package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import static com.nucleolab.radiation.RadiationContent.*;

final class LabBlockTags extends BlockTagsProvider {
    LabBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper helper) {
        super(output, lookup, NucleoLab.MODID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider lookup) {
        var pickaxe = tag(BlockTags.MINEABLE_WITH_PICKAXE);
        NucleoLab.BLOCKS.getEntries().forEach(block -> {
            if (block.get() != PARAFFIN.get()) pickaxe.add(block.get());
        });
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(PARAFFIN.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(PARAFFIN.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(GALENA.get(), BORAX.get(), LEAD.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(URANINITE.get(), com.nucleolab.field.Field.ZIRCON.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(com.nucleolab.field.Field.MONAZITE.get(),
                com.nucleolab.field.Field.FLUOR.get(), com.nucleolab.field.Field.BRINE.get());
        tag(Tags.Blocks.ORES).add(com.nucleolab.field.Field.MONAZITE.get(),com.nucleolab.field.Field.ZIRCON.get(),
                com.nucleolab.field.Field.FLUOR.get(),com.nucleolab.field.Field.BRINE.get(),GALENA.get(), BORAX.get(), URANINITE.get());
        tag(Tags.Blocks.GLASS_BLOCKS).add(LEAD_GLASS.get());
    }
}
