package net.shirojr.titanfabric.init;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.recipe.custom.*;

public interface TitanFabricRecipeSerializers {
    RecipeSerializer<EffectRecipe> EFFECT = register("effect", new EffectRecipe.Serializer());
    RecipeSerializer<EffectUpgradeRecipe> EFFECT_UPGRADE = register("effect_upgrade", new EffectUpgradeRecipe.Serializer());
    RecipeSerializer<ItemUpgradeRecipe> ITEM_UPGRADE = register("item_upgrade", new ItemUpgradeRecipe.Serializer());
    RecipeSerializer<MultiBowUpgradeRecipe> MULTI_BOW_UPGRADE = register("multi_bow_upgrade", new MultiBowUpgradeRecipe.Serializer());
    RecipeSerializer<ArmorPlatingRecipe> ARMOR_PLATING = register("armor_plating", new ArmorPlatingRecipe.Serializer());
    RecipeSerializer<DyeableRecipe> DYEABLE_RECIPE = register("dyeable_recipe", new DyeableRecipe.Serializer());
    RecipeSerializer<EnchantedDiamondAppleRepairRecipe> ENCHANTED_DIAMOND_APPLE_REPAIR = register(
            "enchanted_diamond_apple_repair",
            new EnchantedDiamondAppleRepairRecipe.Serializer()
    );


    private static <S extends RecipeSerializer<T>, T extends Recipe<?>> S register(String name, S serializer) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, TitanFabric.getId(name), serializer);
    }

    static void initialize() {
        // static initialisation
    }
}
