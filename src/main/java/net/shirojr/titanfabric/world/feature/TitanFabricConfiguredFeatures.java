package net.shirojr.titanfabric.world.feature;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricBlocks;

import java.util.List;

public class TitanFabricConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> CITRIN_ORE = getKey("citrin_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CITRIN_ORE_SMALL = getKey("citrin_ore_small");
    public static final ResourceKey<ConfiguredFeature<?, ?>> EMBER_ORE = getKey("ember_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> EMBER_ORE_BURIED = getKey("ember_ore_buried");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEGEND_ORE = getKey("legend_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEGEND_ORE_SMALL = getKey("legend_ore_small");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEGEND_ORE_MEDIUM = getKey("legend_ore_medium");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEGEND_ORE_BURIED = getKey("legend_ore_buried");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stoneReplacables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslateReplacables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        RuleTest netherrackReplacables = new TagMatchTest(BlockTags.BASE_STONE_NETHER);

        List<OreConfiguration.TargetBlockState> overworldCitrinOres = List.of(
                OreConfiguration.target(stoneReplacables, TitanFabricBlocks.CITRIN_ORE.defaultBlockState())
        );
        List<OreConfiguration.TargetBlockState> netherEmberOres = List.of(
                OreConfiguration.target(netherrackReplacables, TitanFabricBlocks.EMBER_ORE.defaultBlockState())
        );
        List<OreConfiguration.TargetBlockState> overworldLegendOres = List.of(
                //OreFeatureConfig.createTarget(stoneReplacables, TitanFabricBlocks.LEGEND_ORE.getDefaultState()),
                OreConfiguration.target(deepslateReplacables, TitanFabricBlocks.DEEPSLATE_LEGEND_ORE.defaultBlockState())
        );

        register(context, CITRIN_ORE, Feature.ORE, new OreConfiguration(overworldCitrinOres, 9));
        register(context, CITRIN_ORE_SMALL, Feature.ORE, new OreConfiguration(overworldCitrinOres, 4));
        register(context, EMBER_ORE, Feature.ORE, new OreConfiguration(netherEmberOres, 8));
        register(context, EMBER_ORE_BURIED, Feature.ORE, new OreConfiguration(netherEmberOres, 8, 0.5f));
        register(context, LEGEND_ORE, Feature.ORE, new OreConfiguration(overworldLegendOres, 12, 0.7f));
        register(context, LEGEND_ORE_SMALL, Feature.ORE, new OreConfiguration(overworldLegendOres, 4, 0.5f));
        register(context, LEGEND_ORE_MEDIUM, Feature.ORE, new OreConfiguration(overworldLegendOres, 8, 0.5f));
        register(context, LEGEND_ORE_BURIED, Feature.ORE, new OreConfiguration(overworldLegendOres, 8, 1.0f));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> getKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, TitanFabric.getId(name));
    }

    @SuppressWarnings("SameParameterValue")
    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(
            BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
            context.register(key, new ConfiguredFeature<>(feature, configuration));
    }


    public static void initialize() {
        // static init
    }
}
