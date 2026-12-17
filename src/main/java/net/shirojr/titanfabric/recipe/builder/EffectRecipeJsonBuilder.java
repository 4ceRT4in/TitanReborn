package net.shirojr.titanfabric.recipe.builder;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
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
        Advancement.Builder builder = exporter.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
                .rewards(AdvancementRewards.Builder.recipe(recipeId))
                .requirements(AdvancementRequirements.Strategy.OR);
        this.criteria.forEach(builder::addCriterion);
        EffectRecipe effectRecipe = new EffectRecipe(this.base, this.modifier, this.result);
        exporter.accept(recipeId, effectRecipe, builder.build(recipeId.withPrefix("recipes/" + EffectRecipe.CATEGORY.name().toLowerCase() + "/")));
    }

    private void validate(Identifier recipeId) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + recipeId);
        }
    }
}
