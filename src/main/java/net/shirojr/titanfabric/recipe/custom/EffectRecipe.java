package net.shirojr.titanfabric.recipe.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;
import net.shirojr.titanfabric.util.IngredientModule;
import net.shirojr.titanfabric.util.effects.EffectHelper;
import net.shirojr.titanfabric.util.effects.WeaponEffect;
import net.shirojr.titanfabric.util.effects.WeaponEffectData;
import net.shirojr.titanfabric.util.effects.WeaponEffectType;
import net.shirojr.titanfabric.util.items.WeaponEffectCrafting;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class EffectRecipe extends CustomRecipe {
    public final IngredientModule base;
    public final IngredientModule modifier;
    private final Result result;
    @Nullable
    private WeaponEffectData effectData;

    public static final CraftingBookCategory CATEGORY = CraftingBookCategory.MISC;

    public EffectRecipe(IngredientModule base, IngredientModule modifier, Result result) {
        super(CraftingBookCategory.MISC);
        this.base = base;
        this.modifier = modifier;
        this.result = result;
    }

    @Override
    public CraftingBookCategory category() {
        return CATEGORY;
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        int matchingStacks = 0;
        this.effectData = null;
        for (int i = 0; i < input.items().size(); i++) {
            ItemStack stack = input.getItem(i);
            if (base.test(stack, i)) {
                matchingStacks++;
            } else if (modifier.test(stack, i)) {
                matchingStacks++;
                try {
                    this.getWeaponEffectIfMissing(stack);
                } catch (IllegalArgumentException e) {
                    return false;
                }
            } else if (stack.isEmpty() && !base.contains(i) && !modifier.contains(i)) {
                matchingStacks++;
            }
        }
        return matchingStacks == 9;
    }

    private void getWeaponEffectIfMissing(ItemStack modifierStack) throws IllegalArgumentException {
        WeaponEffect weaponEffect = null;
        if (this.effectData != null) return;
        if (modifierStack.getItem() instanceof PotionItem) {
            weaponEffect = EffectHelper.getWeaponEffectFromPotion(modifierStack);
        } else if (modifierStack.getItem() instanceof WeaponEffectCrafting) {
            weaponEffect = WeaponEffectData.get(modifierStack, WeaponEffectType.INNATE_EFFECT).map(WeaponEffectData::weaponEffect).orElse(null);
        }
        if (weaponEffect == null || !EffectHelper.getAllPossibleEffects(this.result.item).contains(weaponEffect)) {
            throw new IllegalArgumentException();
        }
        this.effectData = new WeaponEffectData(
                WeaponEffectType.INNATE_EFFECT,
                weaponEffect,
                1
        );
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return base.fits(width, height) || modifier.fits(width, height);
    }

    @Override
    public ItemStack craft(CraftingInput input, HolderLookup.Provider lookup) {
        return this.getResultStack();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registriesLookup) {
        return this.getResultStack();
    }

    private ItemStack getResultStack() {
        if (this.effectData == null) {
            TitanFabric.LOGGER.warn("No Effect Data available", new NullPointerException());
            return ItemStack.EMPTY;
        }
        ItemStack stack = EffectHelper.applyEffectToStack(this.result.item.getDefaultInstance().copyWithCount(this.result.count), this.effectData, false);
        return Optional.of(stack).orElseThrow();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TitanFabricRecipeSerializers.EFFECT;
    }

    public static class Serializer implements RecipeSerializer<EffectRecipe> {
        public static final MapCodec<EffectRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                        IngredientModule.CODEC.fieldOf("base").forGetter(recipe -> recipe.base),
                        IngredientModule.CODEC.fieldOf("modifier").forGetter(recipe -> recipe.modifier),
                        Result.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)
                ).apply(instance, EffectRecipe::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, EffectRecipe> PACKET_CODEC = StreamCodec.composite(
                IngredientModule.PACKET_CODEC, effectRecipe -> effectRecipe.base,
                IngredientModule.PACKET_CODEC, effectRecipe -> effectRecipe.modifier,
                Result.PACKET_CODEC, effectRecipe -> effectRecipe.result,
                EffectRecipe::new
        );

        @Override
        public MapCodec<EffectRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, EffectRecipe> streamCodec() {
            return PACKET_CODEC;
        }
    }

    public record Result(Item item, int count) {
        public static final MapCodec<Result> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Identifier.CODEC.xmap(BuiltInRegistries.ITEM::get, BuiltInRegistries.ITEM::getKey).fieldOf("result").forGetter(Result::item),
                Codec.INT.fieldOf("count").forGetter(Result::count)
        ).apply(instance, Result::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Result> PACKET_CODEC = StreamCodec.composite(
                Identifier.STREAM_CODEC.map(BuiltInRegistries.ITEM::get, BuiltInRegistries.ITEM::getKey), Result::item,
                ByteBufCodecs.VAR_INT, Result::count,
                Result::new
        );
    }
}
