package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;

public record BackPackScreenPacket(ItemStack backPackStack) implements CustomPacketPayload {
    public static final Type<BackPackScreenPacket> IDENTIFIER = new Type<>(TitanFabric.getId("backpack_inventory_open"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BackPackScreenPacket> CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, BackPackScreenPacket::backPackStack,
            BackPackScreenPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return IDENTIFIER;
    }

    @SuppressWarnings("unused")
    public void handlePacket(ClientPlayNetworking.Context context) {
        TitanFabric.LOGGER.info("backpack screen packet arrived on client");
    }
}
