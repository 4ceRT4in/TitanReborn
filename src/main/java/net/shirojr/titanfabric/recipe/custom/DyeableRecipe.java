package net.shirojr.titanfabric.recipe.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.shirojr.titanfabric.init.TitanFabricDataComponents;
import net.shirojr.titanfabric.init.TitanFabricRecipeSerializers;

import java.util.List;

public class DyeableRecipe extends NormalCraftingRecipe {
    private final ItemStack dyeableResult;
    private final List<Ingredient> dyeableIngredients;

    public DyeableRecipe(String group, CraftingBookCategory category, ItemStack result, List<Ingredient> ingredients) {
        super(new Recipe.CommonInfo(true), new CraftingRecipe.CraftingBookInfo(category, group));
        this.dyeableResult = result;
        this.dyeableIngredients = ingredients;
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.create(dyeableIngredients);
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

        return itemToDye.getItem() == this.dyeableResult.getItem();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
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

        ItemStack result = this.dyeableResult.copy();
        if(inputItem.get(TitanFabricDataComponents.BACKPACK_CONTENT) != null) {
            result.set(TitanFabricDataComponents.BACKPACK_CONTENT, inputItem.get(TitanFabricDataComponents.BACKPACK_CONTENT));
        }

        result.set(DataComponents.BASE_COLOR, inputItem.get(DataComponents.BASE_COLOR));

        for (DyeColor color : DyeColor.values()) {
            if (Items.DYE.pick(color) == dye.getItem()) {
                result.set(DataComponents.BASE_COLOR, color);
                break;
            }
        }

        return result;
    }

    @Override
    public RecipeSerializer<DyeableRecipe> getSerializer() {
        return TitanFabricRecipeSerializers.DYEABLE_RECIPE;
    }

    public static class Serializer {

        private static final MapCodec<DyeableRecipe> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                        Codec.STRING.optionalFieldOf("group", "").forGetter(DyeableRecipe::group),
                        CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(DyeableRecipe::category),
                        ItemStack.CODEC.fieldOf("result").forGetter(r -> r.dyeableResult),
                        Ingredient.CODEC.listOf().fieldOf("ingredients").flatXmap(ingredients -> {
                            List<Ingredient> filtered = ingredients.stream().filter(i -> !i.isEmpty()).toList();
                            if (filtered.size() != 2) {
                                return DataResult.error(() -> "DyeableRecipe requires exactly 2 ingredients");
                            }
                            return DataResult.success(filtered);
                        }, DataResult::success).forGetter(r -> r.dyeableIngredients)
                ).apply(instance, DyeableRecipe::new)
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, DyeableRecipe> PACKET_CODEC = StreamCodec.of(net.shirojr.titanfabric.recipe.custom.DyeableRecipe.Serializer::write, net.shirojr.titanfabric.recipe.custom.DyeableRecipe.Serializer::read);

        public static final RecipeSerializer<DyeableRecipe> INSTANCE = new RecipeSerializer<>(CODEC, PACKET_CODEC);

        private static DyeableRecipe read(RegistryFriendlyByteBuf buf) {
            String group = buf.readUtf();
            CraftingBookCategory category = buf.readEnum(CraftingBookCategory.class);
            int size = buf.readVarInt();
            List<Ingredient> ingredients = new java.util.ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
            }
            ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
            return new DyeableRecipe(group, category, result, ingredients);
        }

        private static void write(RegistryFriendlyByteBuf buf, DyeableRecipe recipe) {
            buf.writeUtf(recipe.group());
            buf.writeEnum(recipe.category());
            buf.writeVarInt(recipe.dyeableIngredients.size());
            for (Ingredient ingredient : recipe.dyeableIngredients) {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
            }
            ItemStack.STREAM_CODEC.encode(buf, recipe.dyeableResult);
        }
    }

    public static class Type implements RecipeType<DyeableRecipe> {
        private Type() {}
        public static final Type INSTANCE = new Type();
        public static final String ID = "dyeable_crafting";
    }
}
