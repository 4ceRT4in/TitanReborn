package net.shirojr.titanfabric.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record BackPackContent(List<ItemStack> items) {

    public static final Codec<BackPackContent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.listOf().fieldOf("items").forGetter(BackPackContent::items)
    ).apply(instance, BackPackContent::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BackPackContent> PACKET_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.optional(ItemStack.OPTIONAL_STREAM_CODEC).apply(ByteBufCodecs.list()),
                    items -> items.items().stream()
                            .map(stack -> stack.isEmpty() ? Optional.<ItemStack>empty() : Optional.of(stack))
                            .toList(),
                    list -> new BackPackContent(
                            list.stream()
                                    .map(opt -> opt.orElse(ItemStack.EMPTY))
                                    .toList()
                    )
            );

    public BackPackContent() {
        this(new ArrayList<>());
    }

    public BackPackContent(List<ItemStack> items) {
        this.items = new ArrayList<>(items);
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public ItemStack getItem(int index) {
        if (index >= 0 && index < items.size()) {
            return items.get(index);
        }
        return ItemStack.EMPTY;
    }

    public static BackPackContent empty() {
        return new BackPackContent();
    }
}