package net.shirojr.titanfabric.recipe.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;

import java.util.Optional;
import java.util.stream.Stream;

public class MultiBowUpgradeRecipe implements SmithingRecipe {
    final Ingredient base;
    final Ingredient addition;
    final ItemStack result;

    public MultiBowUpgradeRecipe(Ingredient base, Ingredient addition, ItemStack result) {
        this.base = base;
        this.addition = addition;
        this.result = result;
    }


    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        if (getValidLevel(input.base(), input.addition()).isEmpty()) return false;
        return input.template().isEmpty() && this.base.test(input.base()) && this.addition.test(input.addition());
    }

    @Override
    public ItemStack craft(SmithingRecipeInput input, HolderLookup.Provider lookup) {
        Optional<Integer> level = getValidLevel(input.base(), input.addition());
        if (level.isEmpty()) return ItemStack.EMPTY;
        ItemStack itemStack = input.base().transmuteCopy(this.result.getItem(), this.result.getCount());
        itemStack.set(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, level.get() + 1);
        itemStack.applyComponents(this.result.getComponentsPatch());
        return itemStack;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.result;
    }

    private static Optional<Integer> getValidLevel(ItemStack base, ItemStack addition) {
        int baseLevel = base.getOrDefault(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, -1);
        int additionLevel = addition.getOrDefault(TitanFabricDataComponents.MULTI_BOW_MAX_ARROWS_COUNT, -1);
        if (baseLevel != additionLevel) return Optional.empty();
        if (baseLevel < 0/* || baseLevel >= MAX_ALLOWED_LEVEL*/) return Optional.empty();
        return Optional.of(baseLevel);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TitanFabricRecipeSerializers.MULTI_BOW_UPGRADE;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return this.base.test(stack);
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return this.addition.test(stack);
    }

    @Override
    public boolean isIncomplete() {
        return Stream.of(this.base, this.addition).anyMatch(Ingredient::isEmpty);
    }

    public static class Serializer implements RecipeSerializer<MultiBowUpgradeRecipe> {
        private static final MapCodec<MultiBowUpgradeRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
                                Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition),
                                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
                        )
                        .apply(instance, MultiBowUpgradeRecipe::new)
        );
        public static final StreamCodec<RegistryFriendlyByteBuf, MultiBowUpgradeRecipe> PACKET_CODEC = StreamCodec.of(
                MultiBowUpgradeRecipe.Serializer::write, MultiBowUpgradeRecipe.Serializer::read
        );

        @Override
        public MapCodec<MultiBowUpgradeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MultiBowUpgradeRecipe> streamCodec() {
            return PACKET_CODEC;
        }

        private static MultiBowUpgradeRecipe read(RegistryFriendlyByteBuf buf) {
            Ingredient ingredient2 = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Ingredient ingredient3 = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            ItemStack itemStack = ItemStack.STREAM_CODEC.decode(buf);
            return new MultiBowUpgradeRecipe(ingredient2, ingredient3, itemStack);
        }

        private static void write(RegistryFriendlyByteBuf buf, MultiBowUpgradeRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.base);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.addition);
            ItemStack.STREAM_CODEC.encode(buf, recipe.result);
        }
    }
}
