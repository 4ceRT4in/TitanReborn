package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.shirojr.titanfabric.TitanFabric;

public record DisableSwimmingPacket(boolean enabled) implements CustomPacketPayload {
    private static volatile boolean clientEnabled = true;

    public static final Type<DisableSwimmingPacket> IDENTIFIER =
            new Type<>(TitanFabric.getId("disable_swimming_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DisableSwimmingPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, DisableSwimmingPacket::enabled,
            DisableSwimmingPacket::new
    );

    public void sendPacket(ServerPlayer target) {
        ServerPlayNetworking.send(target, this);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return IDENTIFIER;
    }

    public static boolean isClientEnabled() {
        return clientEnabled;
    }

    public static void handlePacket(DisableSwimmingPacket packet, ClientPlayNetworking.Context context) {
        context.client().execute(() -> clientEnabled = packet.enabled());
    }
}
