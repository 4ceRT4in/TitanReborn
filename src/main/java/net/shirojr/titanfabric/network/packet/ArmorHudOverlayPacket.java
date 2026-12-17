package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.shirojr.titanfabric.TitanFabric;

public record ArmorHudOverlayPacket(boolean enabled) implements CustomPacketPayload {
    private static volatile boolean clientEnabled = true;

    public static final Type<ArmorHudOverlayPacket> IDENTIFIER =
            new Type<>(TitanFabric.getId("armor_hud_overlay_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorHudOverlayPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ArmorHudOverlayPacket::enabled,
            ArmorHudOverlayPacket::new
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

    public static void handlePacket(ArmorHudOverlayPacket packet, ClientPlayNetworking.Context context) {
        context.client().execute(() -> clientEnabled = packet.enabled());
    }
}
