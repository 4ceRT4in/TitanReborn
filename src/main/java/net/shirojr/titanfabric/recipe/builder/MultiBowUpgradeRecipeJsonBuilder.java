package net.shirojr.titanfabric.recipe.builder;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.shirojr.titanfabric.recipe.custom.MultiBowUpgradeRecipe;

import java.util.LinkedHashMap;
import java.util.Map;

public class MultiBowUpgradeRecipeJsonBuilder {
    private final Ingredient base;
    private final ItemStack result;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    protected MultiBowUpgradeRecipeJsonBuilder(Ingredient base, ItemStack result) {
        this.base = base;
        this.result = result;
    }

    public static MultiBowUpgradeRecipeJsonBuilder create(Ingredient base, ItemStack result) {
        return new MultiBowUpgradeRecipeJsonBuilder(base, result);
    }

    public MultiBowUpgradeRecipeJsonBuilder criterion(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void offerTo(RecipeOutput exporter, Identifier recipeId) {
        this.validate(recipeId);
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, recipeId);
        RecipeUnlockAdvancementBuilder builder = new RecipeUnlockAdvancementBuilder();
        this.criteria.forEach(builder::unlockedBy);
        MultiBowUpgradeRecipe recipe = new MultiBowUpgradeRecipe(this.base, this.base, this.result);
        exporter.accept(key, recipe, builder.build(exporter, key, RecipeCategory.COMBAT));
    }

    private void validate(Identifier recipeId) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + recipeId);
        }
    }
}
