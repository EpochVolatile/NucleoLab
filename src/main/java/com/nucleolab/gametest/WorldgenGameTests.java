package com.nucleolab.gametest;

import com.nucleolab.radiation.RadiationContent;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class WorldgenGameTests {
    @GameTest(template = "lab")
    public static void overworldVeinsReplaceStoneAndDeepslate(GameTestHelper h) {
        var level = h.getLevel();
        var access = level.registryAccess();
        var biomes = access.registryOrThrow(Registries.BIOME);
        var plains = biomes.getOrThrow(Biomes.PLAINS).getGenerationSettings();
        var nether = biomes.getOrThrow(Biomes.NETHER_WASTES).getGenerationSettings();
        var end = biomes.getOrThrow(Biomes.THE_END).getGenerationSettings();
        var center = h.absolutePos(new BlockPos(8, 5, 8));
        for (var block : List.of(RadiationContent.URANINITE, RadiationContent.GALENA, RadiationContent.BORAX)) {
            var configured = access.registryOrThrow(Registries.CONFIGURED_FEATURE)
                    .getOrThrow(ResourceKey.create(Registries.CONFIGURED_FEATURE, block.getId()));
            var placed = access.registryOrThrow(Registries.PLACED_FEATURE)
                    .getHolderOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, block.getId()));
            h.assertTrue(placed.value().feature().value() == configured, "Miswired feature " + block.getId());
            h.assertTrue(plains.features().get(GenerationStep.Decoration.UNDERGROUND_ORES.ordinal()).contains(placed),
                    "Biome modifier missing in the Overworld for " + block.getId());
            h.assertTrue(!nether.hasFeature(placed.value()) && !end.hasFeature(placed.value()), "Ore leaked to another dimension");
            for (var stone : List.of(Blocks.STONE, Blocks.DEEPSLATE)) {
                // The size-nine borax vein probes a 9 × 9 footprint, including across chunk boundaries.
                var min = center.offset(-4, -4, -4);
                var max = center.offset(4, 2, 4);
                for (var pos : BlockPos.betweenClosed(min, max)) level.setBlockAndUpdate(pos, stone.defaultBlockState());
                // A finished GameTest chunk normally retains only runtime maps. OreFeature reads the generation map.
                for (int cx = min.getX() >> 4; cx <= (max.getX() >> 4); cx++) {
                    for (int cz = min.getZ() >> 4; cz <= (max.getZ() >> 4); cz++) {
                        Heightmap.primeHeightmaps(level.getChunk(cx, cz), Set.of(Heightmap.Types.OCEAN_FLOOR_WG));
                    }
                }
                var random = RandomSource.create(42);
                boolean generated = configured.place(level, level.getChunkSource().getGenerator(), random, center);
                h.assertTrue(generated && BlockPos.betweenClosedStream(min, max)
                        .anyMatch(pos -> level.getBlockState(pos).is(block.get())), "No " + block.getId() + " in " + stone);
            }
        }
        h.succeed();
    }
}
