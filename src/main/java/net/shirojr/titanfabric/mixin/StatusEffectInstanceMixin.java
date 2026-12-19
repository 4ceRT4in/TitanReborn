package net.shirojr.titanfabric.mixin;

import net.minecraft.core.Holder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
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
    private Holder<MobEffect> effect;
    @Shadow
    @Nullable
    private MobEffectInstance hiddenEffect;
    @Unique
    private MobEffectInstance previousStatusEffectInstance = null;

    @Unique
    private boolean appliedPreviousStatusEffectInstance = false;

    @Inject(method = "<init>(Lnet/minecraft/world/effect/MobEffectInstance;)V", at = @At("RETURN"))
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
    @Inject(method = "setDetailsFrom", at = @At("RETURN"))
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

    @Inject(method = "update(Lnet/minecraft/world/effect/MobEffectInstance;)Z", at = @At("TAIL"))
    private void titanfabric$clearDiamondAbsorptionFallback(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        if (!this.effect.equals(TitanFabricStatusEffects.DIAMOND_ABSORPTION)) return;
        this.hiddenEffect = null;
    }

    @WrapOperation(method = "tickServer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/effect/MobEffect;shouldApplyEffectTickThisTick(II)Z"))
    private boolean updateMixin(MobEffect effect, int duration, int amplifier, Operation<Boolean> original,
                                @Local(argsOnly = true) LivingEntity entity) {
        // Special case for Regeneration + Wither interaction
        if (this.effect.equals(MobEffects.REGENERATION) && entity.hasEffect(MobEffects.WITHER)) {
            MobEffectInstance witherEffect = entity.getEffect(MobEffects.WITHER);
            if (witherEffect != null) {
                int i = (50 + ((witherEffect.getAmplifier() + 1) * 10)) >> amplifier;
                return i <= 0 || duration % i == 0;
            }
        }
        return original.call(effect, duration, amplifier);
    }

    @Inject(method = "tickServer", at = @At("RETURN"))
    private void updateMixin(ServerLevel level, LivingEntity entity, Runnable overwriteCallback,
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
