package net.shirojr.titanfabric.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.stream.Collectors;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public record IngredientModule(Ingredient ingredient, int[] slots) {
    public static final MapCodec<IngredientModule> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(IngredientModule::ingredient),
                    Codec.INT.listOf().xmap(
                            list -> list.stream().mapToInt(Integer::intValue).toArray(),
                            array -> Arrays.stream(array).boxed().toList()
                    ).fieldOf("slots").forGetter(IngredientModule::slots)
            ).apply(instance, IngredientModule::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, IngredientModule> PACKET_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, IngredientModule::ingredient,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()).map(
                    list -> list.stream().mapToInt(Integer::intValue).toArray(),
                    array -> Arrays.stream(array).boxed().collect(Collectors.toList())
            ), IngredientModule::slots,
            IngredientModule::new
    );

    public boolean test(ItemStack stack, int index) {
        if (!this.ingredient.test(stack)) return false;
        for (int slot : this.slots) {
            if (slot == index) {
                return true;
            }
        }
        return false;
    }

    public boolean contains(int slot) {
        for (int i : slots) {
            if (i == slot) return true;
        }
        return false;
    }

    public int highestSlot() {
        int lastSlot = 0;
        for (int slot : slots) {
            if (slot > lastSlot) lastSlot = slot;
        }
        return lastSlot;
    }

    public boolean fits(int width, int height) {
        int lastIndex = width * height - 1;
        return lastIndex <= highestSlot();
    }
}
