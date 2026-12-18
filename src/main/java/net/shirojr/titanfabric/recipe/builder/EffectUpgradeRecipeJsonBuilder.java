package net.shirojr.titanfabric.recipe.builder;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.shirojr.titanfabric.recipe.custom.EffectUpgradeRecipe;

import java.util.LinkedHashMap;
import java.util.Map;

public class EffectUpgradeRecipeJsonBuilder {
    private final RecipeCategory category;
    private final Ingredient base;
    private final Ingredient addition;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    protected EffectUpgradeRecipeJsonBuilder(RecipeCategory category, Ingredient base, Ingredient addition) {
        this.category = category;
        this.base = base;
        this.addition = addition;
    }

    public static EffectUpgradeRecipeJsonBuilder create(Ingredient base, Ingredient addition, RecipeCategory category) {
        return new EffectUpgradeRecipeJsonBuilder(category, base, addition);
    }

    public EffectUpgradeRecipeJsonBuilder criterion(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void offerTo(RecipeOutput exporter, Identifier recipeId) {
        this.validate(recipeId);
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, recipeId);
        RecipeUnlockAdvancementBuilder builder = new RecipeUnlockAdvancementBuilder();
        this.criteria.forEach(builder::unlockedBy);
        EffectUpgradeRecipe effectUpgradeRecipe = new EffectUpgradeRecipe(this.base, this.addition);
        exporter.accept(key, effectUpgradeRecipe, builder.build(exporter, key, this.category));
    }

    private void validate(Identifier recipeId) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + recipeId);
        }
    }
}
