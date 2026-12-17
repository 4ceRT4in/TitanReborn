package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.util.DamageTiltAvoider;

import java.util.Optional;

public record ArmorDamageTiltFixPacket(Optional<ItemStack> bufferStack) implements CustomPacketPayload {
    public ArmorDamageTiltFixPacket(ItemStack bufferStack) {
        this(Optional.ofNullable(bufferStack.isEmpty() ? null : bufferStack));
    }

    public static final Type<ArmorDamageTiltFixPacket> IDENTIFIER =
            new Type<>(TitanFabric.getId("armor_damage_tilt"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArmorDamageTiltFixPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ItemStack.STREAM_CODEC), ArmorDamageTiltFixPacket::bufferStack,
            ArmorDamageTiltFixPacket::new
    );

    public void sendPacket(ServerPlayer target) {
        ServerPlayNetworking.send(target, this);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return IDENTIFIER;
    }

    public static void handlePacket(ArmorDamageTiltFixPacket packet, ClientPlayNetworking.Context context) {
        if (!(context.player() instanceof DamageTiltAvoider tilter)) return;
        tilter.titanReborn$setArmorStackBuffer(packet.bufferStack.orElse(null));
    }
}
