package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.power.PowerContent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.radiation.RadiationContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class SurvivalGameTests {
    @GameTest(template = "lab")
    public static void mineAndCraftAtTheWorkbench(GameTestHelper h) {
        for (var ore : List.of(GALENA, BORAX, URANINITE)) {
            var state = ore.get().defaultBlockState();
            h.assertTrue(state.requiresCorrectToolForDrops()
                    && !Items.WOODEN_PICKAXE.getDefaultInstance().isCorrectToolForDrops(state)
                    && Items.STONE_PICKAXE.getDefaultInstance().isCorrectToolForDrops(state) == (ore != URANINITE)
                    && Items.IRON_PICKAXE.getDefaultInstance().isCorrectToolForDrops(state), "Wrong tool tier " + ore.getId());
        }
        var level = h.getLevel();
        var recipes = level.getRecipeManager();
        var results = new HashSet<String>();
        // Match through the whole recipe manager to catch collisions with vanilla or another lab recipe.
        for (var entry : recipes.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!entry.id().getNamespace().equals(NucleoLab.MODID)) continue;
            var recipe = entry.value();
            int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
            var slots = new ArrayList<ItemStack>();
            for (var ingredient : recipe.getIngredients()) {
                slots.add(ingredient.isEmpty() ? ItemStack.EMPTY : ingredient.getItems()[0].copy());
            }
            while (slots.size() % width != 0) slots.add(ItemStack.EMPTY);
            var input = CraftingInput.of(width, slots.size() / width, slots);
            var matched = recipes.getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
            var actual = matched.value().assemble(input, level.registryAccess());
            h.assertTrue(matched.id().equals(entry.id()) && !actual.isEmpty()
                    && ItemStack.matches(actual, recipe.getResultItem(level.registryAccess())),
                    "Workbench cannot produce " + entry.id() + " from its ingredients");
            results.add(entry.id().getPath());
        }
        h.assertTrue(results.containsAll(List.of("lab_notebook", "geiger_counter", "nuclide_analyzer",
                "pool_reactor_controller", "heat_exchanger", "steam_turbine", "energy_buffer",
                "medical_isotope_generator", "gamma_irradiator", "rtg_generator", "pu238_cartridge",
                "sr90_cartridge", "cloud_chamber", "electromagnet_coil", "cyclotron", "rutherford_bench",
                "o18_target", "ne22_target", "mo98_target", "co59_target", "leu_fuel_assembly",
                "gas_centrifuge", "spent_fuel_rack", "vitrification_kiln", "depleted_uranium_block",
                "leu_fuel_assembly_from_pellet", "sample_u238_from_depleted", "tokamak_controller",
                "superconducting_coil", "tritium_blanket", "vacuum_vessel_window", "deuterium_cell",
                "tritium_cell", "helium3_cell", "collider_controller", "beam_pipe", "detector_chamber",
                "standard_model_display")), "Missing lab recipes");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void useBucketsOnHeatExchanger(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(3, 2, 3));
        level.setBlockAndUpdate(pos, PowerContent.EXCHANGER.get().defaultBlockState());
        var tank = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.UP);
        var hit = new BlockHitResult(pos.getCenter().add(0, 0.5, 0), Direction.UP, pos, false);
        var hand = InteractionHand.MAIN_HAND;
        try (var player = new LabTestPlayer(level)) {
            player.setPos(pos.getCenter().add(1, 0, 0));
            player.setItemInHand(hand, Items.WATER_BUCKET.getDefaultInstance());
            h.assertTrue(!player.getAbilities().instabuild && tank != null && tank.getFluidInTank(0).isEmpty(),
                    "Expected an empty tank and survival player");
            h.assertTrue(player.gameMode.useItemOn(player, level, player.getItemInHand(hand), hand, hit).consumesAction()
                    && player.getItemInHand(hand).is(Items.BUCKET) && tank.getFluidInTank(0).getAmount() == 1000
                    && level.isEmptyBlock(pos.above()), "Filling by bucket failed or spilled water");
            h.assertTrue(player.gameMode.useItemOn(player, level, player.getItemInHand(hand), hand, hit).consumesAction()
                    && player.getItemInHand(hand).is(Items.WATER_BUCKET) && tank.getFluidInTank(0).isEmpty(),
                    "Bucket did not recover the same water");
            h.succeed();
        }
    }
}
