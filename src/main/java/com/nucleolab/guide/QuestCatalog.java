package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Guided 7-chapter, 28-quest survival roadmap telling players what to build next and why.
 */
public final class QuestCatalog {
    public enum CheckMode {
        /** Starter/component quests: holding the item OR finishing the linked experiment completes it. */
        OBTAIN,
        /** Facility/operation quests: requires actual use/placement, linked experiment, or team milestone. */
        OPERATE
    }

    public record Chapter(String id, String iconId) {}
    public record Quest(int index, int chapter, String id, String targetItemId, int parentIndex,
                        String rewardItemId, int rewardCount, String experimentId, CheckMode checkMode) {
        public Item targetItem() {
            return BuiltInRegistries.ITEM.get(ResourceLocation.parse(targetItemId));
        }
        public ItemStack rewardStack() {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(rewardItemId));
            return item == Items.AIR ? new ItemStack(Items.EMERALD, rewardCount) : new ItemStack(item, rewardCount);
        }
    }

    public static final List<Chapter> CHAPTERS = List.of(
            new Chapter("ch1", "nucleolab:geiger_counter"),
            new Chapter("ch2", "nucleolab:pool_reactor_controller"),
            new Chapter("ch3", "nucleolab:induction_furnace"),
            new Chapter("ch4", "nucleolab:blueprint_cannon"),
            new Chapter("ch5", "nucleolab:flash_suite"),
            new Chapter("ch6", "nucleolab:rover_kit"),
            new Chapter("ch7", "nucleolab:orbital_console")
    );

    public static final List<Quest> QUESTS = List.of(
            // Chapter 1: Enlightenment & Radiation Detection
            new Quest(0, 0, "q_notebook", "nucleolab:lab_notebook", -1, "minecraft:copper_ingot", 6, "", CheckMode.OBTAIN),
            new Quest(1, 0, "q_geiger", "nucleolab:geiger_counter", 0, "nucleolab:lead_block", 3, Experiment.BACKGROUND.id, CheckMode.OBTAIN),
            new Quest(2, 0, "q_lead", "nucleolab:lead_block", 1, "minecraft:redstone", 8, Experiment.SHIELDING.id, CheckMode.OBTAIN),
            new Quest(3, 0, "q_cloud", "nucleolab:cloud_chamber", 2, "minecraft:emerald", 3, Experiment.TRACKS.id, CheckMode.OBTAIN),

            // Chapter 2: First Clean Nuclear Power
            new Quest(4, 1, "q_fuel", "nucleolab:fuel_column_leu", 3, "minecraft:iron_ingot", 8, "", CheckMode.OBTAIN),
            new Quest(5, 1, "q_pool", "nucleolab:pool_reactor_controller", 4, "nucleolab:lead_block", 4, Experiment.CRITICALITY.id, CheckMode.OPERATE),
            new Quest(6, 1, "q_exchanger", "nucleolab:heat_exchanger", 5, "minecraft:water_bucket", 1, "", CheckMode.OBTAIN),
            new Quest(7, 1, "q_turbine", "nucleolab:steam_turbine", 6, "nucleolab:carbon_analyzer", 1, Experiment.POWER.id, CheckMode.OPERATE),

            // Chapter 3: Zero-Carbon Industry & Village Renewal
            new Quest(8, 2, "q_analyzer", "nucleolab:carbon_analyzer", 7, "minecraft:copper_ingot", 8, "", CheckMode.OPERATE),
            new Quest(9, 2, "q_furnace", "nucleolab:induction_furnace", 8, "minecraft:iron_ingot", 12, "", CheckMode.OPERATE),
            new Quest(10, 2, "q_grid", "nucleolab:district_grid", 9, "minecraft:emerald", 4, "", CheckMode.OPERATE),
            new Quest(11, 2, "q_dac", "nucleolab:dac_tower", 10, "minecraft:quartz", 12, "", CheckMode.OPERATE),

            // Chapter 4: Villager Engineers & Large Nuclear Plants
            new Quest(12, 3, "q_table", "nucleolab:engineering_table", 11, "nucleolab:work_order", 1, "", CheckMode.OBTAIN),
            new Quest(13, 3, "q_cannon", "nucleolab:blueprint_cannon", 12, "nucleolab:grid_anchor", 1, "", CheckMode.OBTAIN),
            new Quest(14, 3, "q_plant", "nucleolab:plant_reactor_controller", 13, "minecraft:emerald", 6, Experiment.PWR_LOOP.id, CheckMode.OPERATE),
            new Quest(15, 3, "q_pylon", "nucleolab:lattice_pylon", 14, "minecraft:copper_block", 4, "", CheckMode.OBTAIN),

            // Chapter 5: Precision Detectors & Nuclear Oncology
            new Quest(16, 4, "q_hpge", "nucleolab:hpge_cryostat_controller", 11, "minecraft:emerald", 4, Experiment.HPGE_CRYO_DOUBLET.id, CheckMode.OPERATE),
            new Quest(17, 4, "q_riid", "nucleolab:handheld_gamma_spectrometer", 16, "minecraft:gold_ingot", 6, "", CheckMode.OBTAIN),
            new Quest(18, 4, "q_radon", "nucleolab:radon_exhaust", 16, "minecraft:emerald", 4, Experiment.RADON_HOME_MITIGATION.id, CheckMode.OPERATE),
            new Quest(19, 4, "q_flash", "nucleolab:flash_suite", 18, "minecraft:emerald", 8, "", CheckMode.OPERATE),

            // Chapter 6: Accelerators, Expeditions & Megascience
            new Quest(20, 5, "q_cyclotron", "nucleolab:cyclotron", 14, "minecraft:emerald", 6, Experiment.CYCLOTRON.id, CheckMode.OPERATE),
            new Quest(21, 5, "q_hotcell", "nucleolab:hot_cell_workstation", 20, "nucleolab:lead_block", 4, Experiment.HOT_CELL_RADIOPHARMA.id, CheckMode.OBTAIN),
            new Quest(22, 5, "q_rover", "nucleolab:rover_kit", 15, "minecraft:copper_block", 4, "", CheckMode.OBTAIN),
            new Quest(23, 5, "q_xfel", "nucleolab:xfel_console", 20, "minecraft:emerald", 8, "", CheckMode.OPERATE),

            // Chapter 7: Controlled Fusion & Orbital Station
            new Quest(24, 6, "q_tokamak", "nucleolab:tokamak_controller", 14, "minecraft:emerald", 8, Experiment.TOKAMAK.id, CheckMode.OPERATE),
            new Quest(25, 6, "q_fusion", "nucleolab:fusion_facility_controller", 24, "minecraft:emerald", 10, Experiment.GRAND_TOKAMAK.id, CheckMode.OPERATE),
            new Quest(26, 6, "q_drill", "nucleolab:emergency_drill_console", 14, "minecraft:emerald", 8, Experiment.CONTROL_ROOM_EMERGENCY_DRILLS.id, CheckMode.OPERATE),
            new Quest(27, 6, "q_orbital", "nucleolab:orbital_console", 25, "minecraft:diamond_block", 1, "", CheckMode.OPERATE)
    );

    private QuestCatalog() {}

    /** Evaluates current live quest completion bitmask from discoveries, team honours, real usage stats, and starter inventory. */
    public static int evaluate(ServerPlayer player, int savedCompleted) {
        int mask = savedCompleted | 1; // Quest 0 (opening handbook/quest book) is immediately completable
        var discovery = player.getData(GuideContent.DISCOVERY);
        var honours = com.nucleolab.team.Collective.refresh(player);
        int schoolLessons = honours.lessons();
        if ((schoolLessons & 1) != 0) mask |= (1 << 3);
        if ((schoolLessons & 2) != 0) mask |= (1 << 1) | (1 << 2);
        if ((schoolLessons & 8) != 0) mask |= (1 << 8);
        if (honours.count("drill") > 0) mask |= (1 << 26);
        if (hasAdvancement(player, "climate/district")) mask |= (1 << 8) | (1 << 10);
        if (hasAdvancement(player, "expedition/drive")) mask |= (1 << 22);

        var inv = player.getInventory();
        var stats = player.getStats();
        for (var q : QUESTS) {
            int bit = 1 << q.index();
            if ((mask & bit) != 0) continue;
            if (!q.experimentId().isEmpty()) {
                if (honours.has("exp/" + q.experimentId())) {
                    mask |= bit;
                    continue;
                }
                for (var exp : Experiment.values()) {
                    if (exp.id.equals(q.experimentId()) && discovery.completed(exp)) {
                        mask |= bit;
                        break;
                    }
                }
            }
            if ((mask & bit) != 0) continue;
            Item target = q.targetItem();
            if (target == Items.AIR) continue;
            if (q.checkMode() == CheckMode.OBTAIN) {
                if (inv.countItem(target) > 0 || stats.getValue(Stats.ITEM_USED.get(target)) > 0) {
                    mask |= bit;
                }
            } else {
                // Operational quests cannot be cheesed by simply passing an unplaced item between players.
                if (stats.getValue(Stats.ITEM_USED.get(target)) > 0) {
                    mask |= bit;
                }
            }
        }
        return mask;
    }

    private static boolean hasAdvancement(ServerPlayer player, String path) {
        if (player.server == null) return false;
        var adv = player.server.getAdvancements().get(NucleoLab.id(path));
        return adv != null && player.getAdvancements().getOrStartProgress(adv).isDone();
    }

    public static int nextRecommended(int completedMask) {
        for (var q : QUESTS) {
            int bit = 1 << q.index();
            if ((completedMask & bit) == 0 && (q.parentIndex() < 0 || (completedMask & (1 << q.parentIndex())) != 0)) {
                return q.index();
            }
        }
        return QUESTS.size() - 1;
    }
}
