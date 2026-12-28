package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class BootstrapGameTests {
    @GameTest(template = "lab")
    public static void registryAndLevel(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.ITEM.get(NucleoLab.id("lab_badge")) == NucleoLab.LAB_BADGE.get(),
                "Laboratory badge was not registered");
        helper.assertTrue(BuiltInRegistries.CREATIVE_MODE_TAB.containsKey(NucleoLab.id("lab")),
                "Missing NucleoLab creative tab");
        helper.setBlock(1, 1, 1, Blocks.QUARTZ_BLOCK);
        helper.assertBlockPresent(Blocks.QUARTZ_BLOCK, 1, 1, 1);
        helper.succeed();
    }
}
