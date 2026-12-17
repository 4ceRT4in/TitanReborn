package net.shirojr.titanfabric.recipe.builder;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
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
        Advancement.Builder builder = exporter.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
                .rewards(AdvancementRewards.Builder.recipe(recipeId))
                .requirements(AdvancementRequirements.Strategy.OR);
        this.criteria.forEach(builder::addCriterion);
        MultiBowUpgradeRecipe recipe = new MultiBowUpgradeRecipe(this.base, this.base, this.result);
        exporter.accept(recipeId, recipe, builder.build(recipeId.withPrefix("recipes/" + RecipeCategory.COMBAT.name().toLowerCase() + "/")));
    }

    private void validate(Identifier recipeId) {
        if (this.criteria.isEmpty()) {
            throw new IllegalStateException("No way of obtaining recipe " + recipeId);
        }
    }
}
