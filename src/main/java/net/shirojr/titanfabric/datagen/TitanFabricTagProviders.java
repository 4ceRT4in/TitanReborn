package net.shirojr.titanfabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import net.shirojr.titanfabric.init.TitanFabricDamageTypes;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.init.TitanFabricTags;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class TitanFabricTagProviders {
    private static ResourceKey<Item>[] itemKeys(Item... items) {
        return java.util.Arrays.stream(items)
                .map(item -> BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow())
                .toArray(ResourceKey[]::new);
    }

    private static ResourceKey<Block>[] blockKeys(Block... blocks) {
        return java.util.Arrays.stream(blocks)
                .map(block -> BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow())
                .toArray(ResourceKey[]::new);
    }

    public static class ItemTagsProvider extends FabricTagsProvider<Item> {
        public ItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.ITEM, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            tag(TitanFabricTags.Items.BETTER_SMELTING_ITEMS)
                    .addOptionalTag(ItemTags.COAL_ORES)
                    .addOptionalTag(ItemTags.COPPER_ORES)
                    .addOptionalTag(ItemTags.IRON_ORES)
                    .addOptionalTag(ItemTags.GOLD_ORES)
                    .addOptionalTag(ItemTags.REDSTONE_ORES)
                    .addOptionalTag(ItemTags.LAPIS_ORES)
                    .addOptionalTag(ItemTags.EMERALD_ORES)
                    .addOptionalTag(ItemTags.DIAMOND_ORES)
                    .addOptionalTag(ConventionalItemTags.RAW_MATERIALS)
                    .addOptionalTag(ConventionalItemTags.ORES_IN_GROUND_NETHERRACK)
                    .add(itemKeys(Items.ANCIENT_DEBRIS))
                    .add(itemKeys(TitanFabricBlocks.CITRIN_ORE.asItem(), TitanFabricBlocks.EMBER_ORE.asItem(),
                            TitanFabricBlocks.DEEPSLATE_LEGEND_ORE.asItem(), TitanFabricItems.EMBER_SHARD,
                            TitanFabricItems.LEGEND_POWDER))
                    .setReplace(false);
            tag(TitanFabricTags.Items.HIGH_HEAT_SMELTING)
                    .add(itemKeys(TitanFabricBlocks.CITRIN_ORE.asItem(), TitanFabricBlocks.EMBER_ORE.asItem(), TitanFabricBlocks.DEEPSLATE_LEGEND_ORE.asItem()))
                    .add(itemKeys(TitanFabricItems.EMBER_SHARD, TitanFabricItems.LEGEND_POWDER))
                    .setReplace(false);
            tag(TitanFabricTags.Items.DEFAULT_CROSSBOW_ARROWS)
                    .add(itemKeys(Items.ARROW, Items.SPECTRAL_ARROW, Items.FIREWORK_ROCKET))
                    .setReplace(false);
            tag(TitanFabricTags.Items.DEFAULT_ARROWS)
                    .add(itemKeys(Items.ARROW, Items.SPECTRAL_ARROW))
                    .setReplace(false);
            tag(TitanFabricTags.Items.ARMOR_PLATING)
                    .add(itemKeys(TitanFabricItems.LEGEND_ARMOR_PLATING, TitanFabricItems.EMBER_ARMOR_PLATING, TitanFabricItems.CITRIN_ARMOR_PLATING,
                            TitanFabricItems.DIAMOND_ARMOR_PLATING, TitanFabricItems.NETHERITE_ARMOR_PLATING))
                    .setReplace(false);
            tag(TitanFabricTags.Items.PLATEABLE_ARMOR)
                    .add(itemKeys(TitanFabricItems.CITRIN_HELMET, TitanFabricItems.CITRIN_CHESTPLATE, TitanFabricItems.CITRIN_LEGGINGS,
                            TitanFabricItems.CITRIN_BOOTS, TitanFabricItems.EMBER_HELMET, TitanFabricItems.EMBER_CHESTPLATE,
                            TitanFabricItems.EMBER_LEGGINGS, TitanFabricItems.EMBER_BOOTS, TitanFabricItems.LEGEND_HELMET,
                            TitanFabricItems.LEGEND_CHESTPLATE, TitanFabricItems.LEGEND_LEGGINGS, TitanFabricItems.LEGEND_BOOTS,
                            Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS,
                            Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS))
                    .setReplace(false);
            tag(ItemTags.TRIMMABLE_ARMOR)
                    .add(itemKeys(TitanFabricItems.CITRIN_HELMET, TitanFabricItems.CITRIN_CHESTPLATE, TitanFabricItems.CITRIN_LEGGINGS,
                            TitanFabricItems.CITRIN_BOOTS, TitanFabricItems.EMBER_HELMET, TitanFabricItems.EMBER_CHESTPLATE,
                            TitanFabricItems.EMBER_LEGGINGS, TitanFabricItems.EMBER_BOOTS, TitanFabricItems.LEGEND_HELMET,
                            TitanFabricItems.LEGEND_CHESTPLATE, TitanFabricItems.LEGEND_LEGGINGS, TitanFabricItems.LEGEND_BOOTS))
                    .setReplace(false);
            tag(TitanFabricTags.Items.DYES)
                    .add(Items.DYE.asList().stream()
                            .map(item -> BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow())
                            .toArray(ResourceKey[]::new))
                    .setReplace(false);
        }
    }

    public static class BlockTagsProvider extends FabricTagsProvider<Block> {
        public BlockTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.BLOCK, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            tag(TitanFabricTags.Blocks.HIGH_HEAT_FURNACES)
                    .add(blockKeys(Blocks.BLAST_FURNACE, TitanFabricBlocks.DIAMOND_FURNACE))
                    .setReplace(false);
            tag(BlockTags.ANVIL)
                    .add(blockKeys(TitanFabricBlocks.NETHERITE_ANVIL))
                    .setReplace(false);
            tag(BlockTags.NEEDS_IRON_TOOL)
                    .add(blockKeys(TitanFabricBlocks.CITRIN_ORE, TitanFabricBlocks.CITRIN_BLOCK))
                    .add(blockKeys(TitanFabricBlocks.EMBER_ORE, TitanFabricBlocks.EMBER_BLOCK))
                    .add(blockKeys(TitanFabricBlocks.DEEPSLATE_LEGEND_ORE, TitanFabricBlocks.LEGEND_CRYSTAL, TitanFabricBlocks.LEGEND_BLOCK))
                    .setReplace(false);
            tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .add(blockKeys(TitanFabricBlocks.CITRIN_ORE, TitanFabricBlocks.CITRIN_BLOCK))
                    .add(blockKeys(TitanFabricBlocks.EMBER_ORE, TitanFabricBlocks.EMBER_BLOCK))
                    .add(blockKeys(TitanFabricBlocks.DEEPSLATE_LEGEND_ORE, TitanFabricBlocks.LEGEND_CRYSTAL, TitanFabricBlocks.LEGEND_BLOCK))
                    .add(blockKeys(TitanFabricBlocks.DIAMOND_FURNACE, TitanFabricBlocks.NETHERITE_ANVIL))
                    .setReplace(false);

            // no campfires, furnaces, ... They should be handled over their LIT BlockState Property
            tag(TitanFabricTags.Blocks.HOT_BLOCKS)
                    .add(blockKeys(Blocks.LAVA, Blocks.LAVA_CAULDRON, Blocks.MAGMA_BLOCK, Blocks.FIRE, Blocks.SOUL_FIRE));
        }
    }

    public static class DamageTypeTagsProvider extends FabricTagsProvider<DamageType> {
        public DamageTypeTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
            super(output, Registries.DAMAGE_TYPE, registriesFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider wrapperLookup) {
            Map<TagKey<DamageType>, HashSet<TitanFabricDamageTypes.DamageTypePair>> invertedMap = new HashMap<>();
            for (var entry : TitanFabricDamageTypes.ALL_DAMAGE_TYPES.entrySet()) {
                for (TagKey<DamageType> tag : entry.getValue().tags()) {
                    invertedMap.computeIfAbsent(tag, damageTypeTagKey -> new HashSet<>()).add(entry.getValue());
                }
            }
            for (var entry : invertedMap.entrySet()) {
                TagAppender<DamageType> builder = tag(entry.getKey()).setReplace(false);
                for (TitanFabricDamageTypes.DamageTypePair damageTypePair : entry.getValue()) {
                    builder.addOptional(damageTypePair.get());
                }
            }
        }
    }


    public static void addProviders(FabricDataGenerator.Pack pack) {
        pack.addProvider(ItemTagsProvider::new);
        pack.addProvider(BlockTagsProvider::new);
        pack.addProvider(DamageTypeTagsProvider::new);
    }
}
