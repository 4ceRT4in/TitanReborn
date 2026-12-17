package net.shirojr.titanfabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.Unbreakable;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.item.custom.TitanFabricArrowItem;
import net.shirojr.titanfabric.item.custom.TitanFabricShieldItem;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.shirojr.titanfabric.item.custom.armor.ArmorPlatingItem;
import net.shirojr.titanfabric.item.custom.armor.CitrinArmorItem;
import net.shirojr.titanfabric.item.custom.armor.EmberArmorItem;
import net.shirojr.titanfabric.item.custom.armor.LegendArmorItem;
import net.shirojr.titanfabric.item.custom.bow.LegendBowItem;
import net.shirojr.titanfabric.item.custom.bow.MultiBowItem;
import net.shirojr.titanfabric.item.custom.bow.NetheriteBowItem;
import net.shirojr.titanfabric.item.custom.bow.TitanCrossBowItem;
import net.shirojr.titanfabric.item.custom.material.TitanFabricToolMaterials;
import net.shirojr.titanfabric.item.custom.misc.*;
import net.shirojr.titanfabric.item.custom.sword.CitrinSwordItem;
import net.shirojr.titanfabric.item.custom.sword.DiamondSwordItem;
import net.shirojr.titanfabric.item.custom.sword.EmberSwordItem;
import net.shirojr.titanfabric.item.custom.sword.LegendSwordItem;
import net.shirojr.titanfabric.item.custom.spear.SpearTier;
import net.shirojr.titanfabric.item.custom.spear.TitanFabricSpearItem;
import net.shirojr.titanfabric.util.SwordType;
import net.shirojr.titanfabric.util.effects.ArmorPlateType;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@SuppressWarnings("unused")
public interface TitanFabricItems {
    List<Item> ALL_ITEMS = new ArrayList<>();

    List<SwordItem> EFFECT_SWORDS = new ArrayList<>();
    List<TitanFabricSpearItem> EFFECT_SPEARS = new ArrayList<>();
    List<CitrinArmorItem> CITRIN_ARMOR_ITEMS = new ArrayList<>();
    List<EmberArmorItem> EMBER_ARMOR_ITEMS = new ArrayList<>();
    List<LegendArmorItem> LEGEND_ARMOR_ITEMS = new ArrayList<>();

    Item CITRIN_SHARD = register("citrin_shard",
            new Item(new Item.Properties().stacksTo(64)));
    Item EMBER_INGOT = register("ember_ingot",
            new Item(new Item.Properties().fireResistant().stacksTo(64)));
    Item LEGEND_INGOT = register("legend_ingot",
            new Item(new Item.Properties().stacksTo(64)));
    Item LEGEND_POWDER = register("legend_powder",
            new Item(new Item.Properties().stacksTo(64)));
    Item EMBER_SHARD = register("ember_shard",
            new Item(new Item.Properties().fireResistant().stacksTo(64)));
    Item SPEAR_POLE = register("spear_pole",
            new Item(new Item.Properties().stacksTo(16)));

    //region armor
    CitrinArmorItem CITRIN_HELMET = registerArmor("citrin_helmet",
            new CitrinArmorItem(ArmorItem.Type.HELMET, new Item.Properties()), CITRIN_ARMOR_ITEMS);
    CitrinArmorItem CITRIN_CHESTPLATE = registerArmor("citrin_chestplate",
            new CitrinArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Properties()), CITRIN_ARMOR_ITEMS);
    CitrinArmorItem CITRIN_LEGGINGS = registerArmor("citrin_leggings",
            new CitrinArmorItem(ArmorItem.Type.LEGGINGS, new Item.Properties()), CITRIN_ARMOR_ITEMS);
    CitrinArmorItem CITRIN_BOOTS = registerArmor("citrin_boots",
            new CitrinArmorItem(ArmorItem.Type.BOOTS, new Item.Properties()), CITRIN_ARMOR_ITEMS);

    EmberArmorItem EMBER_HELMET = registerArmor("ember_helmet",
            new EmberArmorItem(ArmorItem.Type.HELMET, new Item.Properties().fireResistant()), EMBER_ARMOR_ITEMS);
    EmberArmorItem EMBER_CHESTPLATE = registerArmor("ember_chestplate",
            new EmberArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Properties().fireResistant()), EMBER_ARMOR_ITEMS);
    EmberArmorItem EMBER_LEGGINGS = registerArmor("ember_leggings",
            new EmberArmorItem(ArmorItem.Type.LEGGINGS, new Item.Properties().fireResistant()), EMBER_ARMOR_ITEMS);
    EmberArmorItem EMBER_BOOTS = registerArmor("ember_boots",
            new EmberArmorItem(ArmorItem.Type.BOOTS, new Item.Properties().fireResistant()), EMBER_ARMOR_ITEMS);

    LegendArmorItem LEGEND_HELMET = registerArmor("legend_helmet",
            new LegendArmorItem(ArmorItem.Type.HELMET, new Item.Properties(), 2.0f), LEGEND_ARMOR_ITEMS);
    LegendArmorItem LEGEND_CHESTPLATE = registerArmor("legend_chestplate",
            new LegendArmorItem(ArmorItem.Type.CHESTPLATE, new Item.Properties(), 4.0f), LEGEND_ARMOR_ITEMS);
    LegendArmorItem LEGEND_LEGGINGS = registerArmor("legend_leggings",
            new LegendArmorItem(ArmorItem.Type.LEGGINGS, new Item.Properties(), 3.0f), LEGEND_ARMOR_ITEMS);
    LegendArmorItem LEGEND_BOOTS = registerArmor("legend_boots",
            new LegendArmorItem(ArmorItem.Type.BOOTS, new Item.Properties(), 1.0f), LEGEND_ARMOR_ITEMS);
    //endregion

    HashSet<WeaponEffectData> INNATE_POISON_COMP = new HashSet<>(Set.of(new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, WeaponEffect.POISON, 2)));
    HashSet<WeaponEffectData> INNATE_FIRE_COMP = new HashSet<>(Set.of(new WeaponEffectData(WeaponEffectType.INNATE_EFFECT, WeaponEffect.FIRE, 2)));

    CitrinSwordItem CITRIN_SWORD = registerEffectSword("citrin_sword",
            new CitrinSwordItem(true, TitanFabricToolMaterials.CITRIN, removeBaseDamage(6), -2.4f, SwordType.DEFAULT, new Item.Properties().component(TitanFabricDataComponents.WEAPON_EFFECTS, INNATE_POISON_COMP)));
    CitrinSwordItem CITRIN_GREATSWORD = registerEffectSword("citrin_greatsword",
            new CitrinSwordItem(true, TitanFabricToolMaterials.CITRIN_GREAT, removeBaseDamage(7), -3f, SwordType.GREAT_SWORD, new Item.Properties().component(TitanFabricDataComponents.WEAPON_EFFECTS, INNATE_POISON_COMP)));
    EmberSwordItem EMBER_SWORD = registerEffectSword("ember_sword",
            new EmberSwordItem(true, TitanFabricToolMaterials.EMBER, removeBaseDamage(7), -2.4f, SwordType.DEFAULT, new Item.Properties().fireResistant().component(TitanFabricDataComponents.WEAPON_EFFECTS, INNATE_FIRE_COMP)));
    EmberSwordItem EMBER_GREATSWORD = registerEffectSword("ember_greatsword",
            new EmberSwordItem(true, TitanFabricToolMaterials.EMBER_GREAT, removeBaseDamage(8), -3f, SwordType.GREAT_SWORD, new Item.Properties().fireResistant().component(TitanFabricDataComponents.WEAPON_EFFECTS, INNATE_FIRE_COMP)));
    LegendSwordItem LEGEND_SWORD = registerEffectSword("legend_sword",
            new LegendSwordItem(true, TitanFabricToolMaterials.LEGEND, removeBaseDamage(8), -2.4f, SwordType.DEFAULT,
                    new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true))));
    LegendSwordItem LEGEND_GREATSWORD = registerEffectSword("legend_greatsword",
            new LegendSwordItem(true, TitanFabricToolMaterials.LEGEND_GREAT, removeBaseDamage(9), -3f, SwordType.GREAT_SWORD,
                    new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true))));
    DiamondSwordItem DIAMOND_SWORD = registerEffectSword("diamond_sword",
            new DiamondSwordItem(true, TitanFabricToolMaterials.DIAMOND, 6, -2.4f, SwordType.DEFAULT, null, new Item.Properties(), false));
    DiamondSwordItem DIAMOND_GREATSWORD = registerEffectSword("diamond_greatsword",
            new DiamondSwordItem(true, TitanFabricToolMaterials.DIAMOND_GREAT, removeBaseDamage(8), -3f, SwordType.GREAT_SWORD, null, new Item.Properties(), true));
    SwordItem NETHERITE_SWORD = new SwordItem(TitanFabricToolMaterials.NETHERITE,
            new Item.Properties().fireResistant().attributes(SwordItem.createAttributes(TitanFabricToolMaterials.NETHERITE, removeBaseDamage(9), -2.4f)));  // registered in ItemsMixin class
    TitanFabricSwordItem NETHERITE_GREATSWORD = register("netherite_greatsword",
            new TitanFabricSwordItem(false, TitanFabricToolMaterials.NETHERITE_GREAT, removeBaseDamage(10), -3f, SwordType.GREAT_SWORD, null, new Item.Properties().fireResistant()));

    TitanFabricSpearItem CITRIN_SPEAR = registerEffectSpear("citrin_spear", new TitanFabricSpearItem(SpearTier.CITRIN, new Item.Properties()));
    TitanFabricSpearItem EMBER_SPEAR = registerEffectSpear("ember_spear", new TitanFabricSpearItem(SpearTier.EMBER, new Item.Properties().fireResistant()));
    TitanFabricSpearItem DIAMOND_SPEAR = registerEffectSpear("diamond_spear", new TitanFabricSpearItem(SpearTier.DIAMOND, new Item.Properties()));
    TitanFabricSpearItem LEGEND_SPEAR = registerEffectSpear("legend_spear", new TitanFabricSpearItem(SpearTier.LEGEND, new Item.Properties()));
    TitanFabricSpearItem NETHERITE_SPEAR = register("netherite_spear", new TitanFabricSpearItem(SpearTier.NETHERITE, new Item.Properties().fireResistant()));

    TitanCrossBowItem TITAN_CROSSBOW = register("legend_crossbow", new TitanCrossBowItem(new Item.Properties().stacksTo(1)
            .component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
            .component(DataComponents.UNBREAKABLE, new Unbreakable(true))
    ));
    LegendBowItem LEGEND_BOW = register("legend_bow", new LegendBowItem(new Item.Properties().stacksTo(1)
            .component(DataComponents.UNBREAKABLE, new Unbreakable(true)))
    );
    NetheriteBowItem NETHERITE_BOW = register("netherite_bow", new NetheriteBowItem(
            new Item.Properties().durability(500).fireResistant()));
    MultiBowItem MULTI_BOW_1 = register("multi_bow_1", new MultiBowItem(
            new Item.Properties().stacksTo(1).durability(500), 1, 10));
    MultiBowItem MULTI_BOW_2 = register("multi_bow_2", new MultiBowItem(
            new Item.Properties().stacksTo(1).durability(1000), 2, 20));
    MultiBowItem MULTI_BOW_3 = register("multi_bow_3", new MultiBowItem(
            new Item.Properties().stacksTo(1).durability(1500), 3, 30));


    TitanFabricArrowItem EFFECT_ARROW = register("effect_arrow",
            new TitanFabricArrowItem(new Item.Properties().stacksTo(32)));

    TitanFabricShieldItem DIAMOND_SHIELD = register("diamond_shield",
            new TitanFabricShieldItem(new Item.Properties().stacksTo(1).durability(1685),4, Items.DIAMOND));
    TitanFabricShieldItem NETHERITE_SHIELD = register("netherite_shield",
            new TitanFabricShieldItem(new Item.Properties().stacksTo(1).durability(3370).fireResistant(),2, Items.NETHERITE_INGOT));
    TitanFabricShieldItem LEGEND_SHIELD = register("legend_shield",
            new TitanFabricShieldItem(new Item.Properties().stacksTo(1).component(DataComponents.UNBREAKABLE, new Unbreakable(true)),3, TitanFabricItems.LEGEND_INGOT));

    ArmorPlatingItem CITRIN_ARMOR_PLATING = register("citrin_armor_plating",
            new ArmorPlatingItem(new Item.Properties().stacksTo(16), ArmorPlateType.CITRIN));

    ArmorPlatingItem DIAMOND_ARMOR_PLATING = register("diamond_armor_plating",
            new ArmorPlatingItem(new Item.Properties().stacksTo(16), ArmorPlateType.DIAMOND));

    ArmorPlatingItem EMBER_ARMOR_PLATING = register("ember_armor_plating",
            new ArmorPlatingItem(new Item.Properties().stacksTo(16).fireResistant(), ArmorPlateType.EMBER));

    ArmorPlatingItem NETHERITE_ARMOR_PLATING = register("netherite_armor_plating",
            new ArmorPlatingItem(new Item.Properties().stacksTo(16).fireResistant(), ArmorPlateType.NETHERITE));

    ArmorPlatingItem LEGEND_ARMOR_PLATING = register("legend_armor_plating",
            new ArmorPlatingItem(new Item.Properties().stacksTo(16), ArmorPlateType.LEGEND));


    ParachuteItem PARACHUTE = register("parachute",
            new ParachuteItem(new Item.Properties().stacksTo(1)/*.maxDamage(250)*/.component(TitanFabricDataComponents.ACTIVATED, false)));

    CitrinStarItem CITRIN_STAR = register("citrin_star",
            new CitrinStarItem(new Item.Properties().stacksTo(4)));

    FlintAndEmberItem FLINT_AND_EMBER = register("flint_and_ember",
            new FlintAndEmberItem(new Item.Properties().fireResistant().stacksTo(1).durability(64)));

    EssenceItem ESSENCE = register("essence", new EssenceItem(
            new Item.Properties().stacksTo(16)));

    Item SWORD_HANDLE = register("sword_handle",
            new Item(new Item.Properties().stacksTo(16)));
    Item DIAMOND_APPLE = register("diamond_apple",
            new DiamondAppleItem(new Item.Properties().stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(1.2f).alwaysEdible().build()), 0, 3600));
    Item ENCHANTED_DIAMOND_APPLE = register("enchanted_diamond_apple",
            new EnchantedDiamondAppleItem(new Item.Properties().stacksTo(1).durability(3).rarity(Rarity.EPIC)
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(1.2f).alwaysEdible().build())));

    BackPackItem POTION_BUNDLE = register("potion_bundle", new BackPackItem(new Item.Properties().stacksTo(1), BackPackItem.Type.POTION));

    BackPackItem BACKPACK_SMALL = register("small_backpack", new BackPackItem(new Item.Properties().stacksTo(1), BackPackItem.Type.SMALL));

    BackPackItem BACKPACK_MEDIUM = register("medium_backpack", new BackPackItem(new Item.Properties().stacksTo(1), BackPackItem.Type.MEDIUM));

    BackPackItem BACKPACK_BIG = register("big_backpack", new BackPackItem(new Item.Properties().stacksTo(1), BackPackItem.Type.BIG));


    private static <T extends Item> T register(String name, T item) {
        T registeredEntry = Registry.register(BuiltInRegistries.ITEM, TitanFabric.getId(name), item);
        ALL_ITEMS.add(registeredEntry);
        return registeredEntry;
    }

    private static <T extends SwordItem> T registerEffectSword(String name, T item) {
        register(name, item);
        EFFECT_SWORDS.add(item);
        return item;
    }

    private static <T extends TitanFabricSpearItem> T registerEffectSpear(String name, T item) {
        register(name, item);
        EFFECT_SPEARS.add(item);
        return item;
    }

    private static <T extends ArmorItem> T registerArmor(String name, T item, List<T> list) {
        register(name, item);
        list.add(item);
        return item;
    }


    static void initialize() {
        // static initialisation
    }

    private static int removeBaseDamage(int damage) {
        return damage - 1;
    }
}
