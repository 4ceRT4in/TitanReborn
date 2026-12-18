package net.shirojr.titanfabric.recipe.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleSmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;

import java.util.List;
import java.util.Optional;

/** Repairs a used Enchanted Diamond Apple at the smithing table. */
public class EnchantedDiamondAppleRepairRecipe extends SimpleSmithingRecipe {
    public EnchantedDiamondAppleRepairRecipe() {
        super(new Recipe.CommonInfo(true));
    }

    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        return input.template().isEmpty()
                && isDamagedApple(input.base())
                && isValidAddition(input.base(), input.addition());
    }

    @Override
    public ItemStack assemble(SmithingRecipeInput input) {
        if (!isDamagedApple(input.base()) || !isValidAddition(input.base(), input.addition())) {
            return ItemStack.EMPTY;
        }

        ItemStack repaired = input.base().copy();
        repaired.setCount(1);
        if (input.addition().is(Items.DIAMOND_BLOCK)) {
            repaired.setDamageValue(repaired.getDamageValue() - 1);
        } else {
            repaired.setDamageValue(0);
        }
        return repaired;
    }

    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return TitanFabricItems.ENCHANTED_DIAMOND_APPLE.getDefaultInstance();
    }

    @Override
    public RecipeSerializer<EnchantedDiamondAppleRepairRecipe> getSerializer() {
        return TitanFabricRecipeSerializers.ENCHANTED_DIAMOND_APPLE_REPAIR;
    }

    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.empty();
    }

    @Override
    public Ingredient baseIngredient() {
        return Ingredient.of(TitanFabricItems.ENCHANTED_DIAMOND_APPLE);
    }

    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(Ingredient.of(TitanFabricItems.ENCHANTED_DIAMOND_APPLE, Items.DIAMOND_BLOCK));
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.createFromOptionals(List.of(templateIngredient(), Optional.of(baseIngredient()), additionIngredient()));
    }

    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    public boolean isBaseIngredient(ItemStack stack) {
        return isDamagedApple(stack);
    }

    public boolean isAdditionIngredient(ItemStack stack) {
        return isDamagedApple(stack) || stack.is(Items.DIAMOND_BLOCK);
    }

    private static boolean isDamagedApple(ItemStack stack) {
        return stack.getCount() == 1
                && stack.is(TitanFabricItems.ENCHANTED_DIAMOND_APPLE)
                && stack.isDamaged();
    }

    private static boolean isValidAddition(ItemStack base, ItemStack addition) {
        return addition.is(Items.DIAMOND_BLOCK)
                || isDamagedApple(addition) && componentsMatchExceptDamage(base, addition);
    }

    private static boolean componentsMatchExceptDamage(ItemStack first, ItemStack second) {
        ItemStack normalizedFirst = first.copy();
        ItemStack normalizedSecond = second.copy();
        normalizedFirst.setDamageValue(0);
        normalizedSecond.setDamageValue(0);
        return ItemStack.isSameItemSameComponents(normalizedFirst, normalizedSecond);
    }

    public static class Serializer {
        private static final EnchantedDiamondAppleRepairRecipe RECIPE = new EnchantedDiamondAppleRepairRecipe();
        private static final MapCodec<EnchantedDiamondAppleRepairRecipe> CODEC = MapCodec.unit(RECIPE);
        private static final StreamCodec<RegistryFriendlyByteBuf, EnchantedDiamondAppleRepairRecipe> PACKET_CODEC =
                StreamCodec.unit(RECIPE);

        public static final RecipeSerializer<EnchantedDiamondAppleRepairRecipe> INSTANCE = new RecipeSerializer<>(CODEC, PACKET_CODEC);
    }
}
