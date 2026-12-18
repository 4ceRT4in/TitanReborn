package net.shirojr.titanfabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.shirojr.titanfabric.item.custom.TitanFabricSwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricBlocks;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.item.custom.armor.CitrinArmorItem;
import net.shirojr.titanfabric.item.custom.armor.EmberArmorItem;
import net.shirojr.titanfabric.item.custom.armor.LegendArmorItem;
import net.shirojr.titanfabric.item.custom.misc.BackPackItem;
import net.shirojr.titanfabric.recipe.builder.EffectRecipeJsonBuilder;
import net.shirojr.titanfabric.recipe.builder.EffectUpgradeRecipeJsonBuilder;
import net.shirojr.titanfabric.recipe.builder.ItemUpgradeRecipeJsonBuilder;
import net.shirojr.titanfabric.recipe.builder.MultiBowUpgradeRecipeJsonBuilder;
import net.shirojr.titanfabric.recipe.custom.EffectRecipe;
import net.shirojr.titanfabric.util.IngredientModule;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TitanFabricRecipeProvider extends FabricRecipeProvider {
    public TitanFabricRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries,
                                                  BootstrapContext<Recipe<?>> recipes,
                                                  BootstrapContext<Advancement> advancements) {
        return new Recipes(recipes, advancements);
    }

    private static class Recipes extends RecipeProvider {
        private Recipes(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
            super(recipes, advancements);
        }

    @Override
    public void buildRecipes() {
        RecipeOutput exporter = this.output;
        offerBackpack(TitanFabricItems.BACKPACK_BIG, Items.DIAMOND, exporter);
        offerBackpack(TitanFabricItems.BACKPACK_MEDIUM, Items.GOLD_INGOT, exporter);
        offerBackpack(TitanFabricItems.BACKPACK_SMALL, Items.IRON_INGOT, exporter);

        nineBlockStorageRecipes(
                RecipeCategory.MISC, TitanFabricItems.CITRIN_SHARD,
                RecipeCategory.BUILDING_BLOCKS, TitanFabricBlocks.CITRIN_BLOCK
        );
        nineBlockStorageRecipes(
                RecipeCategory.MISC, TitanFabricItems.LEGEND_INGOT,
                RecipeCategory.BUILDING_BLOCKS, TitanFabricBlocks.LEGEND_BLOCK
        );
        nineBlockStorageRecipes(
                RecipeCategory.MISC, TitanFabricItems.EMBER_INGOT,
                RecipeCategory.BUILDING_BLOCKS, TitanFabricBlocks.EMBER_BLOCK
        );

        offerHeatTreatment(exporter, TitanFabricBlocks.CITRIN_ORE.asItem(), TitanFabricItems.CITRIN_SHARD);
        offerHeatTreatment(exporter, TitanFabricItems.EMBER_SHARD, TitanFabricItems.EMBER_INGOT);
        offerHeatTreatment(exporter, TitanFabricBlocks.EMBER_ORE.asItem(), TitanFabricItems.EMBER_SHARD);
        offerHeatTreatment(exporter, TitanFabricBlocks.DEEPSLATE_LEGEND_ORE.asItem(), TitanFabricBlocks.LEGEND_CRYSTAL.asItem());
        offerHeatTreatment(exporter, TitanFabricItems.LEGEND_POWDER, TitanFabricItems.LEGEND_INGOT);

        for (CitrinArmorItem entry : TitanFabricItems.CITRIN_ARMOR_ITEMS) {
            offerCitrinArmor(exporter, entry);
        }
        for (EmberArmorItem entry : TitanFabricItems.EMBER_ARMOR_ITEMS) {
            offerSpecialArmor(exporter, entry, TitanFabricItems.EMBER_INGOT, Items.FIRE_CHARGE);
        }
        for (LegendArmorItem entry : TitanFabricItems.LEGEND_ARMOR_ITEMS) {
            offerSpecialArmor(exporter, entry, TitanFabricItems.LEGEND_INGOT, TitanFabricBlocks.LEGEND_CRYSTAL.asItem());
        }
        for (TitanFabricSwordItem effectSword : TitanFabricItems.EFFECT_SWORDS) {
            Identifier id = BuiltInRegistries.ITEM.getKey(effectSword);
            offerEssenceUpgrade(id.getPath() + "_upgrade", effectSword, exporter);
        }
        offerEssenceUpgrade("vanilla_diamond_sword_upgrade", Items.DIAMOND_SWORD, exporter);

        offerSwords(exporter, TitanFabricItems.CITRIN_SWORD, TitanFabricItems.CITRIN_GREATSWORD, TitanFabricItems.CITRIN_SHARD);
        offerSwords(exporter, TitanFabricItems.EMBER_SWORD, TitanFabricItems.EMBER_GREATSWORD, TitanFabricItems.EMBER_INGOT);
        offerSwords(exporter, TitanFabricItems.LEGEND_SWORD, TitanFabricItems.LEGEND_GREATSWORD, TitanFabricItems.LEGEND_INGOT);
        offerSwords(exporter, null, TitanFabricItems.DIAMOND_GREATSWORD, Items.DIAMOND);
        netheriteSmithing(TitanFabricItems.EMBER_GREATSWORD, RecipeCategory.COMBAT, TitanFabricItems.NETHERITE_GREATSWORD);

        offerEffectItems(exporter, Items.BLAZE_POWDER, List.of(4), Items.POTION, List.of(1, 3, 5, 7), TitanFabricItems.ESSENCE, 1);
        offerEffectItems(exporter, Items.ARROW, List.of(1, 3, 5, 7), Items.POTION, List.of(4), TitanFabricItems.EFFECT_ARROW, 2);
        offerEnchantedDiamondApple(exporter);

        offerLegendBowCrafting(exporter);
        offerLegendCrossbowCrafting(exporter);
        offerItemUpgrade(exporter, Items.BOW, TitanFabricItems.EMBER_INGOT, TitanFabricItems.MULTI_BOW_1, "multi_bow_1_upgrade");
        offerMultiBowUpgrade(exporter, TitanFabricItems.MULTI_BOW_1, TitanFabricItems.MULTI_BOW_2);
        offerMultiBowUpgrade(exporter, TitanFabricItems.MULTI_BOW_2, TitanFabricItems.MULTI_BOW_3);
        shaped(RecipeCategory.COMBAT, TitanFabricItems.MULTI_BOW_1)
                .define('s', Items.STRING).define('e', TitanFabricItems.EMBER_INGOT).define('#', Items.STICK)
                .pattern(" #s")
                .pattern("e s")
                .pattern(" #s")
                .unlockedBy(getHasName(TitanFabricItems.EMBER_INGOT), has(TitanFabricItems.EMBER_INGOT))
                .save(exporter);

        offerArmorPlating(exporter, TitanFabricItems.DIAMOND_ARMOR_PLATING, Items.DIAMOND);
        // offerArmorPlating(exporter, TitanFabricItems.NETHERITE_ARMOR_PLATING, Items.NETHERITE_INGOT);
        offerArmorPlating(exporter, TitanFabricItems.CITRIN_ARMOR_PLATING, TitanFabricItems.CITRIN_SHARD);
        offerArmorPlating(exporter, TitanFabricItems.EMBER_ARMOR_PLATING, TitanFabricItems.EMBER_INGOT);
        offerArmorPlating(exporter, TitanFabricItems.LEGEND_ARMOR_PLATING, TitanFabricItems.LEGEND_INGOT);
    }

    private void offerEssenceUpgrade(String name, Item base, RecipeOutput exporter) {
        EffectUpgradeRecipeJsonBuilder.create(Ingredient.of(base), Ingredient.of(TitanFabricItems.ESSENCE), RecipeCategory.COMBAT)
                .criterion(getHasName(base), has(base)).offerTo(exporter, TitanFabric.getId(name));
    }

    private void offerBackpack(BackPackItem item, Item centerPiece, RecipeOutput exporter) {
        String name = BuiltInRegistries.ITEM.getKey(item).getPath();
        shaped(RecipeCategory.MISC, item)
                .pattern("sws").pattern("wcw").pattern("lwl")
                .define('s', Items.STRING).define('w', ItemTags.WOOL).define('c', centerPiece).define('l', Items.LEATHER)
                .unlockedBy(getHasName(centerPiece), has(centerPiece))
                .save(exporter, recipeKey(name));
    }

    private void offerCitrinArmor(RecipeOutput exporter, Item output) {
        String name = BuiltInRegistries.ITEM.getKey(output).getPath();
        ShapedRecipeBuilder builder = shaped(RecipeCategory.COMBAT, output);
        builder = builder.define('X', TitanFabricItems.CITRIN_SHARD);
        switch (output.getDefaultInstance().get(DataComponents.EQUIPPABLE).slot()) {
            case FEET -> builder = builder
                    .pattern("X X")
                    .pattern("X X");
            case CHEST -> builder = builder
                    .pattern("X X")
                    .pattern("XXX")
                    .pattern("XXX");
            case HEAD -> builder = builder
                    .pattern("XXX")
                    .pattern("X X");
            case LEGS -> builder = builder
                    .pattern("XXX")
                    .pattern("X X")
                    .pattern("X X");
        }
        builder.unlockedBy(
                getHasName(TitanFabricItems.CITRIN_SHARD),
                has(TitanFabricItems.CITRIN_SHARD)
        ).save(exporter, recipeKey(name));
    }

    private void offerSpecialArmor(RecipeOutput exporter, Item output, Item baseMaterial, Item extraItem) {
        String name = BuiltInRegistries.ITEM.getKey(output).getPath();
        ShapedRecipeBuilder builder = shaped(RecipeCategory.COMBAT, output);
        builder = builder.define('X', baseMaterial).define('E', extraItem);
        switch (output.getDefaultInstance().get(DataComponents.EQUIPPABLE).slot()) {
            case FEET -> builder = builder
                    .pattern("X X")
                    .pattern("XEX");
            case CHEST -> builder = builder
                    .pattern("X X")
                    .pattern("XEX")
                    .pattern("XXX");
            case HEAD -> builder = builder
                    .pattern("XXX")
                    .pattern("XEX");
            case LEGS -> builder = builder
                    .pattern("XXX")
                    .pattern("XEX")
                    .pattern("X X");
        }
        builder.unlockedBy(
                getHasName(baseMaterial),
                has(baseMaterial)
        ).unlockedBy(
                getHasName(extraItem),
                has(extraItem)
        ).save(exporter, recipeKey(name));
    }

    private void offerHeatTreatment(RecipeOutput exporter, Item input, Item output) {
        String name = BuiltInRegistries.ITEM.getKey(output).getPath();
        oreBlasting(List.of(input), RecipeCategory.MISC, CookingBookCategory.MISC, output, 0.7f, 100, name);
        oreSmelting(List.of(input), RecipeCategory.MISC, CookingBookCategory.MISC, output, 0.7f, 200, name);
    }

    private void offerSwords(RecipeOutput exporter, @Nullable Item outputSword, @Nullable Item outputGreatsword, Item material) {
        if (outputGreatsword != null) {
            shaped(RecipeCategory.COMBAT, outputGreatsword)
                    .define('X', Ingredient.of(material))
                    .define('#', Ingredient.of(TitanFabricItems.SWORD_HANDLE))
                    .pattern(" XX")
                    .pattern("XXX")
                    .pattern("#X ")
                    .unlockedBy(getHasName(material), has(material))
                    .save(exporter, recipeKey(BuiltInRegistries.ITEM.getKey(outputGreatsword).getPath()));
        }
        if (outputSword != null) {
            shaped(RecipeCategory.COMBAT, outputSword)
                    .define('#', TitanFabricItems.SWORD_HANDLE)
                    .define('X', material)
                    .pattern("X")
                    .pattern("X")
                    .pattern("#")
                    .unlockedBy(getHasName(material), has(material))
                    .save(exporter, recipeKey(BuiltInRegistries.ITEM.getKey(outputSword).getPath()));
        }
    }

    @SuppressWarnings("SameParameterValue")
    private void offerEffectItems(RecipeOutput exporter, Item base, List<Integer> baseSlots, Item modifier, List<Integer> modifierSlots, Item result, int resultCount) {
        IngredientModule baseModule = new IngredientModule(Ingredient.of(base), baseSlots.stream().mapToInt(Integer::intValue).toArray());
        IngredientModule modifierModule = new IngredientModule(Ingredient.of(modifier), modifierSlots.stream().mapToInt(Integer::intValue).toArray());
        String name = BuiltInRegistries.ITEM.getKey(result).getPath();

        EffectRecipeJsonBuilder.create(baseModule, modifierModule, new EffectRecipe.Result(result, resultCount))
                .criterion(getHasName(Items.BLAZE_POWDER), has(Items.BLAZE_POWDER))
                .criterion(getHasName(Items.POTION), has(Items.POTION))
                .offerTo(exporter, TitanFabric.getId(name));
    }

    private void offerMultiBowUpgrade(RecipeOutput exporter, Item base, Item result) {
        String name = BuiltInRegistries.ITEM.getKey(result).getPath();
        MultiBowUpgradeRecipeJsonBuilder.create(Ingredient.of(base), result.getDefaultInstance())
                .criterion(getHasName(base), has(base))
                .offerTo(exporter, TitanFabric.getId(name + "_upgrade"));
    }

    private void offerItemUpgrade(RecipeOutput exporter, Item base, Item addition, Item result, String name) {
        ItemUpgradeRecipeJsonBuilder.create(Ingredient.of(base), Ingredient.of(addition), result.getDefaultInstance(), RecipeCategory.COMBAT)
                .criterion(getHasName(base), has(base))
                .criterion(getHasName(addition), has(addition))
                .offerTo(exporter, TitanFabric.getId(name));
    }

    private void offerLegendBowCrafting(RecipeOutput exporter) {
        shaped(RecipeCategory.COMBAT, TitanFabricItems.LEGEND_BOW)
                .define('#', Items.STICK)
                .define('X', Items.STRING)
                .define('&', TitanFabricItems.LEGEND_INGOT)
                .pattern(" #X")
                .pattern("& X")
                .pattern(" #X")
                .unlockedBy(getHasName(TitanFabricItems.LEGEND_INGOT), has(TitanFabricItems.LEGEND_INGOT))
                .save(exporter, recipeKey("legend_bow_crafting"));
    }

    private void offerLegendCrossbowCrafting(RecipeOutput exporter) {
        shaped(RecipeCategory.COMBAT, TitanFabricItems.TITAN_CROSSBOW)
                .define('#', Items.STICK)
                .define('$', Items.TRIPWIRE_HOOK)
                .define('&', TitanFabricItems.LEGEND_INGOT)
                .define('~', Items.STRING)
                .pattern("#&#")
                .pattern("~$~")
                .pattern(" # ")
                .unlockedBy(getHasName(TitanFabricItems.LEGEND_INGOT), has(TitanFabricItems.LEGEND_INGOT))
                .save(exporter, recipeKey("legend_crossbow_crafting"));
    }

    private void offerArmorPlating(RecipeOutput exporter, Item output, Item ingot) {
        String name = BuiltInRegistries.ITEM.getKey(output).getPath();

        shaped(RecipeCategory.COMBAT, output)
                .define('i', ingot)
                .pattern(" i ").pattern("iii").pattern(" i ")
                .unlockedBy(getHasName(ingot), has(ingot))
                .save(exporter, recipeKey(name));

        shaped(RecipeCategory.COMBAT, output, 2)
                .define('i', ingot).define('o', output)
                .pattern(" i ").pattern("ioi").pattern(" i ")
                .unlockedBy(getHasName(ingot), has(ingot))
                .save(exporter, recipeKey(name + "_increased"));
    }

    private void offerEnchantedDiamondApple(RecipeOutput exporter) {
        shaped(RecipeCategory.FOOD, TitanFabricItems.ENCHANTED_DIAMOND_APPLE)
                .define('D', Items.DIAMOND_BLOCK)
                .define('A', TitanFabricItems.DIAMOND_APPLE)
                .pattern(" D ")
                .pattern("DAD")
                .pattern(" D ")
                .unlockedBy(getHasName(TitanFabricItems.DIAMOND_APPLE), has(TitanFabricItems.DIAMOND_APPLE))
                .unlockedBy(getHasName(Items.DIAMOND_BLOCK), has(Items.DIAMOND_BLOCK))
                .save(exporter, recipeKey("enchanted_diamond_apple"));
    }

    private static ResourceKey<Recipe<?>> recipeKey(String name) {
        return ResourceKey.create(Registries.RECIPE, TitanFabric.getId(name));
    }
    }
}
