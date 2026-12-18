package net.shirojr.titanfabric.cca.implementation;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.shirojr.titanfabric.TitanFabricComponents;
import net.shirojr.titanfabric.cca.component.DiamondAbsorptionComponent;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import net.shirojr.titanfabric.util.effects.DiamondAbsorptionHelper;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

public class DiamondAbsorptionComponentImpl implements DiamondAbsorptionComponent, AutoSyncedComponent {
    private static final float EPSILON = 0.01f;

    private final LivingEntity provider;

    private float diamondAbsorptionAmount;
    private float effectAbsorptionAmount;
    private float retainedAbsorptionCap;
    private float lastObservedAbsorptionAmount;
    private int lastObservedEffectAmplifier = -1;
    private int lastObservedEffectDuration;
    private boolean preserveAbsorptionOnRemoval;

    public DiamondAbsorptionComponentImpl(LivingEntity provider) {
        this.provider = provider;
    }

    @Override
    public float getDiamondAbsorptionAmount() {
        return diamondAbsorptionAmount;
    }

    @Override
    public void setDiamondAbsorptionAmount(float amount, boolean shouldSync) {
        float sanitized = Math.max(0.0f, amount);
        if (Math.abs(this.diamondAbsorptionAmount - sanitized) < EPSILON) return;

        this.diamondAbsorptionAmount = sanitized;
        if (shouldSync) {
            sync();
        }
    }

    @Override
    public float getEffectAbsorptionAmount() {
        return effectAbsorptionAmount;
    }

    @Override
    public void setEffectAbsorptionAmount(float amount, boolean shouldSync) {
        float sanitized = Math.max(0.0f, amount);
        if (Math.abs(this.effectAbsorptionAmount - sanitized) < EPSILON) return;

        this.effectAbsorptionAmount = sanitized;
        if (shouldSync) {
            sync();
        }
    }

    @Override
    public void sync() {
        TitanFabricComponents.DIAMOND_ABSORPTION.sync(provider);
    }

    @Override
    public void markPreserveAbsorptionOnRemoval() {
        this.preserveAbsorptionOnRemoval = true;
    }

    @Override
    public boolean consumePreserveAbsorptionOnRemoval() {
        boolean shouldPreserve = this.preserveAbsorptionOnRemoval;
        this.preserveAbsorptionOnRemoval = false;
        return shouldPreserve;
    }

    @Override
    public void serverTick() {
        MobEffectInstance effectInstance = provider.getEffect(TitanFabricStatusEffects.DIAMOND_ABSORPTION);
        float currentAbsorption = provider.getAbsorptionAmount();

        if (effectInstance != null) {
            this.preserveAbsorptionOnRemoval = false;
            int amplifier = effectInstance.getAmplifier();
            int duration = effectInstance.getDuration();
            float targetAmount = DiamondAbsorptionHelper.getAbsorptionAmount(amplifier);
            DiamondAbsorptionHelper.applyMaxAbsorptionModifier(provider, amplifier);
            this.retainedAbsorptionCap = Math.max(this.retainedAbsorptionCap, Math.max(currentAbsorption, targetAmount));

            if (amplifier != this.lastObservedEffectAmplifier || duration > this.lastObservedEffectDuration) {
                float updatedAbsorption = Math.max(currentAbsorption, targetAmount);
                if (updatedAbsorption > currentAbsorption) {
                    provider.setAbsorptionAmount(updatedAbsorption);
                    currentAbsorption = provider.getAbsorptionAmount();
                }

                float effectAmount = Math.min(currentAbsorption, targetAmount);
                setDiamondAbsorptionAmount(effectAmount, true);
                setEffectAbsorptionAmount(effectAmount, true);
                this.lastObservedAbsorptionAmount = currentAbsorption;
            }

            this.lastObservedEffectAmplifier = amplifier;
            this.lastObservedEffectDuration = duration;
        } else {
            this.lastObservedEffectAmplifier = -1;
            this.lastObservedEffectDuration = 0;
            if (this.diamondAbsorptionAmount > 0.0f) {
                setDiamondAbsorptionAmount(0.0f, true);
            }
            setEffectAbsorptionAmount(0.0f, true);
            this.preserveAbsorptionOnRemoval = false;

            if (this.retainedAbsorptionCap > EPSILON && currentAbsorption > EPSILON) {
                this.retainedAbsorptionCap = currentAbsorption;
                DiamondAbsorptionHelper.applyMaxAbsorptionModifier(provider.getAttributes(), currentAbsorption);
            } else {
                this.retainedAbsorptionCap = 0.0f;
                DiamondAbsorptionHelper.clearMaxAbsorptionModifier(provider);
            }
        }

        if (this.diamondAbsorptionAmount > currentAbsorption + EPSILON) {
            setDiamondAbsorptionAmount(currentAbsorption, true);
        }
        if (this.effectAbsorptionAmount > currentAbsorption + EPSILON) {
            setEffectAbsorptionAmount(currentAbsorption, true);
        }

        this.lastObservedAbsorptionAmount = currentAbsorption;
    }

    @Override
    public void readData(ValueInput input) {
        input.child("diamond_absorption").ifPresent(data -> {
            this.diamondAbsorptionAmount = data.getFloatOr("amount", 0.0f);
            this.effectAbsorptionAmount = data.getFloatOr("effect_amount", 0.0f);
            this.retainedAbsorptionCap = data.getFloatOr("retained_cap", 0.0f);
            this.lastObservedAbsorptionAmount = data.getFloatOr("last_absorption", 0.0f);
            this.lastObservedEffectAmplifier = data.getIntOr("last_amplifier", 0);
            this.lastObservedEffectDuration = data.getIntOr("last_duration", 0);
        });
    }

    @Override
    public void writeData(ValueOutput output) {
        ValueOutput data = output.child("diamond_absorption");
        data.putFloat("amount", this.diamondAbsorptionAmount);
        data.putFloat("effect_amount", this.effectAbsorptionAmount);
        data.putFloat("retained_cap", this.retainedAbsorptionCap);
        data.putFloat("last_absorption", this.lastObservedAbsorptionAmount);
        data.putInt("last_amplifier", this.lastObservedEffectAmplifier);
        data.putInt("last_duration", this.lastObservedEffectDuration);
    }

    @Override
    public void writeSyncPacket(RegistryFriendlyByteBuf buf, ServerPlayer recipient) {
        buf.writeFloat(this.diamondAbsorptionAmount);
        buf.writeFloat(this.effectAbsorptionAmount);
    }

    @Override
    public void applySyncPacket(RegistryFriendlyByteBuf buf) {
        this.diamondAbsorptionAmount = buf.readFloat();
        this.effectAbsorptionAmount = buf.readFloat();
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
        return player.equals(provider);
    }
}
