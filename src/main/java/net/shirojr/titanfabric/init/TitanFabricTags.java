package net.shirojr.titanfabric.init;


import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.shirojr.titanfabric.TitanFabric;


public class TitanFabricTags {
    private static <T> TagKey<T> createTag(String name, ResourceKey<? extends Registry<T>> registryKey) {
        return TagKey.create(registryKey, TitanFabric.getId(name));
    }

    public static class Items {
        public static final TagKey<Item> DEFAULT_ARROWS = createTag("default_selectable_arrows", Registries.ITEM);
        public static final TagKey<Item> DEFAULT_CROSSBOW_ARROWS = createTag("default_selectable_crossbow_arrows", Registries.ITEM);
        public static final TagKey<Item> BETTER_SMELTING_ITEMS = createTag("improved_diamond_furnace_smelting_items", Registries.ITEM);
        public static final TagKey<Item> HIGH_HEAT_SMELTING = createTag("high_heat_smelting_only_items", Registries.ITEM);
        public static final TagKey<Item> PLATEABLE_ARMOR = createTag("plateable_armor", Registries.ITEM);
        public static final TagKey<Item> DYES = createTag("dye", Registries.ITEM);
        public static final TagKey<Item> ARMOR_PLATING = createTag("armor_plating", Registries.ITEM);
    }

    public static class Blocks {
        public static final TagKey<Block> HIGH_HEAT_FURNACES = createTag("high_heat_furnaces", Registries.BLOCK);
        public static final TagKey<Block> HOT_BLOCKS = createTag("hot", Registries.BLOCK);
    }
}