package net.shirojr.titanfabric.network.packet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.shirojr.titanfabric.TitanFabric;
import net.shirojr.titanfabric.effect.ImmunityEffect;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public record ImmunityBlockedEffectPacket(UUID entityUuid, Optional<Identifier> blockedEffectId) implements CustomPacketPayload {
    public ImmunityBlockedEffectPacket(UUID entityUuid, @Nullable MobEffect blockedEffect) {
        this(entityUuid, Optional.ofNullable(blockedEffect).map(BuiltInRegistries.MOB_EFFECT::getKey));
    }

    public static final Type<ImmunityBlockedEffectPacket> IDENTIFIER =
            new Type<>(TitanFabric.getId("immunity_blocked_effect_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ImmunityBlockedEffectPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, ImmunityBlockedEffectPacket::entityUuid,
            ByteBufCodecs.optional(Identifier.STREAM_CODEC), ImmunityBlockedEffectPacket::blockedEffectId,
            ImmunityBlockedEffectPacket::new
    );

    public void sendPacket(ServerPlayer target) {
        ServerPlayNetworking.send(target, this);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return IDENTIFIER;
    }

    public static void handlePacket(ImmunityBlockedEffectPacket packet, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            var clientPlayer = context.client().player;
            if (packet.blockedEffectId().isEmpty()) {
                ImmunityEffect.clearBlockedEffect(packet.entityUuid());
                return;
            }
            MobEffect effect = BuiltInRegistries.MOB_EFFECT.getValue(packet.blockedEffectId().get());
            if (effect == null) {
                ImmunityEffect.clearBlockedEffect(packet.entityUuid());
                return;
            }
            ImmunityEffect.setBlockedEffect(packet.entityUuid(), effect);

            // Ensure client state cannot keep a stale blocked effect entry.
            if (clientPlayer != null && clientPlayer.getUUID().equals(packet.entityUuid())) {
                Holder<MobEffect> blockedEffectEntry = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
                if (clientPlayer.hasEffect(blockedEffectEntry)) {
                    clientPlayer.removeEffect(blockedEffectEntry);
                }
            }
        });
    }
}
