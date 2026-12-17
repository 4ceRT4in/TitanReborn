package net.shirojr.titanfabric.recipe.custom;

import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;
import net.shirojr.titanfabric.util.effects.ArmorPlateType;
import net.shirojr.titanfabric.util.effects.ArmorPlatingHelper;

import java.util.stream.Stream;

public class ArmorPlatingRecipe implements SmithingRecipe {
    final Ingredient base;
    final Ingredient addition;

    public ArmorPlatingRecipe(Ingredient base, Ingredient addition) {
        this.base = base;
        this.addition = addition;
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        return input.template().isEmpty() && isBaseIngredient(input.base()) && isAdditionIngredient(input.addition());
    }

    @Override
    public ItemStack craft(SmithingRecipeInput input, HolderLookup.Provider lookup) {
        ItemStack inputStack = input.base();
        ItemStack plateStack = input.addition();

        if (!isBaseIngredient(inputStack) || !isAdditionIngredient(plateStack)) {
            return ItemStack.EMPTY;
        }

        ItemStack outputStack = inputStack.copyWithCount(1);

        ArmorPlateType plateType = null;
        if (plateStack.is(TitanFabricItems.LEGEND_ARMOR_PLATING)) {
            plateType = ArmorPlateType.LEGEND;
        } else if (plateStack.is(TitanFabricItems.CITRIN_ARMOR_PLATING)) {
            plateType = ArmorPlateType.CITRIN;
        } else if (plateStack.is(TitanFabricItems.EMBER_ARMOR_PLATING)) {
            plateType = ArmorPlateType.EMBER;
        } else if (plateStack.is(TitanFabricItems.DIAMOND_ARMOR_PLATING)) {
            plateType = ArmorPlateType.DIAMOND;
        } else if (plateStack.is(TitanFabricItems.NETHERITE_ARMOR_PLATING)) {
            plateType = ArmorPlateType.NETHERITE;
        }

        if (!outputStack.isEnchanted()) {
            return ItemStack.EMPTY;
        }

        if (ArmorPlatingHelper.hasArmorPlating(outputStack)) {
            ArmorPlatingHelper.removeAllArmorPlates(outputStack);
        }

        if (plateType != null) {
            ArmorPlatingHelper.applyArmorPlate(outputStack, plateType);
        }

        return outputStack;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        ItemStack resultStack = new ItemStack(TitanFabricItems.LEGEND_ARMOR_PLATING);
        return resultStack;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TitanFabricRecipeSerializers.ARMOR_PLATING;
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

    public static class Serializer implements RecipeSerializer<ArmorPlatingRecipe> {
        private static final MapCodec<ArmorPlatingRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
                                Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition)
                        )
                        .apply(instance, ArmorPlatingRecipe::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, ArmorPlatingRecipe> PACKET_CODEC = StreamCodec.of(
                ArmorPlatingRecipe.Serializer::write, ArmorPlatingRecipe.Serializer::read
        );

        @Override
        public MapCodec<ArmorPlatingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ArmorPlatingRecipe> streamCodec() {
            return PACKET_CODEC;
        }

        private static ArmorPlatingRecipe read(RegistryFriendlyByteBuf buf) {
            Ingredient base = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Ingredient addition = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            return new ArmorPlatingRecipe(base, addition);
        }

        private static void write(RegistryFriendlyByteBuf buf, ArmorPlatingRecipe recipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.base);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.addition);
        }
    }
}