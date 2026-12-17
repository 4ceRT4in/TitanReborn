package net.shirojr.titanfabric.recipe.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;

public class DyeableRecipe extends ShapelessRecipe {
    public DyeableRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients) {
        super(group, category, result, ingredients);
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        ItemStack itemToDye = ItemStack.EMPTY;
        ItemStack dye = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() instanceof DyeItem) {
                    if (!dye.isEmpty()) return false;
                    dye = stack;
                } else {
                    if (!itemToDye.isEmpty()) return false;
                    itemToDye = stack;
                }
            }
        }

        if (itemToDye.isEmpty() || dye.isEmpty()) return false;

        return itemToDye.getItem() == this.getResultItem(null).getItem();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider lookup) {
        ItemStack inputItem = ItemStack.EMPTY;
        ItemStack dye = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() instanceof DyeItem) {
                    dye = stack;
                } else {
                    inputItem = stack;
                }
            }
        }

        if (inputItem.isEmpty() || dye.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = this.getResultItem(lookup).copy();
        if(inputItem.get(TitanFabricDataComponents.BACKPACK_CONTENT) != null) {
            result.set(TitanFabricDataComponents.BACKPACK_CONTENT, inputItem.get(TitanFabricDataComponents.BACKPACK_CONTENT));
        }

        result.set(DataComponents.BASE_COLOR, inputItem.get(DataComponents.BASE_COLOR));

        DyeColor color = ((DyeItem) dye.getItem()).getDyeColor();
        result.set(DataComponents.BASE_COLOR, color);

        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TitanFabricRecipeSerializers.DYEABLE_RECIPE;
    }

    public static class Serializer implements RecipeSerializer<DyeableRecipe> {
        public static final net.shirojr.titanfabric.recipe.custom.DyeableRecipe.Serializer INSTANCE = new net.shirojr.titanfabric.recipe.custom.DyeableRecipe.Serializer();

        private static final MapCodec<DyeableRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                        Codec.STRING.optionalFieldOf("group", "").forGetter(DyeableRecipe::getGroup),
                        CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(DyeableRecipe::category),
                        ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.getResultItem(null)),
                        Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(ingredients -> {
                            Ingredient[] filtered = ingredients.stream().filter(i -> !i.isEmpty()).toArray(Ingredient[]::new);
                            if (filtered.length != 2) {
                                return DataResult.error(() -> "DyeableRecipe requires exactly 2 ingredients");
                            }
                            return DataResult.success(NonNullList.of(Ingredient.EMPTY, filtered));
                        }, DataResult::success).forGetter(CraftingRecipe::getIngredients)
                ).apply(instance, DyeableRecipe::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, DyeableRecipe> PACKET_CODEC = StreamCodec.of(net.shirojr.titanfabric.recipe.custom.DyeableRecipe.Serializer::write, net.shirojr.titanfabric.recipe.custom.DyeableRecipe.Serializer::read);

        @Override
        public MapCodec<DyeableRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DyeableRecipe> streamCodec() {
            return PACKET_CODEC;
        }

        private static DyeableRecipe read(RegistryFriendlyByteBuf buf) {
            String group = buf.readUtf();
            CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
            int size = buf.readVarInt();
            NonNullList<Ingredient> ingredients = NonNullList.withSize(size, Ingredient.EMPTY);
            for (int i = 0; i < size; i++) {
                ingredients.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
            }
            ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
            return new DyeableRecipe(group, category, result, ingredients);
        }

        private static void write(RegistryFriendlyByteBuf buf, DyeableRecipe recipe) {
            buf.writeUtf(recipe.getGroup());
            buf.writeEnum(recipe.category());
            buf.writeVarInt(recipe.getIngredients().size());
            for (Ingredient ingredient : recipe.getIngredients()) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
            }
            ItemStack.STREAM_CODEC.encode(buf, recipe.getResultItem(null));
        }
    }

    public static class Type implements RecipeType<DyeableRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "dyeable_crafting";
    }
}