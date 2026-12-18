package net.shirojr.titanfabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.recipe.custom.*;

public interface TitanFabricRecipeSerializers {
    RecipeSerializer<EffectRecipe> EFFECT = register("effect", EffectRecipe.Serializer.INSTANCE);
    RecipeSerializer<EffectUpgradeRecipe> EFFECT_UPGRADE = register("effect_upgrade", EffectUpgradeRecipe.Serializer.INSTANCE);
    RecipeSerializer<ItemUpgradeRecipe> ITEM_UPGRADE = register("item_upgrade", ItemUpgradeRecipe.Serializer.INSTANCE);
    RecipeSerializer<MultiBowUpgradeRecipe> MULTI_BOW_UPGRADE = register("multi_bow_upgrade", MultiBowUpgradeRecipe.Serializer.INSTANCE);
    RecipeSerializer<ArmorPlatingRecipe> ARMOR_PLATING = register("armor_plating", ArmorPlatingRecipe.Serializer.INSTANCE);
    RecipeSerializer<DyeableRecipe> DYEABLE_RECIPE = register("dyeable_recipe", DyeableRecipe.Serializer.INSTANCE);
    RecipeSerializer<EnchantedDiamondAppleRepairRecipe> ENCHANTED_DIAMOND_APPLE_REPAIR = register(
            "enchanted_diamond_apple_repair",
            EnchantedDiamondAppleRepairRecipe.Serializer.INSTANCE
    );


    private static <S extends RecipeSerializer<T>, T extends Recipe<?>> S register(String name, S serializer) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, TitanFabric.getId(name), serializer);
    }

    static void initialize() {
        // static initialisation
    }
}
