package net.shirojr.titanfabric.world.feature;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricBlocks;

import java.util.List;

public class TitanFabricConfiguredFeatures {
    public static final ResourceKey<Feature> CITRIN_ORE = getKey("citrin_ore");
    public static final ResourceKey<Feature> CITRIN_ORE_SMALL = getKey("citrin_ore_small");
    public static final ResourceKey<Feature> EMBER_ORE = getKey("ember_ore");
    public static final ResourceKey<Feature> EMBER_ORE_BURIED = getKey("ember_ore_buried");
    public static final ResourceKey<Feature> LEGEND_ORE = getKey("legend_ore");
    public static final ResourceKey<Feature> LEGEND_ORE_SMALL = getKey("legend_ore_small");
    public static final ResourceKey<Feature> LEGEND_ORE_MEDIUM = getKey("legend_ore_medium");
    public static final ResourceKey<Feature> LEGEND_ORE_BURIED = getKey("legend_ore_buried");

    public static void bootstrap(BootstrapContext<Feature> context) {
        RuleTest stoneReplacables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplacables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest netherrackReplacables = new TagMatchTest(BlockTags.BASE_STONE_NETHER);

        List<BlockReplacement> overworldCitrinOres = List.of(
                BlockReplacement.replace(stoneReplacables, TitanFabricBlocks.CITRIN_ORE.defaultBlockState())
        );
        List<BlockReplacement> netherEmberOres = List.of(
                BlockReplacement.replace(netherrackReplacables, TitanFabricBlocks.EMBER_ORE.defaultBlockState())
        );
        List<BlockReplacement> overworldLegendOres = List.of(
                //OreFeatureConfig.createTarget(stoneReplacables, TitanFabricBlocks.LEGEND_ORE.getDefaultState()),
                BlockReplacement.replace(deepslateReplacables, TitanFabricBlocks.DEEPSLATE_LEGEND_ORE.defaultBlockState())
        );

        context.register(CITRIN_ORE, new OreFeature(overworldCitrinOres, 9));
        context.register(CITRIN_ORE_SMALL, new OreFeature(overworldCitrinOres, 4));
        context.register(EMBER_ORE, new OreFeature(netherEmberOres, 8));
        context.register(EMBER_ORE_BURIED, new OreFeature(netherEmberOres, 8, 0.5f));
        context.register(LEGEND_ORE, new OreFeature(overworldLegendOres, 12, 0.7f));
        context.register(LEGEND_ORE_SMALL, new OreFeature(overworldLegendOres, 4, 0.5f));
        context.register(LEGEND_ORE_MEDIUM, new OreFeature(overworldLegendOres, 8, 0.5f));
        context.register(LEGEND_ORE_BURIED, new OreFeature(overworldLegendOres, 8, 1.0f));
    }

    private static ResourceKey<Feature> getKey(String name) {
        return ResourceKey.create(Registries.FEATURE, TitanFabric.getId(name));
    }


    public static void initialize() {
        // static init
    }
}
