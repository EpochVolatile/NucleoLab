package com.nucleolab.climate;

import com.nucleolab.NucleoLab;
import com.nucleolab.field.Field;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

/** Injects thematic NucleoLab starter gear and nuclear ores into vanilla bonus & worldgen loot chests. */
@EventBusSubscriber(modid = NucleoLab.MODID)
public final class LabLootEvents {
    private static final ResourceLocation BONUS_CHEST = ResourceLocation.withDefaultNamespace("chests/spawn_bonus_chest");

    private LabLootEvents() {}

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation id = event.getName();
        if (!"minecraft".equals(id.getNamespace())) return;
        String path = id.getPath();

        if (id.equals(BONUS_CHEST)) {
            // Guaranteed starter pack in spawn bonus chest: Quest Book, Notebook, Geiger Counter, Carbon Analyzer & Lead/Galena
            event.getTable().addPool(LootPool.lootPool()
                    .name("nucleolab_bonus_guides")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(GuideContent.QUEST_BOOK.get()))
                    .build());
            event.getTable().addPool(LootPool.lootPool()
                    .name("nucleolab_bonus_geiger")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(RadiationContent.GEIGER.get()))
                    .build());
            event.getTable().addPool(LootPool.lootPool()
                    .name("nucleolab_bonus_supplies")
                    .setRolls(UniformGenerator.between(2, 3))
                    .add(LootItem.lootTableItem(ClimateContent.SCANNER.get()).setWeight(3))
                    .add(LootItem.lootTableItem(GuideContent.NOTEBOOK.get()).setWeight(2))
                    .add(LootItem.lootTableItem(RadiationContent.LEAD.get()).setWeight(5)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                    .add(LootItem.lootTableItem(RadiationContent.GALENA.get()).setWeight(5)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6))))
                    .build());
            return;
        }

        if (path.startsWith("chests/village/")) {
            event.getTable().addPool(LootPool.lootPool()
                    .name("nucleolab_village_supplies")
                    .setRolls(ConstantValue.exactly(1))
                    .when(LootItemRandomChanceCondition.randomChance(0.45f))
                    .add(LootItem.lootTableItem(RadiationContent.LEAD.get()).setWeight(5)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                    .add(LootItem.lootTableItem(RadiationContent.BORAX.get()).setWeight(4)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                    .add(LootItem.lootTableItem(ClimateContent.SCANNER.get()).setWeight(2))
                    .add(LootItem.lootTableItem(ClimateContent.COMPASS.get()).setWeight(2))
                    .add(LootItem.lootTableItem(RadiationContent.GEIGER.get()).setWeight(2))
                    .add(LootItem.lootTableItem(GuideContent.NOTEBOOK.get()).setWeight(2))
                    .build());
            return;
        }

        if (path.equals("chests/abandoned_mineshaft") || path.equals("chests/simple_dungeon")
                || path.equals("chests/desert_pyramid") || path.equals("chests/jungle_temple")
                || path.equals("chests/stronghold_corridor") || path.equals("chests/buried_treasure")) {
            event.getTable().addPool(LootPool.lootPool()
                    .name("nucleolab_dungeon_ores")
                    .setRolls(UniformGenerator.between(1, 2))
                    .when(LootItemRandomChanceCondition.randomChance(0.55f))
                    .add(LootItem.lootTableItem(RadiationContent.URANINITE.get()).setWeight(4)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                    .add(LootItem.lootTableItem(RadiationContent.GALENA.get()).setWeight(5)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5))))
                    .add(LootItem.lootTableItem(RadiationContent.BORAX.get()).setWeight(4)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5))))
                    .add(LootItem.lootTableItem(Field.ZIRCON.get()).setWeight(3)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                    .add(LootItem.lootTableItem(Field.FLUOR.get()).setWeight(3)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                    .add(LootItem.lootTableItem(ClimateContent.GRAPHITE.get()).setWeight(3)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                    .add(LootItem.lootTableItem(RadiationContent.LEAD.get()).setWeight(3)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                    .build());
        }
    }
}
