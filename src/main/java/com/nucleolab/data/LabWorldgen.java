package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import java.util.List;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import static com.nucleolab.radiation.RadiationContent.*;

/** Tuned for a short teaching playthrough. The ranges and counts have no geological interpretation. */
final class LabWorldgen {
    private record Ore(DeferredBlock<Block> block, int size, int attempts, int minY, int maxY) {
        ResourceKey<ConfiguredFeature<?, ?>> configured() {
            return ResourceKey.create(Registries.CONFIGURED_FEATURE, block.getId());
        }
        ResourceKey<PlacedFeature> placed() {
            return ResourceKey.create(Registries.PLACED_FEATURE, block.getId());
        }
    }

    private static final List<Ore> ORES = List.of(
            new Ore(URANINITE, 5, 6, -56, 16),
            new Ore(GALENA, 8, 8, -32, 64),
            new Ore(BORAX, 9, 10, 0, 96),
            new Ore(com.nucleolab.field.Field.ZIRCON,7,6,-48,40),
            new Ore(com.nucleolab.field.Field.FLUOR,8,8,-45,50));
    private static final ResourceKey<ConfiguredFeature<?,?>> FIND=ResourceKey.create(Registries.CONFIGURED_FEATURE,NucleoLab.id("discovery"));
    private static final ResourceKey<PlacedFeature> SITES=ResourceKey.create(Registries.PLACED_FEATURE,FIND.location());

    private LabWorldgen() {}

    static RegistrySetBuilder registries() {
        return new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, LabWorldgen::configure)
                .add(Registries.PLACED_FEATURE, LabWorldgen::place)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, LabWorldgen::biomes);
    }

    private static void configure(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        FeatureUtils.register(context,FIND,com.nucleolab.field.Field.DISCOVERY.get(),
                net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration.INSTANCE);
        for (var ore : ORES) {
            var state = ore.block.get().defaultBlockState().setValue(com.nucleolab.field.DepositBlock.NATURAL, true);
            var targets = List.of(
                    OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), state),
                    OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), state));
            FeatureUtils.register(context, ore.configured(), Feature.ORE, new OreConfiguration(targets, ore.size));
        }
    }

    private static void place(BootstrapContext<PlacedFeature> context) {
        var configured = context.lookup(Registries.CONFIGURED_FEATURE);
        PlacementUtils.register(context,SITES,configured.getOrThrow(FIND),BiomeFilter.biome());
        for (var ore : ORES) {
            PlacementUtils.register(context, ore.placed(), configured.getOrThrow(ore.configured()),
                    CountPlacement.of(ore.attempts), InSquarePlacement.spread(),
                    HeightRangePlacement.triangle(VerticalAnchor.absolute(ore.minY), VerticalAnchor.absolute(ore.maxY)),
                    BiomeFilter.biome());
        }
    }

    private static void biomes(BootstrapContext<BiomeModifier> context) {
        var overworld = context.lookup(Registries.BIOME).getOrThrow(BiomeTags.IS_OVERWORLD);
        var placed = context.lookup(Registries.PLACED_FEATURE);
        context.register(ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,NucleoLab.id("add_discovery")),
            new BiomeModifiers.AddFeaturesBiomeModifier(overworld,HolderSet.direct(placed.getOrThrow(SITES)),
                GenerationStep.Decoration.SURFACE_STRUCTURES));
        for (var ore : ORES) {
            var key = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                    NucleoLab.id("add_" + ore.block.getId().getPath()));
            context.register(key, new BiomeModifiers.AddFeaturesBiomeModifier(overworld,
                    HolderSet.direct(placed.getOrThrow(ore.placed())), GenerationStep.Decoration.UNDERGROUND_ORES));
        }
    }
}
