package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.item.custom.armor.LegendArmorItem;

public record BowScreenPacket(ItemStack selectedStack) implements CustomPacketPayload {
    public static final Type<BowScreenPacket> IDENTIFIER =
            new Type<>(TitanFabric.getId("bow_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BowScreenPacket> CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, BowScreenPacket::selectedStack,
            BowScreenPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return IDENTIFIER;
    }

    public void sendPacket() {
        ClientPlayNetworking.send(this);
    }

    public void handlePacket(ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        player.displayClientMessage(Component.literal("Arrow Packet arrived on server side"), false);
        player.displayClientMessage(Component.literal("Selected Arrow: " + selectedStack), false);
    }
}
