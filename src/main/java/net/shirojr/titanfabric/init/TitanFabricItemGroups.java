package net.shirojr.titanfabric.init;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.util.SwordType;
import net.shirojr.titanfabric.util.VariationHolder;
import net.shirojr.titanfabric.util.effects.EffectHelper;

import java.util.Comparator;
import java.util.List;

public class TitanFabricItemGroups {

    public static final ResourceKey<CreativeModeTab> TITAN = register(
            "titan",
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(TitanFabricBlocks.LEGEND_CRYSTAL))
                    .title(Component.translatable("itemGroup.titanfabric.titan"))
                    .build()
    );

    // Fabric sorts modded creative tabs by registry ID. These prefixes keep the four tabs together
    // in the intended order without changing their visible translated names.
    public static final ResourceKey<CreativeModeTab> SWORD_VARIANTS = register(
            "titan_1_sword_variants",
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(TitanFabricItems.LEGEND_SWORD))
                    .title(Component.translatable("itemGroup.titanfabric.sword_variants"))
                    .build()
    );

    public static final ResourceKey<CreativeModeTab> GREATSWORD_VARIANTS = register(
            "titan_2_greatsword_variants",
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(TitanFabricItems.LEGEND_GREATSWORD))
                    .title(Component.translatable("itemGroup.titanfabric.greatsword_variants"))
                    .build()
    );

    public static final ResourceKey<CreativeModeTab> SPEAR_VARIANTS = register(
            "titan_3_spear_variants",
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(TitanFabricItems.LEGEND_SPEAR))
                    .title(Component.translatable("itemGroup.titanfabric.spear_variants"))
                    .build()
    );


    static {

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries ->
                addPotionFamilies(
                        entries,
                        List.of(TitanFabricPotions.STRONG_FIRE_RESISTANCE),
                        List.of(TitanFabricPotions.STRONG_WEAKNESS)
                )
        );

        ItemGroupEvents.modifyEntriesEvent(TITAN).register(entries -> {

            addRaw(
                    entries,

                    // Citrin
                    TitanFabricBlocks.CITRIN_ORE,
                    TitanFabricItems.CITRIN_SHARD,
                    TitanFabricBlocks.CITRIN_BLOCK,

                    // Ember
                    TitanFabricBlocks.EMBER_ORE,
                    TitanFabricItems.EMBER_SHARD,
                    TitanFabricItems.EMBER_INGOT,
                    TitanFabricBlocks.EMBER_BLOCK,

                    // Legend
                    TitanFabricBlocks.DEEPSLATE_LEGEND_ORE,
                    TitanFabricBlocks.LEGEND_CRYSTAL,
                    TitanFabricItems.LEGEND_POWDER,
                    TitanFabricItems.LEGEND_INGOT,
                    TitanFabricBlocks.LEGEND_BLOCK,

                    TitanFabricItems.SWORD_HANDLE,

                    TitanFabricItems.SPEAR_POLE
            );

            addRaw(
                    entries,

                    TitanFabricItems.CITRIN_SWORD,
                    TitanFabricItems.EMBER_SWORD,
                    TitanFabricItems.LEGEND_SWORD
            );

            addRaw(
                    entries,

                    TitanFabricItems.CITRIN_GREATSWORD,
                    TitanFabricItems.EMBER_GREATSWORD,
                    TitanFabricItems.DIAMOND_GREATSWORD,
                    TitanFabricItems.LEGEND_GREATSWORD,
                    TitanFabricItems.NETHERITE_GREATSWORD
            );

            addRaw(
                    entries,

                    TitanFabricItems.CITRIN_SPEAR,
                    TitanFabricItems.EMBER_SPEAR,
                    TitanFabricItems.DIAMOND_SPEAR,
                    TitanFabricItems.LEGEND_SPEAR,
                    TitanFabricItems.NETHERITE_SPEAR
            );

            addVar(
                    entries,
                    TitanFabricItems.ESSENCE
            );

            addRaw(
                    entries,

                    TitanFabricItems.MULTI_BOW_1,
                    TitanFabricItems.MULTI_BOW_2,
                    TitanFabricItems.MULTI_BOW_3,
                    TitanFabricItems.LEGEND_BOW,
                    TitanFabricItems.NETHERITE_BOW,
                    TitanFabricItems.TITAN_CROSSBOW
            );

            addVar(
                    entries,
                    TitanFabricItems.EFFECT_ARROW
            );

            addRaw(
                    entries,

                    TitanFabricItems.DIAMOND_SHIELD,
                    TitanFabricItems.LEGEND_SHIELD,
                    TitanFabricItems.NETHERITE_SHIELD
            );

            addRaw(
                    entries,

                    // Citrin
                    TitanFabricItems.CITRIN_HELMET,
                    TitanFabricItems.CITRIN_CHESTPLATE,
                    TitanFabricItems.CITRIN_LEGGINGS,
                    TitanFabricItems.CITRIN_BOOTS,

                    // Ember
                    TitanFabricItems.EMBER_HELMET,
                    TitanFabricItems.EMBER_CHESTPLATE,
                    TitanFabricItems.EMBER_LEGGINGS,
                    TitanFabricItems.EMBER_BOOTS,

                    // Legend
                    TitanFabricItems.LEGEND_HELMET,
                    TitanFabricItems.LEGEND_CHESTPLATE,
                    TitanFabricItems.LEGEND_LEGGINGS,
                    TitanFabricItems.LEGEND_BOOTS
            );

            addRaw(
                    entries,

                    TitanFabricItems.CITRIN_ARMOR_PLATING,
                    TitanFabricItems.EMBER_ARMOR_PLATING,
                    TitanFabricItems.DIAMOND_ARMOR_PLATING,
                    TitanFabricItems.LEGEND_ARMOR_PLATING,
                    TitanFabricItems.NETHERITE_ARMOR_PLATING
            );

            addRaw(
                    entries,

                    TitanFabricItems.BACKPACK_SMALL,
                    TitanFabricItems.BACKPACK_MEDIUM,
                    TitanFabricItems.BACKPACK_BIG,
                    TitanFabricItems.POTION_BUNDLE
            );

            addRaw(
                    entries,

                    TitanFabricItems.FLINT_AND_EMBER,
                    TitanFabricItems.PARACHUTE,
                    TitanFabricItems.CITRIN_STAR,
                    TitanFabricItems.DIAMOND_APPLE,
                    TitanFabricItems.ENCHANTED_DIAMOND_APPLE
            );

            entries.getContext()
                    .holders()
                    .lookup(Registries.ENCHANTMENT)
                    .ifPresent(wrapper -> {

                        addEnchBook(
                                entries,
                                wrapper,
                                Enchantments.POWER,
                                6
                        );

                        addEnchBook(
                                entries,
                                wrapper,
                                Enchantments.PROTECTION,
                                5
                        );

                        addEnchBook(
                                entries,
                                wrapper,
                                Enchantments.SHARPNESS,
                                6
                        );
                    });

            addPotionFamilies(
                    entries,

                    List.of(
                            TitanFabricPotions.INDESTRUCTIBLE_POTION,
                            TitanFabricPotions.LONG_INDESTRUCTIBLE_POTION
                    ),

                    List.of(
                            TitanFabricPotions.FROSTBURN_POTION,
                            TitanFabricPotions.LONG_FROSTBURN_POTION,
                            TitanFabricPotions.STRONG_FROSTBURN_POTION
                    ),

                    List.of(
                            TitanFabricPotions.IMMUNITY_POTION,
                            TitanFabricPotions.LONG_IMMUNITY_POTION
                    ),

                    List.of(
                            TitanFabricPotions.RECOVERY_POTION,
                            TitanFabricPotions.LONG_RECOVERY_POTION,
                            TitanFabricPotions.STRONG_RECOVERY_POTION
                    ),

                    List.of(
                            TitanFabricPotions.STRONG_FIRE_RESISTANCE
                    ),

                    List.of(
                            TitanFabricPotions.STRONG_WEAKNESS
                    )
            );

            addRaw(
                    entries,

                    TitanFabricBlocks.DIAMOND_FURNACE,
                    TitanFabricBlocks.NETHERITE_ANVIL,

                    TitanFabricBlocks.CITRIN_BARREL_BOMB,
                    TitanFabricBlocks.EMBER_BARREL_BOMB
            );
        });

        ItemGroupEvents.modifyEntriesEvent(SWORD_VARIANTS).register(entries ->
                addEffectSwords(
                        entries,
                        SwordType.DEFAULT
                )
        );

        ItemGroupEvents.modifyEntriesEvent(GREATSWORD_VARIANTS).register(entries ->
                addEffectSwords(
                        entries,
                        SwordType.GREAT_SWORD
                )
        );


        ItemGroupEvents.modifyEntriesEvent(SPEAR_VARIANTS).register(
                TitanFabricItemGroups::addEffectSpears
        );
    }

    private static void addRaw(
            FabricItemGroupEntries entries,
            ItemLike... items
    ) {
        for (ItemLike item : items) {
            entries.accept(
                    item.asItem().getDefaultInstance()
            );
        }
    }

    private static void addVar(
            FabricItemGroupEntries entries,
            ItemLike item
    ) {
        Item actualItem = item.asItem();

        if (actualItem instanceof VariationHolder holder) {

            for (ItemStack stack : holder.getVariations()) {
                entries.accept(stack);
            }

        } else {
            entries.accept(
                    actualItem.getDefaultInstance()
            );
        }
    }

    private static void addEffectSwords(
            FabricItemGroupEntries entries,
            SwordType type
    ) {

        List<SwordItem> swords = TitanFabricItems.EFFECT_SWORDS
                .stream()
                .filter(sword ->
                        sword instanceof TitanFabricSwordItem tf
                                && tf.getSwordType() == type
                )
                .sorted(
                        Comparator.comparingInt(
                                TitanFabricItemGroups::getMaterialOrder
                        )
                )
                .toList();

        for (SwordItem sword : swords) {

            List<ItemStack> effectStacks =
                    EffectHelper.generateWeaponEffectStacks(
                            sword,
                            false
                    );

            for (ItemStack stack : effectStacks) {
                entries.accept(stack);
            }
        }
    }


    private static void addEffectSpears(
            FabricItemGroupEntries entries
    ) {

        List<TitanFabricSpearItem> spears =
                TitanFabricItems.EFFECT_SPEARS
                        .stream()
                        .sorted(
                                Comparator.comparingInt(
                                        TitanFabricItemGroups::getMaterialOrder
                                )
                        )
                        .toList();

        for (TitanFabricSpearItem spear : spears) {

            List<ItemStack> effectStacks =
                    EffectHelper.generateWeaponEffectStacks(
                            spear,
                            false
                    );

            for (ItemStack stack : effectStacks) {
                entries.accept(stack);
            }
        }
    }

    private static int getMaterialOrder(Item item) {

        String path = BuiltInRegistries.ITEM
                .getKey(item)
                .getPath()
                .toLowerCase();

        if (path.startsWith("citrin_")) {
            return 0;
        }

        if (path.startsWith("ember_")) {
            return 1;
        }

        if (path.startsWith("diamond_")) {
            return 2;
        }

        if (path.startsWith("legend_")) {
            return 3;
        }

        if (path.startsWith("netherite_")) {
            return 4;
        }

        return 99;
    }

    private static void addEnchBook(
            FabricItemGroupEntries entries,
            HolderLookup<Enchantment> wrapper,
            ResourceKey<Enchantment> key,
            int level
    ) {

        wrapper.get(key).ifPresent(entry -> {

            ItemStack stack =
                    EnchantedBookItem.createForEnchantment(
                            new EnchantmentInstance(
                                    entry,
                                    level
                            )
                    );

            entries.accept(stack);
        });
    }

    @SafeVarargs
    private static void addPotionFamilies(
            FabricItemGroupEntries entries,
            List<Holder<Potion>>... potionFamilies
    ) {

        addPotionType(
                entries,
                Items.POTION,
                potionFamilies
        );

        addPotionType(
                entries,
                Items.SPLASH_POTION,
                potionFamilies
        );

        addPotionType(
                entries,
                Items.LINGERING_POTION,
                potionFamilies
        );
    }

    @SafeVarargs
    private static void addPotionType(
            FabricItemGroupEntries entries,
            Item potionItem,
            List<Holder<Potion>>... potionFamilies
    ) {

        for (List<Holder<Potion>> potionFamily :
                potionFamilies) {

            for (Holder<Potion> potion :
                    potionFamily) {

                entries.accept(
                        PotionContents.createItemStack(
                                potionItem,
                                potion
                        )
                );
            }
        }
    }

    @SuppressWarnings("SameParameterValue")
    private static ResourceKey<CreativeModeTab> register(
            String name,
            CreativeModeTab group
    ) {

        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                TitanFabric.getId(name),
                group
        );

        return ResourceKey.create(
                BuiltInRegistries.CREATIVE_MODE_TAB.key(),
                TitanFabric.getId(name)
        );
    }

    public static void initialize() {
    }
}
