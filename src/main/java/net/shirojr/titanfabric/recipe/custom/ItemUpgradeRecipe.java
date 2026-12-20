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
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class ItemUpgradeRecipe extends SimpleSmithingRecipe {
    final Ingredient base;
    final Ingredient addition;
    final ItemStackTemplate result;

    public ItemUpgradeRecipe(Ingredient base, Ingredient addition, ItemStackTemplate result) {
        super(new Recipe.CommonInfo(true));
        this.base = base;
        this.addition = addition;
        this.result = result;
    }

    public ItemUpgradeRecipe(Ingredient base, Ingredient addition, ItemStack result) {
        this(base, addition, ItemStackTemplate.fromNonEmptyStack(result));
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        return input.template().isEmpty() && isBaseIngredient(input.base()) && isAdditionIngredient(input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        if (!input.template().isEmpty() || !isBaseIngredient(input.base()) || !isAdditionIngredient(input.addition())) {
            return ItemStack.EMPTY;
        }
        ItemStack resultStack = this.result.create();
        ItemStack output = input.base().transmuteCopy(resultStack.getItem(), resultStack.getCount());
        output.applyComponents(resultStack.getComponentsPatch());
        return output;
    }

    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.result.create();
    }

    @Override
    public RecipeSerializer<ItemUpgradeRecipe> getSerializer() {
        return TitanFabricRecipeSerializers.ITEM_UPGRADE;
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
        private static final MapCodec<ItemUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
                                Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition),
                                ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
                        )
                        .apply(instance, ItemUpgradeRecipe::new)
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, ItemUpgradeRecipe> PACKET_CODEC = StreamCodec.of(
                ItemUpgradeRecipe.Serializer::write, ItemUpgradeRecipe.Serializer::read
        );

        public static final RecipeSerializer<ItemUpgradeRecipe> INSTANCE = new RecipeSerializer<>(CODEC, PACKET_CODEC);

        private static ItemUpgradeRecipe read(RegistryFriendlyByteBuf buf) {
            Ingredient base = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Ingredient addition = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
            return new ItemUpgradeRecipe(base, addition, result);
        }

        private static void write(RegistryFriendlyByteBuf buf, ItemUpgradeRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.base);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.addition);
            ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
        }
    }
}
