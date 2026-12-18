package net.shirojr.titanfabric.recipe.builder;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.shirojr.titanfabric.recipe.custom.EffectRecipe;
import net.shirojr.titanfabric.util.IngredientModule;

import java.util.LinkedHashMap;
import java.util.Map;

public class EffectRecipeJsonBuilder {
    private final IngredientModule base;
    private final IngredientModule modifier;
    private final EffectRecipe.Result result;
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    protected EffectRecipeJsonBuilder(IngredientModule base, IngredientModule modifier, EffectRecipe.Result result) {
        this.base = base;
        this.modifier = modifier;
        this.result = result;
    }

    public static EffectRecipeJsonBuilder create(IngredientModule base, IngredientModule modifier, EffectRecipe.Result result) {
        return new EffectRecipeJsonBuilder(base, modifier, result);
    }

    public EffectRecipeJsonBuilder criterion(String name, Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    public void offerTo(RecipeOutput exporter, Identifier recipeId) {
        this.validate(recipeId);
        ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, recipeId);
        RecipeUnlockAdvancementBuilder builder = new RecipeUnlockAdvancementBuilder();
        this.criteria.forEach(builder::unlockedBy);
        EffectRecipe effectRecipe = new EffectRecipe(this.base, this.modifier, this.result);
        exporter.accept(key, effectRecipe, builder.build(exporter, key, RecipeCategory.MISC));
    }

    private void validate(Identifier recipeId) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + recipeId);
        }
    }
}
