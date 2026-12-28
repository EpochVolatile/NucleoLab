package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.sample.NuclideAnalyzerBlockEntity;
import com.nucleolab.sample.NuclideAnalyzerMenu;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.sample.SampleContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class NuclideAnalyzerGameTests {
    @GameTest(template = "lab")
    public static void oreRecipesPreserveUnknownComposition(GameTestHelper h) {
        for (var id : List.of("u238", "u235", "th232", "k40")) {
            var recipe = h.getLevel().getRecipeManager().byKey(NucleoLab.id("sample_" + id)).orElseThrow();
            var stack = recipe.value().getResultItem(h.getLevel().registryAccess());
            var data = stack.get(COMPONENT.get());
            h.assertTrue(stack.is(SAMPLE.get()) && data != null && !data.identified()
                    && data.primaryNuclideId().equals(id) && data.composition().get(id) == 10000, "Invalid recipe " + id);
        }
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void identifyThroughMenuAndPersistDiscovery(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            identify(h, player);
        }
    }

    private static void identify(GameTestHelper h, LabTestPlayer player) {
        var pos = new BlockPos(3, 2, 4);
        h.setBlock(pos, ANALYZER.get());
        NuclideAnalyzerBlockEntity analyzer = h.getBlockEntity(pos);
        var absolute = h.absolutePos(pos);
        var handler = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, absolute, null);
        h.assertTrue(handler != null, "Missing item handler");
        h.assertTrue(!handler.insertItem(0, Items.STICK.getDefaultInstance(), false).isEmpty(), "Accepted unrelated item");
        h.assertTrue(handler.insertItem(0, SampleContent.sample("k40"), false).isEmpty(), "Sample rejected");
        var menu = (NuclideAnalyzerMenu) analyzer.createMenu(1, player.getInventory(), player);
        player.containerMenu = menu;
        player.setPos(absolute.getCenter().add(20, 0, 0));
        h.assertTrue(!menu.clickMenuButton(player, 0), "Remote analysis should be rejected");
        h.assertTrue(!handler.getStackInSlot(0).get(COMPONENT.get()).identified(), "Rejected scan modified the sample");
        player.setPos(absolute.getCenter().add(1, 0, 0));
        h.assertTrue(!menu.clickMenuButton(player, 17), "Invalid button accepted");
        h.assertTrue(menu.clickMenuButton(player, 0), "Scan failed");
        var state = handler.getStackInSlot(0).get(COMPONENT.get());
        h.assertTrue(state.identified() && state.primaryNuclideId().equals("k40"), "Incorrect identification");
        var discovery = player.server.getAdvancements().get(NucleoLab.id("discovery/k40"));
        h.assertTrue(discovery != null && player.getAdvancements().getOrStartProgress(discovery).isDone(),
                "Identification did not unlock discovery");
        var lookup = h.getLevel().registryAccess();
        var restored = new NuclideAnalyzerBlockEntity(absolute, analyzer.getBlockState());
        restored.loadWithComponents(analyzer.saveWithFullMetadata(lookup), lookup);
        h.assertTrue(state.equals(restored.samples().getStackInSlot(0).get(COMPONENT.get())), "Saved sample changed");
        h.assertTrue(menu.quickMoveStack(player, 0).is(SAMPLE.get()) && handler.getStackInSlot(0).isEmpty(), "Extraction failed");
        h.succeed();
    }
}
