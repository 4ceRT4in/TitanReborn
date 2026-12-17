package net.shirojr.titanfabric.init;

import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.shirojr.titanfabric.TitanFabric;

public class TitanFabricPotions {
    /** Separate registered variants keep brewing, splash and lingering contents identical. */
    public static Holder<Potion> STRONG_FIRE_RESISTANCE =
            registerPotion("strong_fire_resistance", "fire_resistance", MobEffects.FIRE_RESISTANCE, 900, 1, Potions.FIRE_RESISTANCE, Items.GLOWSTONE_DUST);
    public static Holder<Potion> STRONG_WEAKNESS =
            registerPotion("strong_weakness", "weakness", MobEffects.WEAKNESS, 300, 3, Potions.WEAKNESS, Items.GLOWSTONE_DUST);
    public static Holder<Potion> INDESTRUCTIBLE_POTION =
            registerPotion("indestructibility_potion", TitanFabricStatusEffects.INDESTRUCTIBILITY,
                    1800, 0, Potions.AWKWARD, TitanFabricBlocks.LEGEND_CRYSTAL.asItem());
    public static Holder<Potion> LONG_INDESTRUCTIBLE_POTION =
            registerPotion("long_indestructibility_potion", TitanFabricStatusEffects.INDESTRUCTIBILITY,
                    3600, 0, INDESTRUCTIBLE_POTION, Items.REDSTONE);

    public static Holder<Potion> FROSTBURN_POTION =
            registerPotion("frostburn_potion", TitanFabricStatusEffects.FROSTBURN,
                    400, 6, Potions.AWKWARD, Items.SNOWBALL);
    public static Holder<Potion> STRONG_FROSTBURN_POTION =
            registerPotion("strong_frostburn_potion", TitanFabricStatusEffects.FROSTBURN,
                    300, 12, FROSTBURN_POTION, Items.GLOWSTONE_DUST);
    public static Holder<Potion> LONG_FROSTBURN_POTION =
            registerPotion("long_frostburn_potion", TitanFabricStatusEffects.FROSTBURN,
                    600, 6, FROSTBURN_POTION, Items.REDSTONE);

    public static Holder<Potion> IMMUNITY_POTION =
            registerPotion("immunity_potion", TitanFabricStatusEffects.IMMUNITY,
                    1800, 0, Potions.AWKWARD, TitanFabricItems.CITRIN_STAR);
    public static Holder<Potion> LONG_IMMUNITY_POTION =
            registerPotion("long_immunity_potion", TitanFabricStatusEffects.IMMUNITY,
                    3600, 0, IMMUNITY_POTION, Items.REDSTONE);
    public static Holder<Potion> RECOVERY_POTION =
            registerPotion("recovery_potion", TitanFabricStatusEffects.RECOVERY,
                    900, 0, Potions.AWKWARD, Items.GOLDEN_APPLE);
    public static Holder<Potion> STRONG_RECOVERY_POTION =
            registerPotion("strong_recovery_potion", TitanFabricStatusEffects.STRONG_RECOVERY,
                    600, 0, RECOVERY_POTION, Items.GLOWSTONE_DUST);
    public static Holder<Potion> LONG_RECOVERY_POTION =
            registerPotion("long_recovery_potion", TitanFabricStatusEffects.LONG_RECOVERY,
                    1800, 0, RECOVERY_POTION, Items.REDSTONE);

    public static Holder<Potion> registerPotion(String id, Holder<MobEffect> effect, int duration, int amplifier, Holder<Potion> input, Item ingredient) {
        return registerPotion(id, null, effect, duration, amplifier, input, ingredient);
    }

    public static Holder<Potion> registerPotion(String id, String baseName, Holder<MobEffect> effect, int duration, int amplifier, Holder<Potion> input, Item ingredient) {
        Potion potion = Registry.register(BuiltInRegistries.POTION, TitanFabric.getId(id), new Potion(baseName, new MobEffectInstance(effect, duration, amplifier)));
        Holder<Potion> entry = BuiltInRegistries.POTION.wrapAsHolder(potion);
        registerRecipes(input, ingredient, entry);
        return entry;
    }

    public static void registerRecipes(Holder<Potion> input, Item ingredient, Holder<Potion> output) {
        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> builder.addMix(input, ingredient, output));
    }

    public static void initialize() {
        // static initialisation
    }
}
