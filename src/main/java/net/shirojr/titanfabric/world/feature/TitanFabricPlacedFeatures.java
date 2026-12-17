package net.shirojr.titanfabric.world.feature;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.shirojr.titanfabric.TitanFabric;

import java.util.List;

public class TitanFabricPlacedFeatures {
    public static final ResourceKey<PlacedFeature> DIAMOND_ORE = getKey("diamond_ore_reduced_placed");
    public static final ResourceKey<PlacedFeature> DIAMOND_ORE_MEDIUM = getKey("diamond_ore_medium_reduced_placed");
    public static final ResourceKey<PlacedFeature> DIAMOND_ORE_LARGE = getKey("diamond_ore_large_reduced_placed");
    public static final ResourceKey<PlacedFeature> DIAMOND_ORE_BURIED = getKey("diamond_ore_buried_reduced_placed");

    public static final ResourceKey<PlacedFeature> CITRIN_ORE_UPPER = getKey("citrin_ore_upper_placed");
    public static final ResourceKey<PlacedFeature> CITRIN_ORE_MIDDLE = getKey("citrin_ore_middle_placed");
    public static final ResourceKey<PlacedFeature> CITRIN_ORE_SMALL = getKey("citrin_ore_small_placed");

    public static final ResourceKey<PlacedFeature> EMBER_ORE = getKey("ember_ore_placed");
    public static final ResourceKey<PlacedFeature> EMBER_ORE_EXTRA = getKey("ember_ore_extra_placed");

    public static final ResourceKey<PlacedFeature> LEGEND_ORE = getKey("legend_ore_placed");
    public static final ResourceKey<PlacedFeature> LEGEND_ORE_MEDIUM = getKey("legend_ore_medium_placed");
    public static final ResourceKey<PlacedFeature> LEGEND_ORE_LARGE = getKey("legend_ore_large_placed");
    public static final ResourceKey<PlacedFeature> LEGEND_ORE_BURIED = getKey("legend_ore_buried_placed");


    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, DIAMOND_ORE, configuredFeatures.getOrThrow(OreFeatures.ORE_DIAMOND_SMALL),
                TitanFabricOrePlacement.modifiersWithCount(UniformInt.of(5, 6),
                        HeightRangePlacement.triangle(
                                VerticalAnchor.aboveBottom(-80),
                                VerticalAnchor.aboveBottom(80)
                        )
                )
        );
        register(context, DIAMOND_ORE_MEDIUM, configuredFeatures.getOrThrow(OreFeatures.ORE_DIAMOND_MEDIUM),
                TitanFabricOrePlacement.modifiersWithCount(UniformInt.of(1, 2),
                        HeightRangePlacement.uniform(
                                VerticalAnchor.absolute(-64),
                                VerticalAnchor.absolute(-4)
                        )
                )
        );
        register(context, DIAMOND_ORE_LARGE, configuredFeatures.getOrThrow(OreFeatures.ORE_DIAMOND_LARGE),
                TitanFabricOrePlacement.modifiersWithRarity(11,
                        HeightRangePlacement.triangle(
                                VerticalAnchor.aboveBottom(-80),
                                VerticalAnchor.aboveBottom(80)
                        )
                )
        );
        register(context, DIAMOND_ORE_BURIED, configuredFeatures.getOrThrow(OreFeatures.ORE_DIAMOND_BURIED),
                TitanFabricOrePlacement.modifiersWithCount(UniformInt.of(3, 4),
                        HeightRangePlacement.triangle(
                                VerticalAnchor.aboveBottom(-80),
                                VerticalAnchor.aboveBottom(80)
                        )
                )
        );

        register(context, CITRIN_ORE_UPPER, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.CITRIN_ORE),
                TitanFabricOrePlacement.modifiersWithCount(72,
                        HeightRangePlacement.triangle(
                                VerticalAnchor.absolute(80),
                                VerticalAnchor.absolute(384)
                        )
                )
        );
        register(context, CITRIN_ORE_MIDDLE, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.CITRIN_ORE),
                TitanFabricOrePlacement.modifiersWithCount(8,
                        HeightRangePlacement.triangle(
                                VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(56)
                        )
                )
        );
        register(context, CITRIN_ORE_SMALL, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.CITRIN_ORE_SMALL),
                TitanFabricOrePlacement.modifiersWithCount(8,
                        HeightRangePlacement.uniform(
                                VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(72)
                        )
                )
        );

        register(context, EMBER_ORE, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.EMBER_ORE),
                TitanFabricOrePlacement.modifiersWithCount(8,
                        HeightRangePlacement.uniform(
                                VerticalAnchor.aboveBottom(10),
                                VerticalAnchor.belowTop(10)
                        )
                )
        );
        register(context, EMBER_ORE_EXTRA, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.EMBER_ORE),
                TitanFabricOrePlacement.modifiersWithCount(8,
                        HeightRangePlacement.uniform(
                                VerticalAnchor.aboveBottom(10),
                                VerticalAnchor.belowTop(10)
                        )
                )
        );

        register(context, LEGEND_ORE, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.LEGEND_ORE_SMALL),
                TitanFabricOrePlacement.modifiersWithCount(UniformInt.of(4, 5),
                        HeightRangePlacement.triangle(
                                VerticalAnchor.aboveBottom(-80),
                                VerticalAnchor.aboveBottom(80)
                        )
                )
        );
        register(context, LEGEND_ORE_MEDIUM, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.LEGEND_ORE_MEDIUM),
                TitanFabricOrePlacement.modifiersWithCount(1,
                        HeightRangePlacement.uniform(
                                VerticalAnchor.absolute(-64),
                                VerticalAnchor.absolute(-4)
                        )
                )
        );
        register(context, LEGEND_ORE_LARGE, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.LEGEND_ORE),
                TitanFabricOrePlacement.modifiersWithRarity(14,
                        HeightRangePlacement.triangle(
                                VerticalAnchor.aboveBottom(-80),
                                VerticalAnchor.aboveBottom(80)
                        )
                )
        );
        register(context, LEGEND_ORE_BURIED, configuredFeatures.getOrThrow(TitanFabricConfiguredFeatures.LEGEND_ORE_BURIED),
                TitanFabricOrePlacement.modifiersWithCount(UniformInt.of(2, 3),
                        HeightRangePlacement.triangle(
                                VerticalAnchor.aboveBottom(-80),
                                VerticalAnchor.aboveBottom(80)
                        )
                )
        );
    }

    private static ResourceKey<PlacedFeature> getKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, TitanFabric.getId(name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                                 Holder<ConfiguredFeature<?, ?>> configuredFeature, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuredFeature, List.copyOf(modifiers)));
    }
}
