package net.shirojr.titanfabric.effect;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.network.packet.ImmunityBlockedEffectPacket;
import net.shirojr.titanfabric.util.LoggerUtil;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ImmunityEffect extends MobEffect {
    private static final Map<UUID, MobEffect> entityBlockedEffect = new ConcurrentHashMap<>();

    public ImmunityEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Nullable
    public static MobEffect getBlockedEffects(UUID uuid) {
        return entityBlockedEffect.get(uuid);
    }

    public static void setBlockedEffect(UUID uuid, @Nullable MobEffect effect) {
        if (effect == null) {
            entityBlockedEffect.remove(uuid);
            return;
        }
        entityBlockedEffect.put(uuid, effect);
    }

    public static void clearBlockedEffect(UUID uuid) {
        entityBlockedEffect.remove(uuid);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) return false;

        MobEffectInstance immunityEffect = entity.getEffect(TitanFabricStatusEffects.IMMUNITY);
        if (immunityEffect != null && immunityEffect.getDuration() <= 1) {
            UUID uuid = entity.getUUID();
            resetImmunity(entity);
            LoggerUtil.devLogger("Immunity expired for " + uuid + ". Cleared immunity effect");
        }

        return false;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration <= 1;
    }


    public static void checkAndBlockNegativeEffect(LivingEntity entity, MobEffectInstance newEffect) {
        if (entity.level() == null || entity.level().isClientSide()) return;
        MobEffectInstance immunityEffect = entity.getEffect(TitanFabricStatusEffects.IMMUNITY);

        if (immunityEffect != null && newEffect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
            UUID uuid = entity.getUUID();
            MobEffect blocked = entityBlockedEffect.get(uuid);

            if (blocked != null) {
                if (blocked == newEffect.getEffect().value()) {
                    entity.removeEffect(newEffect.getEffect());
                    LoggerUtil.devLogger("Immunity for " + uuid + " blocked known effect: " + newEffect.getEffect().value().getDescriptionId());
                }
            } else {
                MobEffect newlyBlocked = newEffect.getEffect().value();
                setBlockedEffect(uuid, newlyBlocked);
                if (entity instanceof ServerPlayer player) {
                    new ImmunityBlockedEffectPacket(uuid, newlyBlocked).sendPacket(player);
                }
                entity.removeEffect(newEffect.getEffect());
                LoggerUtil.devLogger("Immunity for " + uuid + " now protects against new effect: " + newEffect.getEffect().value().getDescriptionId());
            }
        }
    }

    public static void resetImmunity(LivingEntity entity) {
        UUID uuid = entity.getUUID();
        clearBlockedEffect(uuid);
        if (entity instanceof ServerPlayer player) {
            new ImmunityBlockedEffectPacket(uuid, Optional.empty()).sendPacket(player);
        }
        LoggerUtil.devLogger("Immunity reset for " + uuid + ". Cleared immunity effect");
    }

    public static void syncBlockedEffect(ServerPlayer player) {
        UUID uuid = player.getUUID();
        new ImmunityBlockedEffectPacket(uuid, getBlockedEffects(uuid)).sendPacket(player);
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributeContainer) {
        super.removeAttributeModifiers(attributeContainer);
    }
}
