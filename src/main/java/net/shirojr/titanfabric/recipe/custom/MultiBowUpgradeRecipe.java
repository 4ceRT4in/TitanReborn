package net.shirojr.titanfabric.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class MultiBowUpgradeRecipe extends SimpleSmithingRecipe {
    final Ingredient base;
    final Ingredient addition;
    final ItemStackTemplate result;

    public MultiBowUpgradeRecipe(Ingredient base, Ingredient addition, ItemStackTemplate result) {
        super(new Recipe.CommonInfo(true));
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    public MultiBowUpgradeRecipe(Ingredient base, Ingredient addition, ItemStack result) {
        this(base, addition, ItemStackTemplate.fromNonEmptyStack(result));
    }


    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        if (getValidLevel(input.base(), input.addition()).isEmpty()) return false;
        return input.template().isEmpty() && this.base.test(input.base()) && this.addition.test(input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        Optional<Integer> level = getValidLevel(input.base(), input.addition());
        if (level.isEmpty()) return ItemStack.EMPTY;
        ItemStack resultStack = this.result.create();
        ItemStack itemStack = input.base().transmuteCopy(resultStack.getItem(), resultStack.getCount());
        itemStack.set(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, level.get() + 1);
        itemStack.applyComponents(resultStack.getComponentsPatch());
        return itemStack;
    }

    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.result.create();
    }

    private static Optional<Integer> getValidLevel(ItemStack base, ItemStack addition) {
        int baseLevel = base.getOrDefault(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, -1);
        int additionLevel = addition.getOrDefault(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, -1);
        if (baseLevel != additionLevel) return Optional.empty();
        if (baseLevel < 0/* || baseLevel >= MAX_ALLOWED_LEVEL*/) return Optional.empty();
        return Optional.of(baseLevel);
    }

    @Override
    public RecipeSerializer<MultiBowUpgradeRecipe> getSerializer() {
        return TitanFabricRecipeSerializers.MULTI_BOW_UPGRADE;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.empty();
    }

    @Override
    public Ingredient baseIngredient() {
        return base;
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(addition);
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.createFromOptionals(List.of(templateIngredient(), Optional.of(base), additionIngredient()));
    }

    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    public boolean isBaseIngredient(ItemStack stack) {
        return this.base.test(stack);
    }

    public boolean isAdditionIngredient(ItemStack stack) {
        return this.addition.test(stack);
    }

    public boolean isIncomplete() {
        return Stream.of(this.base, this.addition).anyMatch(Ingredient::isEmpty);
    }

    public static class Serializer {
        private static final MapCodec<MultiBowUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
                                Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition),
                                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
                        )
                        .apply(instance, MultiBowUpgradeRecipe::new)
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, MultiBowUpgradeRecipe> PACKET_CODEC = StreamCodec.of(
                MultiBowUpgradeRecipe.Serializer::write, MultiBowUpgradeRecipe.Serializer::read
        );

        public static final RecipeSerializer<MultiBowUpgradeRecipe> INSTANCE = new RecipeSerializer<>(CODEC, PACKET_CODEC);

        private static MultiBowUpgradeRecipe read(RegistryFriendlyByteBuf buf) {
            Ingredient ingredient2 = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Ingredient ingredient3 = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            ItemStackTemplate itemStack = ItemStackTemplate.STREAM_CODEC.decode(buf);
            return new MultiBowUpgradeRecipe(ingredient2, ingredient3, itemStack);
        }

        private static void write(RegistryFriendlyByteBuf buf, MultiBowUpgradeRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.base);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.addition);
            ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
        }
    }
}
