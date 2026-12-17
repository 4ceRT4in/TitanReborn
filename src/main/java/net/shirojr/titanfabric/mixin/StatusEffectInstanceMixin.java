package net.shirojr.titanfabric.mixin;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.shirojr.titanfabric.access.StatusEffectInstanceAccessor;
import net.shirojr.titanfabric.data.BufferStatusEffectInstance;
import net.shirojr.titanfabric.init.TitanFabricStatusEffects;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
public class StatusEffectInstanceMixin implements StatusEffectInstanceAccessor {

    @Shadow
    private int duration;

    @Shadow
    @Final
    private Holder<MobEffect> type;
    @Shadow
    @Nullable
    private MobEffectInstance hiddenEffect;
    @Unique
    private MobEffectInstance previousStatusEffectInstance = null;

    @Unique
    private boolean appliedPreviousStatusEffectInstance = false;

    @Inject(method = "<init>(Lnet/minecraft/entity/effect/StatusEffectInstance;)V", at = @At("RETURN"))
    private void copyConstructorMixin(MobEffectInstance instance, CallbackInfo ci) {
        if (instance != null) {
            StatusEffectInstanceAccessor accessor = (StatusEffectInstanceAccessor) instance;
            MobEffectInstance previousEffect = accessor.titanfabric$getPreviousStatusEffect();
            if (previousEffect != null) {
                this.previousStatusEffectInstance = new MobEffectInstance(previousEffect);
                // this.appliedPreviousStatusEffectInstance = ((StatusEffectInstanceAccessor) instance).titanfabric$getPreviousStatusEffect();
            }
        }
    }

    // Add method to preserve state during serialization
    @Inject(method = "copyFrom", at = @At("RETURN"))
    private void copyFromMixin(MobEffectInstance that, CallbackInfo ci) {
        if (that != null) {
            StatusEffectInstanceAccessor accessor = (StatusEffectInstanceAccessor) that;
            MobEffectInstance previousEffect = accessor.titanfabric$getPreviousStatusEffect();
            if (previousEffect != null) {
                this.previousStatusEffectInstance = new MobEffectInstance(previousEffect);
                //this.appliedPreviousStatusEffectInstance = ((StatusEffectInstanceAccessor) that).titanfabric$getAppliedPreviousStatusEffect();
            }
        }
    }

    @Inject(method = "upgrade", at = @At("TAIL"))
    private void titanfabric$clearDiamondAbsorptionFallback(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        if (!this.type.equals(TitanFabricStatusEffects.DIAMOND_ABSORPTION)) return;
        this.hiddenEffect = null;
    }

    @Redirect(method = "update", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/effect/StatusEffect;canApplyUpdateEffect(II)Z"))
    private boolean updateMixin(MobEffect effect, int duration, int amplifier,
                                LivingEntity entity, Runnable overwriteCallback) {
        // Special case for Regeneration + Wither interaction
        if (effect.equals(MobEffects.REGENERATION) && entity.hasEffect(MobEffects.WITHER)) {
            MobEffectInstance witherEffect = entity.getEffect(MobEffects.WITHER);
            if (witherEffect != null) {
                int i = (50 + ((witherEffect.getAmplifier() + 1) * 10)) >> amplifier;
                return i <= 0 || duration % i == 0;
            }
        }
        return this.type.value().shouldApplyEffectTickThisTick(duration, amplifier);
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void updateMixin(LivingEntity entity, Runnable overwriteCallback,
                             CallbackInfoReturnable<Boolean> info) {
        if (this.previousStatusEffectInstance != null &&
                !info.getReturnValue() &&
                !this.appliedPreviousStatusEffectInstance &&
                this.previousStatusEffectInstance.getDuration() > 200) {

            // Create a copy of the previous effect to avoid modification issues
            MobEffectInstance updatedPrevEffect = new MobEffectInstance(
                    this.previousStatusEffectInstance.getEffect(),
                    this.previousStatusEffectInstance.getDuration() - 200,
                    this.previousStatusEffectInstance.getAmplifier()
            );

            entity.forceAddEffect(updatedPrevEffect, null);
            this.appliedPreviousStatusEffectInstance = true;
        }
    }

    @Inject(method = "writeNbt", at = @At("HEAD"))
    private void writeNbtMixin(CallbackInfoReturnable<Tag> cir) {
        if (this.previousStatusEffectInstance == null) return;
        BufferStatusEffectInstance buffer = new BufferStatusEffectInstance(
                this.previousStatusEffectInstance.getEffect(),
                this.previousStatusEffectInstance.getDuration(),
                this.previousStatusEffectInstance.getAmplifier()
        );
        BufferStatusEffectInstance.CODEC.encodeStart(NbtOps.INSTANCE, buffer).getPartialOrThrow();
    }

    @Inject(method = "fromNbt*", at = @At("RETURN"))
    private static void fromNbtMixin(CompoundTag nbt, CallbackInfoReturnable<MobEffectInstance> info) {
        MobEffectInstance result = info.getReturnValue();
        BufferStatusEffectInstance.CODEC.parse(NbtOps.INSTANCE, nbt).result().ifPresent(bufferInstance -> {
            if (!(result instanceof StatusEffectInstanceAccessor resultAccessor)) return;
            resultAccessor.titanfabric$setPreviousStatusEffect(
                    new MobEffectInstance(bufferInstance.effect(), bufferInstance.duration(), bufferInstance.amplifier())
            );
        });
    }

    @Override
    public void titanfabric$setPreviousStatusEffect(@Nullable MobEffectInstance statusEffectInstance) {
        this.previousStatusEffectInstance = statusEffectInstance != null ? new MobEffectInstance(statusEffectInstance) : null;
        this.appliedPreviousStatusEffectInstance = false;
    }

    @Override
    public @Nullable MobEffectInstance titanfabric$getPreviousStatusEffect() {
        return this.previousStatusEffectInstance;
    }

    @Override
    public void titanfabric$setDuration(int duration) {
        this.duration = duration;
    }
}
