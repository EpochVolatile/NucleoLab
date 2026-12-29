package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.field.DepositBlock;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

final class LabBlockLoot extends BlockLootSubProvider {
    LabBlockLoot(HolderLookup.Provider lookup) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), lookup);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return NucleoLab.BLOCKS.getEntries().stream().<Block>map(holder -> holder.get()).toList();
    }

    @Override
    protected void generate() {
        getKnownBlocks().forEach(block -> {
            if (block instanceof DepositBlock) {
                var fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
                var natural = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(DepositBlock.NATURAL, true));
                add(block, createSingleItemTable(block).apply(ApplyBonusCount.addOreBonusCount(fortune)
                        .when(natural).when(doesNotHaveSilkTouch())));
            } else if (block instanceof com.nucleolab.ocean.Mooring.Riser || block instanceof com.nucleolab.ocean.DiveLight
                    || block instanceof com.nucleolab.hv.LineSection || block == NucleoLab.INSTRUMENT_SECTION.get() || block == NucleoLab.STATION_TOP.get())
                add(block, net.minecraft.world.level.storage.loot.LootTable.lootTable());
            else if(block==com.nucleolab.expedition.Polar.CORE.get()||block==com.nucleolab.expedition.Polar.PLATE.get())
                add(block,createSingleItemTable(block).apply(net.minecraft.world.level.storage.loot.functions.CopyBlockState
                        .copyState(block).copy(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT)));
            else if(block==NucleoLab.FIELD_SECTION.get())
                add(block,createSingleItemTable(block).apply(net.minecraft.world.level.storage.loot.functions.CopyBlockState
                        .copyState(block).copy(com.nucleolab.machine.ArcSection.Field.PAGE)
                        .copy(com.nucleolab.machine.ArcSection.Field.SLOT).copy(com.nucleolab.machine.ArcSection.FACE)));
            else if(block==NucleoLab.ARC_SECTION.get())
                add(block,createSingleItemTable(block).apply(net.minecraft.world.level.storage.loot.functions.CopyBlockState
                        .copyState(block).copy(com.nucleolab.machine.ArcSection.PART).copy(com.nucleolab.machine.ArcSection.FACE)));
            else if(block instanceof com.nucleolab.oncology.FlashSuite)
                add(block,createSingleItemTable(block).apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
                    .setCount(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(0))
                    .when(net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
                        .hasBlockStateProperties(block).setProperties(net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder
                            .properties().hasProperty(com.nucleolab.oncology.FlashSuite.PART,1)).invert())));
            else if(block instanceof com.nucleolab.field.HardyCrop crop){
                var ripe=net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
                    .hasBlockStateProperties(crop).setProperties(net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder
                        .properties().hasProperty(net.minecraft.world.level.block.CropBlock.AGE,7));
                var table=createSingleItemTable(crop);
                for(var drop:java.util.List.of(crop.asItem(),crop.food().asItem()))
                    table.withPool(net.minecraft.world.level.storage.loot.LootPool.lootPool().when(ripe)
                        .add(net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(drop)
                            .apply(net.minecraft.world.level.storage.loot.functions.SetItemCountFunction.setCount(
                                net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(drop==crop.asItem()?1:5)))));
                add(crop,table);
            }else dropSelf(block);
        });
    }
}
