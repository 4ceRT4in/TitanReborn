package net.shirojr.titanfabric.init;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.shirojr.titanfabric.network.packet.*;

public class TitanFabricNetworkingPayloads {
    static {
        registerC2S(ArrowSelectionPacket.IDENTIFIER, ArrowSelectionPacket.CODEC);
        registerC2S(BowScreenPacket.IDENTIFIER, BowScreenPacket.CODEC);
        registerC2S(ExtendedInventoryOpenPacket.IDENTIFIER, ExtendedInventoryOpenPacket.CODEC);

        registerS2C(BackPackScreenPacket.IDENTIFIER, BackPackScreenPacket.CODEC);
        registerS2C(ArmorDamageTiltFixPacket.IDENTIFIER, ArmorDamageTiltFixPacket.CODEC);
        registerS2C(ArmorHudOverlayPacket.IDENTIFIER, ArmorHudOverlayPacket.CODEC);
        registerS2C(DisableSwimmingPacket.IDENTIFIER, DisableSwimmingPacket.CODEC);
        registerS2C(ImmunityBlockedEffectPacket.IDENTIFIER, ImmunityBlockedEffectPacket.CODEC);
    }

    private static <T extends CustomPacketPayload> void registerS2C(CustomPacketPayload.Type<T> packetIdentifier, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.clientboundPlay().register(packetIdentifier, codec);
    }

    private static <T extends CustomPacketPayload> void registerC2S(CustomPacketPayload.Type<T> packetIdentifier, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.serverboundPlay().register(packetIdentifier, codec);
    }


    public static void initialize() {
        // static initialisation
    }
}
