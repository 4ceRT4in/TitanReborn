package net.shirojr.titanfabric.recipe.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricItems;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;

/** Repairs a used Enchanted Diamond Apple at the smithing table. */
public class EnchantedDiamondAppleRepairRecipe implements SmithingRecipe {
    @Override
    public boolean matches(SmithingRecipeInput input, Level world) {
        return input.template().isEmpty()
                && isDamagedApple(input.base())
                && isValidAddition(input.base(), input.addition());
    }

    @Override
    public ItemStack craft(SmithingRecipeInput input, HolderLookup.Provider lookup) {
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

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return TitanFabricItems.ENCHANTED_DIAMOND_APPLE.getDefaultInstance();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TitanFabricRecipeSerializers.ENCHANTED_DIAMOND_APPLE_REPAIR;
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return isDamagedApple(stack);
    }

    @Override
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

    public static class Serializer implements RecipeSerializer<EnchantedDiamondAppleRepairRecipe> {
        private static final EnchantedDiamondAppleRepairRecipe INSTANCE = new EnchantedDiamondAppleRepairRecipe();
        private static final MapCodec<EnchantedDiamondAppleRepairRecipe> CODEC = MapCodec.unit(INSTANCE);
        private static final StreamCodec<RegistryFriendlyByteBuf, EnchantedDiamondAppleRepairRecipe> PACKET_CODEC =
                StreamCodec.unit(INSTANCE);

        @Override
        public MapCodec<EnchantedDiamondAppleRepairRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, EnchantedDiamondAppleRepairRecipe> streamCodec() {
            return PACKET_CODEC;
        }
    }
}
